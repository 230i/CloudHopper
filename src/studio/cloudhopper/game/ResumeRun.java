package studio.cloudhopper.game;

import java.io.*;
import java.util.zip.CRC32;
import android.content.SharedPreferences;
import android.util.Base64;

/** One small snapshot of an interrupted run. No Java object deserialization. */
final class ResumeRun {
    private static final String KEY="paused.637";
    static void clear(SharedPreferences prefs){
        if(prefs.contains(KEY))prefs.edit().remove(KEY).apply();
    }
    static void transfer(Game g,Checkpoint c,boolean modern)throws IOException{
        int date=c.value(g.mapDay);
        boolean free=c.value(g.freeChoice),race=c.value(g.raceChoice);
        if(c.in!=null){
            if(date<19000101||date>99991231||free||race||g.restoreNight)throw new IOException();
            DayRoute.first(date);
            if(race)g.raceLength(false);
            g.start(free,race,date);
        }
        g.f.checkpoint(c);g.lens.checkpoint(c);
        if(race)for(Pilot p:g.rivals)p.checkpoint(c);
        g.journal.checkpoint(c);g.special.checkpoint(c);g.challenge.checkpoint(c);
        g.cadence.checkpoint(c);
        g.prevBest=c.value(g.prevBest);g.prevMs=c.value(g.prevMs);g.medals=c.value(g.medals);
        g.earnedStars=c.value(g.earnedStars);g.earnedLetters=c.value(g.earnedLetters);
        g.remaining=c.value(g.remaining);g.waking=c.value(g.waking);g.fromHome=c.value(g.fromHome);
        g.angle=c.value(g.angle);g.wingPose=c.value(g.wingPose);g.anim=c.value(g.anim);
        g.trailHead=c.value(g.trailHead);g.trailCount=c.value(g.trailCount);g.trailTick=c.value(g.trailTick);
        c.array(g.tx);c.array(g.ty);c.array(g.played);
        g.lastCloud=c.value(g.lastCloud);g.lastPickup=c.value(g.lastPickup);
        g.noticeIn=c.value(g.noticeIn);g.noticeOut=c.value(g.noticeOut);
        g.noticeStart=c.value(g.noticeStart);if(modern)c.array(g.notices);
        else{
            int[] old=new int[Special.COUNT+1+30];
            if(c.in==null)System.arraycopy(g.notices,0,old,0,old.length);
            c.array(old);
            if(g.noticeIn>old.length)throw new IOException();
            if(c.in!=null)System.arraycopy(old,0,g.notices,0,old.length);
            if(c.in!=null&&g.journal.rank==10)java.util.Arrays.fill(g.journal.best,0);
        }
        if(g.f.free!=free||g.f.race!=race||g.f.over||g.f.first<0||g.f.gates<0||g.f.x<0||
           g.trailHead<0||g.trailHead>=g.tx.length||g.trailCount<0||g.trailCount>g.tx.length||
           g.journal.rank<0||g.journal.rank>Journal.COUNT||g.noticeIn>g.notices.length||
           g.noticeOut<0||g.noticeOut>g.noticeIn||g.lens.scale<.5||g.lens.scale>.81)throw new IOException();
    }
    // Append to the 637 layout so interrupted runs from the previous version
    // remain readable. A trailer is optional only on the old snapshot.
    private static void details(Game g,Checkpoint c)throws IOException{
        if(c.value(638)!=638)throw new IOException();
        int finish=c.value(g.f.finish);
        if(finish!=Flight.FINISH&&(!g.f.race||finish!=Flight.LONG_FINISH))throw new IOException();
        if(c.in!=null&&g.f.race){
            g.raceLength(finish==Flight.LONG_FINISH);
            if(g.daily!=g.mapDay){g.daily=g.mapDay;g.recordMs=Safe.number(g.prefs,g.nightKey()+"."+g.mapDay,0);}
            g.setDistance(finish);
        }
        g.f.heldRoll=c.value(g.f.heldRoll);
        if(g.f.race)for(Pilot p:g.rivals)p.runner.heldRoll=c.value(p.runner.heldRoll);
        g.boost=c.value(g.boost);g.squash=c.value(g.squash);g.doubleFlash=c.value(g.doubleFlash);
        g.pointsTime=c.value(g.pointsTime);g.awardKind=c.value(g.awardKind);
        g.awardSum=c.value(g.awardSum);g.awardHot=c.value(g.awardHot);g.extraIcon=c.value(g.extraIcon);
        g.personalBest=c.value(g.personalBest);
        if(c.in!=null)g.awardText="+"+g.awardSum;
        c.array(g.life);c.array(g.px);c.array(g.py);c.array(g.dx);c.array(g.dy);c.array(g.shades);
    }
    static void permanent(Game g){
        Journal j=g.journal;
        int rank=Math.min(Journal.COUNT,Safe.number(g.prefs,"roost",0));
        if(j.rank<rank){
            j.load(rank,0,0,0);j.advanced=true;
            j.anchor(g.f);j.completed=j.earned=0;
        }
        if(j.rank==rank)for(int i=0;i<3;i++){
            j.best[i]=Math.min(j.goal(i),Math.max(j.best[i],Safe.number(g.prefs,"card"+i,0)));
        }
        for(int i=0;i<Special.COUNT;i++)
            g.special.restore(i,Math.max(g.special.best[i],Safe.number(g.prefs,"seal"+i,0)));
        if(g.f.classic()&&(Safe.number(g.prefs,"dailyStamp",0)==g.mapDay||Safe.number(g.prefs,"daily."+g.mapDay,0)==1))g.challenge.begin(g.mapDay,true);
    }
    private static void extra(Game g,Checkpoint c)throws IOException{
        g.pHead=c.value(g.pHead);if(g.pHead<0||g.pHead>=g.px.length)throw new IOException();g.oldTime=c.value(g.oldTime);g.oldIcon=c.value(g.oldIcon);
        g.oldExtra=c.value(g.oldExtra);g.oldHot=c.value(g.oldHot);g.oldSum=c.value(g.oldSum);
        g.slipTime=c.value(g.slipTime);g.cloudDepth=c.value(g.cloudDepth);
        g.f.trimInput=c.value(g.f.trimInput);
        g.f.pressed=c.value(g.f.pressed);g.f.steered=c.value(g.f.steered);
        g.challenge.slide=c.value(g.challenge.slide);
        g.challenge.startSlides=c.value(g.challenge.startSlides);
        g.challenge.prevSlides=c.value(g.challenge.prevSlides);
        if(c.in!=null){
            if(g.pHead<0||g.cloudDepth<0||g.f.trimInput<0||g.f.trimInput>1)throw new IOException();
            g.oldText="+"+g.oldSum;
        }
    }
    static void trick(Game g,Checkpoint c)throws IOException{
        g.spinTicks=c.value(g.spinTicks);g.spinLength=c.value(g.spinLength);g.spinSign=c.value(g.spinSign);
        if(g.spinLength<0||g.spinLength>202||g.spinTicks<0||g.spinTicks>g.spinLength||
            (g.spinLength>0&&(!g.f.crossing||Math.abs(g.spinSign)!=1)))throw new IOException();
    }
    static void current(Game g,Checkpoint c)throws IOException{
        g.f.motionState(c);
        if(g.f.race)for(Pilot p:g.rivals)p.runner.motionState(c);
        g.oldCardHint=c.value(g.oldCardHint);g.tuckBlend=c.value(g.tuckBlend);g.recoil=c.value(g.recoil);
        g.awardMask=c.value(g.awardMask);g.oldMask=c.value(g.oldMask);
        c.array(g.previousClip);
        if(g.f.activeSlides<0||g.f.activeSlides>g.f.clean||g.f.rollTicks<0||g.f.rollTicks>240||
            g.f.diveAge<0||g.f.diveAge>.21||g.remaining< -1e-8||g.remaining>Flight.STEP+.000001)throw new IOException();
    }
    static final class Buffer extends ByteArrayOutputStream{
        final CRC32 crc=new CRC32();
        final byte[] scratch=new byte[2048];
        final DataOutputStream stream=new DataOutputStream(this);
        Buffer(){super(40960);}
        long sum(){crc.reset();crc.update(buf,0,count);return crc.getValue();}
        String encode(){return Base64.encodeToString(buf,0,count,Base64.NO_WRAP);}
    }
    // Capture mutable state only on the game thread. The worker gets an
    // immutable copy. Publishing is ordered against pause, exit and restart.
    private static final java.util.concurrent.ExecutorService WRITER=
        java.util.concurrent.Executors.newSingleThreadExecutor(r->{
            Thread t=new Thread(r,"CloudHopper-checkpoint");t.setDaemon(true);return t;
        });
    static void publish(Game g,String data){g.prefs.edit().putString(KEY,data).apply();}
    static void save(Game g){capture(g,false);}
    static void autosave(Game g){capture(g,true);}
    private static void capture(Game g,boolean background){
        final long generation=++g.snapshotGeneration;
        try{
            Buffer bytes=g.storage;bytes.reset();
            DataOutputStream out=bytes.stream;
            out.writeInt(g.f.terrain.v46?-646:g.f.terrain.v47?-647:g.f.terrain.v48?-648:g.f.terrain.v49?-649:g.f.priorFlight?-650:g.f.previousSea?-651:-652);out.writeBoolean(g.f.terrain.priorHills);out.writeLong(g.routeSeed);out.writeBoolean(g.f.terrain.wideExit);out.writeBoolean(g.f.terrain.shallow);out.writeBoolean(g.f.terrain.earlier);out.writeBoolean(g.f.night);out.writeBoolean(g.f.terrain.legacy);out.writeBoolean(g.f.terrain.oldWidths);out.writeBoolean(g.f.terrain.priorRamp);
            Checkpoint c=new Checkpoint(null,out);c.scratch=bytes.scratch;transfer(g,c,true);details(g,c);extra(g,c);current(g,c);trick(g,c);out.writeDouble(g.f.auroraTime);g.expedition.checkpoint(c,g.f);
            out.writeLong(bytes.sum());
            if(!background){publish(g,bytes.encode());return;}
            byte[] snapshot=bytes.toByteArray();
            WRITER.execute(()->{
                String encoded=Base64.encodeToString(snapshot,Base64.NO_WRAP);
                new android.os.Handler(android.os.Looper.getMainLooper()).post(
                    ()->g.publishSnapshot(generation,encoded));
            });
        }catch(IOException invalid){clear(g.prefs);}
    }
    static void restore(Game g){
        g.snapshotGeneration++;
        try{
            String data=g.prefs.getString(KEY,null);
            if(data==null)return;
            if(data.length()>100000)throw new IOException();
            byte[] bytes=Base64.decode(data,Base64.NO_WRAP);
            if(bytes.length<16)throw new IOException();
            CRC32 crc=new CRC32();crc.update(bytes,0,bytes.length-8);
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
            if(crc.getValue()!=new DataInputStream(new ByteArrayInputStream(bytes,bytes.length-8,8)).readLong())throw new IOException();
            Checkpoint c=new Checkpoint(in,null);
            in.mark(8);int version=in.readInt();boolean varied=version==-646||version==-647||version==-648||version==-649||version==-650||version==-651||version==-652,steep=varied||version==-645,winds=steep||version==-644,fresh=winds||version==-643,latest=fresh||version==-642,modern=latest||version==-641||version==-640,current=modern||version==-639;
            if(!current)in.reset();
            g.v46=version==-646;g.v47=version==-647;g.v48=version==-648;g.v49=version==-649;
            g.priorHills=!varied||in.readBoolean();
            if(varied)g.routeSeed=in.readLong();
            g.wideExit=!steep||in.readBoolean();
            g.oldRunway=!fresh||in.readBoolean();g.priorCourse=!latest||in.readBoolean();g.restoreNight=latest&&in.readBoolean();
            g.restoringLegacy=!current||in.readBoolean();g.priorWidths=!modern||in.readBoolean();g.priorRamp=!latest&&version!=-641||in.readBoolean();
            g.restoring=true;
            try{
                transfer(g,c,modern);
                if(in.available()>8)details(g,c);
                else if(g.f.race)g.setDistance(Flight.FINISH);
                if(modern){extra(g,c);current(g,c);if(fresh)trick(g,c);
                    if(varied){
                        g.f.auroraTime=c.value(0.0);
                        if(g.f.auroraTime<0||g.f.auroraTime>g.f.doubleTime+1e-6)throw new IOException();
                        g.f.priorFlight=version!=-651&&version!=-652;g.f.previousSea=version!=-652;
                        if(version==-652||version==-651||in.available()>8)g.expedition.checkpoint(c,g.f);
                        else {g.expedition.startSlides=g.f.activeSlides;g.expedition.restore(g.f);}
                    }else if(winds){
                        // v44/v45 carried a 60-byte crossing trailer. Retain the
                        // posted score, drop the retired pickup and its popup.
                        if(in.skipBytes(60)!=60)throw new EOFException();
                        if((g.awardMask&(1<<16))!=0)g.pointsTime=-10;
                        if((g.oldMask&(1<<16))!=0)g.oldTime=-10;
                    }
                }
                else{
                    // Preserve already earned progress without promoting an idle run.
                    g.f.activeSlides=g.f.clean;
                    if(current){
                        extra(g,c);
                        g.awardMask=(1<<g.awardKind)|(g.extraIcon==0?0:1<<g.extraIcon);
                        g.oldMask=(1<<g.oldIcon)|(g.oldExtra==0?0:1<<g.oldExtra);
                    }
                    else if(g.f.classic()){
                    // Pre-639 runs had no per-island slide baseline.
                    g.challenge.prevSlides=g.f.clean;
                    g.challenge.startSlides=g.f.gates==0&&!g.f.crossing?0:g.f.clean;
                    g.challenge.slide=g.f.clean>g.challenge.startSlides;
                }
                    g.oldCardHint=!current&&g.f.classic()&&(g.f.gates>0||g.f.crossing);
                }
                g.glow=g.f.aurora()?Daylight.ease((g.f.currentDouble-Flight.AURORA_TIME)/.34):0;
                g.lastBackup=g.f.time;
            }finally{g.v49=g.v48=g.v47=g.v46=g.priorHills=g.wideExit=g.oldRunway=g.restoring=g.restoreNight=g.priorCourse=g.restoringLegacy=g.priorWidths=g.priorRamp=false;}
            permanent(g);
            if(in.available()!=8)throw new IOException();
            g.lens.setFixed(g.fixedLens,g.f);g.scene.reset(g.f,g.lens);
            g.zoom=(float)g.scene.scale;g.cam=(float)g.scene.origin-270;
            g.change(Game.PAUSE);
        }catch(IOException|RuntimeException badSave){
            g.journal.load(Safe.number(g.prefs,"roost",0),Safe.number(g.prefs,"card0",0),
                    Safe.number(g.prefs,"card1",0),Safe.number(g.prefs,"card2",0));
            for(int i=0;i<Special.COUNT;i++)g.special.restore(i,Safe.number(g.prefs,"seal"+i,0));
            g.expedition.begin();g.progressModified=false;clear(g.prefs);g.home();
        }
    }
}

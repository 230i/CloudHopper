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
    static void transfer(Game g,Checkpoint c)throws IOException{
        int date=c.value(g.mapDay);
        boolean free=c.value(g.freeChoice),race=c.value(g.raceChoice);
        if(c.in!=null){
            if(date<19000101||date>99991231||free&&race)throw new IOException();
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
        g.noticeStart=c.value(g.noticeStart);c.array(g.notices);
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
            if(g.daily!=g.mapDay){g.daily=g.mapDay;g.recordMs=0;}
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
        if(g.f.classic()&&Safe.number(g.prefs,"dailyStamp",0)==g.mapDay)g.challenge.begin(g.mapDay,true);
    }
    static void save(Game g){
        try{
            ByteArrayOutputStream bytes=new ByteArrayOutputStream(40960);
            DataOutputStream out=new DataOutputStream(bytes);
            Checkpoint c=new Checkpoint(null,out);transfer(g,c);details(g,c);
            CRC32 crc=new CRC32();crc.update(bytes.toByteArray());
            out.writeLong(crc.getValue());
            g.prefs.edit().putString(KEY,Base64.encodeToString(bytes.toByteArray(),Base64.NO_WRAP)).apply();
        }catch(IOException invalid){clear(g.prefs);}
    }
    static void restore(Game g){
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
            g.restoring=true;
            try{
                transfer(g,c);
                if(in.available()>8)details(g,c);
                else if(g.f.race)g.setDistance(Flight.FINISH);
            }finally{g.restoring=false;}
            permanent(g);
            if(in.available()!=8)throw new IOException();
            g.lens.setFixed(g.fixedLens,g.f);g.scene.reset(g.f,g.lens);
            g.zoom=(float)g.scene.scale;g.cam=(float)g.scene.origin-270;
            g.change(Game.PAUSE);
        }catch(IOException|RuntimeException badSave){
            g.journal.load(Safe.number(g.prefs,"roost",0),Safe.number(g.prefs,"card0",0),
                    Safe.number(g.prefs,"card1",0),Safe.number(g.prefs,"card2",0));
            for(int i=0;i<Special.COUNT;i++)g.special.restore(i,Safe.number(g.prefs,"seal"+i,0));
            g.progressModified=false;clear(g.prefs);g.home();
        }
    }
}

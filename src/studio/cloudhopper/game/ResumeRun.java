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
    static void save(Game g){
        try{
            ByteArrayOutputStream bytes=new ByteArrayOutputStream(40960);
            DataOutputStream out=new DataOutputStream(bytes);
            transfer(g,new Checkpoint(null,out));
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
            transfer(g,new Checkpoint(in,null));
            if(in.available()!=8)throw new IOException();
            g.lens.setFixed(g.fixedLens,g.f);g.scene.reset(g.f,g.lens);
            g.zoom=(float)g.scene.scale;g.cam=(float)g.scene.origin-270;
            g.change(Game.PAUSE);g.prefs.edit().putString(KEY,data).apply();
        }catch(IOException|RuntimeException badSave){
            clear(g.prefs);g.home();
        }
    }
}

package studio.cloudhopper.game;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.content.Context;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import java.io.FileOutputStream;
import java.util.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34,qualifiers="zh-rCN-w1080dp-h540dp-land-xxxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Upgrade39 {
 @Test public void run()throws Exception{
  Activity host=Robolectric.buildActivity(Activity.class).setup().get();
  Game g=new Game(host);g.layout(0,0,2160,1080);g.quality=2;g.lang=1;g.music=g.vibe=g.sound=g.voice=false;g.active=true;
  g.prefs.edit().clear().commit();

  for(int i=0;i<3;i++){
   java.io.File file=new java.io.File("prior"+i);

   g.home();
   try(java.io.DataInputStream w=new java.io.DataInputStream(new java.io.FileInputStream(file))){
    g.prefs.edit().putString("paused.637",w.readUTF()).commit();ResumeRun.restore(g);
    if(g.state!=Game.PAUSE||w.readDouble()!=g.f.x||w.readDouble()!=g.f.y||w.readInt()!=g.f.score()||
        w.readInt()!=g.f.finish||w.readInt()!=g.f.gates)throw new AssertionError("mismatch "+i);
    for(double e:g.f.terrain.edges)if(w.readDouble()!=e)throw new AssertionError("terrain "+i);
    for(int k=0;k<g.f.terrain.count;k++)if(w.readDouble()!=g.f.terrain.iy[k])throw new AssertionError("pickup "+i+"/"+k);
    g.back();g.simulate(g.lastSim+80);g.pause();ResumeRun.restore(g);
    if(!g.f.terrain.legacy||g.state!=Game.PAUSE)throw new AssertionError("twice");
    System.out.println("PASS old 0.6.38 snapshot, layout, score, continuation and second save "+i);
   }

  }
  g.dispose();
 }
}
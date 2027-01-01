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
public class Upgrade38 {
 @Test public void run()throws Exception{
  Activity host=Robolectric.buildActivity(Activity.class).setup().get();
  Game g=new Game(host);g.layout(0,0,2160,1080);g.quality=2;g.lang=1;g.music=g.vibe=g.sound=g.voice=false;g.active=true;
  g.prefs.edit().clear().commit();

  for(int i=0;i<3;i++){
   java.io.File file=new java.io.File("prior"+i);

   g.raceLength(true);g.start(i==1,i==2,20270106);g.change(Game.RUN);long tick=g.lastSim;
   Pilot p=new Pilot(1);p.reset(i==2?20270106:i==1?719:DayRoute.seed(20270106));
   p.runner.reset(i==2?20270106:i==1?719:DayRoute.seed(20270106),i==1,i==2);
   for(int j=1;j<=9600;j++){p.step();g.down=p.dive;g.simulate(tick+(j*1000L+239)/240);}
   if(g.state!=Game.RUN)throw new AssertionError();
   g.pause();try(java.io.DataOutputStream w=new java.io.DataOutputStream(new FileOutputStream(file))){
    w.writeUTF(g.prefs.getString("paused.637",""));w.writeDouble(g.f.x);w.writeDouble(g.f.y);
    w.writeInt(g.f.score());w.writeInt(g.f.finish);w.writeInt(g.f.gates);
    for(double e:g.f.terrain.edges)w.writeDouble(e);
    for(double e:g.f.terrain.iy)w.writeDouble(e);
   }

  }
  g.dispose();
 }
}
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
public class Frames{
 Game g;int w,h;
 void frame(String tag,int width,int height)throws Exception{
  w=width;h=height;g.layout(0,0,w,h);g.lastDraw=0;
  Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);g.draw(new Canvas(b));
  try(FileOutputStream out=new FileOutputStream("proof/"+tag+".jpg")){
   if(!b.compress(Bitmap.CompressFormat.JPEG,96,out))throw new AssertionError();
  }
  b.recycle();
 }
 @Test public void run()throws Exception{
  org.robolectric.android.controller.ActivityController<Activity> controller=Robolectric.buildActivity(Activity.class).setup();
  Activity host=controller.get();
  g=new Game(host);
  g.prefs.edit().clear().putBoolean("profileSince640",true).commit();
  g.a.night=Art.nightImage(host,false);g.skyBank=new Clouds(host,false);
  g.quality=2;g.lang=1;g.music=g.vibe=g.sound=g.voice=false;g.active=true;g.anim=2.2f;
  g.animal=2;g.home();frame("home",2048,930);
  g.openJournal();g.bookTab=2;g.previewRank=20;frame("palace",1768,1650);g.back();
  int date=20270101;
  for(int round=0;round<3;round++){
   g.start(false,false,date);
   long t=android.os.SystemClock.uptimeMillis()+900000;
   g.wake(t);
   for(int i=1;i<=13;i++)g.simulate(t+i*40);
   g.waking=0;
   long seed=DayRoute.seed(date);
   Pilot p=new Pilot(round%2);p.reset(seed);p.runner.reset(seed,false);p.precise=round==1;
   Flight f=g.f;
   boolean approach=false,bank=false;
   for(int i=1;i<170000&&!f.over;i++){
     p.step();g.down=p.dive;
     g.simulate(t+520+(i*1000L+239)/240);
     if(i%4!=0||f.over)continue;
     g.anim=2.2f+(float)f.time;
     if(!approach&&round==0&&f.terrain.rim(0)-f.x<1580){
         approach=true;frame("ramp",2048,930);
     }
     if(!bank&&round==0&&f.crossing&&f.progress()>.62){
         bank=true;frame("inlet",2048,930);
     }
   }
   if(!f.over||g.state!=Game.SLEEP||g.board.size!=round+1)throw new AssertionError("run");
   System.out.println("Completed "+f.score()+" "+f.island()+" "+f.time+" "+g.lastRank);
   g.rest.age=4;
   if(round==2){
     frame("sleep",2048,930);frame("fold",1768,1650);frame("narrow",904,988);
     g.tap(g.mx,g.my-52*g.resultScale());
     if(g.state!=Game.BOARD)throw new AssertionError("board hit");
     frame("scores",1768,1650);
   }
   g.home();
  }
  g.dispose();controller.pause().stop().destroy();
 }
}

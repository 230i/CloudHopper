package studio.cloudhopper.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.view.MotionEvent;
import android.view.ViewGroup;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@org.robolectric.annotation.ConscryptMode(org.robolectric.annotation.ConscryptMode.Mode.OFF)
@RunWith(RobolectricTestRunner.class)
@Config(qualifiers="zh-rCN-w960dp-h540dp-land-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CompatibilityTest {
    private Game g;
    private void finger(int action,int... ids){
        MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[ids.length];
        MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[ids.length];
        for(int i=0;i<ids.length;i++){
            props[i]=new MotionEvent.PointerProperties();props[i].id=ids[i];
            coords[i]=new MotionEvent.PointerCoords();
            coords[i].x=g.mx*g.unit;coords[i].y=g.my*g.unit;
        }
        MotionEvent e=MotionEvent.obtain(0,0,action,ids.length,props,coords,0,0,1,1,0,0,0,0);
        g.onTouchEvent(e);e.recycle();
    }
    private void render(Canvas canvas){g.draw(canvas);}
    @Test public void launchPlayResumeAndExit(){
        Context app=org.robolectric.RuntimeEnvironment.getApplication();
        SharedPreferences prefs=app.getSharedPreferences("cloud.hopper.preferences",0);
        prefs.edit().clear().putInt("fps",900).putInt("quality",-2).putString("locale","bad")
            .putInt("seal0",3).putInt("seal5",1).putInt("pet",2).putInt("roost",2).commit();
        org.robolectric.android.controller.ActivityController<MainActivity> life=
            Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity host=life.get();
        g=(Game)((ViewGroup)host.findViewById(android.R.id.content)).getChildAt(0);
        host.onWindowFocusChanged(true);
        assertTrue(g.active);assertEquals(0,g.limit);assertEquals(0,g.quality);assertEquals(0,g.language);
        assertEquals(2,g.animal);assertEquals(2,g.journal.rank);assertEquals(33,g.special.mask);
        int[][] sizes={{800,480,0,0},{1280,720,0,0},{1280,960,84,0},{1600,720,104,20},{1024,1024,0,0}};
        for(int[] s:sizes){
            g.layout(0,0,s[0],s[1]);g.cutL=s[2];g.cutT=s[3];g.layoutGame();
            assertTrue(g.unit*770<=s[0]-2*s[2]+.01);
            assertTrue(g.unit*540<=s[1]-2*s[3]+.01);
            Bitmap image=Bitmap.createBitmap(s[0],s[1],Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(image);
            g.home();render(canvas);
            assertTrue((image.getPixel(s[0]/2,s[1]/2)>>>24)>0);
            g.openJournal();g.bookTab=1;g.sealPage=2;render(canvas);g.back();
            g.start(false,false);render(canvas);
            finger(MotionEvent.ACTION_DOWN,3);assertTrue(g.down);assertEquals(Game.RUN,g.state);
            finger(MotionEvent.ACTION_POINTER_DOWN | (1<<8),3,5);
            finger(MotionEvent.ACTION_POINTER_UP,3,5);assertFalse(g.down);
            finger(MotionEvent.ACTION_UP,5);
            finger(MotionEvent.ACTION_DOWN,4);finger(MotionEvent.ACTION_CANCEL,4);assertFalse(g.down);
            g.simulate(g.lastSim+200);assertEquals(0,g.f.time,0);
            g.simulate(g.lastSim+200);assertTrue(g.f.time>0);
            render(canvas);
            double clock=g.f.time;host.onWindowFocusChanged(false);
            assertEquals(Game.PAUSE,g.state);assertFalse(g.down);
            g.simulate(g.lastSim+9000);assertEquals(clock,g.f.time,0);
            host.onWindowFocusChanged(true);assertEquals(Game.PAUSE,g.state);
            g.back();assertEquals(Game.RUN,g.state);
            g.f.clock=.001;g.simulate(g.lastSim+80);assertEquals(Game.SLEEP,g.state);
            for(int i=0;i<48;i++)g.tickRest(.07f);
            assertTrue(g.rest.ready());render(canvas);
            for(int m=0;m<2;m++){
                g.start(m==0,m==1);g.wake(100);g.simulate(250);render(canvas);
                g.pause();g.finish();assertEquals(Game.STATS,g.state);render(canvas);
            }
            g.home();image.recycle();
        }
        Art lite=new Art(host,true);
        assertTrue(lite.dawn.getWidth()<1000 && lite.night.getWidth()<1000);
        assertEquals(g.a.friends.getWidth(),lite.friends.getWidth());
        g.start(false,false);g.wake(100);g.simulate(250);
        life.pause().stop();assertFalse(g.active);assertEquals(Game.PAUSE,g.state);
        life.restart().start().resume();host.onWindowFocusChanged(true);assertTrue(g.active);
        life.pause().stop().destroy();
        g.focus(true);g.dispose();assertFalse(g.active);assertNull(g.pool);assertNull(g.musicPlayer);
        System.out.println("PASS API "+Build.VERSION.SDK_INT+" launches, 5 viewports, gestures, modes, sleep, lifecycle and preferences");
    }
}

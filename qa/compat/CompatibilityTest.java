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
    private void slide(int a,float x,float y){
        MotionEvent e=MotionEvent.obtain(1000,1000+a*70,a,(g.mx+x)*g.unit,(g.my+y)*g.unit,0);
        g.onTouchEvent(e);e.recycle();
    }
    private void regression(MainActivity host,SharedPreferences prefs){
        for(int mode=0;mode<3;mode++){
            g.start(mode==1,mode==2);g.wake(1000);g.down=true;
            for(int i=0;i<8;i++)g.simulate(g.lastSim+120);
            double t=g.f.time+g.inputCount*Flight.STEP;
            g.simulate(g.lastSim+500);
            assertEquals(t,g.f.time,1e-9);assertEquals(Game.PAUSE,g.state);
            g.pause();
            slide(0,0,-90);slide(2,35,0);slide(1,97,143);
            assertEquals(Game.PAUSE,g.state);
            slide(0,-105,77);slide(1,105,77);assertEquals(Game.PAUSE,g.state);
            slide(0,11,143);slide(1,13,143);assertEquals(Game.PAUSE,g.state);
            assertTrue(prefs.contains("paused.637"));
            double x=g.f.x,y=g.f.y,clock=g.f.clock;int sum=g.savedStars,score=g.f.score();
            Flight reference=new Flight();reference.reset(mode==2?g.daily:mode==1?719L:DayRoute.seed(g.mapDay),mode==1,mode==2);
            reference.factor=mode==0?Journal.factor(g.journal.startRank):100;
            for(int i=0;i<Math.round(g.f.time*240);i++)reference.step(true);
            Pilot opponent=new Pilot(0);opponent.reset(g.daily);
            if(mode==2)for(int i=0;i<Math.round(g.f.time*240);i++)opponent.step();
            String snapshot=prefs.getString("paused.637",null);g.home();
            // Use the actual snapshot after evicting in-memory state.
            assertFalse(prefs.contains("paused.637"));
            prefs.edit().putString("paused.637",snapshot).commit();
            ResumeRun.restore(g);
            assertEquals(Game.PAUSE,g.state);assertEquals(x,g.f.x,0);assertEquals(y,g.f.y,0);
            assertEquals(clock,g.f.clock,0);assertEquals(score,g.f.score());assertFalse(g.down);
            g.back();g.pause();assertEquals(sum,g.savedStars);
            g.back();
            for(int i=0;i<30;i++){
                g.simulate(g.lastSim+100);
                for(int j=0;j<24;j++){reference.step(false);if(mode==2)opponent.step();}
                assertEquals(reference.x,g.f.x,1e-6);assertEquals(reference.score(),g.f.score());
                if(mode==2)assertEquals(opponent.runner.x,g.rivals[0].runner.x,1e-6);
            }
            g.simulate(g.lastSim+1400);assertEquals(Game.PAUSE,g.state);
            g.finish();assertFalse(prefs.contains("paused.637"));
        }
        g.raceLength(false);g.start(false,true);
        slide(0,71,-179);slide(1,71,-179);
        assertEquals(Game.READY,g.state);assertEquals(9600,g.f.finish);
        assertEquals(9600,g.rivals[0].runner.finish);
        g.wake(100);g.simulate(250);g.pause();ResumeRun.restore(g);
        assertEquals(Game.PAUSE,g.state);assertTrue(g.marathon);assertEquals(9600,g.f.finish);
        g.home();g.raceLength(false);g.start(false,true);g.wake(100);g.simulate(250);g.pause();
        try{
            java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
            java.io.DataOutputStream out=new java.io.DataOutputStream(bytes);
            ResumeRun.transfer(g,new Checkpoint(null,out),false);
            java.util.zip.CRC32 check=new java.util.zip.CRC32();check.update(bytes.toByteArray());
            out.writeLong(check.getValue());
            prefs.edit().putString("paused.637",android.util.Base64.encodeToString(bytes.toByteArray(),android.util.Base64.NO_WRAP)).commit();
        }catch(java.io.IOException e){throw new AssertionError(e);}
        g.raceLength(true);ResumeRun.restore(g);
        assertEquals(Game.PAUSE,g.state);assertFalse(g.marathon);assertEquals(4800,g.f.finish);
        g.home();g.start(false,false);g.change(Game.RUN);
        g.f.time=1;g.f.chain=3;g.f.points=90;g.reward(Flight.SMOOTH,90);assertFalse(g.awardHot);
        g.f.time+=.04;g.f.points+=100;g.f.extra+=100;g.reward(Flight.LETTER,200);assertTrue(g.awardHot);
        assertEquals("+"+g.f.scaled(90),g.oldText);assertFalse(g.oldHot);g.pHead=19;int first=g.lastValue;
        g.f.points+=20;g.f.extra+=20;g.reward(Flight.GUST,40);
        assertEquals(first+g.lastValue,g.awardSum);assertEquals(Flight.LETTER,g.extraIcon);
        g.pause();prefs.edit().putInt("roost",7).putInt("seal2",1).putInt("card0",2).commit();
        ResumeRun.restore(g);assertEquals(Game.PAUSE,g.state);assertEquals(7,g.journal.rank);assertEquals(19,g.pHead);assertEquals("+"+g.f.scaled(90),g.oldText);
        assertEquals(Flight.LETTER,g.extraIcon);assertTrue(g.special.best[2]>=1);
        g.back();g.pause();assertEquals(7,prefs.getInt("roost",0));g.home();
        prefs.edit().putString("paused.637","broken").commit();
        ResumeRun.restore(g);assertEquals(Game.HOME,g.state);assertFalse(prefs.contains("paused.637"));
        assertEquals(2,Game.divisor(120,90));assertEquals(2,Game.divisor(90,60));
        assertEquals(1,Game.divisor(119.88f,120));assertEquals(2,Game.divisor(60,30));
        System.out.println("PASS 3 snapshot continuations, score & rival equivalence, menu, gaps, pacing");
    }
    @Test public void profileGeneration(){
        Context ctx=org.robolectric.RuntimeEnvironment.getApplication();
        SharedPreferences prefs=ctx.getSharedPreferences("cloud.hopper.preferences",0);
        prefs.edit().clear().putInt("roost",10).putInt("pet",2).putInt("best",8555)
             .putString("paused.637","old").putInt("seal0",3).putInt("topClassic.size",18).commit();
        org.robolectric.android.controller.ActivityController<android.app.Activity> temp=Robolectric.buildActivity(android.app.Activity.class).setup();
        android.app.Activity host=temp.get();
        Game first=new Game(host);
        assertEquals(0,first.journal.rank);assertEquals(0,first.board.size);assertEquals(0,first.best);
        assertFalse(prefs.contains("paused.637"));assertFalse(prefs.contains("seal0"));first.dispose();
        prefs.edit().putInt("roost",19).putInt("pet",2).putInt("best",1234).commit();
        Game next=new Game(host);
        assertEquals(19,next.journal.rank);assertEquals(2,next.animal);assertEquals(1234,next.best);
        next.dispose();temp.pause().stop().destroy();
        System.out.println("PASS reset old data once, retain 640 progress on next launch");
    }
    @Test public void launchPlayResumeAndExit(){
        Context app=org.robolectric.RuntimeEnvironment.getApplication();
        SharedPreferences prefs=app.getSharedPreferences("cloud.hopper.preferences",0);
        prefs.edit().clear().putBoolean("profileSince640",true).putInt("fps",900).putInt("quality",-2).putString("locale","bad")
            .putString("seal1","bad").putString("effect","oops").putString("classic.touches","x").putInt("seal0",3).putInt("seal5",1).putInt("pet",2).putInt("roost",2).commit();
        org.robolectric.android.controller.ActivityController<MainActivity> life=
            Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity host=life.get();
        g=(Game)((ViewGroup)host.findViewById(android.R.id.content)).getChildAt(0);
        host.onWindowFocusChanged(true);
        assertTrue(g.active);assertEquals(0,g.limit);assertEquals(0,g.quality);assertEquals(0,g.language);
        assertEquals(2,g.animal);assertEquals(2,g.journal.rank);assertEquals(33,g.special.mask);
        int[][] sizes={{2048,930,0,0},{1920,904,105,24},{1768,1650,28,27},{904,988,0,0},{800,480,0,0},{1280,720,0,0},{1280,960,84,0},{1600,720,104,20},{1024,1024,0,0}};
        for(int[] s:sizes){
            g.layout(0,0,s[0],s[1]);g.cutL=s[2];g.cutT=s[3];g.layoutGame();
            assertTrue(g.unit*770<=s[0]-2*s[2]+.01);
            assertTrue(g.unit*540<=s[1]-2*s[3]+.01);
            Bitmap image=Bitmap.createBitmap(s[0],s[1],Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(image);
            g.home();render(canvas);
            assertEquals(s[0]*.5f,(g.mx+Nightfall.X*g.resultScale())*g.unit,.002f);
            assertEquals(s[1]*.5f,g.my*g.unit,.002f);
            assertTrue(g.my-234>=s[3]/g.unit);
            assertTrue(g.mx-325>=g.side);
            g.under=Game.HOME;
            for(int layer:new int[]{Game.BOOK,Game.ANIMALS,Game.MIX,Game.OPTIONS}){
                g.change(layer);render(canvas);
            }
            g.home();g.openJournal();g.bookTab=2;g.previewRank=20;render(canvas);
            assertTrue(g.mx-215-19>=g.side);g.tap(g.mx-215,g.my+84);assertEquals(10,g.previewRank);
            g.tap(g.mx-215,g.my+84);assertEquals(5,g.previewRank);
            g.back();g.home();
            g.tap(g.side+279,g.top+28);assertEquals(Game.BOARD,g.state);render(canvas);
            g.back();assertEquals(Game.HOME,g.state);int entries=g.board.size;
            assertTrue((image.getPixel(s[0]/2,s[1]/2)>>>24)>0);
            g.openJournal();g.bookTab=1;g.sealPage=2;render(canvas);g.back();
            g.start(false,false);render(canvas);
            finger(MotionEvent.ACTION_DOWN,3);assertTrue(g.down);assertEquals(Game.RUN,g.state);
            finger(MotionEvent.ACTION_POINTER_DOWN | (1<<8),3,5);
            finger(MotionEvent.ACTION_POINTER_UP,3,5);assertFalse(g.down);
            finger(MotionEvent.ACTION_UP,5);
            finger(MotionEvent.ACTION_DOWN,4);finger(MotionEvent.ACTION_CANCEL,4);assertFalse(g.down);
            g.simulate(g.lastSim+200);assertEquals(0,g.f.time,0);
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
            g.saveRun();assertEquals(entries+1,g.board.size);
            g.tap(g.mx+Nightfall.X*g.resultScale(),g.my-82*g.resultScale());
            assertEquals(Game.BOARD,g.state);render(canvas);
            g.back();assertEquals(Game.SLEEP,g.state);assertEquals(entries+1,g.board.size);
            for(int m=0;m<2;m++){
                g.start(m==0,m==1);g.wake(100);g.simulate(250);render(canvas);
                g.pause();g.finish();assertEquals(Game.STATS,g.state);render(canvas);
            }
            g.home();image.recycle();
        }
        g.start(true,false);g.change(Game.RUN);
        for(int j=0;j<70;j++){g.down=j<17;g.simulate(g.lastSim+32);}
        g.pause();assertTrue(g.canRetry());int coins=g.savedStars;
        double before=g.f.time;
        g.tap(g.mx,g.my+29);assertEquals(Game.RUN,g.state);
        assertTrue(g.f.time<before);assertFalse(g.f.onGround);
        double replay=g.f.x;
        g.simulate(g.lastSim+57);g.pause();assertEquals(coins,g.savedStars);
        g.retryHill();assertEquals(replay,g.f.x,0);g.home();
        g.start(false,true);g.change(Game.RUN);g.simulate(g.lastSim+450);
        assertEquals(Game.PAUSE,g.state);assertEquals(0,g.f.time,0);
        regression(host,prefs);
        assertEquals(sizes.length,g.board.size);
        for(int i=0;i<25;i++){
            g.start(false,false);g.change(Game.RUN);g.f.time=5;g.f.points=10000+i*100;
            g.f.travel=3000;g.f.over=true;g.finish();g.saveRun();
            assertEquals(1,g.lastRank);
        }
        assertEquals(20,g.board.size);assertEquals(4,g.board.pages());
        for(int i=0;i<5;i++){
            Leaderboard loaded=new Leaderboard(i);loaded.load(prefs);
            assertEquals(20,loaded.size);
            for(int j=1;j<20;j++)assertTrue(loaded.value(loaded.rows[j-1])>=loaded.value(loaded.rows[j]));
        }
        g.home();g.openBoard();
        for(int i=0;i<5;i++){
            g.tap(g.mx-210+100*i,g.my-170);assertEquals(i,g.shown().metric);
            g.tap(g.mx,g.my-84);assertEquals(0,g.boardDetail);g.back();
        }
        g.back();
        g.start(false,false);g.change(Game.RUN);g.f.time=5;g.f.points=12400;
        g.f.travel=3000;g.f.over=true;g.finish();assertEquals(2,g.lastRank);
        g.start(false,false);g.change(Game.RUN);g.f.time=5;g.f.points=12390;
        g.f.travel=3100;g.f.over=true;g.finish();assertEquals(1,g.lastRank);
        Leaderboard again=new Leaderboard();again.load(prefs);
        assertEquals(20,again.size);assertEquals(310,again.rows[0].metres);
        for(int i=1;i<20;i++)assertFalse(again.rows[i].ahead(again.rows[i-1]));
        g.home();g.openBoard();g.tap(g.mx-100,g.my+166);assertEquals(3,g.boardPage);
        g.tap(g.mx+100,g.my+166);assertEquals(0,g.boardPage);g.back();
        System.out.println("PASS Classic top 20, order, ties, pause, duplicate save, paging and reload");
        try{
            byte[] bytes=g.board.exportData();
            Leaderboard copy=Leaderboard.read(new java.io.ByteArrayInputStream(bytes));
            assertEquals(20,copy.size);assertEquals(310,copy.rows[0].metres);
            copy.merge(g.board,prefs);
            assertArrayEquals(bytes,copy.exportData());
            bytes[51]^=1;
            try{Leaderboard.read(new java.io.ByteArrayInputStream(bytes));fail("invalid backup");}
            catch(java.io.IOException expected){}
            g.openBoard();g.tap(g.mx,g.my-84);assertEquals(0,g.boardDetail);g.back();
            assertEquals(Game.BOARD,g.state);g.back();assertEquals(Game.HOME,g.state);
            int leader=g.board.rows[0].score;
            g.start(false,false,20270101);g.change(Game.RUN);g.f.time=50;g.f.points=leader+1000;
            g.pause();g.finish();assertEquals(leader,g.maxScore);assertEquals(20,g.board.size);
            for(int gap:new int[]{200,249,250,251,299,300,301,350,400,449}){
                g.start(false,true,20270101);g.change(Game.RUN);g.simulate(g.lastSim+gap);
                assertEquals(24,Math.round(g.f.time*240));assertEquals(Game.RUN,g.state);
                for(int j=0;j<6;j++)g.simulate(g.lastSim+16);
                assertEquals((long)Math.floor((gap+96)*.24+1e-7),Math.round(g.f.time*240));
            }
            g.start(false,true,20270101);g.change(Game.RUN);g.f.time=44;g.f.over=true;g.finish();
            g.start(false,true,20270102);g.change(Game.RUN);g.pause();g.home();
            g.start(false,true,20270101);assertEquals(44000,g.recordMs);
            g.start(false,false,20270101);g.change(Game.RUN);g.f.time=10;g.f.points=41000;g.f.over=true;g.finish();
            g.rest.age=.7;slide(0,-50,160);slide(1,-50,160);
            assertTrue(g.rest.ready());assertEquals(Game.SLEEP,g.state);
            g.home();
        }catch(java.io.IOException fail){throw new AssertionError(fail);}
        System.out.println("PASS award layers, cursor, backups, unfinished scores, 10 stalls, night dates, rest skip");
        Art lite=new Art(host,true);
        assertTrue(lite.dawn.getWidth()<1000 && lite.night.getWidth()<1000);
        assertEquals(g.a.friends.getWidth(),lite.friends.getWidth());
        g.start(false,false);g.wake(100);g.simulate(250);
        life.pause().stop();assertFalse(g.active);assertEquals(Game.PAUSE,g.state);
        life.restart().start().resume();host.onWindowFocusChanged(true);assertTrue(g.active);
        life.pause().stop().destroy();
        g.focus(true);g.dispose();assertFalse(g.active);assertNull(g.pool);assertNull(g.musicPlayer);
        System.out.println("PASS API "+Build.VERSION.SDK_INT+" launches, 9 viewports, gestures, modes, sleep, lifecycle and preferences");
    }
}

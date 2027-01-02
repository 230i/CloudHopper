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
    private void markActive(){
        g.f.steered=true;g.f.activeSlides=1;g.f.clean=Math.max(1,g.f.clean);
    }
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
        for(int mode=0;mode<1;mode++){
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
            Flight reference=new Flight();reference.reset(mode==1?719L:g.routeSeed,mode==1,false);
            reference.factor=mode!=1?Journal.factor(g.journal.startRank):100;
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
            assertFalse(g.f.held);assertEquals(0,g.f.rollTicks);
            reference.cancelPress();
            g.back();g.pause();assertEquals(sum,g.savedStars);
            g.back();
            for(int i=0;i<30;i++){
                g.simulate(g.lastSim+100);
                for(int j=0;j<24;j++){reference.step(false);if(mode==2)opponent.step();}
                assertEquals(reference.x,g.f.x,1e-6);assertEquals(reference.score(),g.f.score());
                assertEquals(mode==2,g.f.night);
            }
            g.simulate(g.lastSim+1400);assertEquals(Game.PAUSE,g.state);
            g.finish();assertFalse(prefs.contains("paused.637"));
        }
        g.home();g.start(false,false,20261230);g.wake(1000);
        g.simulate(g.lastSim+150);g.pause();
        double resumedX=g.f.x;
        String encoded=prefs.getString("paused.637",null);assertNotNull(encoded);
        byte[] now=android.util.Base64.decode(encoded,android.util.Base64.NO_WRAP);
        // Strip the 646 flags, seed, spin and aurora clock.
        byte[] legacy=new byte[now.length-46];
        System.arraycopy(now,0,legacy,0,4);System.arraycopy(now,17,legacy,4,2);
        System.arraycopy(now,20,legacy,6,now.length-60);
        java.nio.ByteBuffer.wrap(legacy).putInt(-640);
        java.util.zip.CRC32 ck=new java.util.zip.CRC32();ck.update(legacy,0,legacy.length-8);
        java.nio.ByteBuffer.wrap(legacy).putLong(legacy.length-8,ck.getValue());
        g.home();prefs.edit().putString("paused.637",android.util.Base64.encodeToString(legacy,android.util.Base64.NO_WRAP)).commit();
        ResumeRun.restore(g);assertEquals(Game.PAUSE,g.state);assertTrue(g.f.terrain.priorRamp);
        assertEquals(resumedX,g.f.x,0);
        ResumeRun.save(g);ResumeRun.restore(g);assertTrue(g.f.terrain.priorRamp);
        g.home();g.start(false,false,20261230);assertFalse(g.f.terrain.priorRamp);g.home();
        assertEquals(22222222L,Game.framePeriod(90,60));
        assertEquals(16666667L,Game.framePeriod(120,90));
        assertEquals(0,Game.framePeriod(119.88f,120));
        System.out.println("PASS previous 640 checkpoint restore, second save and clean new ramp");
        g.start(false,true);
        assertFalse(g.f.night);assertFalse(g.f.free);assertTrue(g.f.classic());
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
        System.out.println("PASS classic snapshot continuation, score equivalence, menu, gaps, pacing");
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
            assertTrue(g.unit*770<=s[0]+.01);assertTrue(g.unit*540<=s[1]+.01);
            assertEquals(24,g.rightSide,.001f);
            assertTrue(g.unit*668<=s[0]-2*s[2]+.01);
            assertTrue(g.unit*472<=s[1]-2*s[3]+.01);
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
            g.openJournal();g.bookTab=1;g.sealPage=2;render(canvas);g.tap(g.mx+173,g.my-167);assertEquals(3,g.bookTab);render(canvas);g.back();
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
            markActive();g.f.clock=.001;g.simulate(g.lastSim+80);assertEquals(Game.SLEEP,g.state);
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
        g.pause();assertFalse(g.canRetry());assertFalse(g.f.free);g.home();
        g.start(false,true);g.change(Game.RUN);g.simulate(g.lastSim+450);
        assertEquals(Game.PAUSE,g.state);assertEquals(0,g.f.time,0);
        regression(host,prefs);
        assertEquals(sizes.length,g.board.size);
        for(int i=0;i<25;i++){
            g.start(false,false);g.change(Game.RUN);g.f.time=5;g.f.points=10000+i*100;
            markActive();g.f.travel=3000;g.f.over=true;g.finish();g.saveRun();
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
        markActive();g.f.travel=3000;g.f.over=true;g.finish();assertEquals(2,g.lastRank);
        g.start(false,false);g.change(Game.RUN);g.f.time=5;g.f.points=12390;
        markActive();g.f.travel=3100;g.f.over=true;g.finish();assertEquals(1,g.lastRank);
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
                assertEquals(12,Math.round(g.f.time*240));assertEquals(Game.RUN,g.state);
                for(int j=0;j<16;j++)g.simulate(g.lastSim+16);
                assertEquals((long)Math.floor((gap+256)*.24+1e-7),Math.round(g.f.time*240));
            }
            byte[] full=Leaderboard.exportAll(g.rankings);
            Leaderboard[] copiedBoards=Leaderboard.readAll(new java.io.ByteArrayInputStream(full));
            assertEquals(5,copiedBoards.length);
            for(int pos=0;pos<5;pos++){
                Leaderboard src=g.rankings[pos],dst=copiedBoards[pos];
                assertEquals(src.size,dst.size);
                for(int row=0;row<src.size;row++)assertEquals(src.value(src.rows[row]),dst.value(dst.rows[row]));
            }
            full[full.length-2]^=2;
            try{Leaderboard.readAll(new java.io.ByteArrayInputStream(full));fail("damaged multi-table backup");}
            catch(java.io.IOException expected){}
            g.start(false,true,20270101);assertTrue(g.f.classic());assertFalse(g.f.night);
            g.start(false,false,20270101);g.change(Game.RUN);g.f.time=10;g.f.points=41000;g.f.over=true;g.finish();
            g.rest.age=.7;slide(0,-50,160);slide(1,-50,160);
            assertTrue(g.rest.ready());assertEquals(Game.SLEEP,g.state);
            g.home();
        }catch(java.io.IOException fail){throw new AssertionError(fail);}
        System.out.println("PASS award layers, cursor, backups, unfinished scores, 10 stalls, retired modes, rest skip");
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
    void frame(int width,int height,String tag)throws Exception{
        if(g.getWidth()!=width||g.getHeight()!=height){g.layout(0,0,width,height);g.layoutGame();}g.lastDraw=0;
        Bitmap b=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);g.draw(new Canvas(b));
        if(Build.VERSION.SDK_INT==34&&new java.io.File("proof").isDirectory())try(java.io.FileOutputStream o=new java.io.FileOutputStream("proof/52"+tag+".jpg")){
            assertTrue(b.compress(Bitmap.CompressFormat.JPEG,95,o));
        }
        b.recycle();
    }
    void event(int type,long time,float x,float y){
        MotionEvent e=MotionEvent.obtain(0,time,type,x*g.unit,y*g.unit,0);
        try{g.onTouchEvent(e);}finally{e.recycle();}
    }
    void rest(){for(int t=0;t<85;t++)g.advancePets(1f/120);assertFalse(g.petsMoving());}
    @Test public void scenario() throws Exception{
        org.robolectric.android.controller.ActivityController<android.app.Activity> ctl=Robolectric.buildActivity(android.app.Activity.class).setup();
        android.app.Activity host=ctl.get();
        SharedPreferences db=host.getSharedPreferences("cloud.hopper.preferences",0);
        db.edit().clear().putBoolean("profileSince640",true).putInt("pet",1).putInt("stars",0).commit();
        g=new Game(host);g.active=true;g.lang=1;g.quality=2;g.voice=g.sound=g.vibe=g.music=false;
        g.a.night=Art.nightImage(host,false);g.skyBank=new Clouds(host,false);
        assertEquals(5,g.owned);assertEquals(0,g.animal);
        assertEquals(Calls.FILES.length,Calls.LEVELS.length+Calls.START);
        java.util.Set<Integer> clips=new java.util.HashSet<Integer>();
        for(int i=0;i<Calls.PETS;i++){
            for(int j=0;j<5;j++)assertTrue(clips.add(Calls.index(i,j)));
            for(int j=0;j<7;j++)assertTrue(clips.add(Calls.alternate(i,j)));
            assertTrue(clips.add(Calls.soar(i)));
        }
        assertEquals(Calls.FILES.length-Calls.START,clips.size());
        g.home();frame(1280,580,"home");g.tap(g.side+28,g.top+28);
        assertEquals(Game.ANIMALS,g.state);
        if(!Boolean.getBoolean("playtest")){
            g.tap(g.petSlot(1),g.my+89);g.tap(g.mx+102,g.my+86);assertFalse(g.owns(1));
        }else assertEquals(99999,g.wallet());
        g.savedStars=60000;db.edit().putInt("stars",60000).commit();

        event(0,100,g.mx+140,g.my);event(2,180,g.mx-110,g.my);
        assertTrue(g.petDragging&&g.petPos>.35&&g.petPos<.50);
        frame(1280,580,"swipe");
        event(1,210,g.mx-168,g.my);assertEquals(1,g.petPage);assertTrue(g.petPos<.8);
        rest();assertEquals(1,g.petPage);assertEquals(-1,g.previewPet);assertEquals(-1,g.buyPet);
        event(0,400,g.mx,g.my);event(2,440,g.mx-120,g.my);event(3,460,g.mx-130,g.my);
        rest();assertEquals(1,g.petPage);
        g.tap(g.mx-231,g.my+156);rest();assertEquals(0,g.petPage);
        event(0,500,g.mx+40,g.my);event(2,540,g.mx-87,g.my);
        frame(1100,1030,"resize");rest();assertEquals(0,g.petPage);
        event(1,600,g.mx-140,g.my);
        event(0,700,g.mx+160,g.my);event(2,730,g.mx-150,g.my);
        g.focus(false);g.focus(true);rest();assertEquals(0,g.petPage);
        frame(1280,580,"before");
        g.voice=false;int startFunds=g.wallet();
        g.tap(g.petSlot(1),g.my-23);assertEquals(1,g.previewPet);
        assertEquals(-1,g.pendingGreeting);assertEquals(startFunds,g.wallet());g.tap(g.mx,g.my);
        g.voice=true;
        for(int i=0;i<12;i++){
            assertEquals(i==0||i==2,g.owns(i));
            if(i%4==0){if(i!=0)g.tap(g.mx+231,g.my+156);rest();frame(1280,580,"page"+i);}
            if(g.owns(i))continue;
            assertEquals(i/4,g.petPage);int before=g.wallet();
            g.tap(g.petSlot(i),g.my-23);assertEquals(i,g.previewPet);assertEquals(0,g.animal);
            assertEquals(-1,g.pendingGreeting);assertEquals(-1,g.playingClip);
            if(i>=10)frame(1120,970,"preview"+i);
            g.tap(g.mx+102,g.my+86);assertFalse(g.owns(i));assertEquals(before,g.wallet());
            g.tap(g.petSlot(i),g.my+89);assertEquals(i,g.buyPet);
            if(i>=10)frame(1120,970,"confirm");
            g.tap(g.mx+102,g.my+86);assertTrue(g.owns(i));g.adopt(i);
            int hello=Calls.alternate(i,Calls.WAKE);
            if(g.pendingGreeting==hello){g.loaded[hello]=true;g.playGreeting();}
            assertEquals(hello,g.playingClip);assertEquals(-1,g.pendingGreeting);
            assertEquals(before-Game.PRICES[i],g.wallet());assertEquals(60000,g.savedStars);assertEquals(0,g.animal);
        }
        int remaining=g.wallet();
        g.tap(g.petSlot(11),g.my-23);assertEquals(11,g.animal);assertEquals(Game.HOME,g.state);g.dispose();
        g=new Game(host);g.active=true;g.quality=2;g.lang=1;g.voice=g.music=g.vibe=g.sound=false;
        g.a.night=Art.nightImage(host,false);g.skyBank=new Clouds(host,false);
        assertEquals(11,g.animal);assertEquals(remaining,g.wallet());assertEquals(4095,g.owned);

        g.home();frame(1250,650,"unicorn");g.tap(g.mx+220,g.actionY());assertEquals(Game.HOME,g.state);
        g.tap(g.mx,g.actionY());assertTrue(g.f.classic()&&!g.f.night&&!g.f.free&&!g.f.race);
        assertEquals(Game.READY,g.state);
        long time=android.os.SystemClock.uptimeMillis()+10000;g.wake(time);
        for(int i=1;i<35;i++)g.simulate(time+50*i);
        g.pause();double x=g.f.x;ResumeRun.restore(g);assertEquals(Game.PAUSE,g.state);assertFalse(g.f.night);assertEquals(x,g.f.x,0);
        g.back();g.f.time=25;g.f.spent=25;g.f.clock=53;g.f.stars=133;g.f.speed=1090;g.f.chain=5;g.f.points=24400;
        markActive();g.f.clock=.00001;g.simulate(g.lastSim+60);if(g.state==Game.RUN&&g.f.over)g.finish();
        assertEquals(Game.SLEEP,g.state);g.rest.age=3;
        assertEquals(0,g.nightRanks[0].size);assertEquals(1,g.board.size);
        frame(1440,650,"night");frame(1060,1020,"fold");g.openBoard();assertFalse(g.boardNight);frame(1280,720,"rank");
        for(int i=0;i<5;i++){g.tap(g.mx-210+100*i,g.my-170);assertEquals(i,g.boardMode);}
        g.home();g.start(false,true);assertFalse(g.f.night);g.home();g.start(true,false);assertFalse(g.f.free);
        for(int dir:new int[]{1,-1}){
            g.home();g.start(false,false);g.wake(time);g.waking=0;g.f.time=20;g.f.x=g.f.terrain.departure(0)+1;g.f.vx=786;g.f.vy=-210;g.f.y=16;g.f.onGround=false;
            g.f.step(true);assertTrue(g.f.crossing);g.clearTrick();
            for(int j=0;j<92;j++)g.stepTrick(true);
            assertEquals(0,g.spinLength);g.stepTrick(false);
            event(0,time+10,g.mx,g.my);
            for(int j=1;j<= (dir==1?3:7);j++)g.simulate(time+10+50*j);
            event(1,time+10+(dir==1?150:350),g.mx,g.my);
            if(dir==1)g.simulate(time+169);
            assertEquals(dir,g.spinSign);assertTrue(g.spinLength>75);
            for(int j=0;j<40;j++){g.f.step(false);g.stepTrick(false);}
            g.lens.reset(false);g.scene.reset(g.f,g.lens);g.lastSim=android.os.SystemClock.uptimeMillis()+3000;
            frame(1280,592,"turn"+dir);
            g.pause();int spins=g.spinTicks;ResumeRun.restore(g);assertEquals(Game.PAUSE,g.state);
            assertEquals(spins,g.spinTicks);assertEquals(dir,g.spinSign);g.back();
            for(int j=0;j<203;j++){g.f.step(false);g.stepTrick(false);}
            assertEquals(0,g.spinLength);assertTrue(g.loopBadge);
        }
        g.home();frame(1080,1040,"square");g.change(Game.ANIMALS);g.lang=3;frame(1080,1040,"english");g.lang=1;
        g.home();g.animal=10;frame(1600,720,"jade");
        g.change(Game.BOOK);frame(1440,710,"medal");
        assertTrue(g.loopBadge);assertTrue(db.getBoolean("loopBadge43",false));
        g.change(Game.ANIMALS);g.petDragging=false;g.petPos=g.petPage=2;
        int[][] sizes={{2048,930,0,0},{1920,904,105,24},{1768,1650,28,27},{904,988,0,0},{800,480,0,0},{1280,720,0,0},{1280,960,84,0},{1600,720,104,20},{1024,1024,0,0}};
        for(int[] dims:sizes){
            g.edgeL=dims[2];g.edgeR=dims[3];frame(dims[0],dims[1],"fit"+dims[0]);
            assertTrue(g.unit*(g.mx-321)>=dims[2]-1&&g.unit*(g.mx+321)<=dims[0]-dims[3]+1);
            assertTrue(g.unit*(g.my-215)>0&&g.unit*(g.my+215)<dims[1]);
        }
        Art light=new Art(host,true,true);
        Bitmap sheet=Bitmap.createBitmap(820,350,Bitmap.Config.ARGB_8888);
        light.c=new Canvas(sheet);light.c.drawColor(0xfffff2dc);
        for(int i=0;i<12;i++){
            light.sleeping=i>=10;light.critter(81+136*(i%6),93+167*(i/6),2.0f,i,0,0,0,false);
        }
        if(Build.VERSION.SDK_INT==34&&new java.io.File("proof").isDirectory())try(java.io.FileOutputStream o=new java.io.FileOutputStream("proof/52light.jpg")){
            assertTrue(sheet.compress(Bitmap.CompressFormat.JPEG,96,o));}
        sheet.recycle();
        g.voice=false;g.owned=5;g.spentCoins=0;g.savedStars=12000;
        g.adopt(10);assertTrue(g.owns(10));assertEquals(-1,g.pendingGreeting);assertEquals(-1,g.playingClip);
        g.dispose();ctl.pause().stop().destroy();
    }
    @Test public void newMapAndTriple() throws Exception {
        org.robolectric.android.controller.ActivityController<android.app.Activity> ctl=Robolectric.buildActivity(android.app.Activity.class).setup();
        android.app.Activity host=ctl.get();
        SharedPreferences db=host.getSharedPreferences("cloud.hopper.preferences",0);
        db.edit().clear().putBoolean("profileSince640",true).putInt("pet",2).commit();
        g=new Game(host);g.active=true;g.lang=1;g.quality=2;g.sound=g.voice=g.music=g.vibe=false;
        g.a.night=Art.nightImage(host,false);g.skyBank=new Clouds(host,false);
        g.home();long preview=g.previewSeed;
        double[] visible=g.f.terrain.edges.clone();
        g.start(false,false,20270102);assertEquals(preview,g.routeSeed);
        assertArrayEquals(visible,g.f.terrain.edges,0);
        Flight f=g.f;
        long first=g.routeSeed;double initial=f.terrain.edges[3],bank=f.terrain.edges[16];
        g.start(false,false,20270102);assertNotEquals(first,g.routeSeed);
        assertEquals(initial,f.terrain.edges[3],0);assertNotEquals(bank,f.terrain.edges[16],0);
        long seed=g.routeSeed;double[] h=f.terrain.heights.clone(),xs=f.terrain.edges.clone();
        g.change(Game.RUN);
        f.time=45;f.x=f.terrain.departure(0)+1;f.y=-92;f.vx=800;f.vy=-515;f.onGround=false;
        markActive();f.chain=6;f.currentDouble=f.doubleTime=f.longest=29.65;f.stars=15;f.travel=f.x-Flight.START;
        f.paidMeters=f.meters();f.center(true);g.lens.reset(false);g.scene.reset(f,g.lens);
        g.lastSim=android.os.SystemClock.uptimeMillis()+200000;
        g.simulate(g.lastSim+125);assertEquals(2,f.multiplier());assertTrue(f.crossing);
        frame(1550,710,"before30");g.pause();ResumeRun.restore(g);
        assertEquals(Game.PAUSE,g.state);assertFalse(f.aurora());assertEquals(seed,g.routeSeed);
        assertArrayEquals(xs,f.terrain.edges,0);assertArrayEquals(h,f.terrain.heights,0);
        g.back();g.lastSim=android.os.SystemClock.uptimeMillis()+200000;
        for(int k=0;k<12;k++){g.simulate(g.lastSim+90);g.anim=(float)f.time;}
        assertEquals(3,f.multiplier());assertTrue(f.crossing);assertTrue(f.auroraTime>.7);assertEquals(0,f.points);
        frame(1550,710,"polar");frame(1060,994,"foldPolar");
        assertEquals(1,g.expedition.earned);
        double base=f.currentDouble;
        for(int level=1;level<=4;level++){
            f.currentDouble=Expedition.threshold(level)+3;
            g.expedition.restore(f);assertEquals(level,g.expedition.lastStage);assertEquals(level,g.expedition.phase,0);
            frame(1420,680,"phase"+level);
        }
        f.currentDouble=base;g.expedition.restore(f);
        g.pause();frame(1550,710,"pausePolar");
        double t=f.currentDouble,at=f.auroraTime;int points=f.score(),m=f.meters();
        ResumeRun.restore(g);assertEquals(Game.PAUSE,g.state);assertTrue(f.aurora());
        assertEquals(points,f.score());assertEquals(at,f.auroraTime,0);assertEquals(t,f.currentDouble,0);
        assertEquals(seed,g.routeSeed);g.back();g.lastSim=android.os.SystemClock.uptimeMillis()+200000;
        g.simulate(g.lastSim+92);assertEquals(3*(f.meters()-m),f.score()-points);
        f.over=true;g.finish();g.rest.age=3;frame(1420,680,"statsPolar");
        assertEquals((int)Math.round(f.auroraTime*1000),g.board.rows[0].aurora);
        Leaderboard copy=Leaderboard.read(new java.io.ByteArrayInputStream(g.board.exportData()));
        assertEquals(g.board.rows[0].aurora,copy.rows[0].aurora);
        long original=g.routeSeed;f.terrain.taken[0]=0;
        g.tap(g.mx-164*g.resultScale(),g.my+151*g.resultScale());
        assertEquals(Game.READY,g.state);assertEquals(original,g.routeSeed);
        assertArrayEquals(xs,f.terrain.edges,0);assertArrayEquals(h,f.terrain.heights,0);
        assertEquals(Flight.DAY,f.clock,0);assertEquals(0,f.stars);
        assertEquals(-1,f.terrain.taken[0]);assertEquals(1,g.expedition.earned);
        int prior=g.expedition.total,priorBest=g.best,priorMoney=g.savedStars;
        assertTrue(prior>0);assertEquals(prior,db.getInt(Expedition.TIME,-1));
        assertEquals(1,db.getInt(Expedition.KEY,-1));
        g.change(Game.RUN);f.time=1;f.over=true;f.travel=14000;f.stars=800;g.finish();g.rest.age=3;
        assertEquals(1,g.board.size);assertEquals(0,g.lastRank);assertEquals(prior,g.expedition.total);
        assertEquals(priorBest,g.best);assertEquals(priorMoney,g.savedStars);
        g.tap(g.mx,g.my+151*g.resultScale());assertEquals(Game.READY,g.state);
        assertNotEquals(original,g.routeSeed);assertNotEquals(h[16],f.terrain.heights[16],0);
        assertEquals(prior,g.expedition.runBase);assertFalse(f.aurora());
        g.home();g.openJournal();g.tap(g.mx+173,g.my-167);assertEquals(3,g.bookTab);
        frame(1440,680,"expedition");g.lang=3;frame(904,988,"expeditionEn");g.lang=1;g.back();
        g.home();g.openBoard();g.boardDetail=0;frame(1280,590,"polarDetails");g.boardDetail=-1;
        g.home();g.change(Game.BOOK);g.recordsPage=true;frame(1280,590,"polarBests");
        g.recordsPage=false;g.lang=1;frame(1280,590,"bookCN");
        g.lang=3;frame(1280,590,"bookEN");
        g.dispose();ctl.pause().stop().destroy();
    }
    @Test public void shopIsolationAndCliff() throws Exception {
        org.robolectric.android.controller.ActivityController<android.app.Activity> ctl=Robolectric.buildActivity(android.app.Activity.class).setup();
        android.app.Activity host=ctl.get();
        SharedPreferences db=host.getSharedPreferences("cloud.hopper.preferences",0);
        boolean test=Boolean.getBoolean("playtest");
        db.edit().clear().commit();
        g=new Game(host);assertEquals(test?99999:0,g.wallet());assertEquals(5,g.owned);g.dispose();
        db.edit().clear().putBoolean("profileSince640",true).putInt("pet",2).putInt("flock42",7)
            .putInt("stars",519).putInt("spent42",300).putInt("roost",4)
            .putInt("play.build",626).putInt("play.start",1).putInt("play.spent",800).putInt("play.flock",15).commit();
        g=new Game(host);g.active=true;g.lang=1;g.quality=2;g.voice=g.music=g.sound=g.vibe=false;
        assertEquals(test?99999:219,g.wallet());assertEquals(519,g.savedStars);
        assertEquals(4,g.journal.rank);assertEquals(test?15:7,g.owned);
        g.home();g.change(Game.ANIMALS);frame(1560,704,test?"TestWallet":"RetailWallet");
        g.adopt(10);g.adopt(10);assertEquals(test,g.owns(10));
        assertEquals(test?99999-4800:219,g.wallet());
        if(test){g.animal=10;g.savePrefs();}
        assertEquals(2,db.getInt("pet",0));assertEquals(300,db.getInt("spent42",0));assertEquals(7,db.getInt("flock42",0));
        g.dispose();g=new Game(host);g.active=true;g.lang=1;g.quality=2;g.voice=g.music=g.sound=g.vibe=false;
        assertEquals(test?10:2,g.animal);
        g.home();g.start(false,false,20270102);g.change(Game.RUN);g.f.stars=13;g.pause();
        assertEquals(519,g.savedStars);
        g.back();g.f.steered=true;g.f.activeSlides=g.f.clean=1;g.pause();
        assertEquals(532,g.savedStars);assertEquals(test?95212:232,g.wallet());
        g.back();g.pause();assertEquals(532,g.savedStars);
        g.home();g.start(false,false,20270102);g.change(Game.RUN);
        Flight f=g.f;Flight.Ridge r=f.terrain;
        int idx=java.util.Arrays.binarySearch(r.edges,r.departure(0));
        double base=r.edges[idx-1],top=r.edges[idx-2],mid=top,pitch=0;
        for(int i=1;i<1000;i++){
            double x=top+(base-top)*i/1000;
            double d=r.slope(x);
            if(d>pitch){pitch=d;mid=x;}
        }
        assertTrue(r.ordinaryCoast());
        assertTrue(base-top>=265 && base-top<555);
        assertTrue(mid>top+.40*(base-top)&&mid<top+.60*(base-top));
        assertTrue(pitch>.12&&pitch<1.18);
        g.lastSim=android.os.SystemClock.uptimeMillis()+200000;
        g.lens.reset(false);
        f.onGround=true;
        f.x=base-7700;f.y=r.height(f.x);f.vx=780;f.vy=f.vx*r.d;f.center(true);
        for(int off:new int[]{3870,2900,2170,1550,1320,1060,685,265,92,-150}){
            while(f.x<base-off){
                f.x=Math.min(base-off,f.x+780*Flight.STEP);
                f.y=r.height(f.x);f.vy=780*r.d;f.center(true);g.lens.step(f);
            }
            f.x=base-off;f.y=r.height(f.x);f.vx=880;f.vy=880*r.d;f.speed=Math.hypot(f.vx,f.vy);f.time=30;
            f.center(true);f.travel=f.x-Flight.START;f.paidMeters=f.meters();
            g.scene.reset(f,g.lens);
            frame(1600,726,"cliff"+off);
            if(off==265)frame(1110,1024,"cliffFold");
        }
        g.pause();ResumeRun.restore(g);assertEquals(Game.PAUSE,g.state);assertFalse(g.f.terrain.wideExit);
        assertTrue(g.f.terrain.ordinaryCoast());assertEquals(pitch,g.f.terrain.slope(mid),0);
        g.dispose();ctl.pause().stop().destroy();
    }
    @Test public void wardrobe() throws Exception {
        org.robolectric.android.controller.ActivityController<android.app.Activity> ctl=Robolectric.buildActivity(android.app.Activity.class).setup();
        android.app.Activity host=ctl.get();
        SharedPreferences db=host.getSharedPreferences("cloud.hopper.preferences",0);
        db.edit().clear().putBoolean("profileSince640",true).putInt("pet",2).putInt("stars",805)
            .putInt("spent42",5).putInt("aurora.rewards",1).putInt("roost",3).commit();
        boolean test=Boolean.getBoolean("playtest");
        g=new Game(host);g.active=true;g.lang=1;g.quality=2;g.voice=g.sound=g.music=g.vibe=false;
        g.home();g.change(Game.ANIMALS);frame(1584,720,"closetPets");
        Wardrobe w=g.closet;int coins=g.wallet();assertEquals(test?99999:800,coins);
        w.open(g,1);assertEquals(-1,w.pet);
        g.tap(g.petSlot(2),g.my+89);assertEquals(2,w.pet);
        assertTrue(w.available(g,24));assertFalse(w.available(g,12));
        assertTrue(w.available(g,22));assertFalse(w.available(g,23));
        g.tap(g.mx+DressingRoom.cx(0,1),g.my+DressingRoom.cy(0,1));
        assertEquals(2,w.pick);assertEquals(0,w.looks[2]);assertEquals(coins,g.wallet());
        g.tap(g.mx+111,g.my+158);assertEquals(2,w.confirm);g.back();assertEquals(0,w.confirm);
        assertEquals(0,w.looks[2]);assertEquals(coins,g.wallet());
        g.tap(g.mx+111,g.my+158);g.tap(g.mx+88,g.my+55);
        assertEquals(2,w.looks[2]);assertEquals(coins-350,g.wallet());
        g.tap(g.mx+111,g.my+158);assertEquals(0,w.confirm);assertEquals(coins-350,g.wallet());
        w.choose(1);assertTrue(w.apply(g,24));
        w.choose(2);assertTrue(w.apply(g,25));
        w.choose(3);assertTrue(w.apply(g,33));
        w.choose(4);w.pick=48;w.confirm=48;assertFalse(w.apply(g,48));w.confirm=0;
        w.pick=43;w.confirm=43;if(!test)assertFalse(w.apply(g,43));w.confirm=0;
        int look=w.looks[2];assertEquals(24,Wardrobe.part(look,1));
        g.back();assertEquals(-1,w.pet);
        g.tap(g.petSlot(0),g.my+89);assertTrue(w.apply(g,2));assertEquals(coins-350,g.wallet());
        assertEquals(2,w.looks[0]);assertEquals(look,w.looks[2]);
        g.dispose();g=new Game(host);g.active=true;g.voice=g.music=g.vibe=g.sound=false;
        assertEquals(coins-350,g.wallet());assertEquals(test?5:355,db.getInt("spent42",-1));
        assertEquals(look,g.closet.looks[2]);assertEquals(2,g.closet.looks[0]);
        g.home();g.change(Game.ANIMALS);w=g.closet;w.open(g,2);
        w.choose(1);g.tap(g.mx-186,g.my+158);assertEquals(0,Wardrobe.part(w.looks[2],1));
        assertEquals(0,w.pick);assertEquals(w.looks[2],w.preview());
        assertEquals(2,Wardrobe.part(w.looks[2],0));assertEquals(33,Wardrobe.part(w.looks[2],3));
        assertEquals(25,Wardrobe.part(w.looks[2],2));
        g.owned=4095;g.journal.rank=20;g.expedition.earned=127;g.savedStars=500000;
        for(int tab=0;tab<5;tab++){
            g.tap(g.mx+117*(tab-2),g.my-119);assertEquals(tab,w.tab);
            for(int id=Wardrobe.START[tab];id<Wardrobe.START[tab+1];id++){
                int k=id-Wardrobe.START[tab],prior=g.wallet();
                g.tap(g.mx+DressingRoom.cx(tab,k),g.my+DressingRoom.cy(tab,k));assertEquals(id,w.pick);
                boolean available=w.available(g,id);
                g.tap(g.mx+111,g.my+158);
                if(!available){assertEquals(id,w.confirm);g.tap(g.mx+88,g.my+55);}
                assertEquals(prior-(available?0:Wardrobe.COST[id]),g.wallet());
                assertTrue(Wardrobe.wearing(w.looks[2],tab,id));
                assertEquals(w.looks[2],w.preview());
                for(int lang=1;lang<=3;lang++)assertTrue(Wardrobe.name(id,lang).length()>0);
            }
            g.lang=tab%3+1;
            frame(tab%2==0?980:1780,tab%2==0?970:730,"style"+tab);
        }
        g.lang=1;w.choose(0);w.apply(g,1);assertEquals(48,Wardrobe.part(w.looks[2],1));
        w.choose(4);assertTrue(w.apply(g,0));assertEquals(0,w.looks[2]);
        int before=g.wallet();
        Bitmap sample=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888);
        Art art=new Art(host,true,true);art.c=new Canvas(sample);
        for(int i=0;i<Calls.PETS;i++)for(int id=1;id<=48;id++){
            art.gear.preview=Wardrobe.replace(0,Wardrobe.slot(id),id);art.t=.3f*id;
            int save=art.c.getSaveCount();
            art.sleeping=(id%2)==0;art.critter(128,128,2,i,33,11,.03f,true);
            assertEquals(save,art.c.getSaveCount());assertNull(art.p.getColorFilter());
        }
        sample.recycle();assertEquals(before,g.wallet());assertEquals(2,g.animal);
        g.dispose();ctl.pause().stop().destroy();
    }
}

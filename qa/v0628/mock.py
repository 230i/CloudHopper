"""Exercise the game methods outside Android with an in-memory preferences map and mock SoundPool."""
from pathlib import Path as P
root=P(__file__).resolve().parents[2]
out=root/'build/mock628'
out.mkdir(exist_ok=True)
game=(root/'src/studio/cloudhopper/game/Game.java').read_text()
def extract(a,b):
 start=game.index(a)
 return game[start:game.index(b,start)]
def method(name):
 start=game.index(name)
 return game[start:game.index('\n    }',start)+6]
src="""package studio.cloudhopper.game;
import android.content.SharedPreferences;
import java.util.*;
import static java.lang.Math.*;
class TestGame implements Flight.Listener {
    static int GOLD,PAPER;
    // Only the game input dispatcher is under test in this mock. The full
    // Android suite exercises purchases and the live dressing screen.
    static class DressingRoom {static void touch(TestGame g,float x,float y){}}
    static class Closet {int pet=-1,confirm; boolean back(){return false;} void open(TestGame g,int i){}}
    final Closet closet=new Closet();
    long drawStart;int drawFrames;
    static float sn(double n){return (float)Math.sin(n);}
    static class ResumeRun{static class Buffer{}static void save(TestGame g){}static void autosave(TestGame g){}static void clear(SharedPreferences p){}}
    static final class Art{boolean rich=true;int dayOffset;void landscape(long seed){}void star(float x,float y,float w,int c){}void dot(float x,float y,float w,int c){}}
    static final class SystemClock {static long uptimeMillis(){return 0;}}
    static class SoundPool{
        int played=0; int last=-1;boolean fail;
        int play(int id,float l,float r,int pr,int loop,float rate){
            if(l!=r || l<0 || l>1 || loop!=0 || !(rate>=.90f&&rate<=1.12f))throw new AssertionError();
            if(fail)return 0;
            last=id;
            return ++played;
        }
        void stop(int i){}
        void setVolume(int stream,float a,float b){if(a!=b||a<0||a>1)throw new AssertionError();}
    }
    static class HapticFeedbackConstants{static int CLOCK_TICK,VIRTUAL_KEY;}
    void performHapticFeedback(int x){}
    void invalidate(){}
    void setKeepScreenOn(boolean x){}
    void requestRate(){}
    void refreshLoop(){}
    void syncMusic(){}
    long snapshotGeneration;
    String recap;
    float glow;
    Shop shop;
    final Object app=null;
    static final int AURORA_SOUND=Calls.FILES.length;
    void prepareVoice(int pet){}
    void shine(int clip,float volume,float rate){if(active&&state==RUN&&!catchingUp&&sound&&pool!=null&&loaded[clip])pool.play(effects[clip],volume,volume,1,0,rate);}
    void loadClip(Object a,int id){}
    static int alpha(int color,float strength){return 0;}
    static double noticeDuration(int id){return id<=-100?3.2:2.5;}
"""+extract('    static final int HOME','    final Activity app;')+'''
    final SharedPreferences prefs;
    final Art a=new Art();
    TestGame(SharedPreferences db){
       prefs=db;shop=new Shop(db);f.listener=this;w=1080;h=540;mx=540;my=270;side=24;top=16;lang=1;active=true;voice=true;sound=true;
       pool=new SoundPool();
       for(int i=0;i<effects.length;i++){effects[i]=i+1;loaded[i]=true;}
       records.load(db);
    }
'''+extract('    final Flight f=', '    final Choreographer')+extract('    SoundPool pool;', '    MediaPlayer musicPlayer;')+extract('    final Lens lens=', '    Game(Activity context)')+extract('    private void setLanguage','    void musicLevel(')+extract('    void savePrefs()', '    void dispose()')+extract('    void change(int next)','    void key(boolean press)')+method('    void key(boolean press)')+extract('    void beginChallenge(', '    @Override protected void onDraw')+'\n}\n'
(out/'TestGame.java').write_text(src.replace(method("    void transferBoard(boolean save)"), "    void transferBoard(boolean save){}"))
records=(root/'qa/v0628/RecordsTest.java').read_text()
store=records[records.index('    private static final class Store'):records.index('    public static void main')].replace('RecordsTest.class','MockTest.class').replace('if(m.getName().equals("putInt"))','if(m.getName().equals("putBoolean"))return obj;\n                if(m.getName().equals("putInt"))')
qa=(root/'qa/Playback.java').read_text()
def q(a,b):
 start=qa.index(a)
 return qa[start:qa.index(b,start)]
test="""package studio.cloudhopper.game;
import java.util.*;
import java.lang.reflect.Proxy;
import android.content.SharedPreferences;
class MockTest {
 TestGame g;
 static class SystemClock{static long uptimeMillis(){return 0;}}
 void report(String s){System.out.println("MOCK: "+s);}
 void runOnMainSync(Runnable r){r.run();}
 public static void main(String[] args){new MockTest().run();}
"""+store+q('    long origin;', '    public void onCreate')+q('    private void advance','    private void snapshot')+'''
    private void snapshot(int at, String label){advance(at);}
'''+q('    private void expect','    public void onStart')+'''
    void run(){
        Store db=new Store(); g=new TestGame(db.prefs);
        g.animal=2;g.journal.load(0,0,0,0);
        g.home();g.owned=(1<<Calls.PETS)-1;
'''+q('            snapshot(0,"home")','            // SoundPool')+q('            for(int n=0;n<4;n++){','            runOnMainSync(()->{g.stopVoice();g.journal.load')+'''
    g.start(false,false);
    g.f.launchUp=670;g.f.cleanRelease=true;
    g.loaded[Calls.index(2,Calls.LIFT)]=false;
    if(g.speak(false,Calls.LIFT)||!g.waitingCall||g.lastVoice>=0)throw new AssertionError("unloaded sample counted");
    g.loaded[Calls.index(2,Calls.LIFT)]=true;
    g.stopVoice();
    g.pool.fail=true;
    if(g.speak(false,Calls.LIFT)||g.lastVoice>=0)throw new AssertionError("failed playback counted");
    g.pool.fail=false;
    if(!g.speak(false,Calls.LIFT)||g.speak(false,Calls.LIFT))throw new AssertionError("retry or duplicate");
    g.f.time=30;
    g.f.incomingChain=4;g.f.lastAir=1.5;g.mask=15;
    if(g.speak(false,Calls.IMPACT)||!g.speak(false,Calls.HIGH))throw new AssertionError("mute propagation");
    report("PASS failed stream retry, cooldown and disabled impact");
    for(int pet=0;pet<4;pet++){
        g.animal=pet;g.mask=31;g.state=TestGame.MIX;
        for(int action=0;action<5;action++){
            g.tap(g.mx+190,g.my-96+53*action);
            if(g.mask!=(31^(1<<action))||g.prefs.getInt("calls."+pet,-1)!=g.mask)throw new AssertionError("mute");
            g.tap(g.mx-195,g.my-96+53*action);
            if((g.playingClip!=Calls.index(pet,action)&&g.playingClip!=Calls.alternate(pet,action))||g.voiceStream==0||g.pool.last!=g.playingClip+1)throw new AssertionError("route");
            g.tap(g.mx+190,g.my-96+53*action);
            if(g.mask!=31)throw new AssertionError("restore");
        }
        g.voice=false;
        g.stopVoice();
        g.tap(g.mx-195,g.my-96);
        if(g.voiceStream!=0)throw new AssertionError("global mute");
        g.voice=true;
    }
    report("PASS 4x5 manual previews, 20 saved switches and global mute");
'''+(root/'qa/v0629/ending.inc').read_text()+'''
    }
}
'''
(out/'MockTest.java').write_text(test.replace("g.my+124","g.my+165").replace('52 distinct clips loaded, 4 previews','4 preview routes with mock streams').replace('Game.', 'TestGame.').replace('TestTestGame.','TestGame.'))

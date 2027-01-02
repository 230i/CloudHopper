package studio.cloudhopper.game;
import android.app.*;
import android.content.Intent;
import android.os.*;
import android.graphics.*;
import android.util.Base64;
import android.view.ViewGroup;
import java.io.ByteArrayOutputStream;

public class Playback extends Instrumentation {
    // Software renderer for the API 29 emulator, using the target's views/resources.
    static final class TestHost extends Activity{
        TestHost(android.content.Context c){attachBaseContext(c);}
        @Override public android.content.res.Resources.Theme getTheme(){return getBaseContext().getTheme();}
        @Override public android.content.res.AssetManager getAssets(){return getBaseContext().getAssets();}
        @Override public android.content.res.Resources getResources(){return getBaseContext().getResources();}
        @Override public Object getSystemService(String name){return getBaseContext().getSystemService(name);}
    }
    Activity host;
    Game g;
    long origin;
    int[] ticks={0,137,375,533,882,1063,1500,1742,1968,2158,2476,2658,2896,3047,3342,3563,3861,4014,4364,4598,4858,5039,5176,5404};
    int idx,now;
    public void onCreate(Bundle b){super.onCreate(b);start();}
    private void report(String msg){
        Bundle b=new Bundle();
        b.putString("flight_test",msg); sendStatus(1,b);
    }
    private void advance(final int to){
        while(now<to){
            if(idx<ticks.length&&ticks[idx]==now){g.down=!g.down;idx++;}
            int end=Math.min(now+6,to);
            if(idx<ticks.length)end=Math.min(end,ticks[idx]);
            now=end;
            g.simulate(origin+(now*1000L+239)/240);
            g.anim=now/240f;
        }
    }
    private void snapshot(final int at,final String label){
        if(!label.matches("home|journal|special|growth|jet|stats|island|cloud|updated")){
            runOnMainSync(()->advance(at));
            report(label+" tick "+at+" complete "+g.f.cloudArcs+"/"+g.f.landedArcs+" clouds "+g.f.clouds+" voice "+g.lastVoice+" opening "+g.beak());
            return;
        }
        final Bitmap bitmap=Bitmap.createBitmap(720,360,Bitmap.Config.ARGB_8888);
        runOnMainSync(()->{
            advance(at);
            Canvas c=new Canvas(bitmap);
            c.scale(720f/g.getWidth(),360f/g.getHeight());
            g.onDraw(c);
        });
        ByteArrayOutputStream data=new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG,89,data);
        bitmap.recycle();
        report(label+" "+(g.playingClip<0?"quiet":Calls.FILES[g.playingClip])+" : "+g.f.island()+" x "+g.f.chain+" plus "+g.f.extra+" points "+g.f.score()+" complete "+g.f.cloudArcs+"/"+g.f.landedArcs+" clouds "+g.f.clouds+" voice "+g.lastVoice+" sample "+g.voiceStream+" opening "+g.beak());
        report("Image-"+label+"="+Base64.encodeToString(data.toByteArray(),Base64.NO_WRAP)+"!end!");
    }
    private void expect(int action,String label){
        int clip=Calls.index(2,action);
        report(label+" expected "+Calls.FILES[clip]+" heard request "+(g.playingClip<0?"none":Calls.FILES[g.playingClip])+" stream "+g.voiceStream);
        if((g.playingClip!=clip&&g.playingClip!=Calls.alternate(2,action))||g.voiceStream==0||g.played[action]==0)throw new AssertionError("cat "+label);
    }
    public void onStart(){
        try{
            runOnMainSync(()->{
                host=new TestHost(getTargetContext());
                g=new Game(host);g.layout(0,0,720,360);
                g.active=true;g.voice=true;g.lang=1;g.sound=true;g.vibe=false;g.quality=2;
                if(g.fixedLens&&!g.prefs.contains("cameraLockV2"))throw new AssertionError("natural by default");
                g.animal=2;g.mask=31;g.fixedLens=false;g.journal.load(0,0,0,0);
                g.state=Game.HOME;
            });
            snapshot(0,"home");
            runOnMainSync(()->g.tap(g.side+186,g.top+28));
            if(g.state!=Game.MISSIONS)throw new AssertionError("journal shortcut");
            snapshot(0,"journal");
            runOnMainSync(()->g.tap(g.mx-87,g.my-167));
            if(g.bookTab!=1)throw new AssertionError("special tab");
            snapshot(0,"special");
            runOnMainSync(()->{g.tap(g.mx+43,g.my-167);g.tap(g.mx+215,g.my+84);});
            if(g.bookTab!=2||g.previewRank!=10||g.journal.rank!=0)throw new AssertionError("preview");
            snapshot(0,"growth");
            runOnMainSync(()->{g.back();g.tap(g.w-g.side-111,g.top+31);});
            if(g.state!=Game.MISSIONS||g.bookTab!=2||g.previewRank!=0)throw new AssertionError("home nest");
            runOnMainSync(()->{double rim=g.f.terrain.rim(0);g.tap(g.mx,g.my+155);
                if(rim!=g.f.terrain.rim(0))throw new AssertionError("unstable map");
                g.f.terrain.courseVersion(true);g.f.reset(735,false);g.journal.begin(g.f);g.scene.reset(g.f,g.lens);});
            if(g.state!=Game.READY)throw new AssertionError("start");
            snapshot(0,"ready");
            // SoundPool decodes asynchronously. A slow software emulator
            // can take tens of seconds. Read flags on the listener thread
            // and report failures from this instrumentation thread only.
            int[] pending={48}; String[] detail={""};
            for(int retry=0;retry<800&&pending[0]>0;retry++){
                runOnMainSync(()->{
                    java.util.HashSet<Integer> ids=new java.util.HashSet<>();
                    String missing="";
                    for(int n=5;n<g.effects.length;n++){
                        if(!g.loaded[n]||g.effects[n]==0||!ids.add(g.effects[n]))
                            missing+=" "+Calls.FILES[n]+"#"+g.effects[n];
                    }
                    pending[0]=48-ids.size();detail[0]=missing;
                });
                if(retry%18==0 || pending[0]==0)report("pending "+pending[0]+detail[0]);
                if(pending[0]>0)SystemClock.sleep(880);
            }
            if(pending[0]>0)throw new AssertionError("samples unavailable"+detail[0]);
            for(int n=0;n<4;n++){
                final int pet=n;
                runOnMainSync(()->{g.state=Game.ANIMALS;g.tap(g.petSlot(pet),g.my+12);});
                if(g.playingClip!=Calls.index(n,0)||g.voiceStream==0)throw new AssertionError("preview "+n);
                report("selected "+n+" sample "+Calls.FILES[g.playingClip]+" stream "+g.voiceStream);
                runOnMainSync(()->{g.stopVoice();});
            }
            report("PASS 52 distinct clips loaded, 4 previews");
            runOnMainSync(()->{g.state=Game.ANIMALS;g.tap(g.petSlot(2),g.my+12);});
            if(g.prefs.getInt("pet",-1)!=2||(g.playingClip!=Calls.index(2,0)&&g.playingClip!=Calls.alternate(2,0)))throw new AssertionError("cat saved and heard");
            runOnMainSync(()->{g.tap(g.side+28,g.top+28);});
            if(g.state!=Game.ANIMALS)throw new AssertionError("friends menu");
            snapshot(0,"friends");
            runOnMainSync(()->{g.tap(g.mx,g.my+124);});
            if(g.state!=Game.MIX)throw new AssertionError("mixer entry");
            runOnMainSync(()->{g.tap(g.mx+190,g.my-96+2*53);});
            if(g.mask!=27||g.prefs.getInt("calls.2",-1)!=27)throw new AssertionError("save cloud off");
            snapshot(0,"mixer");
            runOnMainSync(()->g.tap(g.mx-230,g.my-96+2*53));
            if(g.voiceStream==0||(g.playingClip!=Calls.index(2,2)&&g.playingClip!=Calls.alternate(2,2))||g.mask!=27)throw new AssertionError("preview disabled action");
            runOnMainSync(()->{g.back();g.tap(g.petSlot(1),g.my+12);});
            if(g.mask!=31||g.animal!=1)throw new AssertionError("muted another pet");
            runOnMainSync(()->{g.tap(g.side+28,g.top+28);g.tap(g.petSlot(2),g.my+12);});
            if(g.mask!=27)throw new AssertionError("lost voice mask");
            runOnMainSync(()->{g.tap(g.side+28,g.top+28);g.tap(g.mx,g.my+124);g.tap(g.mx,g.my+168);g.back();g.back();});
            if(g.mask!=31||g.prefs.getInt("calls.2",-1)!=31)throw new AssertionError("restore");
            report("PASS mixer audition, per-pet switch, restore, repeatable map");
            runOnMainSync(()->{g.stopVoice();g.state=Game.RUN;g.down=false;
                g.lastSim=origin=SystemClock.uptimeMillis()+6120000;});
            snapshot(188,"lift");
            if(g.lastVoice>0)throw new AssertionError("early call");
            snapshot(268,"call");
            expect(0,"lift");
            snapshot(975,"jet");
            snapshot(1188,"still rising");
            if(g.f.y<-166||g.played[Calls.HIGH]!=0)throw new AssertionError("premature high");
            snapshot(1248,"high");
            if(g.f.boosts!=1||g.f.boostLinks!=1)throw new AssertionError("jet link");
            expect(1,"high");
            snapshot(1330,"climb");
            if(g.f.clouds!=0||g.f.landedArcs!=2)throw new AssertionError("premature crossing");
            snapshot(1472,"cloud");
            if(g.played[Calls.CLOUD]!=0)throw new AssertionError("short skim should not start a second call");
            if(g.f.answers!=1||g.f.cloudAward!=30)throw new AssertionError("reply");
            snapshot(1680,"landing");
            if(g.f.landedArcs!=3||g.f.cloudArcs!=1||g.f.chain!=0)throw new AssertionError("cloud landing");
            snapshot(2280,"repeat");
            if(g.played[Calls.HIGH]!=1)throw new AssertionError("high repeated");
            snapshot(3072,"candidate");
            if(!g.f.pending||g.f.doubled())throw new AssertionError("early credit");
            snapshot(3160,"double");
            expect(3,"streak");
            if(!g.f.doubled()||g.f.extra<=0)throw new AssertionError("double points");
            snapshot(5700,"sea");
            if(!g.f.crossing||g.f.clouds!=2)throw new AssertionError("sea");
            snapshot(6546,"island");
            if(!g.journal.advanced||g.journal.rank<1||g.f.factor!=100||g.prefs.getInt("roost",-1)!=g.journal.rank)throw new AssertionError("no roost");
            if(g.f.gates!=1||!g.f.doubled()||g.f.score()!=6700)throw new AssertionError("arrival");
            runOnMainSync(()->{g.pause();});
            snapshot(6546,"stats");
            runOnMainSync(()->g.tap(g.mx,g.my+29));
            if(g.state!=Game.MISSIONS||g.journalParent!=Game.PAUSE)throw new AssertionError("pause goals");
            runOnMainSync(()->g.tap(g.mx-87,g.my-167));
            if(g.prefs.getInt("seal2",0)!=1||g.prefs.getInt("seal5",0)!=1)throw new AssertionError("seals lost");
            snapshot(6546,"updated");
            runOnMainSync(()->{g.back();g.finish();g.home();g.tap(g.side+96,g.top+28);g.tap(g.mx,g.my+168);});
            if(!g.recordsPage||g.state!=Game.BOOK||g.prefs.getInt("classic.touches",0)<1)throw new AssertionError("records");
            snapshot(6546,"records");
            runOnMainSync(()->{g.back();g.back();g.start(false,false);});
            if(g.f.factor!=Journal.factor(g.journal.rank)||g.f.score()!=0)throw new AssertionError("next multiplier");
            report("PASS roost saved, pause, next factor");
            runOnMainSync(()->{g.start(false,false);g.f.terrain.courseVersion(true);g.f.reset(735,false);g.journal.begin(g.f);idx=0;now=0;g.state=Game.RUN;
                g.lastSim=origin=SystemClock.uptimeMillis()+6120000;g.voice=false;g.quality=1;g.f.clock=27;});
            snapshot(1472,"dusk");
            if(g.f.clouds!=1||g.f.answers!=1||g.lastVoice>0||g.voiceStream!=0)throw new AssertionError("mute");
            runOnMainSync(()->g.f.clock=3.8);
            snapshot(1540,"sunset");
            report("PASS muted cloud");
            runOnMainSync(()->{g.start(false,true);g.f.reset(735,false,true);for(Pilot rival:g.rivals)rival.reset(735);idx=0;now=0;g.state=Game.RUN;
                g.lastSim=origin=SystemClock.uptimeMillis()+6120000;g.quality=2;g.voice=true;});
            snapshot(787,"night");
            if(g.f.factor!=100||Flight.FINISH!=4800||g.journal.rank!=1)throw new AssertionError("night");
            runOnMainSync(()->{g.stopVoice();g.f.lastAir=1.04;g.f.time=45;g.f.incomingChain=0;g.f.impactLoss=50;g.event(Flight.BUMP);});
            if(g.voiceStream!=0)throw new AssertionError("minor impact");
            runOnMainSync(()->{g.f.incomingChain=3;g.event(Flight.BUMP);});
            expect(4,"impact routing");
            report("PASS controls and calls");
            runOnMainSync(()->{g.stopVoice();g.journal.load(0,0,0,0);g.progressModified=true;g.persistJournal();g.state=Game.HOME;});
            report("PASS");
            finish(Activity.RESULT_OK,new Bundle());
        }catch(Throwable e){report(android.util.Log.getStackTraceString(e));finish(Activity.RESULT_CANCELED,new Bundle());}
    }
}

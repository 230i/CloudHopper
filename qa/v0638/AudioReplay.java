package studio.cloudhopper.game;
import java.util.*;
import java.lang.reflect.Proxy;
import android.content.SharedPreferences;
class AudioReplay extends TestGame {
    private static final class Store {
        final Map<String,Integer> values=new HashMap<>();
        final Map<String,Integer> batch=new HashMap<>();
        int writes;
        private final SharedPreferences.Editor edit=(SharedPreferences.Editor)Proxy.newProxyInstance(
            MockTest.class.getClassLoader(),new Class[]{SharedPreferences.Editor.class},(obj,m,args)->{
                if(m.getName().equals("putBoolean"))return obj;
                if(m.getName().equals("putInt")){batch.put((String)args[0],(Integer)args[1]);return obj;}
                if(m.getName().equals("apply")){writes++;values.putAll(batch);batch.clear();return null;}
                throw new AssertionError(m.getName());
            });
        final SharedPreferences prefs=(SharedPreferences)Proxy.newProxyInstance(
            MockTest.class.getClassLoader(),new Class[]{SharedPreferences.class},(obj,m,args)->{
                if(m.getName().equals("getInt"))return values.getOrDefault(args[0],(Integer)args[1]);
                if(m.getName().equals("edit"))return edit;
                throw new AssertionError(m.getName());
            });
    }
 AudioReplay(){super(new Store().prefs);}
 int[] triggered=new int[5],faded=new int[5],soft=new int[5],alternates=new int[5],all=new int[5];int raw,hidden,fail,kcnt,success,current,cleanHit,cloudSea,coastZero,cancel,cl,clSea,updated;double onset;
 @Override boolean speak(boolean preview,int k){
 all[k]++;
 boolean ok=super.speak(preview,k);
 if(ok){triggered[k]++;onset=f.time;if(playingClip==Calls.alternate(animal,k))alternates[k]++;
 if(k==2&&f.crossing)cloudSea++;
 if(k==0&&!f.cleanRelease&&f.jumps!=1)cleanHit++;}
 return ok;}
 @Override void reward(int type,int value){
 double t=pointsTime;super.reward(type,value);if(t==pointsTime)hidden++;raw++;
 }
 @Override public void event(int type){
 super.event(type);
 if(type==Flight.CLOUD){cl++;if(f.crossing)clSea++;}
 }
 void check(int seed){
 Pilot p=new Pilot(seed%2);p.reset(seed);p.runner.reset(seed,false);
 start(false,false,20270101);f.reset(seed,false);journal.load(0,0,0,0);journal.begin(f);change(RUN);waking=0;long base=lastSim;
 for(int i=1;!f.over&&i<140000;i++){
 p.step();down=p.dive;double fade=fadeStart;simulate(base+(i*1000L+239)/240);
 if(fade<0&&fadeStart>=0&&voiceStream>0){faded[syllable]++;if(fadeStart-lastVoice<.12)soft[syllable]++;}
 if(Math.abs(f.x-p.runner.x)>.01)throw new AssertionError();
 }
 }
 public static void main(String[] a){for(int pet:new int[]{2,0,1,3}){
 AudioReplay m=new AudioReplay();m.animal=pet;
 for(int i=0;i<96;i++)m.check(i);
 System.out.println("pet "+pet+" total "+m.raw+" hidden "+m.hidden+" nonclean after 1 "+m.cleanHit+" water voice "+m.cloudSea+" clouds "+m.cl+" sea "+m.clSea);
 for(int[] v:new int[][]{m.all,m.triggered,m.alternates,m.faded,m.soft})System.out.println(Arrays.toString(v));
 }}
}

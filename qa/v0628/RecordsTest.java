package studio.cloudhopper.game;

import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/** Host JVM test. Include android.jar, the compiled game and this class on the classpath.
 * Android interfaces are implemented in memory. No application files are touched. */
public final class RecordsTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    private static final class Store {
        final Map<String,Integer> values=new HashMap<>();
        final Map<String,Integer> batch=new HashMap<>();
        int writes;
        private final SharedPreferences.Editor edit=(SharedPreferences.Editor)Proxy.newProxyInstance(
            RecordsTest.class.getClassLoader(),new Class[]{SharedPreferences.Editor.class},(obj,m,args)->{
                if(m.getName().equals("putInt")){batch.put((String)args[0],(Integer)args[1]);return obj;}
                if(m.getName().equals("apply")){writes++;values.putAll(batch);batch.clear();return null;}
                throw new AssertionError(m.getName());
            });
        final SharedPreferences prefs=(SharedPreferences)Proxy.newProxyInstance(
            RecordsTest.class.getClassLoader(),new Class[]{SharedPreferences.class},(obj,m,args)->{
                if(m.getName().equals("getInt"))return values.getOrDefault(args[0],(Integer)args[1]);
                if(m.getName().equals("edit"))return edit;
                throw new AssertionError(m.getName());
            });
    }
    public static void main(String[] args)throws Exception {
        Store db=new Store();
        db.values.put("score",17500);db.values.put("best",1250);
        db.values.put("stars",500);db.values.put("chain",91);db.values.put("areas",16);
        Records r=new Records();r.load(db.prefs);
        java.lang.reflect.Field label=Records.class.getDeclaredField("display");
        label.setAccessible(true);
        String[] labels=(String[])label.get(r);
        check(labels[0].equals("17500")&&labels[1].equals("1250 m"));
        for(int i=2;i<8;i++)check(labels[i].equals("—"));
        Flight f=new Flight();
        for(int mode=0;mode<3;mode++){
            f.reset(735,mode==0,mode==1);r.begin(f);
            if(mode!=2){f.points=88888;f.time=30;f.maxChain=50;}
            r.save(f,db.prefs);
        }
        check(db.writes==0);
        f.time=54;f.longest=10.29999;f.doubleTime=40;f.gates=2;f.clean=19;f.maxChain=6;
        f.stars=52;f.clouds=3;f.cloudArcs=2;f.travel=9250;
        r.save(f,db.prefs);check(db.writes==0);f.steered=true;f.activeSlides=1;
        r.save(f,db.prefs);r.save(f,db.prefs);
        check(db.writes==1&&labels[0].equals("17500")&&labels[1].equals("1250 m"));
        check(labels[2].equals("10.3 s")&&labels[3].equals("3")&&labels[4].equals("19"));
        check(labels[5].equals("6")&&labels[6].equals("3")&&labels[7].equals("52"));
        f.steered=true;f.activeSlides=1;f.over=true;f.travel=19100;f.points=20000;f.stars+=1;f.longest=34-1e-10;
        r.save(f,db.prefs);r.save(f,db.prefs);
        check(db.writes==2&&db.values.get("classic.coins")==53&&db.values.get("classic.streakTicks")==8160);
        r=new Records();r.load(db.prefs);
        labels=(String[])label.get(r);
        check(labels[0].equals("21910")&&labels[1].equals("1910 m")&&labels[2].equals("34.0 s"));
        f.reset(700,false);r.begin(f);f.time=1;f.points=2;r.save(f,db.prefs);
        f.reset(700,true);r.begin(f);f.time=67;f.clouds=98;f.stars=300;r.save(f,db.prefs);
        check(db.writes==2&&labels[6].equals("3")&&labels[7].equals("53"));
        Store fresh=new Store();r.load(fresh.prefs);
        for(String s:labels)check(s.equals("—"));
        f.reset(700,false);r.begin(f);f.time=.01;r.save(f,fresh.prefs);
        for(String s:labels)check(s.equals("—"));
        System.out.println("PASS classic bests, legacy migration, mode isolation, repeated saves, touch versus completed jump, streak time and reload");
    }
}

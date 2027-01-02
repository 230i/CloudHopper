package studio.cloudhopper.game;
import java.io.*;
import java.util.*;
import static studio.cloudhopper.game.FlightTest.check;

/** Continuous replay. One seed per series, including all ground steps. */
public final class Series {
    // Frozen input recordings use the pre-0.6.42 course. New routes are tested separately.
    public static void main(String[] args) throws Exception {
        Map<String,List<int[]>> groups=new LinkedHashMap<>();
        try(BufferedReader br=new BufferedReader(new FileReader("qa/v0641/pairs.csv"))){
            br.readLine();
            for(String line;(line=br.readLine())!=null;){
                String[] row=line.split(",");
                groups.computeIfAbsent(row[0],k->new ArrayList<>()).add(
                    new int[]{Integer.parseInt(row[2]),Integer.parseInt(row[3]),Integer.parseInt(row[4])});
            }
        }
        System.out.println("reel,seed,tick,relative_s,ground,held,chain,x,y,vx,vy,centre,scale,cloud,call,roll");
        for(String reel:groups.keySet()){
            List<int[]> list=groups.get(reel);
            int seed=list.get(0)[0],begin=list.get(0)[1],end=list.get(list.size()-1)[2];
            Pilot p=new Pilot(seed%2);p.reset(seed);Flight f=p.runner;f.terrain.courseVersion(true);f.terrain.oldRunway(true);f.terrain.exitVersion(true);f.terrain.hillsVersion(true);f.reset(seed,false);
            Lens l=new Lens();l.reset();
            double ref=1;
            int n=0;
            for(int i=1;i<=end;i++){
                boolean g=f.onGround;
                int c=f.chirps,b=f.answers;
                double energy=Math.hypot(f.vx,f.vy);
                p.step();l.step(f);
                if(i<begin)continue;
                if(i==begin)ref=l.scale;
                int[] jump=list.get(n);
                check(seed==jump[0]&&!f.crossing,"seed or break");
                check((g&&!f.onGround)==(jump[1]==i),"unexpected launch");
                check((!g&&f.onGround)==(jump[2]==i),"unexpected touch");
                double ratio=0;
                if(!g&&f.onGround){
                    ratio=f.speed/energy;
                    if(f.chain>0)check(ratio<1.018,"landing energy");
                    n++;
                }
                System.out.printf(Locale.ROOT,"%s,%d,%d,%.6f,%d,%d,%d,%.4f,%.4f,%.4f,%.4f,%.6f,%.6f,%d,%d,%.5f%n",
                    reel,seed,i,(i-begin)/240.,f.onGround?1:0,f.held?1:0,f.chain,f.x,f.y,f.vx,f.vy,
                    (l.origin+f.cy*l.scale)/540,l.scale/ref,f.y<=Flight.CLOUD_LINE?1:0,
                    c!=f.chirps?1:b!=f.answers?2:0,ratio);
            }
            check(n==list.size(),"series incomplete");
        }
    }
}

package studio.cloudhopper.game;
import java.util.*;
public final class Compare{
 public static void main(String[] args){
  int n=args.length==0?96:Integer.parseInt(args[0]);
  for(int m=0;m<2;m++){
   double time=0,hot=0;int total=0,shorts=0,early=0,keep=0,sea=0,coast=0,entry=0,hard=0,cloud=0,goals=0,hits=0,land=0;
   List<Double> lengths=new ArrayList<>();
   for(int s=0;s<n;s++){
    int day=n==96?s:s/2;
    long seed=n==96?s:DayRoute.seed(Integer.parseInt(java.time.LocalDate.of(2026,7,1).plusDays(day).toString().replace("-","")));
    Pilot p=new Pilot(s%2);p.reset(seed);p.precise=m>0;
    Flight f=p.runner;f.reset(seed,false);
    while(!f.over&&f.time<1200){
     boolean was=f.doubled(),oversea=f.crossing;double d=f.currentDouble;int c=f.chain,b=f.bumps;
     p.step();
     if(was&&!f.doubled()){
      lengths.add(f.currentDouble+d);total++;if(c==3)early++;if(d<2)shorts++;if(f.bumps>b)hard++;
     }
     if(!oversea&&f.crossing)coast++;
     if(oversea&&!f.crossing&&was){sea++;if(f.doubled())keep++;}
    }
    if(!f.over)throw new AssertionError("end");
    hot+=f.doubleTime;time+=f.time;entry+=f.entries;hits+=f.bumps;land+=f.clean;cloud+=f.clouds;if(f.longest>=22)goals++;
   }
   Collections.sort(lengths);System.out.printf(Locale.ROOT,"precise=%d n=%d starts=%d ends=%d short=%d (%.2f%%) fourthMiss=%d hard=%d median=%.3f hot=%.2f%% coast=%d kept=%d/%d 22s=%d bumps=%d slides=%d clouds=%d time=%.1f%n",m,n,entry,total,shorts,100.*shorts/total,early,hard,(lengths.get((total-1)/2)+lengths.get(total/2))/2,hot*100/time,coast,keep,sea,goals,hits,land,cloud,time);
  }
 }
}

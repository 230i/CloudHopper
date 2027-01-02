package studio.cloudhopper.game;
import java.util.*;
class RoadTest{
  public static void main(String[] args){
    Expedition e=new Expedition();
    int[] maskCounts=new int[7],reaches=new int[4];
    for(int seed=0;seed<96;seed++){
      Pilot pilot=new Pilot(1);pilot.precise=true;pilot.reset(seed*137L+991);
      Flight f=pilot.runner;f.reset(new Random(0xcafece3812L+seed*58843L).nextLong(),false);
      e.begin();int max=0,prevStage=0;double prevTime=-35,last=0;
      Expedition solo=new Expedition();solo.begin();
      while(!f.over){
        int s=f.activeSlides,c=f.clouds,g=f.gates;
        pilot.step();e.step(f,s,c,g);solo.step(f,s,c,g);
        int stage=f.aurora()?e.lastStage:0;
        if(stage>prevStage){
          if(f.time-prevTime<30-1e-7)throw new AssertionError("early");
          max=Math.max(max,stage);prevTime=f.time;
        }
        if(e.total<last||!Double.isFinite(e.phase)||f.time>500)throw new AssertionError();
        last=e.total;prevStage=stage;
      }
      for(int i=0;i<4;i++)if(max>i)reaches[i]++;
      for(int i=0;i<7;i++)if((solo.earned&1<<i)!=0)maskCounts[i]++;
    }
    System.out.println("No forced state. 96 precision pilot runs. 4 stages reached "+Arrays.toString(reaches)+"; individual goals "+Arrays.toString(maskCounts)+"; cumulative mask "+e.earned+" ticks "+e.total);
    if(e.earned!=127||reaches[3]==0)throw new AssertionError();
  }
}

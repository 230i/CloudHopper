package studio.cloudhopper.game;
import static studio.cloudhopper.game.FlightTest.check;
import java.util.Locale;
/** Identical practice inputs with and without acceleration on the first jet.
 * Both runners still collect the item. Only the second runner's pulse is disabled. */
public final class JetPair{
 public static void main(String[] argv){
  System.out.println("seed,control,hit_tick,at_hit,active_peak_delta,active_vx_at80,control_vx_at80,dx_at80");
  for(int i=0;i<96;i++)for(int mode=0;mode<2;mode++){
   Pilot p=new Pilot(i%2);p.reset(i);
   Flight f=p.runner,g=new Flight();f.reset(i,false);g.reset(i,false);
   int hit=0;double v=0,peak=0;
   for(int tick=1;tick<240*80&&!f.over;tick++){
    if(mode==0)f.step(true);else p.step();
    g.step(mode==0||p.dive);
    if(f.crossing&&hit==0)break;
    if(hit==0){
     check(g.x==f.x&&g.y==f.y&&g.speed==f.speed,"must be identical up to pickup");
     if(f.boosts>0){hit=tick;v=f.speed;g.rush=0;}
    }else{
     peak=Math.max(peak,f.speed-g.speed);
     if(tick==hit+80){
      System.out.printf(Locale.ROOT,"%d,%s,%d,%.3f,%.3f,%.3f,%.3f,%.3f%n",i,mode==0?"hold":"pilot",hit,v,peak,f.vx,g.vx,f.x-g.x);
      break;
     }
    }
   }
  }
 }
}

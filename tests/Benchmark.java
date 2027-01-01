package studio.cloudhopper.game;
import static java.lang.Math.*;
public final class Benchmark {
 public static void main(String[] args) {
  for(int ms:new int[]{360,400,440,460,480,500,520,540,560,580,600,620,640,680,710,750,800}){
    Flight f=new Flight();f.reset(69,false); Lens l=new Lens();l.reset();
    double valley=0,vs=0,lift=0,deg=0,minScale=2,pre=0,initial=0,entry=0;
    while(f.time<5){
     boolean before=f.onGround;double vx=f.vx;
     f.step(f.time<ms*.001);l.step(f);
     if(valley==0&&f.x>=310){valley=f.time;vs=f.vx;}
     if(before&&!f.onGround){lift=f.time;deg=toDegrees(atan2(-f.vy,f.vx));initial=l.scale;entry=f.vx;}
     if(!f.onGround){minScale=min(minScale,l.scale);}
     if(!before&&f.onGround){pre=vx;break;}
    }
    System.out.printf("%3d bottom %.3f/%.0f lift %.3f/%.0f/%.1f° air %.3f gap %.0f x%.0f touch %.0f->%.0f zoom %.3f -> %.3f %s%n",ms,valley,vs,lift,entry,deg,f.lastAir,f.high,f.x,pre,f.vx,initial,minScale,f.pending?"entry":f.bumps>0?"hit":"-");
  }
  int good=0,hit=0;
  for(int i=0;i<=100;i++){
   Flight f=new Flight();f.reset(69,false);
   for(int j=0;j<1000;j++){
    f.step(f.time<(400+3*i)*.001);
    if(f.jumps>0&&f.onGround)break;
   }
   good+=f.pending?1:0;hit+=f.bumps;
  }
  System.out.printf("release 400..700 every 3 ms eligible=%d hit=%d%n",good,hit);
  double l=0,total=0,ratio=0,lands=0,tt=0,n=0,avg=0,peak=0,down=0;
  for(int i=0;i<64;i++){
   Pilot p=new Pilot(1);p.reset(i);
   Flight f=p.runner;f.reset(i,false);
   Lens lens=new Lens();lens.reset();
   l+=(f.terrain.departure(0)-f.x)*.1;
   double v=0,ts=0;
   while(!f.over&&!f.crossing){
    boolean before=f.onGround;int clean=f.clean;double vx=f.vx;
    p.step();lens.step(f);
    if(!before&&f.onGround && f.pending){ratio+=f.vx/vx;lands++;ts=f.time;v=f.vx;}
    if(v>0&&f.onGround&&f.vy<=0){down+=f.vx/v;tt+=f.time-ts;n++;v=0;}
    if(before&&!f.onGround)avg++;
    if(!f.onGround)peak+=Flight.STEP;
   }
   total+=f.time;
  }
  System.out.printf("64 starts island1 length=%.2fm time=%.3fs lifts=%.2f air=%.3f eligible=%.2f vx ratio=%.3f downhill=%.3fs vx ratio=%.3f%n",l/64,total/64,avg/64,peak/avg,lands/64,ratio/lands,tt/n,down/n);
 }
}

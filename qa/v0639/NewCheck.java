package studio.cloudhopper.game;
import java.util.*;
class NewCheck implements Flight.Listener{
 Flight f;int[] a=new int[20];int adj=0,wrong=0,prior=0;double last=-3,when=0;
 public void event(int t){
 if(t==Flight.LETTER||t==Flight.SMOOTH||t==Flight.GUST||t==Flight.CLOUD){
 int h=f.doubled()&&!(t==Flight.SMOOTH&&f.chain==3)?1:0;
 if(f.time-last<.45){a[0]++;if(h!=prior){a[1]++;if(f.time-last<.12)a[2]++;}else if(f.time-last<.085)a[3]++;}
 prior=h;last=f.time;
 }
 }
 public static void main(String[] args){new NewCheck().run();}
 void run(){
 int bank=0,low=0,hit=0,noc=0,hot=0,stay=0,after=0,shorts=0,chains=0,vals=0,up=0,zero=0,coasts=0,cl=0,way=0,cuts=0;
 int[] passive=new int[2],chain=new int[2],mis=new int[2],d=new int[2],min=new int[]{10000,10000},max=new int[2],awards=new int[2];
 double[] clocks=new double[96];double sum=0,screen=0;int oldGate=0;
 for(int day=20270101;day<=20270131;day++){
 for(int m=0;m<2;m++){
 Flight h=new Flight();h.reset(DayRoute.seed(day),false);Daily task=new Daily();task.begin(day,false);Special sp=new Special();sp.begin();Journal j=new Journal();j.begin(h);
 while(!h.over){h.step(m==1);sp.observe(h);task.step(h);j.update(h);}
 sp.update(h);
 if(task.won)passive[m]++;if(h.clean>0)chain[m]++;if(j.rank>0)mis[m]++;if(h.island()==2)d[m]++;if(sp.total()>=2)awards[m]++;min[m]=Math.min(min[m],h.stars);max[m]=Math.max(max[m],h.stars);
 }}
 for(int m=0;m<2;m++)System.out.printf("held=%d days31 island2=%d anyClean=%d won=%d rank=%d >=2seals=%d stars=%d-%d%n",m,d[m],chain[m],passive[m],mis[m],awards[m],min[m],max[m]);
 for(int s=0;s<96;s++){
 Pilot p=new Pilot(s%2);p.reset(s);f=p.runner;f.reset(s,false);f.listener=this;last=-3;
 Flight.Ridge r=f.terrain;
 for(int i=0;i<r.count;i++)if(!r.post[i]&&!r.gust[i]){
 r.at(r.ix[i]);int c=r.cursor;if(c>=8&&c%10==2){bank++;if(r.h-r.iy[i]<74)low++;}
 }
 boolean prev=false,lived=false;double end=0;
 boolean hot0=false;int one=0;
 while(!f.over){
 boolean sea=f.crossing,dub=f.doubled(),pending=f.pending,ready=f.lifting;
 double t=f.currentDouble;int n=f.clean,b=f.bumps;
 p.step();
 if(f.crossing&&!sea){coasts++;if(pending||ready)cuts++;hot0=dub;if(hot0)hot++;}
 if(!f.crossing&&sea){
 if(hot0&&f.doubled()){stay++;lived=true;end=f.time+1;}
 if(hot0&&f.bumps>b)hit++;
 }
 if(lived){if(!f.doubled())lived=false;else if(f.time>=end){after++;lived=false;}}
 if(dub&&!f.doubled()){chains++;if(t<2)shorts++;}
 if(f.clock<=10)sum+=Flight.STEP;
 if(Daylight.left(f)<=10)screen+=Flight.STEP;
 if(f.clock<=10&&f.crossing)one++;
 }
 clocks[s]=f.time; if(f.longest>=28)up++;if(f.longest>=22)vals++;if(f.onGround)zero++;cl+=f.clouds;
 }
 Arrays.sort(clocks);System.out.println("96 runs lengths "+clocks[0]+" "+clocks[48]+" "+clocks[95]+" 22s="+vals+" 28s="+up+" endsOnGround="+zero+" clouds="+cl);
 System.out.printf("sea=%d pendingAtSea=%d hot=%d survive=%d stillHot1s=%d bumped=%d short=%d / %d; low highline=%d / %d; timer realSecondsUnder10=%.2f rendered=%.2f%n",coasts,cuts,hot,stay,after,hit,shorts,chains,low,bank,sum,screen);
 System.out.println("reward close/differentMultiplier/less120ms/sameLess85ms "+Arrays.toString(a));
 }
}

package studio.cloudhopper.game;
import java.util.*;
class Edges{
 public static void main(String[] args){
 for(int m=0;m<4;m++){
 int won=0,rank=0,seal=0,one=0,pass=0,step=0,flat=0,star=0,meters=0,day1=0;
 for(int day=20270101;day<=20270131;day++){
 Flight h=new Flight();h.reset(DayRoute.seed(day),false);Daily task=new Daily();task.begin(day,false);Special sp=new Special();sp.begin();Journal j=new Journal();j.begin(h);
 int i=0;
 while(!h.over){
 h.step(m==0?false:m==1?true:m==2?i<24:i<24||i>26);
 i++;sp.observe(h);task.step(h);if(i%4==0){j.update(h);sp.update(h);}
 }
 j.update(h);sp.update(h);
 if(sp.total()>=1)one++;if(sp.total()>=2)seal++;if(task.won)won++;if(j.rank>0)rank++;if(h.clean>0)pass++;
 if(j.best[0]==15)star++;if(j.best[2]==1100)meters++;
 }
 System.out.println("mode="+m+" daily="+won+" promoted="+rank+" star="+star+" metres="+meters+" seal>=1 "+one+" >=2 "+seal+" clean="+pass);
 }
 for(int v=0;v<2;v++){
 int early=0,late=0,backup=0,stay=0,bad=0,total=0,lack=0,ghost=0,done=0,coastBump=0,leader=0,low=0,press=0,more=0,got=0,skipped=0;
 double max=0;int[] level=new int[12];
 for(int s=0;s<96;s++){
 Pilot p=new Pilot(s%2);p.reset(s);Flight h=p.runner;h.reset(s,false);Journal j=new Journal();j.begin(h);
 int i=0,priorBump=0,last=-1;boolean first=false;double lastLand=0;String cur="";
 while(!h.over){
 boolean hot=h.doubled(),land=h.onGround,sea=h.crossing;int b=h.bumps,cp=h.clouds,prior=h.chain;
 p.step();i++;
 if(hot&&!h.doubled()&&!sea&&land&&h.onGround){if(h.speed<222)low++;if(p.dive)press++;if(h.x>=h.crest)more++;if(!h.pending)got++;}
 if(h.crossing&&!sea){if(hot)first=true;}
 if(!h.crossing&&sea&&hot&&h.doubled()){first=true;lastLand=h.time;last=h.clean;}
 if(first&&!h.crossing&&last>=0&&h.time-lastLand>0){
 if(h.clean>last){done++;first=false;last=-1;}
 else if(!h.doubled()){bad++;first=false;last=-1;}
 }
 if(sea&&h.bumps>b)coastBump++;
 if(sea&&h.clouds>cp&&h.x<h.terrain.coast(h.gates))ghost++;
 if(hot&&!h.doubled()&&h.inCloudJump)backup++;
 if(hot&&!h.doubled()&&h.onGround&&h.wind>0)stay++;
 if(!h.onGround&&h.chain==3&&h.air>=.100&&h.air<.105&&h.held)skipped++;
 if(h.doubled()&&h.currentDouble>=2)early++;
 if(j.advanced&&(h.onGround||h.chain>0)&&j.rank<Journal.COUNT)j.update(h);
 if(i%(v==0?4:8)==0||h.over)j.update(h);
 }
 level[j.rank]++;if(h.longest>=18)total++;if(h.longest>=21)lack++;if(h.longest>=20)leader++;max=Math.max(max,h.longest);
 }
 System.out.printf("day batch%d 18s=%d 20s=%d 21s=%d max=%.2f lvl=%s landBump=%d highbreak=%d waterprior=%d wind=%d coastNext=%d/%d ground low=%d held=%d crest=%d all=%d earlyDive=%d%n",v,total,leader,lack,max,Arrays.toString(level),coastBump,backup,ghost,stay,done,bad,low,press,more,got,skipped);
 }
 }
}

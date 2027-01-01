package studio.cloudhopper.game;
import java.util.*;
class Extra {
 public static void main(String[] args){
 int[] clock=new int[100];int safe=0,a=0,hit=0,cnt=0,late=0,full=0;
 int[] ph=new int[2],ok=new int[2],fail=new int[2],can=new int[2],green=new int[2],bad=new int[2],non=new int[2];
 for(int n=0;n<128;n++){
  Pilot p=new Pilot(n%2);p.reset(n);Flight f=p.runner;f.reset(719,true);
  int index=0;boolean track=false,wait=false;int old=0;
  for(int i=0;i<240*80;i++){
   boolean ground=f.onGround;
   p.step();
   if(wait&&(f.clean!=old||!f.pending&&!f.lifting)){if(f.clean!=old)ok[index]++;else fail[index]++;wait=false;}
   if(track&&p.dive!=(index==1))track=false; if(!ground&&f.onGround&&track){if(f.pending){can[index]++;wait=true;old=f.clean;}else bad[index]++;track=false;}
   if(!ground&&!f.onGround&&track&&p.dive!=(index==1))track=false;
   if(!track&&!f.onGround&&f.air>.115&&i%12==0){
     double ahead=f.forecast(p.dive)-f.x;
     if(ahead>53&&ahead<1150&&f.guide==2){index=p.dive?1:0;track=true;green[index]++;}
   }
  }
 }
 System.out.println("free sampled green per unchanged control history "+Arrays.toString(green)+" pending "+Arrays.toString(can)+" bad "+Arrays.toString(bad)+" points "+Arrays.toString(ok)+" noPoints "+Arrays.toString(fail));
 for(int n=0;n<96;n++){
  Pilot p=new Pilot(n%2);p.reset(n);Flight f=p.runner;f.reset(n,false);int cl=0;double before=-1;
  while(!f.over){
    boolean sea=f.crossing,b=f.doubled();int chain=f.chain,bumps=f.bumps,prev=f.clean;
    p.step();
    if(f.crossing&&!sea&&b)cl++;
    if(!f.crossing&&sea&&b){
     cnt++;
     if(f.doubled())safe++;else if(f.bumps>bumps)hit++;else a++;
    }
  }
 }
 System.out.printf("shores entered hot=%d survived=%d hard=%d ordinary=%d%n",cnt,safe,hit,a);
 }
}

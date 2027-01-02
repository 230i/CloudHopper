package studio.cloudhopper.game;
import java.io.*;import java.util.*;import static java.lang.Math.*;
/** Replay the last pre-crest takeoff, keeping the position relative to the crest.
 * mode 2 = precise, 0 = low cadence. source 1 = previous terrain. Offsets in 240 Hz ticks. */
class Matched{
 public static void main(String[] args)throws Exception{
 int precise=0,earlyOrLate=0,misses=0,sparse=0;
 System.out.println("mode seed gate source adjust base ms steep land before after hit clean");
 for(int mode:new int[]{2,0}){
 Scanner sc=new Scanner(new File(args[0], "edge"+mode+".txt"));sc.nextLine();
 while(sc.hasNextLine()){
 String[] a=sc.nextLine().split(" ");int seed=Integer.parseInt(a[0]),gate=Integer.parseInt(a[1]),hold=Integer.parseInt(a[2]),base=Integer.parseInt(a[3]);
 
 long id=new Random(0xcafece3812L+seed*58843L).nextLong();
 Pilot p=new Pilot(mode==2?1:0);p.precise=mode==2;p.reset(seed*137L+991);Flight f=p.runner;Flight.Ridge r=f.terrain;
 r.previousProfile(true);f.reset(id,false);
 int k=Arrays.binarySearch(r.edges,r.depart[gate]);double top=r.edges[k-2];
 Flight start=new Flight(true);start.terrain.previousProfile(true);start.reset(id,false);
 boolean[] presses=new boolean[8000];int cnt=0;
 while(!f.over&&f.gates<=gate&&! (f.gates==gate&&f.crossing)){
  boolean was=f.onGround;double prev=f.x;p.step();
  if(was&&!f.onGround&&prev<top&&prev>top-3200){Fork.copy(f,start);cnt=0;}
  else if(start.x>31&&cnt<8000)presses[cnt++]=p.dive;
 }
 if(start.x<=31){throw new AssertionError("No launch "+seed+" "+gate);}
 for(int old=1;old>=0;old--)for(int adj:new int[]{-8,-4,0,4,8}){
  Flight g=new Flight(true);Flight.Ridge q=g.terrain;q.previousExit(old==0);q.previousProfile(old==1);g.reset(id,false);Fork.copy(start,g);
  double crest=q.edges[k-2],bot=q.edges[k-1],shift=crest-top;
  g.x+=shift;g.y+=q.height(crest)-r.height(top);g.center(true);g.travel=g.x-Flight.START;g.paidMeters=g.meters();
  int c=0,steep=0,j=0,hit=g.bumps,clean=g.clean;double land=0,u=0,v=0;
  while(!g.over&&!g.crossing&&j<3000){
   double x=g.x,vx=g.vx;boolean on=g.onGround;
   if(on&&x>=crest&&x<bot){c++;if(q.slope(x)>tan(toRadians(40)))steep++;}
   boolean press=mode==2? (x<bot&&j>=hold+adj) : presses[max(0,min(cnt-1,j-adj))];
   g.step(press);j++;
   if(!on&&g.onGround&&g.x>=crest&&land==0){land=(g.x-crest)/(bot-crest);u=vx;v=g.vx;}
  }
  if(old==1 && adj==0 && round(c/.24)!=base)
    throw new AssertionError("Baseline mismatch "+seed+" "+gate);
  if(old==0 && mode==2){
    if(adj==0){precise++; if(c<60)throw new AssertionError("Short contact "+seed+" "+gate);}
    else if(c<60)earlyOrLate++;
  }
  if(old==0 && mode==0 && adj==0){sparse++; if(c==0)misses++;}
  System.out.println(mode+" "+seed+" "+gate+" "+old+" "+adj+" "+base+" "+round(c/.24)+" "+round(steep/.24)+" "+round(land*1000)+" "+round(u)+" "+round(v)+" "+(g.bumps-hit)+" "+(g.clean-clean));
 }
 }
 sc.close();
 }
 if(precise!=68 || sparse!=29 || earlyOrLate>1 || misses>11)
    throw new AssertionError("Tail coverage "+precise+" "+sparse+" "+earlyOrLate+" "+misses);
 System.err.println("PASS 68 precise, 29 sparse, 5 input offsets. Sparse misses "+misses);
 }
}

package studio.cloudhopper.game;
import java.util.*;
class Profile{
 public static void main(String[] args)throws Exception{
 java.lang.reflect.Field field=Flight.class.getDeclaredField("seaTuck");field.setAccessible(true);
 List<Double> lengths=new ArrayList<>();int shore=0,retain=0,earned=0,shorter=0;
 for(int i=0;i<96;i++){
   Pilot p=new Pilot(i%2);p.reset(i);Flight f=p.runner;f.reset(i,false);
   boolean coast=false;double time=-1;
   while(!f.over){
    boolean sea=f.crossing,hot=f.doubled();int clean=f.clean,b=f.bumps;
    double prev=f.vy,vx=f.vx;
    p.step();
    if(!sea&&!f.crossing&&time<0&&f.y<=Flight.CLOUD_LINE)time=f.time;
    if(time>=0&&f.crossing)time=-1;
    if(time>=0&&f.y>Flight.CLOUD_LINE){lengths.add(f.time-time);if(f.time-time<.2)shorter++;time=-1;}
    if(sea&&!f.crossing&&hot){
      shore++;if(f.doubled()){retain++;coast=true;}
      else if(f.bumps==b)System.out.printf("tilt %.2f tuck %.2f vx %.0f vy %.0f loss %.0f%n",f.terrain.slope(f.x),field.getDouble(f),vx,prev,f.impactLoss);
    }
    if(coast&&!f.pending){if(f.clean>clean)earned++;coast=false;}
   }
 }
 Collections.sort(lengths);System.out.printf("shore %d keep %d earn %d median %.4f short %d/%d%n",shore,retain,earned,lengths.get(lengths.size()/2),shorter,lengths.size());
 }
}

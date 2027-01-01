package studio.cloudhopper.game;
import java.lang.reflect.*;
public class Coast {
 public static void main(String[]args)throws Exception{
  Method m=Flight.class.getDeclaredMethod("land",double.class,double.class,double.class,double.class,double.class,double.class,boolean.class);m.setAccessible(true);
  for(double d:new double[]{-.01,.01,.080,.084,.18}){
   Flight f=new Flight(); f.reset(1,false); Flight.Ridge r=f.terrain;double top=r.coast(0);
   double x=top;
   if(d<0){r.at(top+1);x=r.edges[r.cursor+2];}
   for(int i=0;i<7000&&Math.abs(r.slope(x))<Math.abs(d);i++)x+=d<0?-.01:.01;
   f.chain=3;f.onGround=false;f.air=1.5;f.crossing=true;
   double eta=Flight.STEP/2;
   m.invoke(f,x-750*eta,r.height(x)-350*eta,750.,350.,0.,0.,true);
   System.out.printf("slope=%.4f chain=%d pending=%b bumps=%d speed=%.1f%n",r.slope(f.x),f.chain,f.pending,f.bumps,f.speed);
  }
 }
}

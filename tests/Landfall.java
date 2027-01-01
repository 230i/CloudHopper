package studio.cloudhopper.game;
import java.util.*;
import static java.lang.Math.*;
/** First crossing from actual runs, replayed with the same approach and
 * fourteen different inputs. Distances use the same units as Flight.x. */
public final class Landfall {
  public static void main(String[] args){
    System.out.println("approach,seed,mode,departure,arrival,beginX,vx0,vy0,y0,speed0,clock0,tshore,ys,vxs,vys,dx,speed,slope,chain0,chain1,cliff,peakY,vmax,maxdv");
    for(int seed=0;seed<163;seed++){
     int route=(seed==2||seed>=160)?735:seed;
     double freeRange=0; int moved=0;
     for(int mode=0;mode<14;mode++){
      Pilot p=new Pilot(seed%2);p.reset(seed);
      Flight f=p.runner;f.reset(route,false);
      int i=0,k=0;
      boolean down=false;
      while(!f.crossing && !f.over){
       if(seed==0||seed==160)f.step(true);
       else if(seed==1||seed==161)f.step(false);
       else if(seed==2){if(k<ComboTest.events.length&&ComboTest.events[k]==i){down=!down;k++;}f.step(down);}
       else p.step();
       i++;
      }
      double vx0=f.vx,vy0=f.vy,y0=f.y,s0=f.speed,clock0=f.clock,x0=f.x,shore=f.terrain.coast(0);
      int tap=-1; int chain=f.chain,start=i,tc=0,cliff=0;double ys=0,vxs=0,vys=0,peak=0,vmax=0,maxdv=0;
      while(f.crossing&&i<start+3000){
       double before=f.x,v=f.vy,dist=shore-f.x,a=(i-start)/240.;
       
       switch(mode){
        case 0:down=false;break;
        case 1:down=true;break;
        case 2:down=i-start>=85&&i-start<109;break;
        case 3:down=dist<1150 && dist>1050;break;
        case 4:down=dist<620 && dist>536;break;
        case 5:down=dist<350 && dist>280;break;
        case 6:down=dist<180 && dist>110;break;
        case 7:down=dist<0 && dist>-75;break;
        case 8:down=dist<500;break;
        case 9:down=dist<900;break;
        case 10:down=dist<50;break;
        default:
          if(tap<0&&dist<(mode==11?630:mode==12?340:90))tap=i;
          down=tap>=0 && i-tap<24;
       
       }
       f.step(down);i++;
       if(before<shore && f.x>=shore){tc=i;ys=f.y;vxs=f.vx;vys=f.vy;}
       if(f.x<shore && abs(f.y-f.terrain.height(f.x))<1e-6)cliff++;
       if(f.crossing)maxdv=max(maxdv,abs(f.vy-v));
       vmax=max(vmax,f.speed);peak=min(peak,f.y);
      }
      double dx=f.x-shore;
      if(f.crossing||!f.onGround||f.gates!=1||tc==0||cliff!=0||dx<0||dx>=3000||!Double.isFinite(dx)||!Double.isFinite(f.speed))
        throw new AssertionError("invalid landfall "+seed+"/"+mode);
      if(mode==0){freeRange=dx;}
      if(mode==1 && dx>=freeRange)throw new AssertionError("held dive did not shorten crossing");
      if(mode>=11 && abs(dx-freeRange)>25)moved++;
      if(mode==13&&moved==0)throw new AssertionError("100 ms tap did not change landing");
      System.out.printf(Locale.ROOT,"%d,%d,%d,%d,%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%d,%d,%d,%.4f,%.4f,%.4f%n",seed,route,mode,start,i,x0,vx0,vy0,y0,s0,clock0,tc,ys,vxs,vys,f.x-shore,f.speed,f.terrain.slope(f.x),chain,f.chain,cliff,peak,vmax,maxdv);
     }
    }
  }
}

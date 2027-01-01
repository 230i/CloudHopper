package studio.cloudhopper.game;
import static java.lang.Math.*;
import static studio.cloudhopper.game.FlightTest.check;

/** Evaluate the projected disc, the swept body path, reset and wraparound. */
public final class CoinTest {
    public static void main(String[] args){
        double low=999,minSpan=999;
        int n=0,steep=0,passed=0;
        Flight f=new Flight();
        Flight.Ridge r=f.terrain;
        for(int seed=0;seed<36;seed++){
            f.reset(seed,seed%3==1,seed%3==2);
            check(r.ix[0]-f.cx>47,"overlap at start");
            if(f.classic()){
                for(int j=0;j<r.shore.length;j++){
                    double landing=r.coast(j);
                    double bx=landing+Flight.BODY*sin(atan(r.slope(landing)));
                    int coin=r.visibleStart(0,landing);
                    check(!r.post[coin%r.count]&&r.itemX(coin)-bx>47,"overlap on arrival");
                }
            }
            for(int i=0;i<r.count;i++){
                double x=r.ix[i],y=r.iy[i];
                check(r.itemX(i+1)>x,"unordered");
                if(r.post[i])continue;
                n++;
                if(abs(r.slope(x))>.8)steep++;
                minSpan=min(minSpan,r.itemX(i+1)-x);
                // Independent dense Euclidean distance test in world coordinates.
                double d=Double.POSITIVE_INFINITY;
                for(int j=-80;j<=80;j++){
                    double dx=j*.5;
                    double dy=r.height(x+dx)-y;
                    check(dy>0,"pickup in hill");
                    d=min(d,dx*dx+dy*dy);
                }
                low=min(low,sqrt(d)-Flight.COIN);
                check(d>36*36,"insufficient edge clearance");
            }
            for(int tick=0;tick<240*36 && !f.over;tick++){
                f.step(true);
                if(f.onGround)check(abs(hypot(f.cx-f.x,f.cy-f.y)-Flight.BODY)<1e-6,"slope centre");
            }
            int rewards=0;
            for(int i=0;i<r.count&&r.itemX(i)<f.x-55;i++){
                if(r.post[i])continue;
                if(r.height(r.itemX(i))-r.iy[i]>80){check(r.taken[i]<0,"grounded player took aerial coin");continue;}
                check(r.taken[i]==i,"missed a ground pickup");
                passed++;rewards++;
            }
            check(rewards<=f.stars+f.boosts && f.stars+f.boosts<=rewards+4,"duplicate collection");
        }
        check(minSpan>2*Flight.COIN+8,"overlapping coins");
        check(Flight.touches(-90,0,100,0,0,36,36),"swept tangency");
        check(!Flight.touches(-90,0,100,0,0,36.1,36),"swept miss");
        f.reset(1,true);
        double x=r.ix[0],y=r.iy[0];
        f.cx=x+2;f.cy=y;f.collect(x-40,y);f.collect(x-40,y);
        check(f.stars==1&&f.points==12&&r.taken[0]==0,"double award");
        f.reset(1,true);
        f.cx=x+93;f.cy=y-70;f.collect(x+86,y-70);
        check(f.first>0&&r.visibleStart(f.first,x-10)==0&&r.taken[0]==-1&&f.stars==0,"vanished uncollected coin");
        double nx=r.itemX(r.count);
        f.cx=nx+2;f.cy=y;f.collect(nx-2,y);
        check(f.stars==1 && r.taken[0]==r.count,"wrap");
        System.out.printf("PASS %d coins (%d steep), min edge clearance %.2f, min spacing %.2f, %d rolling pickups%n",n,steep,low,minSpan,passed);
    }
}

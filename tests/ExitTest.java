package studio.cloudhopper.game;
import java.util.*;
import static java.lang.Math.*;
import static studio.cloudhopper.game.FlightTest.check;
public class ExitTest{
    // Angle is relative to horizontal. Opening is formed by the steepest
    // tangents facing each other, not the tangent at the zero-slope floor.
    public static void main(String[] args){
        Flight f=new Flight(true); Flight.Ridge r=f.terrain;
        int n=0;double ratios=0,minD=1e9,maxD=0;
        for(int seed=0;seed<256;seed++){
            f.reset(seed,false);
            check(r.ordinaryCoast(),"expected ordinary terrain");
            for(int gate=0;gate<Flight.Ridge.ISLES;gate++){
                double rim=r.departure(gate);
                int j=Arrays.binarySearch(r.edges,rim);
                int first=gate==0?0:Arrays.binarySearch(r.edges,r.coast(gate-1));
                double avg=0;
                for(int k=first;k<j-2;k+=2)avg+=r.edges[k+1]-r.edges[k];
                avg/=((j-first)/2-1);
                for(int k=j-17;k<j;k++){
                    double x=r.edges[k],b=r.edges[k+1],w=b-x;
                    check(w>=205&&w<=555,"special runway");
                    check(r.heights[k]>=-70 && r.heights[k]<=215,"raised approach");
                    check(abs(r.height(x-.0001)-r.height(x+.0001))<.0001,"step");
                    check(abs(r.slope(x-.0001))+abs(r.slope(x+.0001))<.0001,"corner");
                    for(int u=1;u<64;u++){
                        double pt=x+w*u/64,d=r.slope(pt);
                        check(!r.onFace()&&((k&1)==0?d>0:d<0),"special face or reversal");
                        if(u==32)check(abs((r.height(pt+.02)-r.height(pt-.02))/.04-d)<1e-6,"wrong slope");
                    }
                }
                double a=r.edges[j-2],b=r.edges[j-1];
                minD=min(minD,b-a);maxD=max(maxD,b-a);n++;
                ratios+=(b-a)/avg;
                check(r.height(rim)==-32&&abs(r.slope(rim))<1e-7,"coastal seam");
            }
        }
        check(ratios/n>.9&&ratios/n<1.1&&maxD-minD>150,"last descent out of family");
        System.out.printf("PASS %d ordinary exits, mean relative length %.4f, range %.1f..%.1f%n",n,ratios/n,minD,maxD);
        savedCourses();
    }
    static void savedCourses(){
        Flight f=new Flight();Flight.Ridge r=f.terrain;
        r.previousExit(true);
        double minPeak=90,maxPeak=0,widest=0,minDrop=9999;
        for(int seed=0;seed<128;seed++){
            f.reset(seed,false);
            for(int gate=0;gate<16;gate++){
                double lip=r.departure(gate);int j=Arrays.binarySearch(r.edges,lip);
                double a=r.edges[j-2],b=r.edges[j-1];
                minDrop=min(minDrop,r.height(b)-r.height(a));
                // No sudden step up into the last pair of hills.
                for(int u=j-14;u<=j-2;u+=2){
                    double rise=r.heights[u-2]-r.heights[u];
                    check(rise>0&&rise<100,"early ridge not graduated");
                    check(r.heights[u-1]-r.heights[u-2]>76,"no catch hollow");
                }
                for(double point:new double[]{a,b}){
                    r.at(point-.0001);double dd=r.dd;
                    r.at(point+.0001);
                    check(abs(dd-r.dd)<.0016,"curvature at crest or trough");
                }
                for(double x:new double[]{a,b,lip}){
                    check(abs(r.slope(x-.0001))+abs(r.slope(x+.0001))<.0001,"exit seam");
                    check(abs(r.height(x-.0001)-r.height(x+.0001))<.001,"step");
                }
                double peak=0,up=0,at=0,face=0;
                for(double x=a;x<lip;x+=2){
                    double d=r.slope(x),angle=toDegrees(atan(d));
                    check(x<b?d>=-1e-8:d<=1e-8,"reverse");
                    if(x<b-1&&x>a+1){
                        double dd=r.dd;
                        check(abs(dd)/(1+d*d)<.0062,"abrupt change of pitch");
                        check(abs((r.height(x+.02)-r.height(x-.02))/.04-d)<1e-6,"wrong slope");
                        check(abs((r.slope(x+.005)-r.slope(x-.005))/.01-dd)<1e-6,"wrong curvature");
                    }
                    if(angle>peak){peak=angle;at=x;}
                    if(angle>40)face+=2;
                    up=max(up,-angle);
                }
                check(toDegrees(atan(r.slope(a+.10*(b-a))))>=5,"flat start");
                check(r.slope(a+.31*(b-a))>.36,"missing second ripple");
                check(r.slope(a+.20*(b-a))>.08&&r.slope(a+.416*(b-a))>.08,"flat ledge");
                check(r.slope(a+.95*(b-a))>.36,"flat tail before launch");
                double spent=(r.height(a+.60*(b-a))-r.height(a))/(r.height(b)-r.height(a));
                double left=(r.height(b)-r.height(a+.75*(b-a)))/(r.height(b)-r.height(a));
                check(spent>.30&&spent<.36&&left>.41&&left<.45,"unbalanced descent");
                check(face>=250&&at-a>.74*(b-a)&&at-a<.78*(b-a),"steep section length or position");
                minPeak=min(minPeak,peak);maxPeak=max(maxPeak,peak);
                widest=max(widest,180-peak-up);
            }
        }
        check(minDrop>584&&minPeak>48&&maxPeak<52&&widest<97,"exit profile");
        r.previousExit(false);r.hillsVersion(true);f.reset(127,false);
        int j=Arrays.binarySearch(r.edges,r.departure(0));
        double prior=r.edges[j-1]-r.edges[j-2];
        r.hillsVersion(false);r.previousTail(true);f.reset(127,false);
        check(prior>1800&&r.edges[j-1]-r.edges[j-2]>1200&&r.edges[j-1]-r.edges[j-2]<1340,"stale save geometry");
        double legacySlope=r.slope(r.edges[j-2]+.543*(r.edges[j-1]-r.edges[j-2]));
        check(legacySlope>1.35,"lost previous profile");
        r.previousTail(false);r.previousExit(true);f.reset(127,false);
        check(r.edges[j-1]-r.edges[j-2]>1417,"lost v49 coastline");
        r.previousExit(false);f.reset(127,false);
        check(r.edges[j-1]-r.edges[j-2]<555,"cached tail after a restart");
        System.out.printf("PASS legacy 2048 exits: peak %.1f..%.1f, opening <= %.1f, drop >= %.1f%n",minPeak,maxPeak,widest,minDrop);
    }
}

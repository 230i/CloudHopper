package studio.cloudhopper.game;
import static studio.cloudhopper.game.FlightTest.check;
import static java.lang.Math.*;
class CoastlineTest {
    public static void main(String[] args){
        Flight f=new Flight(); int n=0;
        double lo=10,hi=0;
        for(int seed=0;seed<128;seed++){
            f.reset(seed,false);Flight.Ridge r=f.terrain;
            for(int i=0;i<Flight.Ridge.ISLES;i++){
                double rim=r.rim(i),shore=r.coast(i);
                r.at(rim);int j=r.cursor;
                double width=r.edges[j-1]-r.edges[j-2];
                check(width>=1210&&width<=1320,"run-in span");
                int first=0;
                if(i!=0){r.at(r.coast(i-1));first=r.cursor;}
                double total=0;int count=0;
                for(int k=first;k<j-2;k+=2){total+=r.edges[k+1]-r.edges[k];count++;}
                double ratio=width*count/total;
                lo=min(lo,ratio);hi=max(hi,ratio);
                check(ratio>2.8,"short approach");
                for(double x:new double[]{rim,rim+r.outlet(),shore-r.inlet(),shore}){
                    check(abs(r.slope(x-.0001)-r.slope(x+.0001))<.0001,"corner");
                    check(abs(r.height(x-.0001)-r.height(x+.0001))<.0001,"step");
                }
                for(int k=0;k<=48;k++){
                    double u=k/48.,c=1-cos(PI*u);
                    check(abs(r.height(rim+r.outlet()*u)+32-163.5*c)<1e-6,"ocean clip left");
                    check(abs(r.height(shore-r.inlet()*u)-147.5*c)<1e-6,"ocean clip right");
                }
                n++;
            }
        }
        Departure pose=new Departure();float x=-100,y=-100;
        for(int i=0;i<=520;i++){
            pose.sample(i*.001,0,f.vx,f.vy);
            check(pose.x>=x-.0001&&pose.y>=y-.0001,"backward roost jump");
            x=pose.x;y=pose.y;
        }
        System.out.printf("PASS %d shore pairs, run-in / regular descent %.2f to %.2f, monotone nest slide%n",n,lo,hi);
    }
}

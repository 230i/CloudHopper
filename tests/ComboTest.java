package studio.cloudhopper.game;
import static studio.cloudhopper.game.FlightTest.check;

/** A real press/release sequence on a generated route. No state injection. */
public final class ComboTest {
    static final int[] events={0,137,375,533,882,1063,1500,1742,1968,2158,2476,2658,2896,3047,3342,3563,3861,4014,4364,4598,4858,5039,5176,5404};
    static final int[] bonusKeys={0,121,362,539,866,1097,1347,1533,1984};
    static final int[] sample={3160,5160,5900,6130,6546};
    public static void main(String[] args){
        Flight f=new Flight();f.terrain.courseVersion(true);f.reset(735,false);
        int base=0,distance=0,bonus=0,stars=0,letters=0,lands=0,cursor=0,index=0;
        boolean button=false;
        for(int i=0;i<240*48;i++){
            if(cursor<events.length&&i==events[cursor]){cursor++;button=!button;}
            int old=f.chain;
            f.step(button);
            if(old<3&&f.chain==3&&f.entries==1){
                System.out.printf("Double on at %.3fs, score=%d, previous score=%d%n",f.time,f.score(),base+distance+bonus);
            }
            int gain=(f.meters()-distance)+(f.points-base);
            check(f.extra-bonus==(f.chain>=3?gain-(old<3?90:0):0),"Incorrect marginal score");
            if(f.stars>stars)check(f.points-base>=12,"Missing star");
            if(f.letters>letters)check(f.points-base>=100,"Missing letter");
            if(f.clean>lands)check(f.landingValue==(old>=3?2:1)*(45+15*Math.min(f.chain,10)),"Landing multiplier");
            if(i+1==sample[Math.min(index,sample.length-1)]){
                System.out.printf("tick=%d island=%d atSea=%b chain=%d score=%d bonus=%d clock=%.3f%n",i+1,f.island(),f.crossing,f.chain,f.score(),f.extra,f.clock);
                check(f.doubled(),"Expected 2x");
                index++;
            }
            if(i==6545)check(f.island()==2&&!f.crossing&&f.doubled()&&f.extra>0,"2x lost at sea");
            base=f.points;distance=f.meters();bonus=f.extra;stars=f.stars;letters=f.letters;lands=f.clean;
        }
        check(index==5&&f.entries>0&&!f.doubled(),"Multiplier should end after a missed landing");
        System.out.println("PASS combo sequence");
    }
}

package studio.cloudhopper.game;
public final class FixPairs {
 public static void main(String[] args){
    System.out.println("reel,idx,seed,lift_tick,touch_tick");
    for(int seed=1;seed<=10;seed++){
        Pilot p=new Pilot(seed%2);p.reset(seed);Flight f=p.runner;f.reset(seed,false);
        int n=0,lift=0;
        for(int i=1;n<6;i++){
            boolean before=f.onGround;
            p.step();
            if(f.crossing||f.over)throw new AssertionError("short island");
            if(before&&!f.onGround)lift=i;
            if(!before&&f.onGround)System.out.printf("flight%d,%d,%d,%d,%d%n",seed,++n,seed,lift,i);
        }
    }
 }
}

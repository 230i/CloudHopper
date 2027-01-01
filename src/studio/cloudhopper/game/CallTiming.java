package studio.cloudhopper.game;

/** Only an accepted SoundPool stream consumes a cooldown. Preview and pause
 * deliberately leave the in-game history untouched. Time is simulation time. */
final class CallTiming {
    static final int ALL=(1<<Calls.PER_PET)-1;
    private final double[] when=new double[Calls.PER_PET];
    private static final double[] REPEAT={5.5,5.5,7,0,22};
    double last,until;
    int prior;
    CallTiming(){ reset(); }
    void reset(){
        java.util.Arrays.fill(when,-90);
        last=until=-90;prior=-1;
    }
    boolean allow(Flight f,int kind,int mask){
        if((mask&(1<<kind))==0||f.time-when[kind]<REPEAT[kind])return false;
        if(f.time<until+.12)return false;
        double gap=f.time-last;
        if(kind==Calls.STREAK)return gap>=.65;
        if(kind==Calls.CLOUD){
            if(gap<.92)return false;
            return last<f.time-f.air||prior<=Calls.HIGH;
        }
        if(gap<2.55)return false;
        if(kind==Calls.IMPACT){
            return !f.crossing&&f.lastAir>.62&&
                   (f.incomingChain>=3||(f.lastAir>1.65&&f.impactLoss>1100));
        }
        return f.jumps<=1||f.launchUp>=615;
    }
    void accepted(Flight f,int kind,int clip){
        prior=kind;when[kind]=last=f.time;until=last+Calls.duration(clip);
    }
}

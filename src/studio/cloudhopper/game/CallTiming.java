package studio.cloudhopper.game;

/** Only an accepted SoundPool stream consumes a cooldown. Preview and pause
 * deliberately leave the in-game history untouched. Time is simulation time. */
final class CallTiming {
    static final int ALL=(1<<Calls.PER_PET)-1;
    private final double[] when=new double[Calls.PER_PET];
    private static final double[] REPEAT={5.2,5.4,5.4,0,8.5};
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
        if(kind==Calls.CLOUD)return gap>=.70;
        if(kind==Calls.IMPACT){
            return gap>=1.22&&!f.crossing&&f.lastAir>.62&&
                   (f.incomingChain>=3||f.impactLoss>=650);
        }
        if(gap<(f.cleanRelease?2.08:2.60))return false;
        return f.jumps<=1||f.cleanRelease||f.launchUp>=645;
    }
    // Personality gates apply before starting a stream. Short climbs can
    // keep their existing high call instead of starting a chopped reply.
    boolean character(Flight f,int pet,int kind){
        if(kind==Calls.STREAK)return f.time-when[kind]>=(pet==2?7.5:pet==1?6:4.5);
        if(kind==Calls.CLOUD){
            double ascent=-f.vy;
            double required=pet==0?96:pet==1?115:pet==2?131:120;
            if(ascent<required)return false;
            if(f.crossing&&(ascent<required+45||f.terrain.coast(f.gates)-f.x<f.vx*.35))return false;
            if(f.time-f.lastChirp<1.05&&ascent<230)return false;
        }
        if(kind==Calls.LIFT&&f.jumps>1&&!f.cleanRelease&&pet!=0)return false;
        if(kind==Calls.IMPACT&&f.incomingChain<3&&
            f.impactLoss<(pet==2?1010:pet==0?812:pet==1?730:869))return false;
        double gap=pet==2?(kind==Calls.IMPACT?13:7.2):pet==1?6.0:pet==3?5.75:5.2;
        return f.time-when[kind]>=gap;
    }
    void accepted(Flight f,int kind,int clip){
        prior=kind;when[kind]=last=f.time;until=last+Calls.duration(clip)/Calls.rate(f,kind);
    }

    // Fixed field order for the versioned, app-private pause checkpoint.
    void checkpoint(Checkpoint c) throws java.io.IOException {
        c.array(when);
        last=c.value(last);
        until=c.value(until);
        prior=c.value(prior);
    }
}

package studio.cloudhopper.game;

import java.io.IOException;

/** Permanent bits double as cosmetic entitlements. Indices must remain stable. */
final class Expedition {
    static final int COUNT=7, MASK=(1<<COUNT)-1, NOTICE=40;
    static final int INTERVAL=30, TOTAL_TICKS=300*240, MAGIC=651;
    static final String KEY="aurora.rewards", TIME="aurora.totalTicks";
    int earned,total,runBase,startSlides,lastStage;
    boolean lit;
    double flash=-10, phase;
    static int threshold(int level){return (int)Flight.AURORA_TIME+(level-1)*INTERVAL;}
    static int stage(double streak){
        return Math.min(4,Math.max(0,1+(int)Math.floor((streak-Flight.AURORA_TIME+1e-9)/INTERVAL)));
    }
    static double since(int stage,double streak){
        return Math.max(0,streak-Flight.AURORA_TIME-(stage-1)*INTERVAL);
    }
    void load(int unlocked,int ticks){
        earned=unlocked&MASK;total=Math.min(TOTAL_TICKS,Math.max(0,ticks));
    }
    void begin(){
        runBase=total;lit=false;startSlides=lastStage=0;phase=0;flash=-10;
    }
    // Advance once for each completed simulation tick. Neither drawing,
    // wall-clock time, nor an autosave can add time to the expedition.
    int step(Flight f,int beforeSlides,int beforeClouds,int beforeGates){
        int newBits=0;
        if(f.aurora()){
            if(!lit)startSlides=beforeSlides;
            lit=true;
            lastStage=stage(f.currentDouble);
            phase=(lastStage-1)+Daylight.ease(since(lastStage,f.currentDouble)/1.6);
            if(f.activeSlides>beforeSlides)flash=f.time;
            if(f.qualified()){
                newBits=1;
                if(f.activeSlides-startSlides>=2)newBits|=2;
                if(f.clouds>beforeClouds)newBits|=4;
                if(f.gates>beforeGates&&!f.shoreBump)newBits|=8;
                // Unlock clocks never advance the sky palette.
                if(f.currentDouble+1e-9>=40)newBits|=16;
                if(f.currentDouble+1e-9>=45)newBits|=32;
            }
        }else lit=false;
        if(f.qualified()&&f.classic()){
            // High-water mark protects against loading the same snapshot twice.
            total=Math.max(total,(int)Math.min(TOTAL_TICKS,runBase+Math.round(f.auroraTime/Flight.STEP)));
            if(total>=TOTAL_TICKS)newBits|=64;
        }
        newBits&=~earned;earned|=newBits;
        return newBits;
    }
    void restore(Flight f){
        lit=f.aurora();lastStage=lit?stage(f.currentDouble):0;
        phase=lit?lastStage-1+Daylight.ease(since(lastStage,f.currentDouble)/1.6):0;
    }
    void checkpoint(Checkpoint c,Flight f)throws IOException{
        if(c.value(MAGIC)!=MAGIC)throw new IOException();
        runBase=c.value(runBase);startSlides=c.value(startSlides);
        if(runBase<0||runBase>TOTAL_TICKS||startSlides<0||startSlides>f.activeSlides)throw new IOException();
        if(c.in!=null)restore(f);
    }
}

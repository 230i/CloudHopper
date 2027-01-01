package studio.cloudhopper.game;

import static java.lang.Math.*;

/** Stable save slots: the original six seals stay at indices 0..5. */
final class Special {
    static final int PAGE=6;
    static final int[] GOALS={3,1,1,1,2,1, 40,3,3,2,2,1, 8,2,1500,4,22,4};
    static final int COUNT=GOALS.length;
    final int[] best=new int[COUNT];
    private final int[] run=new int[COUNT];
    int mask,earned;
    private int island,stars,letters,boosts,clouds,clean,gates,mailHere,slidesHere,hotLandings;
    private boolean jet,letter,cloud;
    void restore(int i,int value){
        best[i]=min(GOALS[i],max(0,value));
        if(best[i]==GOALS[i])mask|=1<<i;else mask&=~(1<<i);
    }
    void begin(){
        earned=0;
        java.util.Arrays.fill(run,0);
        island=stars=letters=boosts=clouds=clean=gates=mailHere=slidesHere=hotLandings=0;
        jet=letter=cloud=false;
    }
    // Sample once per physics step so a short streak cannot disappear
    // between display frames. Like Daily, count shore pickups on the new island.
    void observe(Flight f){
        if(!f.classic()||f.time<=0)return;
        int section=f.gates+(f.crossing?1:0);
        if(section!=island){
            island=section;mailHere=slidesHere=0;jet=letter=cloud=false;
        }
        if(f.doubled()){
            run[6]+=f.stars-stars;
            run[7]+=f.letters-letters;
            run[8]+=f.boosts-boosts;
            run[9]+=f.clouds-clouds;
        }
        mailHere+=f.letters-letters;
        slidesHere+=f.clean-clean;
        jet|=f.boosts>boosts;letter|=f.letters>letters;cloud|=!f.crossing&&f.clouds>clouds;
        run[10]=max(run[10],mailHere);
        if(jet&&letter&&cloud)run[11]=1;
        run[12]=max(run[12],slidesHere);
        if(f.gates>gates){
            hotLandings=f.doubled()?hotLandings+1:0;
            run[13]=max(run[13],hotLandings);
        }
        if(f.bumps==0)run[14]=max(run[14],f.meters());
        stars=f.stars;letters=f.letters;boosts=f.boosts;clouds=f.clouds;clean=f.clean;gates=f.gates;
    }
    boolean update(Flight f){
        if(!f.classic()||f.time<=0)return false;
        run[0]=f.boosts;run[1]=f.cleanCoast?1:0;run[2]=f.boostLinks;
        run[3]=f.soloCloud?1:0;run[4]=f.links;run[5]=f.hotCoast?1:0;
        run[15]=f.island();run[16]=(int)(f.longest+1e-6);run[17]=f.entries;
        boolean dirty=false;
        for(int i=0;i<COUNT;i++){
            if(f.activeSlides==0||!f.steered||((i==0||i==14)&&f.clean==0))continue;
            if(run[i]>best[i]&&best[i]<GOALS[i]){
                restore(i,run[i]);dirty=true;earned|=mask&(1<<i);
            }
        }
        return dirty;
    }
    int total(){return Integer.bitCount(mask);}

    // Fixed field order for the versioned, app-private pause checkpoint.
    void checkpoint(Checkpoint c) throws java.io.IOException {
        c.array(best);
        c.array(run);
        mask=c.value(mask);
        earned=c.value(earned);
        island=c.value(island);
        stars=c.value(stars);
        letters=c.value(letters);
        boosts=c.value(boosts);
        clouds=c.value(clouds);
        clean=c.value(clean);
        gates=c.value(gates);
        mailHere=c.value(mailHere);
        slidesHere=c.value(slidesHere);
        hotLandings=c.value(hotLandings);
        jet=c.value(jet);
        letter=c.value(letter);
        cloud=c.value(cloud);
    }
}

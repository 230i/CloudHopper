package studio.cloudhopper.game;

/** Classic only. A card records a personal best, never the sum of partial attempts. */
final class Journal {
    static final int METRES=0,STARS=1,SLIDES=2,MAIL=3,CHAIN=4,ISLAND=5,CLOUD=6,SECONDS=7,STREAKS=8;
    static final int[][] ROUTES={
        {STARS,15,SLIDES,3,METRES,1100},
        {MAIL,2,CHAIN,3,ISLAND,2},
        {SECONDS,5,STARS,35,SLIDES,9},
        {CLOUD,1,CHAIN,5,ISLAND,3},
        {STREAKS,2,MAIL,8,SECONDS,10},
        {METRES,6500,CLOUD,2,STARS,95},
        {ISLAND,5,CHAIN,8,SECONDS,15},
        {CLOUD,3,SLIDES,35,STREAKS,4},
        {METRES,12000,SECONDS,18,MAIL,16},
        {ISLAND,7,CLOUD,4,SECONDS,21},
        {SLIDES,36,MAIL,17,STARS,140},
        {CLOUD,5,CHAIN,9,METRES,12500},
        {STREAKS,5,STARS,155,SECONDS,22},
        {SLIDES,40,METRES,13200,MAIL,18},
        {CHAIN,10,CLOUD,6,SECONDS,23},
        {STARS,170,SLIDES,43,METRES,13800},
        {MAIL,19,STREAKS,6,CLOUD,6},
        {SECONDS,25,CHAIN,11,STARS,185},
        {ISLAND,7,SLIDES,46,MAIL,20},
        {METRES,15000,CLOUD,7,SECONDS,28}
    };
    static final int COUNT=ROUTES.length;
    int rank;
    final int[] best=new int[3];
    int startRank,earned;
    boolean advanced;
    int baselineStars,baselineClean,baselineClouds,baselineEntries,baselineMail,baselineMeters;
    int changeRank,completed;
    void anchor(Flight f){
        baselineStars=f.coinCredit();baselineClean=f.activeSlides;baselineClouds=f.clouds;
        baselineEntries=f.entries;baselineMail=f.letters;baselineMeters=f.meters();
    }
    void load(int saved,int a,int b,int c){
        rank=Math.min(COUNT,Math.max(0,saved));
        best[0]=a;best[1]=b;best[2]=c;
        for(int i=0;i<3;i++)best[i]=Math.max(0,Math.min(best[i],goal(i)));
    }
    int type(int i){return ROUTES[Math.min(COUNT-1,rank)][2*i];}
    int goal(int i){return ROUTES[Math.min(COUNT-1,rank)][2*i+1];}
    int value(Flight f,int i){
        switch(type(i)){
            case METRES:return f.qualified()?f.meters()-baselineMeters:0;
            case STARS:return Math.max(0,f.coinCredit()-baselineStars);
            case SLIDES:return Math.max(0,f.activeSlides-baselineClean);
            case MAIL:return f.letters-baselineMail;
            case CHAIN:return advanced?f.chain:f.maxChain;
            case ISLAND:return f.island();
            case CLOUD:return f.clouds-baselineClouds;
            case SECONDS:return (int)((advanced?f.currentDouble:f.longest)+1e-6);
            default:return f.entries-baselineEntries;
        }
    }
    static int factor(int r){return 100+10*r;}
    void begin(Flight f){
        advanced=false;startRank=rank;earned=completed=0;
        baselineStars=baselineClean=baselineClouds=baselineEntries=baselineMail=baselineMeters=0;
        f.factor=f.classic()?factor(rank):100;
    }
    boolean update(Flight f){
        completed=0;if(!f.classic()||rank==COUNT||f.time<=0)return false;
        changeRank=rank;
        boolean dirty=false,complete=true;
        for(int i=0;i<3;i++){
            int next=Math.min(goal(i),value(f,i));
            if(best[i]<next){best[i]=next;dirty=true;if(next==goal(i)){earned|=1<<i;completed|=1<<i;}}
            if(best[i]<goal(i))complete=false;
        }
        if(complete){
            advanced=true;anchor(f);earned=0;
            if(++rank<COUNT)java.util.Arrays.fill(best,0);
            return true;
        }
        return dirty;
    }

    // Fixed field order for the versioned, app-private pause checkpoint.
    void checkpoint(Checkpoint c) throws java.io.IOException {
        rank=c.value(rank);
        c.array(best);
        startRank=c.value(startRank);
        earned=c.value(earned);
        advanced=c.value(advanced);
        baselineStars=c.value(baselineStars);
        baselineClean=c.value(baselineClean);
        baselineClouds=c.value(baselineClouds);
        baselineEntries=c.value(baselineEntries);
        baselineMail=c.value(baselineMail);
        baselineMeters=c.value(baselineMeters);
        changeRank=c.value(changeRank);
        completed=c.value(completed);
    }
}

package studio.cloudhopper.game;

/** Classic only. A card records a personal best, never the sum of partial attempts. */
final class Journal {
    static final int METRES=0,STARS=1,SLIDES=2,MAIL=3,CHAIN=4,ISLAND=5,CLOUD=6,SECONDS=7,STREAKS=8;
    static final int[][] ROUTES={
        {STARS,8,SLIDES,2,METRES,500},
        {MAIL,2,CHAIN,3,ISLAND,2},
        {SECONDS,5,STARS,35,SLIDES,9},
        {CLOUD,1,CHAIN,5,ISLAND,3},
        {STREAKS,2,MAIL,8,SECONDS,10},
        {METRES,6500,CLOUD,2,STARS,95},
        {ISLAND,5,CHAIN,8,SECONDS,15},
        {CLOUD,3,SLIDES,35,STREAKS,4},
        {METRES,12000,SECONDS,24,MAIL,16},
        {ISLAND,7,CLOUD,5,SECONDS,34}
    };
    static final int COUNT=ROUTES.length;
    int rank;
    final int[] best=new int[3];
    int startRank,earned;
    boolean advanced;
    void load(int saved,int a,int b,int c){
        rank=Math.min(COUNT,Math.max(0,saved));
        best[0]=a;best[1]=b;best[2]=c;
        for(int i=0;i<3;i++)best[i]=Math.max(0,Math.min(best[i],goal(i)));
    }
    int type(int i){return ROUTES[Math.min(COUNT-1,rank)][2*i];}
    int goal(int i){return ROUTES[Math.min(COUNT-1,rank)][2*i+1];}
    int value(Flight f,int i){
        switch(type(i)){
            case METRES:return f.meters();
            case STARS:return f.stars;
            case SLIDES:return f.clean;
            case MAIL:return f.letters;
            case CHAIN:return f.maxChain;
            case ISLAND:return f.island();
            case CLOUD:return f.clouds;
            case SECONDS:return (int)(f.longest+1e-6);
            default:return f.entries;
        }
    }
    static int factor(int r){return 100+10*r;}
    void begin(Flight f){
        advanced=false;startRank=rank;earned=0;
        f.factor=f.classic()?factor(rank):100;
    }
    boolean update(Flight f){
        if(!f.classic()||advanced||rank==COUNT||f.time<=0)return false;
        boolean dirty=false,complete=true;
        for(int i=0;i<3;i++){
            int next=Math.min(goal(i),value(f,i));
            if(best[i]<next){best[i]=next;dirty=true;if(next==goal(i))earned|=1<<i;}
            if(best[i]<goal(i))complete=false;
        }
        if(complete){
            advanced=true;
            if(++rank<COUNT)java.util.Arrays.fill(best,0);
            return true;
        }
        return dirty;
    }
}

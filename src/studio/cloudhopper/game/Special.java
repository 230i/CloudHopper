package studio.cloudhopper.game;

/** Six permanent seals earned on classic flights. Existing keys need no migration. */
final class Special {
    static final int COUNT=6;
    static final int[] GOALS={3,1,1,1,2,1};
    final int[] best=new int[COUNT];
    int mask,earned;
    void restore(int i,int value){
        best[i]=Math.min(GOALS[i],Math.max(0,value));
        if(best[i]==GOALS[i])mask|=1<<i;else mask&=~(1<<i);
    }
    void begin(){earned=0;}
    boolean update(Flight f){
        if(!f.classic()||f.time<=0)return false;
        boolean dirty=false;
        for(int i=0;i<COUNT;i++){
            int value=i==0?f.boosts:i==1?(f.cleanCoast?1:0):i==2?f.boostLinks:
                i==3?(f.soloCloud?1:0):i==4?f.links:(f.hotCoast?1:0);
            if(value>best[i]&&best[i]<GOALS[i]){
                restore(i,value);dirty=true;earned|=mask&(1<<i);
            }
        }
        return dirty;
    }
    int total(){return Integer.bitCount(mask);}
}

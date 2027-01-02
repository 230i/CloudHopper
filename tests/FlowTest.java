package studio.cloudhopper.game;
import static studio.cloudhopper.game.FlightTest.check;
import java.util.HashSet;
public final class FlowTest {
 public static void main(String[] args){
    int sea=0,cloud=0,next=0,legs=0;
    HashSet<String> files=new HashSet<>();
    for(int i=0;i<Calls.PETS;i++){
        for(int k=0;k<5;k++)files.add(Calls.FILES[Calls.index(i,k)]);
        for(int k=0;k<7;k++)files.add(Calls.FILES[Calls.alternate(i,k)]);
        files.add(Calls.FILES[Calls.soar(i)]);check(Calls.duration(Calls.soar(i))>.67,"soar length");
    }
    check(files.size()==Calls.PETS*13,"phrase count");
    for(int i=0;i<96;i++){
        Pilot p=new Pilot(i%2);p.reset(i);
        Flight f=p.runner;f.reset(i,false);Journal journal=new Journal();journal.begin(f);
        int base=-1;boolean paid=false;
        for(int t=0;t<360000&&!f.over;t++){
            int c=f.clouds,j=f.jumps;double y=f.y;
            p.step();journal.update(f);
            if(j!=f.jumps)paid=false;
            if(f.y<=Flight.CLOUD_LINE&&y>Flight.CLOUD_LINE&&!paid&&f.vy<0){
                check(c+1==f.clouds,"missed entry");cloud++;if(f.crossing)sea++;paid=true;
            }else check(c==f.clouds,"unearned award");
            check(f.eligibleArcs>=f.clouds,"displayed cloud ratio");
            if(journal.rank>0&&base<0)base=f.letters;
            if(journal.rank==1&&f.letters-base>=2)check(journal.best[0]==2,"next card stuck");
            if(f.held&&!f.onGround)for(int k=0;k<4;k++)check(Calls.interrupted(f,k,true),"dive");
        }
        if(base>=0&&f.letters-base>=2)next++;
        legs+=f.eligibleArcs;
        check(f.over,"missing sunset");
        f.reset(i,false);check(f.clouds==0&&f.eligibleArcs==0,"reset");
        for(int k=0;k<f.terrain.count;k++)check(f.terrain.taken[k]==-1,"reused pickup");
    }
    check(sea>0&&next>0,"coverage");
    System.out.printf("PASS 96 complete runs: %d clouds, %d at sea, %d eligible flights, %d next cards, 156 phrases%n",cloud,sea,legs,next);
 }
}

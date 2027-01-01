package studio.cloudhopper.game;
public class Marks{
 public static void main(String[]args){
 for(int i=0;i<2;i++){
   Flight f=new Flight(); f.reset(i==0?735:165,false);int[] keys=i==0?ComboTest.events:ComboTest.bonusKeys;boolean down=false;int idx=0;
   for(int j=1;j<=(i==0?7300:2170);j++){
    int a=f.jumps,c=f.clean,b=f.clouds;boolean old=f.onGround,at=f.crossing;
    if(idx<keys.length&&j-1==keys[idx]){idx++;down=!down;}
    f.step(down);
    if(at!=f.crossing||f.jumps!=a||b!=f.clouds||c!=f.clean||!old&&f.onGround)
    System.out.printf("%d %d jump%d %s clouds%d wake%b clean%d chain%d score%d boost%d/%d%n",i,j,f.jumps,f.onGround?"touch":"air",f.clouds,f.celebrate,f.clean,f.chain,f.score(),f.boosts,f.boostLinks);
   }
 }
 }
}

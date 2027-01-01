package studio.cloudhopper.game;
public class Pack {
 public static void main(String[] args){
 for(int j=0;j<5;j++){
    double m=0,clean=0,bumps=0,h=0;int frames=0,n=50,jp=0;
    for(int k=0;k<n;k++){
        Flight f=new Flight();f.reset(k,true);
        for(int i=0;i<7200;i++){
            boolean pressed=j==0?true:j==1?false:j==2?(i%312)<142:j==3?f.onGround&&f.terrain.slope(f.x+f.vx*.034)>0:(i%200<111);
            f.step(pressed);
            if(!f.onGround)frames++;
        }
        m+=f.travel/10;clean+=f.clean;bumps+=f.bumps;h+=f.high;jp+=f.jumps;
    }
    System.out.printf("50 courses %d %.2fm, clean %.2f, bumps %.2f, jumps %.2f, air %.1f%%, max clearance %.2f%n",j,m/n,clean/n,bumps/n,jp*1./n,frames/72./n,h/n);
 }
 }
}

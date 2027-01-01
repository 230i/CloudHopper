package studio.cloudhopper.game;
public final class PilotTest {
    public static void main(String[] args){
        for(int j=0;j<3;j++){
            int n=0,teams=0;
            double seconds=0,air=0;
            for(int i=0;i<25;i++){
                Pilot p=new Pilot(j%2);p.reset(20261228+i);
                Flight f=p.runner;
                Lens lens=new Lens();lens.reset();
                int frames=0;
                while(!f.over&&f.time<250){
                    if(j<2)p.step();else f.step(f.onGround&&f.terrain.slope(f.x+f.vx*.034)>0);
                    if(!f.onGround)frames++;
                    lens.step(f);
                    double screen=lens.origin+f.y*lens.scale;
                    FlightTest.check(screen>=Lens.TOP-.001 && screen<=473,"Out-of-frame position");
                }
                FlightTest.check(f.over&&f.meters()>=4800&&Flight.FINISH==4800,"Did not finish");
                seconds+=f.time;air+=frames*Flight.STEP/f.time;
                n+=f.clean;teams+=f.streaks;
                if(i==0)System.out.printf("pilot %d  today %.2fs / %d jumps / %d clean / %d post / %d stamps%n",j,f.time,f.jumps,f.clean,f.letters,f.stars);
            }
            System.out.printf("Average %.2fs, clean %.1f, winds %.1f, air %.1f%%%n",seconds/25,n/25.,teams/25.,air*4);
        }
    }
}

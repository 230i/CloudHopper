package studio.cloudhopper.game;

public final class NightfallTest {
    static void check(boolean yes){if(!yes)throw new AssertionError();}
    public static void main(String[] args){
        Nightfall n=new Nightfall();
        for(int fps:new int[]{24,30,60,90,120,144}){
          for(int gap:new int[]{0,12,128,395,610})for(boolean upgrade:new boolean[]{true,false}){
            n.reset();n.place(gap/540f,upgrade);
            float prev=0,sky=0,buttons=0;
            for(int frame=0;frame<fps*4;frame++){
                double before=n.age;
                n.tick(500,false);
                check(n.age==before);
                n.tick(1./fps,true);
                float here=n.y(0,gap);
                check(here>=prev && here<=gap && n.sky()>=sky && n.actions()>=buttons);
                if(n.age>=n.land)check(here==gap);
                else if(n.age<Nightfall.SHOW+n.delay())check(n.card()==0);
                if(gap>=395&&!upgrade&&n.age>.39&&n.age<n.land)check(n.card()>0);
                if(!n.ready())check(n.hit(-53,151)==0);
                if(n.actions()>0)check(n.card()==1);
                check(n.foldedWing()>=1.7 && n.foldedWing()<=6.3 && n.volume()>.10 && n.volume()<.33);
                prev=here;sky=n.sky();buttons=n.actions();
            }
            check(n.ready()&&n.hit(-164,151)==2&&n.hit(0,151)==4&&n.hit(133,151)==3&&n.hit(40,79)==1&&n.hit(-211,71)==0);
          }
        }
        float peak=0;
        for(double s=0;s<78;s+=.01){
            float d=Daylight.night(s)-Daylight.night(s+2.14/60);
            check(d>=0);
            peak=Math.max(peak,d);
        }
        check(peak<.0021&&Daylight.night(0)==1&&Daylight.stars(0)==1&&Daylight.night(26)==0);
        System.out.println("PASS nightfall at 24/30/60/90/120/144 fps. 60Hz peak night weight step at rate 2.14 = "+peak);
    }
}

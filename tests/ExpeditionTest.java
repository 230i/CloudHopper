package studio.cloudhopper.game;

import static studio.cloudhopper.game.FlightTest.check;
import java.io.*;

/** Time boundaries, events, persistence and replay isolation. */
public final class ExpeditionTest {
    static Flight flight(){
        Flight f=new Flight();f.reset(846,false);
        f.activeSlides=f.clean=1;f.steered=true;f.chain=4;
        return f;
    }
    static int tick(Expedition e,Flight f){
        return e.step(f,f.activeSlides,f.clouds,f.gates);
    }
    static void boundaries(){
        Flight f=flight(); Expedition e=new Expedition();e.begin();
        int prev=0,prior=-1,changes=0;
        for(int i=0;i<=240*133;i++){
            f.currentDouble=f.time=i*Flight.STEP;
            f.auroraTime=Math.max(0,f.time-30);
            int fresh=tick(e,f);
            check(f.multiplier()==(i<7200?2:3),"scoring boundary");
            check(fresh==(i==7200?1:i==9600?16:i==10800?32:0),"timed unlock");
            int stage=Expedition.stage(f.currentDouble);
            if(stage!=prev){
                check(stage==prev+1&&i==7200+7200*prev,"phase at exact tick");
                check(i==Expedition.threshold(stage)*240,"journal must match simulation");
                check(i-prior>=7200,"palette changes too quickly");
                prior=i;prev=stage;changes++;
            }
            check(!e.lit||e.lastStage==stage,"backend matches HUD");
            check(e.phase>=0&&e.phase<=stage,"invalid palette");
        }
        check(changes==4&&e.total==103*240,"four scenes and a stable final scene");
        f.chain=0;f.currentDouble=0;tick(e,f);
        check(!e.lit&&e.total==103*240,"loss during Aurora");
        e.begin();f=flight();f.currentDouble=30;check(tick(e,f)==0,"first light repeats");
        f.auroraTime=197;f.currentDouble=227;check(tick(e,f)==64,"300 s");
        check(tick(e,f)==0&&e.total==72000,"capped progress");
    }
    static void events()throws Exception{
        Expedition e=new Expedition();e.begin();Flight f=flight();
        f.currentDouble=30;check(tick(e,f)==1,"first light");
        ++f.activeSlides;check(e.step(f,1,0,0)==0,"one slide");
        f.chain=0;f.currentDouble=0;tick(e,f);f.chain=3;f.currentDouble=30;tick(e,f);
        ++f.activeSlides;check(e.step(f,2,0,0)==0,"interrupted slides");
        ++f.gates;f.shoreBump=true;check(e.step(f,3,0,0)==0,"crash rewarded");
        f.auroraTime=5;f.currentDouble=35;tick(e,f);
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        e.checkpoint(new Checkpoint(null,new DataOutputStream(bytes)),f);
        for(int i=0;i<2;i++){
            Expedition loaded=new Expedition();loaded.load(e.earned,e.total);loaded.begin();
            loaded.checkpoint(new Checkpoint(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())),null),f);
            tick(loaded,f);
            check(loaded.lit&&loaded.startSlides==2&&loaded.total==1200,"restore double credited time");
            e=loaded;
        }
        f.shoreBump=false;f.activeSlides++;f.clouds++;f.gates++;
        check(e.step(f,3,0,1)==14,"slide, touch and safe landing");
        check(tick(e,f)==0,"event repeated");
        f.auroraTime=10;f.currentDouble=40;check(tick(e,f)==16&&e.lastStage==1,"40s reward changes scene");
        f.auroraTime=15;f.currentDouble=45;check(tick(e,f)==32&&e.lastStage==1,"45s crown");
        e.begin();f=flight();f.currentDouble=315;f.auroraTime=285;
        check(tick(e,f)==64&&e.earned==127,"all seven achievements");
        f=flight();e=new Expedition();e.begin();f.steered=false;f.currentDouble=400;f.auroraTime=370;
        check(tick(e,f)==0&&e.total==0,"idle progress");
    }
    static void missions(){
        Flight f=new Flight();f.reset(395,false);Journal j=new Journal();j.begin(f);
        f.time=30;f.travel=11000;f.steered=true;j.update(f);
        check(j.best[2]==0,"tap alone");
        f.activeSlides=1;j.update(f);check(j.best[2]==1100,"qualified distance");
        int top=0;
        for(int[] row:Journal.ROUTES)for(int i=0;i<row.length;i+=2)
            if(row[i]==Journal.CLOUD)top=Math.max(top,row[i+1]);
        check(top==7,"final cloud goal");
    }
    public static void main(String[] args)throws Exception{
        boundaries();events();missions();
        System.out.println("PASS exact 30/60/90/120 s and x3, independent rewards, interruption, restore, seven achievements, missions");
    }
}

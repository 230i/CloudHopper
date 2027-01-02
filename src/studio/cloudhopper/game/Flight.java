package studio.cloudhopper.game;

import java.util.Random;
import static java.lang.Math.*;

/** Y is positive down. The point x,y is the runner's contact point.
 * Input, the two rival pilots and the live guide all use the same motion law. */
public final class Flight {
    public static final double STEP=1.0/240.0;
    static final double G=520, DIVE=2990, START=31, LIMIT=1320;
    static final int LIFT=1, SMOOTH=2, BUMP=3, TOUCH=4, STAR=5, LETTER=6, WIND=7, DOUBLE=8, DEPART=9, ARRIVE=10, CLOUD=11, CHIRP=12, ANSWER=13, GUST=14, CONTACT=15, AURORA=17;
    static final double PULSE=.32;
    double rush,pace,spent,recovered,slideAt,valley,crest;
    static final double CONFIRM=.100;
    boolean lifting,pending,boostedSlide,cleanCoast,hotCoast,soloCloud;
    int boosts,links,boostLinks;
    // Contact coordinates point down. A high arc enters the bank on its way up.
    static final int CLOUD_LINE=-500, CLOUD_POINTS=30;
    // Already airborne saves keep their cloud bank and steering until rest.
    boolean priorFlight,previousSea;
    boolean coastalControl(){return !priorFlight&&terrain.ordinaryCoast();}
    int cloudLine(){return coastalControl()?CLOUD_LINE:-520;}
    boolean qualified(){return steered&&activeSlides>0;}
    int clouds,cloudAward,cloudRuns,landedArcs,cloudArcs;
    static final double MIN_ARC=.30;
    int chirps,voiceKind,answers;
    // Event-local rollback state for declined or unavailable animal voices.
    double priorAnswer,priorChirp,priorUp;
    int priorJump;
    double lastAnswer,callAt,replyAt;
    double lastChirp,launchUp,voicedUp;
    int incomingChain;
    double impactLoss;
    int voicedJump;
    boolean primed,cleanRelease,steered,pressed;
    double trimInput;
    // Additional state in the 640 snapshot trailer, not the legacy payload.
    double diveAge,releaseAt;
    int activeSlides,breakKind,rollTicks;
    boolean shoreBump;
    boolean activeExit,linkedShore;
    static final int SKIM=1,IMPACT=2,CREST=3,STALL=4;
    void motionState(Checkpoint c)throws java.io.IOException{
        diveAge=c.value(diveAge);releaseAt=c.value(releaseAt);
        activeSlides=c.value(activeSlides);breakKind=c.value(breakKind);
        activeExit=c.value(activeExit);linkedShore=c.value(linkedShore);
        rollTicks=c.value(rollTicks);
    }
    // Drive a brief call from the release that produced a strong climb.
    // Fired once, early, and only while the player is still gliding.
    private void vocalize(){
        if(!primed||air<callAt)return;
        // Wait for real altitude, not a steep launch that the player cuts short.
        if(launchUp>=685 && y>-166 && vy<-285)return;
        primed=false;
        if(held||vy>=-230||time-lastChirp<1.76||time-lastAnswer<1.8||terrain.h-y<14)return;
        if(launchUp>=685 && y>-166)return;
        // A comparable second launch belongs to the same gesture.
        // Leave a gap unless the new ascent is markedly stronger.
        if(jumps==voicedJump+1 && time-lastChirp<3.35 && launchUp<voicedUp+95)return;
        priorChirp=lastChirp;priorJump=voicedJump;priorUp=voicedUp;
        voicedJump=jumps;voicedUp=launchUp;
        // Select a vocalization by the movement that caused it.
        voiceKind=Calls.launch(this);
        chirps++;lastChirp=time;event(CHIRP);
    }
    boolean inCloudJump,celebrate;
    private boolean freshBank;
    static final int FINISH=4800, LONG_FINISH=9600, GATE=450;
    int finish=FINISH;
    double heldRoll;
    int guide;
    public interface Listener { void event(int type); }
    public final Ridge terrain=new Ridge();
    public double x,y,vx,vy,speed,time,air,clock,high,travel,peakSpeed,wind,lastAir;
    public int jumps,clean,chain,maxChain,gates,bumps,points,stars,letters,streaks;
    // meter points and pickup/landing points have separate ledgers. Activating
    // a multiplier never changes the value of an earlier event.
    int extra,paidMeters,entries,mailValue,landingValue;
    double doubleTime,longest,currentDouble;
    static final int DAY=78, BONUS=17;
    int crossingTick,seaSteps;
    boolean crossing;
    private double seaStart,shore,trim,seaTuck;
    boolean night;
    boolean classic(){return !race&&!free;}
    boolean doubled(){return chain>=3;}
    int island(){return gates+1;}
    double progress(){return crossing?bound((x-seaStart)/(shore-seaStart),0,1):0;}
    public boolean onGround,held,free,over,race;
    public Listener listener;
    private double flatTime, brake;
    static final double BODY=24, COIN=10.5;
    // The renderer uses these exact centres. The physical contact with
    // the slope is still x,y. Never use the camera to determine a hit.
    double cx,cy,tilt,grabX,grabY;
    void center(boolean reset){
        double gap=terrain.height(x)-y;
        double fraction=onGround?1:vy<0?0:bound(1-gap/76,0,1);
        double target=atan(terrain.d)*fraction;
        if(onGround||reset)tilt=target;
        else tilt+=(target-tilt)*(.13+.35*fraction);
        cx=x+BODY*sin(tilt);cy=y-BODY*cos(tilt);
    }
    int first;
    public Flight() {this(false);}
    Flight(boolean lazy){if(!lazy)reset(901,true);}
    int eligibleArcs;
    boolean eligible;
    private void countArc(){
        if(!eligible && (air+1e-9>=MIN_ARC||inCloudJump)){
            eligible=true;eligibleArcs++;
        }
    }
    public void reset(long seed,boolean endless){reset(seed,endless,false);}
    public void reset(long seed,boolean endless,boolean racing){
        night=false;terrain.prepare(seed,!endless&&!racing);
        shoreBump=false;diveAge=0;releaseAt=-10;activeSlides=breakKind=rollTicks=0;activeExit=linkedShore=false;
        eligibleArcs=0;eligible=false;
        clouds=cloudAward=cloudRuns=landedArcs=cloudArcs=0;
        lifting=pending=boostedSlide=cleanCoast=hotCoast=soloCloud=false;
        boosts=links=boostLinks=0;
        rush=spent=recovered=slideAt=valley=crest=0;pace=222;
        incomingChain=0;impactLoss=0;
        chirps=voiceKind=answers=0;voicedJump=-5;voicedUp=0;lastAnswer=lastChirp=-10;callAt=0;replyAt=-1;launchUp=diveBias=0;primed=cleanRelease=false;
        freshBank=true;inCloudJump=celebrate=false;
        auroraTime=0;
        crossing=false;seaSteps=crossingTick=extra=paidMeters=entries=mailValue=landingValue=0;
        doubleTime=longest=currentDouble=0;
        factor=100;first=0;finish=FINISH;heldRoll=trimInput=0;steered=pressed=false;free=endless;race=racing;held=over=false;onGround=true;
        x=START;y=terrain.height(x);speed=222;vx=speed/hypot(1,terrain.d);vy=vx*terrain.d;
        time=air=lastAir=flatTime=high=travel=peakSpeed=wind=brake=0;clock=DAY;
        jumps=clean=chain=maxChain=gates=bumps=points=stars=letters=streaks=0;
        center(true);
    }
    public int meters(){return (int)(travel*.1);}
    int factor=100;
    int scaled(int raw){return (int)min(Integer.MAX_VALUE,((long)raw*factor)/100);}
    public int score(){return scaled(meters()+points+extra);}
    private int award(int base){
        points+=base;
        int paid=base*multiplier();
        extra+=paid-base;
        return paid;
    }
    private void creditDistance(){
        int m=meters();
        extra+=(multiplier()-1)*(m-paidMeters);
        paidMeters=m;
    }
    private void loseChain(int reason){
        if(chain>0)breakKind=reason;
        lifting=pending=false;chain=0;currentDouble=0;linkedShore=false;
    }
    // Only the exit on the uphill adjoining the original hollow pays.
    private void creditSlide(){
        lifting=pending=false;clean++;
        if(activeExit)activeSlides++;
        linkedShore=false;
        // The slide that lights the third pip is settled at the incoming rate.
        landingValue=award(45+15*min(chain+1,10));
        chain++;maxChain=max(maxChain,chain);
        if(classic()){
            if(boostedSlide)boostLinks++;
            if(gates>0)links++;
        }
        if(chain==3){entries++;event(DOUBLE);}

        if(chain%2==0){wind=max(wind,3.6-(time-slideAt));streaks++;event(WIND);}
        event(SMOOTH);
    }
    private void event(int t){if(listener!=null)listener.event(t);}
    static double bound(double x,double a,double b){return max(a,min(b,x));}
    private double gravity(boolean down,double vertical,double pressure,double height){
        // Air resistance rises smoothly on a committed high-speed dive.
        double terminal=ease((vertical-1430)/415);
        if(!down){
            // Small, local updraft at cloud height. The first press always
            // overrides it. Keep the forecast on the same trajectory.
            double bank=bound((cloudLine()+24-height)/55,0,1);
            double arc=bound((720-launchUp)/120,0,1);
            return G+14*arc-48*bound(vertical/150,0,1)-435*terminal-bank*bank*(3-2*bank)
                *(30+62*bound((launchUp-710)/170,0,1)+86*ease((cloudLine()-height)/42))
                *bound((260-vertical)/235,.25,1);
        }
        // A late press after the apex should bite quickly. Let someone
        // correcting at the start of an ascent tuck in before the full dive.
        return (DIVE+pressure)*(1-terminal);
    }
    // A tap folds the wings progressively. The same impulse curve is
    // integrated by the guide and live flight. No steering towards a hill.
    private static double tuckForce(double bias,double age){
        // Ease into a corrective dive, especially when already falling.
        double load=ease(age/(.108+.040*bound(bias/535,0,1)));
        return bias-(1-load)*(1020+max(0,bias)*.45);
    }
    // In a committed dive, the nose gradually turns down. Spend a
    // little horizontal motion on descent instead of projecting the entire
    // turn into the single contact tick. Used by the guide and physics.
    private double pitchRate(double px,double u,double v,boolean down){
        if(!down||!terrain.v49||!terrain.natural()||!classic()||v<=40)return 0;
        double d=terrain.departure(gates)-px;
        if(d>=1900||d<0)return 0;
        return (.305+.185*ease((1125-d)/455)*ease((v-820)/580))*ease((1900-d)/780)*ease(d/430)*ease((v-40)/570)*ease((u-460)/335);
    }
    // A long, open glide above the lee face gradually loses lift.
    // Depend on flight duration and vertical speed, never on a landing target.
    private double glideLoss(double px,double u,double v,double span,boolean down){
        if(down||v<20||!terrain.v49||!classic()||!terrain.natural())return 0;
        double d=terrain.departure(gates)-px;
        return ease((u-410)/210)*ease((1920-d)/730)*ease(d/480)*ease((v-20)/230)*ease((span-.51)/.55);
    }
    private double diveBias;
    private static double tuck(double v){
        return 535*bound((v-165)/230,0,1)-410*bound((-v-255)/270,0,1);
    }
    // Predict the first contact from the current state, assuming a constant
    // button. No steering or position corrections are applied to the player.
    double forecast(boolean down){
        guide=0;double a=x,b=y,u=vx,v=vy;
        if(onGround)return x;
        double dt=free?STEP:STEP*4,pressure=held?diveBias:tuck(vy);
        for(int i=0;i<(free?1380:345);i++){
            double fall=glideLoss(a,u,v,air+i*dt+dt*.5,down);
            double turn=pitchRate(a,u,v,down)+.36*fall;
            double ax=-.021*u-turn*v, ay=370*fall+turn*u*ease((1780-v)/320)+gravity(down,v,tuckForce(pressure,(held?min(.2,diveAge+STEP):0)+i*dt+dt*.5),b)-.028*v;
            a+=(u+.5*ax*dt)*dt;b+=(v+.5*ay*dt)*dt;
            u+=ax*dt;v+=ay*dt;
            if(b>=terrain.height(a) && v>terrain.d*u){
                double back=bound((b-terrain.h)/max(.04,v/u-terrain.d),0,u*dt);
                if(free){
                    // The guide uses the same contact bisection as land().
                    double lo=0,hi=dt;
                    for(int n=0;n<8;n++){
                        double mid=(lo+hi)*.5;
                        if(b-mid*(v-.5*ay*mid)<terrain.height(a-mid*(u-.5*ax*mid)))hi=mid;
                        else lo=mid;
                    }
                    double hit=a-lo*(u-.5*ax*lo),d=terrain.slope(hit),hu=u-ax*lo,hv=v-ay*lo;
                    double align=(hu+hv*d)/hypot(1,d)/hypot(hu,hv);
                    guide=canLink(air+(i+1)*dt,d,hv,align,(hv-hu*d)/hypot(1,d))?2:
                        (align<.49||d<-.15&&(hv-hu*d)/hypot(1,d)>316?0:1);
                    return hit;
                }
                double slope=terrain.slope(a-back),speedAt=hypot(u,v);
                double approach=(u+v*slope)/hypot(1,slope)/speedAt;
                guide=canLink(air+(i+1)*dt-back/u,slope,v,approach,(v-u*slope)/hypot(1,slope))?2:
                        (approach<.49||slope<-.15&&(v-u*slope)/hypot(1,slope)>316?0:1);
                return a-back;
            }
        }
        return a;
    }
    // All velocities are in world space. Wind only supports the sea gap.
    // Neither the next downhill nor a landing coordinate enters the model.
    private static double ease(double t){t=bound(t,0,1);return t*t*(3-2*t);}
    // A dive can skim the beacon and still be heading straight into the
    // rounded edge of the island. Resolve that contact with the land solver
    // before starting the crossing, so it cannot occur silently in mid-air.
    private boolean leaving(){
        if(!classic()||crossing)return false;
        double lip=terrain.departure(gates);
        if(x<lip)return false;
        if(!terrain.ordinaryCoast()||onGround||vy<=0||x-lip>=terrain.outlet())return true;
        double room=terrain.height(x)-y;
        double closing=vy-vx*terrain.d;
        return closing<=0 || room>closing*.115;
    }
    private void embark(){
        if(onGround){eligible=false;inCloudJump=false;jumps++;}
        crossing=true;replyAt=-1;primed=false;crossingTick=0;
        if(pending)lifting=pending=false;
        diveAge=0;
        rush=flatTime=brake=air=0;
        trimInput=seaTuck=0;seaStart=x;shore=terrain.coast(gates);
        double gap=terrain.height(x)-y;
        // Energy per unit mass relative to the water, including height at release.
        double head=(vx*vx+vy*vy)/(2*G)+max(0,175-y);
        // Diving down through the beacon loses energy to the updraft.
        // Counting it all as lift made a steep dive out-glide a clean takeoff.
        if(terrain.ordinaryCoast()&&vy>0)head-=.83*vy*vy/(2*G);
        trim=126+295*ease((head-150)/1540);
        // The rising breeze catches dives over the lip. Losing downward
        // energy costs speed. It does not send the pilot to any given spot.
        if(!terrain.natural()&&vy>0){
            double incidence=vy/max(1,speed);
            vx*=1-.20*incidence*incidence*ease((240-gap)/220);
            vy*=1-.86*ease((395-gap)/330);
        }
        onGround=false;celebrate=false;held=false;diveBias=0;
        event(DEPART);
    }
    private void cloudEdge(double oy,double gap){
            countArc();
            if(!inCloudJump && oy>cloudLine() && y<=cloudLine() && vy<0){
                inCloudJump=true;
                if(!doubled())soloCloud=true;
                countArc();clouds++;cloudAward=award(CLOUD_POINTS);
                // Only the first clean entry in a bank can get a reply.
                celebrate=freshBank && !held && vy < -85;
                if(freshBank)cloudRuns++;
                freshBank=false;
                event(CLOUD);
                if(celebrate && time-lastAnswer>5.0){
                    // Do not answer on a skim that is already about to turn.
                    if(-vy>96)replyAt=time+bound(.093+.00013*vy,.048,.082);
                }
            }
            if(replyAt>0 && time>=replyAt){
                replyAt=-1;
                if(!held && vy<0 && y<=cloudLine() && gap>0){
                    answers++;priorAnswer=lastAnswer;lastAnswer=time;voiceKind=Calls.CLOUD;event(ANSWER);
                }
            }
    }
    // A crossing responds to the same uninterrupted touch stream as the hills.
    private final class SeaMotion {
        double x,y,vx,vy,air,trimInput,seaTuck,diveBias,ax,ay;
        boolean held;
        void begin(double px,double py,double u,double v,double elapsed,double pressure,double tuck,double bias,boolean input){
            x=px;y=py;vx=u;vy=v;air=elapsed;trimInput=pressure;seaTuck=tuck;diveBias=bias;held=input;
        }
        // Let taps start a roll while a held tuck commits to the landing.
        // Both coasts use the same response under load and on release.
        private double pressureRamp(){
            double ramp=previousSea?1.37*ease((seaTuck-.032)/.136):2.0*ease((seaTuck-.025)/.115);
            return 1+ease((vx-680)/115)*(-.69+ramp)*(1-ease((seaTuck-.32)/.23));
        }
        private double flareLimit(boolean offshore){
            if(previousSea||!coastalControl())return 1-ease((vy-(offshore?685:625))/250);
            return 1-ease((vy-745)/290);
        }
        private double openLift(){
            if(!coastalControl())return terrain.ordinaryCoast()?.85:1;
            double lift=previousSea?.58*(1-ease((seaTuck-.24)/.16)):1.00*(1-ease((seaTuck-.22)/.16));
            return .85+lift*ease((vx-680)/115);
        }
        void integrate(boolean down,double dt){
            air+=dt;
            if(down&&!held)diveBias=tuck(vy);
            if(!down)diveBias=0;
            held=down;double ux=vx,uy=vy;
            ax=-.021*vx;ay=gravity(down,vy,diveBias,y)-.028*vy;
            if(x<shore){
                double remain=shore-x;
                double eta=remain/max(450,vx);
                // Pressure falls continuously near the far coast. Fast entries
                // retain their head start. A weak launch can still clear the sea.
                double breeze=ease(eta/.97);
                double current=.096*(765-vx)+1.6*max(0,589-vx);
                if(terrain.ordinaryCoast()){
                    // Apply drag gradually over open water without zeroing the
                    // inherited speed or steering toward a fixed landing spot.
                    double excess=max(0,vx-813);
                    current+=.08*max(0,850-vx);
                    current-=.0032*excess*excess;
                }
                double load=down?1:0;
                seaTuck=bound(seaTuck+dt*(down?1:-1.7),0,2.2);
                // Roll input still changes the approach. Avoid cumulative
                // braking over the whole strait when holding for a trick.
                boolean trimHold=terrain.flowing();
                double relief=trimHold?ease((seaTuck-.064)/.19)*ease(eta/.37):0;
                // Ease into the dive during a roll. Near the water line
                // the player retains full control of the landing angle.
                double roll=trimHold?1-.86*ease((1.9-eta)/.88)*ease((eta-.306)/.38)
                                    *(1-ease((seaTuck-.20)/.23)):1;
                if(terrain.natural()){
                    // Allow a roll to start with little pitch change, then
                    // progressively commit the dive as the hold continues.
                    double commit=ease((seaTuck-.335)/.094);
                    roll*=.063+.937*max(commit,ease((.338-eta)/.201));
                    relief*=1-.148*commit*ease((1.18-eta)/.56);
                }
                // Short presses only start the turn. Carry the same tuck
                // curve onto the first landward arc, including a late tap.
                if(coastalControl()) roll=roll*(1-ease((.217-eta)/.12)*(1-pressureRamp()))+.19*ease((.57-eta)/.10)*ease((eta-.18)/.11)*(1-ease((seaTuck-.12)/.11));
                load*=roll*(1-.984*relief);
                double folded=ease((seaTuck-.32)/1.32)*(1-.976*relief);
                // Unfold gradually after an early tap. Carry its reduced lift
                // into the approach even when the up-current has erased vy.
                trimInput=bound(trimInput+dt*(down?(trimHold?.985:4.8)*load:-.30*trimInput),0,1);
                ax+=breeze*(current+20-(104+206*ease((vx-490)/295))*load-154*folded*ease((vx-411)/238));
                double support=max(0,G+2.88*(y+trim-67*trimInput*(1-folded))+2.92*vy);
                double extra=down?(DIVE+diveBias-G)*roll*(1-.976*relief):0;
                if(terrain.natural()&&down)extra+=(terrain.ordinaryCoast()?.72:1)*2230*ease((seaTuck-.388)/.070)*ease((.635-eta)/.26)*(1-ease((seaTuck-.51)/.154));
                if(terrain.natural()){
                    double reach=ease((1.3-eta)/.6)*ease(eta/.30);
                    extra-=243*reach*(1-ease((seaTuck-.405)/.088));

                }
                // Unfolding the wings with time left before land checks the
                // descent. A held dive still follows through to the hollow.
                if(terrain.natural()&&!down)
                    extra-=openLift()*5250*ease((seaTuck-.011)/.077)*ease((vy-123)/160)*flareLimit(true);
                if(air<.20&&vy>0&&terrain.natural()){
                    // Spread lip recovery over the first part of the glide.
                    // A late, steep entry still spends horizontal momentum.
                    double strength=ease(1-air/.20)*ease((y+385)/320);
                    extra-=min(4500,vy*15)*strength/(1-.819*breeze);
                    ax-=vx*1.8*strength*vy*vy/(vx*vx+vy*vy);
                }
                double catchWind=ease((.39-air)/.39)*ease((y+435)/350);
                ay=G-.028*vy-breeze*support+extra*(1-.819*breeze)-876*catchWind;
                // Low-level marine lift supports the approach. Fade this force
                // with time-to-coast. Near the lip the button has full authority.
                double h=bound(eta,.035,.83);
                double future=y+vy*h+.5*G*h*h;
                double buffer=32+57*ease((eta-.12)/.65);
                if(terrain.natural()&&down){
                    double tuckLoad=ease((seaTuck-.419)/.068)*(1-ease((seaTuck-.535)/.148));
                    ay+=(terrain.ordinaryCoast()?.72:1)*1250*tuckLoad*ease((.49-eta)/.32)*bound(1-vy/1750,0,1);
                }
                double lift=ease((future+buffer)/105);
                double vFloor=(vy+90)*2.45;
                ay-=lift*ease(eta/.34)*(max(0,ay-G*.56)+max(0,380+vFloor));
                if(eta<.83){
                    // Keep enough clearance for a tucked approach to reach a real slope.
                    double energy=ease((trim-137)/279);
                    double space=10+folded*(8+63*energy)+(.118-.086*folded)*(trim-120)*(1-.88*trimInput*(1-folded));
                    space+=ease((seaTuck-.14)/.62)*(1-folded)*energy*(trimHold?26:34);
                    if(terrain.natural())space+=(terrain.ordinaryCoast()?49:45)*ease((seaTuck-.52)/.26)*ease((.76-eta)/.27);
                    double budget=2*(-y-space-vy*h)/(h*h);
                    ay=min(ay,max(-3000,budget));
                }
            }else if(terrain.natural()){
                // Releasing a tuck spreads the wings. Carry some of the
                // recovery inland, decaying with both speed and clearance.
                if(down&&coastalControl())ay-=(DIVE+diveBias-G)*(1-pressureRamp())*(1-ease((x-shore-110)/210));
                if(!down){
                    double opening=openLift()*ease((seaTuck-.01)/.08)*ease((vy-130)/160)*ease((420-(x-shore))/235);
                    ay-=5250*opening*flareLimit(false);
                    seaTuck=max(0,seaTuck-dt*1.24);
                }else seaTuck=bound(seaTuck+dt,0,2.2);
            }
            x+=(ux+.5*ax*dt)*dt;y+=(uy+.5*ay*dt)*dt;
            vx+=ax*dt;vy+=ay*dt;
        }
    }
    private final SeaMotion boat=new SeaMotion();
    static final double AURORA_TIME=30;
    double auroraTime;
    boolean aurora(){return classic()&&doubled()&&currentDouble+1e-9>=AURORA_TIME;}
    int multiplier(){return aurora()?3:doubled()?2:1;}
    private void sail(boolean down){
        final double dt=STEP;
        ++crossingTick;++seaSteps;
        double ox=x,oy=y,ux=vx,uy=vy,oldCx=cx,oldCy=cy;
        boat.begin(x,y,vx,vy,air,trimInput,seaTuck,diveBias,held);
        boat.integrate(down,dt);
        x=boat.x;y=boat.y;vx=boat.vx;vy=boat.vy;
        air=boat.air;trimInput=boat.trimInput;seaTuck=boat.seaTuck;
        diveBias=boat.diveBias;held=down;wind=max(0,wind-dt);
        double ax=boat.ax,ay=boat.ay;
        terrain.at(x);
        speed=hypot(vx,vy);
        cloudEdge(oy,terrain.h-y);
        // A late landing can still graze the rounded edge of the
        // departing island as lift builds. Project only inward motion.
        if(terrain.natural()&&x<shore&&x-terrain.departure(gates)<terrain.outlet()&&y>=terrain.h){
            y=terrain.h;
            double inward=vy-vx*terrain.d;
            if(inward>0){
                double tangential=(vx+vy*terrain.d)/(1+terrain.d*terrain.d);
                vx=min(LIMIT,tangential);vy=vx*terrain.d;speed=hypot(vx,vy);
            }
        }
        if(x>=shore && y>=terrain.h && vy<=vx*terrain.d)y=terrain.h;
        if(x>=shore && y>=terrain.h && vy>vx*terrain.d){
            // Exactly the same swept contact, velocity loss and tangent as
            // every other jump. Only a subsequent completed slide pays.
            int beforeBumps=bumps;
            land(ox,oy,ux,uy,ax,ay,true);
            shoreBump=bumps!=beforeBumps;
            if(gates==0&&boosts==0)cleanCoast=true;
            if(doubled())hotCoast=true;
            double after=min(DAY,clock+Daylight.bonus(gates));
            recovered+=after-clock;clock=after;
            crossing=false;gates++;crossingTick=0;
            freshBank=true;inCloudJump=celebrate=false;event(ARRIVE);
        }
        travel=x-START;peakSpeed=max(peakSpeed,vx);creditDistance();center(false);
        if(x>=shore-BODY-38)collect(oldCx,oldCy);
    }
    private boolean clearsLip(double slope,double inv){
        if(speed>675 && slope<-.34)return true;
        double u=speed*inv,v=u*slope;
        double dx=u*STEP*(1-.5*.021*STEP);
        double dy=v*STEP+.5*(G+14-.028*v)*STEP*STEP;
        boolean clear=y+dy+1e-6<terrain.height(x+dx);
        terrain.at(x);
        return clear;
    }
    int coinCredit(){return qualified()?stars:0;}
    // Losing a pointer is not a release. Preserve momentum, sea trim
    // and previously earned credit, but a fresh gesture starts at zero.
    void cancelPress(){
        held=false;rollTicks=0;heldRoll=diveAge=diveBias=0;
    }
    public void step(boolean down) {
        if(over)return;
        time+=STEP;
        if(down){pressed=true;rollTicks=min(240,rollTicks+1);}
        else {
            // An initial tap must not confer control credit on later auto-slides.
            if(held&&rollTicks>=4){releaseAt=time;if(pending||air>.06)steered=true;}
            rollTicks=0;
        }
        boolean departing=leaving(),entering=false;
        if(doubled()){
            boolean lit=aurora();
            doubleTime+=STEP;currentDouble+=STEP;
            if(lit)auroraTime+=STEP;
            else if(aurora()){
                // A sunset on this exact tick must not create a zero-length
                // event. The crossing clock is frozen over the sea.
                double nextPace=pace+(vx-pace)*Daylight.BLEND;
                boolean lastTick=!crossing&&!departing
                    &&clock<=STEP*Daylight.rate(nextPace,gates);
                if(lastTick)currentDouble-=STEP;
                else entering=true;
            }
        }
        if(departing)embark();
        if(crossing){sail(down);settleBonus(entering);return;}
        diveAge=down&&!onGround&&held?min(.2,diveAge+STEP):0;
        heldRoll=onGround&&down?heldRoll+STEP:0;
        if(onGround){primed=false;replyAt=-1;}
        rush=max(0,rush-STEP);
        if(down){
            primed=false;
            replyAt=-1;
            if(!held)diveBias=onGround?0:tuck(vy);
        }else diveBias=0;
        held=down;wind=max(0,wind-STEP);brake=max(0,brake-STEP);
        if(onGround){
            terrain.at(x);
            double slope=terrain.d, inv=1/sqrt(1+slope*slope);
            // Average curvature over the footprint. This avoids a one-sample
            // spike at a seam between two different wavelengths.
            double curve=terrain.bend(x)*inv*inv*inv;
            // On the back of a crest the track can no longer supply a positive
            // normal reaction. A press tucks in and allows a much tighter turn.
            // Use the released gravity and drag, including the first
            // free step. At low speed, a near-zero reaction can otherwise
            // produce repeated detach/contact in one tick at the same x.
            double normal=(G+14-.007*vy)*inv-speed*speed*curve;
            if(!down && slope<-.08 && normal<0 && speed>285 && brake==0 && clearsLip(slope,inv)) {
                onGround=false;air=0;
                // Redirect a little forward speed into lift on a well-loaded
                // ramp. At very high speeds and on flat lips this fades out.
                double load=bound((speed-675)/190,0,1)*bound((1140-speed)/200,0,1);
                double pitch=atan(-slope)+.045*load*bound((-slope-.34)/.35,0,1);
                vx=speed*cos(pitch);vy=-speed*sin(pitch);
                // Round the extreme top of the lift curve. A full-speed
                // steep exit should carry forward, not turn into a near-
                // vertical shot. Keep the tangent angle to clear the ramp.
                if(-vy>858){
                    double factor=(858+24*(1-exp((vy+858)/24)))/(-vy);
                    vx*=factor;vy*=factor;speed*=factor;
                }
                launchUp=-vy;
                if(pending){
                    if(x>valley&&x<crest)lifting=true;
                    else loseChain(CREST);
                }
                cleanRelease=lifting;
                activeExit=lifting&&releaseAt>=slideAt-.36&&time-releaseAt<=.78;
                if(activeExit)steered=true;
                // Let a confirmed slide speak earlier. A climb has its own
                // altitude gate. Diving cancels either pending response.
                callAt=launchUp>=685?.32:cleanRelease?.175:bound(155/launchUp,.220,.277);
                // Keep the first departure audible. Soft reconnects stay quiet.
                double minUp=jumps==0?510:565;
                primed=launchUp>=minUp && speed>=815 && slope<-.38;
                eligible=inCloudJump=celebrate=false;jumps++;event(LIFT);
            }else{
                // Use the actual height change, not the starting slope, to
                // transfer energy. The pitch change on release preserves speed.
                // A shallow valley is a generous release window. Ease the
                // additional pressure out near a flat tangent.
                double g=down?G+(slope>0?2400:2220)*bound(abs(slope)*4.4,0,1):G;
                // Ease pressure while rolling away from a slow, face-on hit.
                // Smooth entries keep their full downhill acceleration.
                if(down && slope>0 && speed<480 && brake>0)
                    g-=(g-G)*.22*bound((480-speed)/250,0,1)*min(1,brake*16);
                // Fade the extra pressure before reaching the limiter.
                // Even after several clean links, entry speed affects the next lift.
                if(down && slope>0 && speed>1100)
                    g-=(g-G)*.70*bound((speed-1100)/210,0,1);
                // Only sustained ground pressure costs energy. A normal dive
                // starts with a fresh grip and keeps its full acceleration.
                double drag=10+speed*speed*.000109;
                // This bank is a single sustained press. Charge grip per ordinary hill length.
                boolean longDrop=terrain.onFace();
                if(longDrop&&down&&slope>0)g-=(g-G)*.465*ease((speed-650)/405);
                if(!terrain.earlier&&classic()&&down&&slope>0&&(terrain.ks[terrain.cursor]<PI/1800||longDrop))
                    heldRoll=max(0,heldRoll-STEP*.78);
                double grip=ease((heldRoll-1.45)/.94);
                if(grip>0){
                    g+=(slope<0?585:-530)*grip*ease(abs(slope)*4);
                    drag+=grip*max(0,speed-235)*.72;
                }
                // A paired descent carries the draft while it is in progress.
                boolean drafting=wind>0||(pending&&(chain&1)!=0);
                double engine=(drafting?123*bound((1270-speed)/260,0,1):0)+max(0,325-speed)*.87;
                // At low speeds, ease out of a tucked climb instead of
                // digging in for multiple seconds near the speed floor.
                if(classic()&&terrain.flowing()&&down&&slope<0&&speed<535)
                    g-=(g-G)*(terrain.natural()?.925:.66)*ease((535-speed)/260);
                if(!terrain.newHills()&&classic() && down && slope>0){
                    double toLip=terrain.departure(gates)-x;
                    if(terrain.oldCourse()){
                        if(toLip<1045)engine+=210*ease(slope*2)*ease((LIMIT-speed)/280);
                    }else if(!terrain.earlier&&toLip<3070&&terrain.ks[terrain.cursor]<PI/1800){
                        engine+=217*ease(slope*7)*ease((LIMIT-speed)/390)*ease((3070-toLip)/410);
                    }else if(toLip<1770){
                        engine+=235*ease(slope*4)*ease((LIMIT-speed)/330)*ease((1770-toLip)/345);
                    }
                }
                // The higher shoulder must remain climbable from a slow roll.
                // The assist is zero at normal cruising speed and in old saves.
                if(!terrain.newHills()&&speed<510&&classic()&&!terrain.wideExit){
                    double remaining=terrain.departure(gates)-x;
                    if(remaining<4100)engine+=(510-speed)*ease((4100-remaining)/440);
                }
                if(rush>0)engine+=920*ease(rush/PULSE)*bound((LIMIT-speed)/374,0,1);
                double next=bound(speed+(g*slope*inv+engine-drag)*STEP,175,LIMIT);
                double ds=(speed+next)*.5*STEP;
                terrain.at(x+.5*ds*inv);
                x+=ds/sqrt(1+terrain.d*terrain.d);
                terrain.at(x);
                double e=speed*speed+2*g*(terrain.h-y)+2*ds*(engine-drag);
                if(longDrop&&speed>660&&e>speed*speed){
                    // Gradually spend remaining headroom rather than
                    // dropping the whole last half of the hill at the cap.
                    double cap=terrain.v48&&terrain.rollingTail()?1276:LIMIT;
                    double room=max(0,cap*cap-speed*speed);
                    e=speed*speed+room*(-expm1((speed*speed-e)/(LIMIT*LIMIT-660*660)));
                }
                double floor=brake>0?158:188;
                speed=sqrt(bound(e,floor*floor,LIMIT*LIMIT));
                y=terrain.h;vx=speed/sqrt(1+terrain.d*terrain.d);vy=vx*terrain.d;
                if(speed<222)flatTime+=STEP;else flatTime=0;
                if(flatTime>.23||(pending&&x>=crest))loseChain(flatTime>.23?STALL:CREST);
            }
        }
        if(!onGround){
            air+=STEP;
            double ox=x,oy=y,ux=vx,uy=vy;
            double fall=glideLoss(x,vx,vy,air-STEP*.5,down);
            double turn=pitchRate(x,vx,vy,down)+.36*fall;
            double ax=-.021*vx-turn*vy,ay=370*fall+turn*vx*ease((1780-vy)/320)+gravity(down,vy,tuckForce(diveBias,diveAge+.5*STEP),y)-.028*vy;
            x+=(vx+.5*ax*STEP)*STEP;y+=(vy+.5*ay*STEP)*STEP;
            vx+=ax*STEP;vy+=ay*STEP;
            terrain.at(x);double gap=terrain.h-y;high=max(high,gap);
            if(lifting&&air+1e-9>=CONFIRM&&gap>0)creditSlide();
            if(gap>0)vocalize();
            cloudEdge(oy,gap);
            if(gap<=0 && vy>vx*terrain.d){
                land(ox,oy,ux,uy,ax,ay,false);
            }else {if(gap<0)y=terrain.h;speed=hypot(vx,vy);}
        }
        travel=x-START;peakSpeed=max(peakSpeed,vx);
        creditDistance();
        if(classic()){
            // Measure forward progress, not vertical dive speed, score or streak.
            pace+=(vx-pace)*Daylight.BLEND;
            double elapsed=min(clock,max(clock-DAY,STEP*Daylight.rate(pace,gates)));
            spent+=elapsed;clock-=elapsed;
        }
        else if(meters()>=(gates+1)*GATE)gates++;
        double ax0=cx,ay0=cy;center(false);
        collect(ax0,ay0);
        if(race && meters()>=finish){over=true;held=false;}
        if(!free&&!race&&clock<=0){clock=0;lifting=pending=false;over=true;held=false;}
        settleBonus(entering);
    }
    private void settleBonus(boolean entering){
        if(over&&entering)return;
        longest=max(longest,currentDouble);
        if(entering&&aurora())event(AURORA);
    }
    private boolean canLink(double span,double slope,double down,double alignment,double normal){
        return validEntry(span,slope,down,alignment)||
            (terrain.natural()&&terrain.onFace()&&chain>0&&span>=MIN_ARC&&down>60
                &&slope>.17&&alignment>.64&&normal<1460)||
            (classic()&&terrain.flowing()&&chain>0&&span>=MIN_ARC
                &&slope>.035&&down>60&&alignment>.59&&normal<895)||
            (chain>0&&span+1e-9>=MIN_ARC&&slope>.068&&down>60&&alignment>.620&&normal<900);
    }
    static boolean validEntry(double span,double slope,double down,double alignment){
        return span+1e-9>=MIN_ARC&&slope>.145&&down>62&&alignment>.704;
    }
    private void land(double ox,double oy,double ux,double uy,double ax,double ay,boolean isShore){
        double lo=0,hi=STEP;
        for(int i=0;i<8;i++){
            double mid=(lo+hi)*.5;
            if(oy+(uy+ay*.5*mid)*mid < terrain.height(ox+(ux+ax*.5*mid)*mid))lo=mid;else hi=mid;
        }
        x=ox+(ux+ax*.5*hi)*hi;terrain.at(x);y=terrain.h;
        vx=ux+ax*hi;vy=uy+ay*hi;
        double slope=terrain.d,inv=1/sqrt(1+slope*slope);
        double along=(vx+vy*slope)*inv,into=max(0,(vy-vx*slope)*inv);
        double impact=hypot(vx,vy);
        boolean good=validEntry(air,slope,vy,along/impact);
        // A near-tangent approach can keep an existing link, but the
        // same-valley launch and 100 ms clearance are still mandatory.
        boolean hard=air>.16 && (along<.49*impact || (slope<-.15 && into>316));
        // A rounded leading edge redirects some normal velocity. A
        // head-on strike still burns speed but never stops the run.
        // A glancing landing redirects momentum without a bonus impulse.
        // Interpolate the loss continuously as the collision steepens.
        double incidence=into/impact;
        double scoop=bound((slope+.06)*3,0,1)*bound((.86-incidence)*3,0,1);
        double retained=along*.994+(impact-along)*scoop*.56;
        // Carry more tangent speed through a linked descent. Only
        // reclaim part of the loss, never add kinetic energy. A flat
        // landing, steep collision or first jump gets no assistance.
        if(good && chain>0){
            double align=bound((.66-incidence)/.33,0,1);
            double bank=bound((slope-.175)/.35,0,1);
            retained+=(impact-retained)*.47*align*align*(3-2*align)*bank;
        }
        double hit=bound((incidence-.6)*2.3,0,1)*bound((.20-slope)*3,0,1);
        retained*=1-.22*hit;
        if(!good&&!isShore&&!hard&&canLink(air,slope,vy,along/impact,into))good=true;
        // The upper shoulder of the run-in is gentler than a normal hill.
        // Judge it on the local tangent and remaining run-out. No free
        // pickup, extra speed or credit without a clean release up the lip.
        if(!terrain.newHills()&&!isShore&&!good&&!hard&&classic()&&!terrain.oldCourse()&&air>=MIN_ARC
            &&terrain.edges[terrain.cursor+1]-terrain.edges[terrain.cursor]>1100
            &&slope>(terrain.earlier?.046:.013)&&vy>60&&into<850&&along>impact*.61)good=true;
        if(isShore){
            // Bad incidence burns energy. A prolonged all-the-way dive
            // cannot farm a free burst from the offshore safety current.
            double folded=ease((seaTuck-.36)/1.17)*(terrain.flowing()?.66:1);
            double alignment=ease((.77-incidence)/.36);
            retained*=1-.47*folded*(1-.68*alignment);
            // On the shallow run-in allow a compressed but forward-directed
            // landing to preserve momentum. Actual head-on strikes still break.
            boolean runIn=coastalControl()&&!previousSea&&slope>.015&&chain>0&&along>.64*impact&&into<1180;
            hard=hard || (!runIn&&incidence>.74 && into>510);
            if(hard)good=false;
            // A shallow, forward-facing touchdown may carry a streak,
            // but never gives a free slide or forgives a head-on strike.
            boolean coastEntry=terrain.natural()&&slope>.20&&incidence<.735&&along>.67*impact;
            if(!good&&!hard&&chain>0&&slope>0&&along>.63*impact&&(into<665||coastEntry||runIn)){
                // Provisional coast link. The existing pending/crest guard
                // still requires leaving this hollow before the crest.
                good=true;
                retained+=(impact-retained)*.26*(1-folded)*ease(slope/.18)*ease((.80-incidence)/.20);
            }
        }
        if(!isShore&&good&&chain>0&&!hard){
            // Do not restore energy in a glancing uphill collision.
            double flow=ease((along/impact-.655)/.22)*ease((slope-.10)/.32);
            retained+=max(0,impact-retained)*flow*.18;
        }
        if(hard){brake=.085+.035*hit;wind=0;}
        // C1 shoulder for very fast oblique impacts, below the hard safety cap.
        if(terrain.onFace()&&retained>1025){
            double room=terrain.rollingTail()?155:230;
            // Keep more tangent speed on a clean dive. No benefit for
            // collisions and glancing hits, no change to the hard speed cap.
            if(terrain.natural()&&good&&!hard)room+=114*ease((.54-incidence)/.35);
            retained=1025+room*(1-exp((1025-retained)/room));
        }
        else if(isShore&&terrain.natural()&&retained>1120)
            retained=1120+92*(1-exp((1120-retained)/92));
        else if(retained>1150)retained=1150+170*(1-exp((1150-retained)/170));
        speed=bound(max(retained,vx*.50+64),215,LIMIT);
        incomingChain=chain;impactLoss=max(0,impact-speed);
        vx=speed*inv;vy=vx*slope;onGround=true;flatTime=0;lastAir=air;
        primed=false;
        if(!isShore&&air+1e-9>=MIN_ARC){landedArcs++;if(inCloudJump)cloudArcs++;}
        // Ignore tiny skips between jumps and dives from the same bank.
        if(!inCloudJump && air>.36)freshBank=true;
        celebrate=false;
        // A brief skim is neither a new slide nor a break. The uphill
        // is still eligible if the same ramp supports another takeoff.
        if(lifting){lifting=false;if(hard||x>=crest)loseChain(hard?IMPACT:CREST);}
        // The seaward edge has no playable hollow. It cannot start a new
        // slide or turn a miss into a collectible on the next island.
        if(!isShore&&classic()&&terrain.ordinaryCoast()&&x>=terrain.departure(gates))good=false;
        linkedShore=isShore&&good;
        if(good&&(isShore||air+1e-9>=MIN_ARC)){
            slideAt=time;boostedSlide=false;
            {
                int bank=terrain.cursor;
                double period=terrain.edges[Ridge.N],offset=floor(x/period)*period;
                if(bank+2<=Ridge.N&&(bank&1)==0){
                    valley=offset+terrain.edges[bank+1];crest=offset+terrain.edges[bank+2];
                    pending=true;event(CONTACT);
                }else {loseChain(SKIM);event(TOUCH);}
            }
        }else if(isShore&&!hard&&chain>0&&slope<=0&&slope>-(coastalControl()?.145:.085)&&along>.64*impact&&into<585&&seaTuck<.9){
            event(TOUCH);
        }else if(hard){loseChain(IMPACT);bumps++;event(BUMP);}
        else if(isShore||air+1e-9>=MIN_ARC){loseChain(SKIM);event(TOUCH);}
        air=0;
    }
    // Pickups form short, non-overlapping routes. A pickup is consumed
    // independently for each racer. Letter carriers receive a tailwind.
    static boolean touches(double ax,double ay,double bx,double by,double x,double y,double radius){
        double dx=bx-ax,dy=by-ay;
        double t=bound(((x-ax)*dx+(y-ay)*dy)/max(1e-12,dx*dx+dy*dy),0,1);
        double u=ax+dx*t-x,v=ay+dy*t-y;
        return u*u+v*v<=radius*radius;
    }
    void collect(double ax,double ay){
        Ridge r=terrain;
        // cx can briefly move backwards while leaving a steep bank.
        while(r.itemX(first)<min(ax,cx)-81)first++;
        for(int i=first;r.itemX(i)<=max(ax,cx)+49;i++){
            int k=i%r.count;
            if(r.taken[k]==i)continue;
            boolean mail=r.post[k];
            double ix=r.itemX(i),iy=r.iy[k];
            if(!touches(ax,ay,cx,cy,ix,iy,BODY+(mail?22:r.gust[k]?16:COIN)+1.5))continue;
            grabX=ix;grabY=iy;r.taken[k]=i;
            if(r.gust[k]){
                boosts++;rush=PULSE;if(pending&&!lifting&&x<crest)boostedSlide=true;award(20);event(GUST);
            }else if(mail){letters++;mailValue=award(100);wind=max(2.1,wind);event(LETTER);}
            else{stars++;award(12);event(STAR);}
        }
    }
    public static final class Ridge {
        private static final int[] WAVES={32,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47};
        static final int ISLES=WAVES.length;
        private static int intervals(){
            int n=0;
            for(int waves:WAVES)n+=waves*2+4;
            return n;
        }
        static final int N=intervals();
        final double[] skew=new double[N];
        private final double[] faceSpan=new double[N];
        final double[] edges=new double[N+1],heights=new double[N+1],ks=new double[N];
        int cursor;
        double d,dd,h;
        final double[] ix=new double[N*2],iy=new double[N*2];
        final int[] taken=new int[N*2];
        final boolean[] post=new boolean[N*2],gust=new boolean[N*2];
        int count;
        double itemX(int i){return ix[i%count]+(i/count)*edges[N];}
        private void add(double x,double y,boolean mail){
            ix[count]=x;iy[count]=y;post[count]=mail;gust[count]=false;taken[count++]=-1;
        }
        // Offset an entire disc, not a point at a fixed vertical offset.
        // Maximise clearance over the hillside under the coin. On the
        // steepest slopes its uphill edge is the limiting contact.
        void line(int k,boolean entry){
            double span=edges[k+1]-edges[k];
            // Allow clearance at the start. Later coasts use the same swept
            // pickup tests as the rest of the island.
            double lead=entry?.363:.185,spacing=entry?.134:.166;
            for(int n=0;n<5;n++)add(edges[k]+(lead+spacing*n)*span,0,false);
        }
        // Build the whole monotone edge table before looking up any heights.
        // During island construction the unbuilt suffix still contains the
        // practice course and cannot be searched with a binary search.
        private void alignRows(){
            cursor=0;
            for(int i=0;i<count;i++){
                if(post[i])continue;
                double x=ix[i];
                double y=height(x)-37;
                int centre=cursor;
                for(int j=-8;j<=8;j++){
                    double dx=4*j;
                    y=min(y,height(x+dx)-sqrt(37*37-dx*dx));
                }
                // High lines reward real flight, while the first valley and jets stay reachable.
                int bank=legacy?cursor:centre;
                double lift=!gust[i]&&bank>=8&&bank%10==2?66+60*sin(PI*(x-edges[bank])/(edges[bank+1]-edges[bank])):0;
                iy[i]=y-1.0-lift;
            }
        }
        int visibleStart(int from,double left){
            while(from>0&&itemX(from-1)>=left-34)from--;
            while(itemX(from)<left-34)from++;
            return from;
        }
        // Each island has its own rhythm and length. The final four
        // half-waves form two rocky headlands with a sea channel in between.
        final double[] highBank=new double[ISLES],depart=new double[ISLES],cape=new double[ISLES],shore=new double[ISLES];
        double repeat(int index,double[] list){return list[index%ISLES]+index/ISLES*edges[N];}
        double departure(int index){return repeat(index,depart);}
        double rim(int index){return repeat(index,cape);}
        double coast(int index){return repeat(index,shore);}
        private void segment(int i,double width,double end){
            edges[i+1]=edges[i]+width;heights[i+1]=end;ks[i]=PI/width;skew[i]=0;
        }
        int generation;
        private boolean valid,classicMap;
        boolean legacy,oldWidths,priorRamp,earlier,shallow,wideExit,priorHills;
        boolean v46,v47,v48,v49;
        void previousExit(boolean old){if(v49!=old){v49=old;valid=false;}}
        // Keep the raised profile and its local physics only on pre-650 checkpoints.
        boolean ordinaryCoast(){return !v49 && natural();}
        void previousProfile(boolean old){if(v48!=old){v48=old;valid=false;}}
        boolean natural(){return rollingTail()&&!v48;}
        private final Tail[] profiles=new Tail[N];
        void previousTail(boolean old){if(v47!=old){v47=old;valid=false;}}
        boolean rollingTail(){return flowing()&&!v47;}
        void previousHills(boolean old){if(v46!=old){v46=old;valid=false;}}
        boolean flowing(){return newHills()&&!v46;}
        private final double[] face=new double[N];
        boolean onFace(){return face[cursor]>0;}
        void hillsVersion(boolean old){
            if(priorHills!=old){priorHills=old;valid=false;}
        }
        boolean newHills(){return !priorHills&&!wideExit&&!earlier&&!shallow&&!priorRamp&&!oldCourse();}
        void exitVersion(boolean old){
            if(wideExit!=old){wideExit=old;valid=false;}
        }
        void oldRunway(boolean old){
            if(shallow!=old){shallow=old;valid=false;}
        }
        void courseVersion(boolean old){
            if(earlier!=old){earlier=old;valid=false;}
        }
        // Independent random channel for shape. Never consume the pickup RNG.
        static double variation(long seed,int half){
            long z=seed+0x9E3779B97F4A7C15L*(half+1);
            z=(z^(z>>>30))*0xBF58476D1CE4E5B9L;
            z=(z^(z>>>27))*0x94D049BB133111EBL;
            return ((z^(z>>>31))>>>11)*0x1.0p-52-1;
        }
        double shoulder(int i,double delta,double span,long seed){
            double variety=variation(seed,i);
            double minWidth=max(213,abs(delta)*1.49);
            // No pinched valley after a steep, fast crest.
            if((i&1)==0&&i>0){
                double pitch=(heights[i-1]-heights[i])/(edges[i]-edges[i-1]);
                minWidth=max(minWidth,245+116*ease((pitch-.405)/.22));
            }
            return bound(span*(1+.18*variety),minWidth,553);
        }
        void rampVersion(boolean prior){
            if(priorRamp!=prior){priorRamp=prior;valid=false;}
        }
        boolean oldCourse(){return legacy||oldWidths;}
        int inlet(){return oldCourse()?219:earlier?395:645;}
        int outlet(){return oldCourse()?211:earlier?315:690;}
        void widthVersion(boolean old){if(old!=oldWidths){oldWidths=old;valid=false;}}
        void layout(boolean old){if(legacy!=old){legacy=old;valid=false;}}
        private long cachedSeed;
        void prepare(long seed,boolean classic){
            if(!valid||classic!=classicMap||seed!=cachedSeed){
                if(classic)archipelago(seed);else make(seed);
                valid=true;classicMap=classic;cachedSeed=seed;
            }else{
                cursor=0;java.util.Arrays.fill(taken,0,count,-1);
            }
        }
        // Geometry is shared by value, pickup state and cursors are private.
        void copyCourse(Ridge source){
            if(valid&&!classicMap&&legacy==source.legacy&&earlier==source.earlier&&cachedSeed==source.cachedSeed)return;
            legacy=source.legacy;earlier=source.earlier;
            if(source.classicMap||!source.valid)throw new IllegalArgumentException();
            generation++;
            java.util.Arrays.fill(face,0);
            System.arraycopy(source.edges,0,edges,0,N+1);
            System.arraycopy(source.heights,0,heights,0,N+1);
            System.arraycopy(source.ks,0,ks,0,N);System.arraycopy(source.skew,0,skew,0,N);
            count=source.count;
            System.arraycopy(source.ix,0,ix,0,count);
            System.arraycopy(source.iy,0,iy,0,count);
            System.arraycopy(source.post,0,post,0,count);
            java.util.Arrays.fill(gust,false);
            valid=true;classicMap=false;cachedSeed=source.cachedSeed;
        }
        void archipelago(long seed){
            generation++;
            generate(seed,true);
            final boolean varied=newHills(),ordinary=ordinaryCoast();
            Random rnd=new Random(seed^91373L);
            int i=0;count=0;
            for(int island=0;island<ISLES;island++){
                int first=i;
                double rhythm=variation(seed^0x416adL,island);
                double relief=variation(seed^0x38e6fL,island);
                double phaseShift=variation(seed^0x39eadL,island)*PI;
                for(int j=0;j<WAVES[island]*2;j++,i++){
                    if(i<8)continue;
                    boolean down=(j&1)==0;
                    int style=island%4;
                    double level=down?156+rnd.nextInt(36):rnd.nextInt(47)-20;
                    double spread=1.60+.29*rnd.nextDouble();
                    if(style==1){level+=down?-24:4;spread+=.28;}
                    if(style==2){level+=down?16:-12;spread-=.10;}
                    if(style==3){level+=down?-14:16;spread-=.10;}
                    if(j%12==7)level=56+rnd.nextInt(23);
                    if(j==0)level=149+(((seed*7919L+island*65537L)>>>5)%42);
                    if(!ordinary&&!oldCourse()&&j==WAVES[island]*2-3)level=-48;
                    if(!ordinary&&j==WAVES[island]*2-2)level=216+(island%3)*4;
                    if(j==WAVES[island]*2-1)level=-32;
                    double width=bound(abs(level-heights[i])*spread+22+rnd.nextInt(45),200,438);
                    // Several approaches are possible, from landing on the
                    // first downhill to clearing the hollow and next crest.
                    long mix=seed*0x9E3779B97F4A7C15L+island*0x632BE59BD9B4E019L;
                    if(j==0)width=249+((mix>>>30)%110);
                    else if(j==1)width=max(abs(level-heights[i])*1.66,216+((mix>>>20)%85));
                    else if(j==2)width=299+((mix>>>36)%107);
                    // Previous saves have a dedicated approach to the coast.
                    if(!ordinary&&j==WAVES[island]*2-2)width=oldCourse()?548+((mix>>>33)%70):1210+((mix>>>33)%111);
                    if(!ordinary&&j==WAVES[island]*2-1)width=424+((mix>>>28)%42);
                    if(!legacy&&island>0&&j>=3&&(ordinary||j<WAVES[island]*2-2)){
                        // Whole groups of valleys breathe together. Alternate long
                        // descents, fast pairs and asymmetrical takeoff shoulders.
                        double phase=2*PI*(j/2)/(3+island%5)+island*1.7;
                        double group=sin(phase),skew=cos(phase*.5)*(down?1:-1);
                        double strength=min(1,island*.28);
                        if(down)level+=strength*13*group;
                        width=bound(width*(1+strength*(.13*group+.10*skew)),
                            max(203,abs(level-heights[i])*1.44),497);
                    }
                    if(!legacy&&!oldWidths&&island>0&&j>=4&&(ordinary||j<WAVES[island]*2-2)){
                        // Give a steep takeoff room to descend. Avoid narrow
                        // catch basins directly behind fast, short ramps.
                        if(down){
                            double lastRise=(heights[i-1]-heights[i])/(edges[i]-edges[i-1]);
                            double steep=ease((lastRise-.43)/.23);
                            width=max(width,258+steep*103+12*sin(j*.85+island));
                            width=min(500,width*1.135);
                        }else width=max(width*.965,abs(level-heights[i])*1.53);
                    }
                    // Spread out the approach to the runway. A lower launch
                    // speed normal to the penultimate shoulder gives the
                    // player time to pick up the long descent near its start.
                    if(!priorRamp&&!oldCourse()){
                        int left=WAVES[island]*2-j;
                        if(!earlier){
                            if(ordinary||left>5){
                                level+=(down?13:10)*variation(seed^0x5fa43L,i);
                                width=shoulder(i,level-heights[i],width,seed);
                            }else if(left==5){level=10+level*.22;width=max(width,395);}
                            else if(left==4){level=98+11*variation(seed,i);width=393+((mix>>>14)%90);}
                            else if(left==3){level=-47+7*variation(seed,i);width=643+((mix>>>39)%114);}
                            else if(left==2){level=217+9*variation(seed,i);width=(island==0?1980:2190)+((mix>>>33)%340);}
                            else width=469+((mix>>>20)%77);
                        }else if(left==5){level=11+level*.29;width=max(width,345);}
                        else if(left==4){level=95+(level-164)*.19;width=335+((mix>>>14)%74);}
                        else if(left==3)width=585+((mix>>>39)%83);
                        else if(left==2)width=min(1319,max(1211,width));
                    }
                    if(!ordinary&&!earlier&&!shallow&&!oldCourse()&&!priorRamp){
                        switch(WAVES[island]*2-j){
                            case 5:level-=5;width+=2;break;
                            case 4:level-=18;break;
                            case 3:level=-68+6*variation(seed,i);width=600+((mix>>>39)%94);break;
                            case 2:level=223+6*variation(seed,i);break;
                            case 1:width=467+((mix>>>20)%74);break;
                        }
                    }
                    // Build altitude over the preceding rollers, then bank into
                    // the launch. Keep the long run-in and all pickup RNG calls.
                    faceSpan[i]=0;
                    if(!ordinary&&!wideExit&&!shallow&&!earlier&&!oldCourse()&&!priorRamp){
                        switch(WAVES[island]*2-j){
                            case 5: level=-136+8*variation(seed,i);width=582+((mix>>>22)%75);break;
                            case 4: level=-68+6*variation(seed,i);width=324+((mix>>>14)%80);break;
                            case 3: level=-341+13*variation(seed,i);width=821+((mix>>>39)%132);break;
                            case 2: faceSpan[i]=562+20*sin(level);break;
                            case 1: width=506+((mix>>>20)%37);break;
                        }
                    }
                    int last=WAVES[island]*2-j;
                    if(varied){
                        // A shared undulation over a few hills varies their size without
                        // putting two abrupt reversals back to back. Preserve the spawn.
                        if(j>=3&&(ordinary||last>5)){
                            double beat=sin(phaseShift+(j/2)*(.98+.43*rhythm));
                            double drift=variation(seed^0x71aceL,i);
                            level+=beat*(down?15:-15)+relief*10+drift*10;
                            level=down?bound(level,104,212):bound(level,-69,74);
                            double span=width*(island==0?0.935:1)*(1+0.109*variation(seed^0x219efL,i)+.08*beat);
                            double pitch=(heights[i-1]-heights[i])/(edges[i]-edges[i-1]);
                            double floor=down?245+102*ease((pitch-.40)/.24):211;
                            width=bound(span,max(floor,abs(level-heights[i])*(down?1.47:1.51)),551);
                        }
                        if(!ordinary)switch(last){
                            case 5:level=-260+11*variation(seed,i);width=795+((mix>>>22)%65);break;
                            case 4:level=-219+9*variation(seed,i);width=275+((mix>>>14)%67);break;
                            case 3:level=-340+10*variation(seed,i);width=635+((mix>>>39)%132);break;
                            case 2:
                                // One unbroken descent, no horizontal lead-in.
                                faceSpan[i]=0;
                                width=(level-heights[i])*(1.113+.043*variation(seed^0x72e3L,i));
                                break;
                            case 1:width=522+((mix>>>20)%34);break;
                        }
                    }
                    // The first hollow is wide enough for a late tuck.
                    // The second receives open glides and early rolls.
                    if(flowing()&&j<3){
                        if(j==1)level=6+((mix>>>39)%11);
                        if(j==0)level=119+((mix>>>18)%16);
                        if(j==0)width=314+((mix>>>30)%18);
                        else if(j==1)width=256+((mix>>>20)%12);
                        else width=465+((mix>>>36)%81);
                        if(natural()){
                            // Allow both a tucked first landing and an open glide
                            // to the next downhill. Keep the first release nearby.
                            if(j==0){
                                width=403+((mix>>>30)%45);
                                level=width*.332+7*relief;
                                if(ordinary){width+=45;level+=14;}
                            }else if(j==1){
                                width=(ordinary?228:271)+((mix>>>20)%27);
                                level=(ordinary?22:25)+((mix>>>39)%13);
                            }else if(ordinary){level+=3;width+=80;}
                        }
                    }
                    if(flowing()&&j>=3){
                        // Group a few bowls by cadence. Limit the *change* of
                        // width as well as the pitch. A deep valley needs a
                        // little more space on its exit side at cruising speed.
                        double wave=sin(phaseShift+(j/2)*(.79+.19*rhythm));
                        double drift=variation(seed^0x96d3L,i);
                        double prev=edges[i]-edges[i-1];
                        double target=(island==0?284:356)+39*wave+24*rhythm+18*drift;
                        // Keep enough rise to launch from a fast bowl.
                        // A low, long exit otherwise projects straight into
                        // the far wall even with an early release.
                        if(island>0&&!down&&(ordinary||last>11))level=min(level,heights[i]-116+9*drift);
                        double range=abs(heights[i]-heights[i-1]);
                        double low=down?268:306+31*ease((range-116)/87);
                        width=bound(.57*width+.33*target+.10*prev,
                            max(max(low,prev*.71),abs(heights[i]-level)*1.59),min(550,prev*1.34));
                        if(island>0&&!down&&(ordinary||last>11))
                            width=min(width,max(low,(heights[i]-level)*2.56));
                        // Lift crests and troughs together. Preserve a downhill
                        // for the player's next landing throughout the climb.
                        double roll=12*drift+8*relief;
                        if(ordinary){
                            // Use the same sequence of rolling valleys all the way to the beacon.
                            // Only the sea level at the shore is constrained. The final uphill
                            // meets the rounded shore at a horizontal tangent, without a launch pad.
                            if(last==1){
                                level=-32;
                                width=bound(width,(heights[i]-level)*1.75,(heights[i]-level)*2.44);
                            }
                        }else if(rollingTail()&&last<=17){
                            if(last>=3){
                                // Each crest and the following hollow share a baseline.
                                double t=(1+(17-last)/2)*.125;
                                double rise=ease(t);
                                double summit=-(380+7*relief)*rise;
                                double amp=158-31*rise+13*wave+9*drift;
                                level=summit+(down?amp:0)+roll*(1-.68*rise);
                                double span=(down?345:375)+32*wave+17*drift+rise*38;
                                width=max(span,abs(level-heights[i])*(down?1.88:2.06));
                                if(island==0&&last>=7){
                                    // Keep the introductory island compact without
                                    // shortening its long slope or touching the clock.
                                    width*=.87;
                                }
                                if(last==4){level=heights[i]+90+4*drift;width=377+17*wave;}
                                if(last==3)width=663+12*wave;
                                if(natural()){
                                    // Widen the catch after a steep takeoff. The matching
                                    // uphill stays short enough to release at cruising speed.
                                    if(last>=5){
                                        double prior=(heights[i-1]-heights[i])/(edges[i]-edges[i-1]);
                                        if(down)width+=12+27*ease((prior-.35)/.28);
                                        else width=max(320,width-41);
                                    }
                                    if(last==4){level=heights[i]+101+4*drift;width=419+14*wave;}
                                    if(last==3)width=685+13*wave;
                                }
                            }else if(last==2){
                                width=1460+20*drift+22*rhythm;
                                profiles[i]=natural()?Tail.SWEEPS[(int)((mix>>>27)%3)]:Tail.PREVIOUS;
                                face[i]=(level-heights[i])/profiles[i].area;
                            }else width=529+16*wave;
                        }else switch(last){
                            case 11:level=-61+roll;width=421+29*wave;break;
                            case 10:level=76+roll;width=358+24*wave;break;
                            case 9:level=-133+roll;width=417+26*wave;break;
                            case 8:level=1+roll;width=362+33*wave;break;
                            case 7:level=-207+roll;width=436+37*wave;break;
                            case 6:level=-74+roll;width=379+32*wave;break;
                            case 5:level=-325+.72*roll;width=526+31*wave;break;
                            case 4:level=-236+.27*roll;width=391+18*wave;break;
                            case 3:level=-343+11*drift;width=831+26*wave;break;
                            case 2:
                                width=1272+36*drift+18*rhythm;
                                // Solve for the span of the steep core so a
                                // longer descent never flattens the face.
                                double drop=level-heights[i];
                                double pitch=1.49+.083*wave;
                                face[i]=.56*1.875/(pitch*width/drop-.66);
                                break;
                            case 1:width=533+24*wave;break;
                        }
                    }
                    segment(i,width,level);
                    if(ordinary&&j>=3){
                        skew[i]=.183*.81*variation(seed^0x2ea1f3d1L,i);
                        continue;
                    }
                    // The second harmonic moves the steepest part up or down
                    // the shoulder. Both end tangents remain exactly horizontal.
                    if(!earlier&&j<WAVES[island]*2-3)
                        skew[i]=(varied&&j>=3&&last>5?.183:.12)*variation(seed^0x2ea1f3d1L,i);
                    if(varied&&last==5)skew[i]=.04;
                    if(varied&&last==3)skew[i]=0.257;
                    if(varied&&last==2)skew[i]=-.054+.034*variation(seed^0x5342L,i);
                    if(flowing()&&j==0)skew[i]=(ordinary?-.17:natural()?-.115:-.126)+.024*variation(seed,i);
                    if(flowing()&&j==1)skew[i]=natural()?.105:.14;
                    if(flowing()&&j==2)skew[i]=ordinary?.08:.312;
                    if(flowing()&&j>=3){
                        if(last==3)skew[i]=natural()?.305:rollingTail()?.226:.29;
                        else if(last==2)skew[i]=0;
                        else if(last==1)skew[i]=-.04;
                        else skew[i]*=last<=11?.45:.81;
                    }
                }
                int end=i;
                highBank[island]=edges[i-2];
                depart[island]=edges[i];
                cape[island]=edges[i];
                // Borrow width from the flat channel. The two dry lips stay
                // the same distance apart and retain the same endpoint tangents.
                double trim=(outlet()+inlet()-430)*.5;
                segment(i++,outlet(),295);
                double reach=legacy||island==0?0:128*sin(island*2.45+seed%17);
                segment(i++,1060+reach-trim,295);
                segment(i++,1060+reach-trim,295);
                segment(i++,inlet(),0);
                shore[island]=edges[i];
                for(int k=first;k<end;k+=2){
                    if(!earlier&&k==end-2)continue;
                    if((k-first)%6==4&&k<end-2){
                        double x=edges[k]+.32*(edges[k+1]-edges[k]);
                        add(x,heights[k]-111-rnd.nextInt(103),true);
                        if((k-first)%12==10){
                            add(edges[k+1],0,false);gust[count-1]=true;
                        }
                    }else line(k,k==first);
                }
            }
            if(i!=N)throw new IllegalStateException("Island boundaries");
            alignRows();
            cursor=0;
        }
        public void make(long seed){generation++;generate(seed,false);}
        private void generate(long seed,boolean firstOnly){
            Random r=new Random(seed);
            java.util.Arrays.fill(face,0);
            cursor=0;edges[0]=0;heights[0]=0;
            double[] widths={310,344,293,278,310,259,460,333};
            double[] levels={175,5,157,-13,191,47,176,6};
            for(int i=0;i<(firstOnly?8:N);i++){
                boolean desc=(i&1)==0;
                int section=(int)(edges[i]/4500)%4;
                double end=desc?150+r.nextInt(53):-18+r.nextInt(58);
                if(section==1)end+=desc?-19:7;
                if(section==2)end+=desc?13:-11;
                if(i%16==11)end=77+r.nextInt(22);
                if(i==N-1)end=0;
                double w=abs(end-heights[i])*(1.31+r.nextDouble()*.46)+r.nextInt(67);
                w=bound(w,185,397);
                if(i<8){w=widths[i];end=levels[i];}
                if(!earlier&&i>=4){
                    if(i!=N-1)end+=variation(seed^0x5fa43L,i)*12;
                    w=shoulder(i,end-heights[i],w,seed);
                    // Keep the first catch downslope under a normal release.
                    // Preserve the nest, initial valley and takeoff point.
                    if(firstOnly&&natural()&&(i==4||i==5))w=max(max(225,abs(end-heights[i])*1.49),w*.88);
                }
                edges[i+1]=edges[i]+w;heights[i+1]=end;ks[i]=PI/w;
                skew[i]=!earlier&&i>=4?.14*variation(seed^0x2ea1f3d1L,i):0;
                if(firstOnly&&natural()&&i==6)skew[i]=.09+skew[i]*.5;
            }
            if(firstOnly)return;
            count=0;
            for(int i=0;i<N;i+=2){
                if(i%6==4){
                    double x=edges[i]+.32*(edges[i+1]-edges[i]);
                    add(x,heights[i]-106-r.nextInt(105),true);
                }else line(i,i==0);
            }
            alignRows();
            cursor=0;
        }
        // A continuous grade, with shallow undulations inherited from the hills.
        // Integrate the grade exactly, including the two end curvatures.
        // Progress along the slope is geometric, never driven by time or input.
        // The slope is integrated once per profile. Heights and tangents
        // are sampled from the same polynomial by rendering and collision.
        private static final class Tail {
            final double[] u,grade,h;
            final double start,end,area;
            Tail(double[] u,double[] grade){
                this.u=u;this.grade=grade;h=new double[u.length];
                start=.6*grade[1];end=-(u.length==10?1.01:1.15)*grade[grade.length-2];
                for(int i=0;i<u.length-1;i++){
                    double a=i==0?start:0,b=i==u.length-2?end:0;
                    h[i+1]=h[i]+(u[i+1]-u[i])*(.5*(grade[i]+grade[i+1])+(a-b)/12);
                }
                area=h[u.length-1];
            }
            static final Tail PREVIOUS=new Tail(new double[]{0,.117,.20,.31,.416,.54,.60,.797,.831,1},
                new double[]{0,.56,.31,1.22,.37,1.11,.971,3.71,3.49,0});
            static Tail sweep(double offset){
                return new Tail(new double[]{0,.108,.196,.315,.418,.52,.61,.699+offset,.76+offset,.85+offset,.908,1},
                    new double[]{0,.555,.45,1.59,.65,1.39,1.37,3.70,4.96,3.75,2.28,0});
            }
            static final Tail[] SWEEPS={sweep(-.011),sweep(0),sweep(.011)};
        }
        private void sampleTail(double t,double invWidth){
            Tail profile=profiles[cursor];
            int j=0;
            while(j<profile.u.length-2&&t>profile.u[j+1])j++;
            double w=profile.u[j+1]-profile.u[j],v=(t-profile.u[j])/w;
            double a=j==0?profile.start:0,b=j==profile.u.length-2?profile.end:0;
            double p=profile.grade[j],delta=profile.grade[j+1]-p;
            double m=3*delta-2*a-b,n=a+b-2*delta;
            double scale=face[cursor];
            h=heights[cursor]+scale*(profile.h[j]+w*v*(p+v*(.5*a+v*(m/3+v*n*.25))));
            d=scale*invWidth*(p+v*(a+v*(m+v*n)));
            dd=scale*invWidth*invWidth/w*(a+v*(2*m+v*3*n));
        }
        public void at(double x){
            if(x<0 || x>=edges[N])x-=Math.floor(x/edges[N])*edges[N];
            if(x<edges[cursor] || x>=edges[cursor+1]){
                if(cursor+2<=N && x>=edges[cursor+1] && x<edges[cursor+2])cursor++;
                else if(cursor>0 && x>=edges[cursor-1] && x<edges[cursor])cursor--;
                else {
                    int a=0,b=N;
                    while(b-a>1){int m=(a+b)>>>1;if(x<edges[m])b=m;else a=m;}
                    cursor=a;
                }
            }
            double k=ks[cursor],phase=(x-edges[cursor])*k,amp=.5*(heights[cursor+1]-heights[cursor]);
            if(face[cursor]>0&&!v47){
                sampleTail(phase/PI,k/PI);return;
            }
            double cos=Math.cos(phase),sin=Math.sin(phase),s=skew[cursor];
            if(face[cursor]>0){
                // Quintic adds zero slope AND curvature at both joins.
                // Collision, preview, predictive control and rendering all
                // sample the same analytic profile.
                double span=face[cursor],v=bound(.5+(phase/PI-.543)/span,0,1);
                double a=v*(1-v),b=k/(PI*span),extra=1.12*amp;
                h=heights[cursor]+amp*.44*(1-cos+.404*sin*sin)+extra*v*v*v*(10+v*(6*v-15));
                d=amp*.44*k*sin*(1+.808*cos)+extra*b*30*a*a;
                dd=amp*.44*k*k*(cos+.808*(cos*cos-sin*sin))+extra*b*b*60*a*(1-2*v);
                return;
            }
            if(k<PI/1800&&!earlier&&!shallow){
                if(!wideExit&&faceSpan[cursor]>0){
                    // Two superposed descents: a long glide and a steep face
                    // that ends at the actual takeoff valley. Blend in with
                    // zero derivatives at the shoulder. End tangent is flat.
                    double drop=437,run=faceSpan[cursor];
                    double base=amp-drop*.5;
                    h=heights[cursor]+base*(1-cos);
                    d=base*k*sin;
                    dd=base*k*k*cos;
                    double q=1-(edges[cursor+1]-x)/run;
                    if(q>0){
                        h+=drop*q*q*q*(8+q*(4*q-11));
                        d+=drop/run*q*q*(1-q)*(24-20*q);
                        dd+=drop/(run*run)*q*(48+q*(80*q-132));
                    }
                    return;
                }
                // Compress the middle of the long descent. Its crest and floor
                // retain a horizontal tangent, including for swept contacts.
                double a=3.8,mix=.64,m=tanh(a),q=tanh(a*cos);
                double grad=1-mix+mix*a*(1-q*q)/m;
                h=heights[cursor]+amp*(1-cos+mix*(cos-q/m));
                d=amp*k*sin*grad;
                dd=amp*k*k*(cos*grad+2*mix*a*a*sin*sin*q*(1-q*q)/m);
                return;
            }
            h=heights[cursor]+amp*(1-cos+s*sin*sin);
            d=amp*k*sin*(1+2*s*cos);
            dd=amp*k*k*(cos+2*s*(cos*cos-sin*sin));
        }
        double bend(double x){
            // Slope is continuous across segment boundaries. Keep the public
            // sample at the centre for all subsequent position queries.
            double k=ks[cursor];
            if(!onFace()&&skew[cursor]==0&&(shallow||earlier||k>=PI/1800)&&x>=edges[cursor]+12 && x<=edges[cursor+1]-12)
                return dd*(1-24*k*k);
            double m=(slope(x+12)-slope(x-12))/24;
            at(x);return m;
        }
        public double height(double x){at(x);return h;}
        public double slope(double x){at(x);return d;}
    }

    // Fixed field order for the versioned, app-private pause checkpoint.
    void checkpoint(Checkpoint c) throws java.io.IOException {
        rush=c.value(rush);
        pace=c.value(pace);
        spent=c.value(spent);
        recovered=c.value(recovered);
        slideAt=c.value(slideAt);
        valley=c.value(valley);
        crest=c.value(crest);
        lifting=c.value(lifting);
        pending=c.value(pending);
        boostedSlide=c.value(boostedSlide);
        cleanCoast=c.value(cleanCoast);
        hotCoast=c.value(hotCoast);
        soloCloud=c.value(soloCloud);
        boosts=c.value(boosts);
        links=c.value(links);
        boostLinks=c.value(boostLinks);
        clouds=c.value(clouds);
        cloudAward=c.value(cloudAward);
        cloudRuns=c.value(cloudRuns);
        landedArcs=c.value(landedArcs);
        cloudArcs=c.value(cloudArcs);
        chirps=c.value(chirps);
        voiceKind=c.value(voiceKind);
        answers=c.value(answers);
        lastAnswer=c.value(lastAnswer);
        callAt=c.value(callAt);
        replyAt=c.value(replyAt);
        lastChirp=c.value(lastChirp);
        launchUp=c.value(launchUp);
        voicedUp=c.value(voicedUp);
        incomingChain=c.value(incomingChain);
        impactLoss=c.value(impactLoss);
        voicedJump=c.value(voicedJump);
        primed=c.value(primed);
        cleanRelease=c.value(cleanRelease);
        inCloudJump=c.value(inCloudJump);
        celebrate=c.value(celebrate);
        freshBank=c.value(freshBank);
        x=c.value(x);
        y=c.value(y);
        vx=c.value(vx);
        vy=c.value(vy);
        speed=c.value(speed);
        time=c.value(time);
        air=c.value(air);
        clock=c.value(clock);
        high=c.value(high);
        travel=c.value(travel);
        peakSpeed=c.value(peakSpeed);
        wind=c.value(wind);
        lastAir=c.value(lastAir);
        jumps=c.value(jumps);
        clean=c.value(clean);
        chain=c.value(chain);
        maxChain=c.value(maxChain);
        gates=c.value(gates);
        bumps=c.value(bumps);
        points=c.value(points);
        stars=c.value(stars);
        letters=c.value(letters);
        streaks=c.value(streaks);
        extra=c.value(extra);
        paidMeters=c.value(paidMeters);
        entries=c.value(entries);
        mailValue=c.value(mailValue);
        landingValue=c.value(landingValue);
        doubleTime=c.value(doubleTime);
        longest=c.value(longest);
        currentDouble=c.value(currentDouble);
        crossingTick=c.value(crossingTick);
        seaSteps=c.value(seaSteps);
        crossing=c.value(crossing);
        seaStart=c.value(seaStart);
        shore=c.value(shore);
        trim=c.value(trim);
        seaTuck=c.value(seaTuck);
        onGround=c.value(onGround);
        held=c.value(held);
        free=c.value(free);
        over=c.value(over);
        race=c.value(race);
        flatTime=c.value(flatTime);
        brake=c.value(brake);
        cx=c.value(cx);
        cy=c.value(cy);
        tilt=c.value(tilt);
        grabX=c.value(grabX);
        grabY=c.value(grabY);
        first=c.value(first);
        eligibleArcs=c.value(eligibleArcs);
        eligible=c.value(eligible);
        factor=c.value(factor);
        diveBias=c.value(diveBias);
        c.array(terrain.taken);
    }
}

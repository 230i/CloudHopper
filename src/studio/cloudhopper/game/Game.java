package studio.cloudhopper.game;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.graphics.Canvas;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.media.MediaPlayer;
import java.util.Calendar;
import android.os.SystemClock;
import android.view.*;
import java.util.Locale;
import java.util.Random;
import static java.lang.Math.*;
import static studio.cloudhopper.game.Art.*;

final class Game extends View implements Flight.Listener,Choreographer.FrameCallback {
    static final int HOME=0,READY=1,RUN=2,PAUSE=3,STATS=4,OPTIONS=5,ANIMALS=6,BOOK=7,MISSIONS=8,MIX=9,SLEEP=10,BOARD=11;
    static final int[] CAPS={0,30,60,90,120,144};
    final Activity app;
    final SharedPreferences prefs;
    final Art a;
    Clouds skyBank;
    final Flight f=new Flight(true);
    final Nightfall rest=new Nightfall();
    boolean runSaved;
    float appliedVolume=.32f;
    final Journal journal=new Journal();
    final Special special=new Special();
    int bookTab,previewRank,sealPage;
    // Queue immutable goal IDs, even when a promotion has reset the card.
    final int[] notices=new int[Special.COUNT+1+Journal.COUNT*3];
    int noticeIn,noticeOut;
    double noticeStart;
    static final double WAKE=Departure.SECONDS;
    // Last take-off, in memory and only when practising in Free mode.
    // Reuse the stream. No map regeneration or shared leaderboard writes.
    static final class Practice extends java.io.ByteArrayOutputStream {
        final Checkpoint writer=new Checkpoint(null,new java.io.DataOutputStream(this));
        Practice(){super(32768);}
        Checkpoint reader(){
            return new Checkpoint(new java.io.DataInputStream(new java.io.ByteArrayInputStream(buf,0,count)),null);
        }
    }
    Practice practice;
    final Departure departure=new Departure();
    boolean fromHome;
    double waking;
    void wake(long now){
        change(RUN);lastSim=now;
        angle=(float)toDegrees(atan2(f.vy,f.vx))*.86f;
        wingPose=7;
        waking=f.classic()?WAKE:0;
    }
    void notifyGoal(int id){
        if(noticeIn==notices.length){
            if(noticeOut==0)return;
            System.arraycopy(notices,noticeOut,notices,0,noticeIn-noticeOut);
            noticeIn-=noticeOut;noticeOut=0;
        }
        if(noticeIn==noticeOut)noticeStart=f.time;
        notices[noticeIn++]=id;
    }
    void collectGoals(){
        int seals=special.mask;
        if(journal.update(f)|special.update(f)){
            progressModified=true;
            for(int i=0;i<3;i++)if((journal.completed&(1<<i))!=0)notifyGoal(-1-3*journal.changeRank-i);
            for(int i=0;i<Special.COUNT;i++)if(((special.mask^seals)&(1<<i))!=0)notifyGoal(4+i);
            if(journal.completed!=0||seals!=special.mask){persistJournal();refreshSnapshot=true;}
        }
    }
    final Records records=new Records();
    final CallTiming cadence=new CallTiming();
    final Daily challenge=new Daily();
    int mapDay,mask=CallTiming.ALL;
    boolean recordsPage;
    final Leaderboard board=new Leaderboard();
    final Leaderboard[] rankings={board,new Leaderboard(1),new Leaderboard(2),new Leaderboard(3),new Leaderboard(4)};
    final int[] positions=new int[rankings.length];
    int boardMode;
    Leaderboard shown(){return rankings[boardMode];}
    int boardPage,boardParent,lastRank;
    int journalParent;
    boolean restoring,restoringLegacy,priorWidths,oldCardHint;
    double lastBackup,releaseX;
    boolean releaseCue;
    int awardMask,oldMask;
    float tuckBlend,recoil;
    int[] audition=new int[20],previousClip=new int[5];
    
    boolean progressModified,refreshSnapshot,personalBest;
    double pointsTime=-10;
    int lastValue,awardKind;
    String awardText="";
    boolean awardHot;
    int extraIcon,awardSum,oldIcon,oldSum,oldExtra;
    String oldText="";
    boolean oldHot;
    double oldTime=-10,slipTime=-10,cloudDepth;
    private boolean forecastDown;
    private int forecastJump=-1;
    private double forecastX,forecastUntil;
    int boardDetail=-1;
    void slip(){
        slipTime=f.time;boost=0;doubleFlash=0;
        trailCount=min(8,trailCount);
    }
    void reward(int type,int raw){
        int delta=f.score()-f.scaled(f.meters()+f.points+f.extra-raw);
        boolean boosted=f.doubled()&&!(type==Flight.SMOOTH&&f.chain==3);
        boolean join=f.time-pointsTime<.45 && boosted==awardHot;
        if(!join&&f.time-pointsTime<.83){
            oldTime=max(pointsTime,f.time-.12);oldMask=awardMask;oldHot=awardHot;oldIcon=awardKind;oldExtra=extraIcon;
            oldSum=awardSum;oldText=awardText;
        }
        awardMask=(join?awardMask:0)|(1<<type);
        extraIcon=join?(type==awardKind?extraIcon:awardKind):0;
        awardSum=delta+(join?awardSum:0);
        lastValue=delta;awardKind=type;pointsTime=f.time;
        awardHot=boosted;awardText="+"+awardSum;
    }
    int[] played=new int[5];
    final Random rnd=new Random();
    final Choreographer scheduler=Choreographer.getInstance();
    SoundPool pool;
    MediaPlayer musicPlayer;
    final Lens lens=new Lens();
    final SceneFrame scene=new SceneFrame();
    final Pilot[] rivals={new Pilot(0),new Pilot(1)};
    boolean music,musicReady,raceChoice,marathon;
    String nightKey(){return marathon?"night9600":"night4800";}
    void raceLength(boolean longer){
        marathon=longer;
        daily=Safe.number(prefs,nightKey()+"Day",0);
        recordMs=Safe.number(prefs,nightKey()+"Ms",0);
    }
    void setDistance(int distance){
        f.finish=distance;for(Pilot p:rivals)p.runner.finish=distance;
    }
    int daily,recordMs,prevMs,savedStars,savedLetters,earnedStars,earnedLetters,recordChain,medals;
    int sections,won;
    float doubleFlash;
    double lastPickup,lastVoice,lastCloud=-10;
    float voicePitch=1,wingPose=8;
    int syllable,playingClip=-1,pendingPreview=-1;
    boolean voice;
    int voiceStream;
    final boolean[] loaded=new boolean[Calls.FILES.length];
    boolean waitingCall;int waitingKind;
    double waitUntil;
    static final int[] goals={30,5,3,1800,8,1};
    static int day(){
        Calendar c=new java.util.GregorianCalendar();
        return c.get(Calendar.YEAR)*10000+(c.get(Calendar.MONTH)+1)*100+c.get(Calendar.DAY_OF_MONTH);
    }
    int place(){
        int ahead=0;
        for(Pilot p:rivals){
            Flight r=p.runner;
            if(r.over&&(!f.over||r.time<f.time)||!r.over&&r.x>f.x)ahead++;
        }
        return ahead+1;
    }
    int value(int i){
        switch(i){case 0:return savedStars;case 1:return savedLetters;case 2:return recordChain;
            case 3:return best;case 4:return sections;default:return won;}
    }
    int medalCount(){
        int n=0;for(int i=0;i<goals.length;i++)if(value(i)>=goals[i])n++;return n;
    }
    int[] effects=new int[Calls.FILES.length];
    int state=HOME, under=HOME, animal, quality, limit, language, lang, best,freeBest, maxScore,prevBest;
    boolean active=false,down=false,freeChoice,vibe,sound,tips,slow,lowRam;
    int buttonsOnDown=-1;
    float w,h,mx,my,unit=1,side,top,bottom,cutL,cutR,cutT,cutB;
    boolean fixedLens;
    float zoom=1,cam=0,anim=0,angle=0,squash,dtSlow,boost;
    long lastSim,lastDraw,deadline,frameStamp;
    double remaining;
    float[] tx=new float[72],ty=new float[72],px=new float[72],py=new float[72],dx=new float[72],dy=new float[72],life=new float[72];
    int trailHead,trailCount,trailTick,pHead;
    int[] shades=new int[72];

    // Old or out-of-range display settings must not break a launch.
    int option(String name,int count){
        try{
            int n=Safe.number(prefs,name,0);
            return n>=0&&n<count?n:0;
        }catch(ClassCastException wrongType){return 0;}
    }
    private boolean disposed;
    void transferBoard(boolean save){
        if(app instanceof MainActivity)((MainActivity)app).selectBackup(save);
    }
    private int controlPointer=-1;
    float touchX,touchY;
    private boolean dragged;
    int growthStart(){return max(0,min(Journal.COUNT-10,previewRank-5));}
    private int pauseAction(float x,float y){
        if(near(x,y,mx,my+29,101,18))return 5;
        if(near(x,y,mx-105,my+77,99,32))return 1;
        if(near(x,y,mx+105,my+77,99,32))return 2;
        if(near(x,y,mx-97,my+143,85,25))return 3;
        if(near(x,y,mx+97,my+143,85,25))return 4;
        return 0;
    }
    Game(Activity context) {
        super(context);app=context;
        prefs=context.getSharedPreferences("cloud.hopper.preferences",Context.MODE_PRIVATE);
        // Permanent save generation, NOT a build number. Never bump for routine upgrades.
        // Clearing and marking use a single editor transaction before any game data is read.
        if(!prefs.contains("profileSince640")){
            prefs.edit().clear().putBoolean("profileSince640",true).apply();
        }
        records.load(prefs);for(Leaderboard table:rankings)table.load(prefs);
        for(int i=0;i<Special.COUNT;i++)special.restore(i,Safe.number(prefs,"seal"+i,0));
        journal.load(Safe.number(prefs,"roost",0),Safe.number(prefs,"card0",0),Safe.number(prefs,"card1",0),Safe.number(prefs,"card2",0));
        animal=option("pet",4);quality=option("quality",3); limit=option("fps",CAPS.length);
        language=option("locale",4);sound=Safe.flag(prefs,"effect",true);vibe=Safe.flag(prefs,"haptic",true);
        tips=Safe.flag(prefs,"hints",true);best=Safe.number(prefs,"best",0);freeBest=Safe.number(prefs,"freebest",0);maxScore=board.size==0?0:board.rows[0].score;
        raceLength(false);
        savedStars=Safe.number(prefs,"stars",0);savedLetters=Safe.number(prefs,"mail",0);
        recordChain=Safe.number(prefs,"chain",0);sections=Safe.number(prefs,"areas",0);won=Safe.number(prefs,"won",0);
        music=Safe.flag(prefs,"music",true);
        voice=Safe.flag(prefs,"voice",sound);
        mask=Safe.number(prefs,"calls."+animal,CallTiming.ALL)&CallTiming.ALL;
        // 0.6.24 stored its default as a choice. Start on the new natural
        // lens on the first 0.6.25 run, then honour changes on this version.
        fixedLens=Safe.flag(prefs,"cameraLockV2",false);
        setLanguage();
        ActivityManager am=(ActivityManager)context.getSystemService(Context.ACTIVITY_SERVICE);
        lowRam=am!=null && (am.isLowRamDevice()||am.getMemoryClass()<128);
        try {
            pool=new SoundPool.Builder().setMaxStreams(5).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
            pool.setOnLoadCompleteListener((source,id,status)->{
                if(source!=pool||status!=0)return;
                for(int i=0;i<effects.length;i++)if(effects[i]==id){
                    loaded[i]=true;
                    if(i==pendingPreview&&voice&&active){
                        for(int k=0;k<Calls.PER_PET;k++)
                            if(i==Calls.preview(animal,k,audition[animal*5+k])){
                                pendingPreview=-1;speak(true,k);break;
                            }
                    }
                    break;
                }
            });
            // Give the selected animal first access to the decoders.
            int selected=Calls.index(animal,0);
            for(int i=0;i<Calls.PER_PET;i++)loadClip(context,selected+i);
            for(int i=0;i<effects.length;i++)
                if(i<Calls.START||i>=Calls.alternate(animal,0)&&i<Calls.alternate(animal,0)+7)loadClip(context,i);
            // Load other companions after the first traversal, in small groups.
            postOnAnimation(new Runnable(){
                int next=Calls.START;
                @Override public void run(){
                    if(disposed||pool==null)return;
                    int count=0;
                    while(next<effects.length&&count<4){
                        if(effects[next]==0){loadClip(context,next);count++;}
                        next++;
                    }
                    if(next<effects.length)postOnAnimation(this);
                }
            });
        }catch(Exception ignored){if(pool!=null)pool.release();pool=null;}
        a=new Art(context,lowRam,true);
        final Context assets=context.getApplicationContext();
        final boolean small=lowRam;
        // Only publish completely decoded, immutable resources to the UI.
        Thread textures=new Thread(()->{
            try{
                android.graphics.Bitmap night=Art.nightImage(assets,small);
                if(night!=null)night.prepareToDraw();
                post(()->{if(!disposed){a.night=night;invalidate();}});
                Clouds bank=new Clouds(assets,small);
                bank.atlas.prepareToDraw();
                post(()->{if(!disposed){skyBank=bank;invalidate();}});
            }catch(RuntimeException|OutOfMemoryError unavailable){
                // Keep the low-cost twilight wash on memory-constrained devices.
            }
        },"CloudHopperTextures");
        textures.start();
        f.listener=this;prepareHome();
        setFocusable(true);setClickable(true);
        try(AssetFileDescriptor track=context.getAssets().openFd("breeze.ogg")){
            musicPlayer=new MediaPlayer();
            musicPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            musicPlayer.setDataSource(track.getFileDescriptor(),track.getStartOffset(),track.getLength());
            musicPlayer.setLooping(true);musicPlayer.setVolume(.32f,.32f);
            musicPlayer.setOnPreparedListener(mp->{if(!disposed&&mp==musicPlayer){musicReady=true;syncMusic();}});
            musicPlayer.setOnErrorListener((mp,w,e)->{if(mp==musicPlayer)musicReady=false;return true;});
            musicPlayer.prepareAsync();
        }catch(Exception ignored){if(musicPlayer!=null)musicPlayer.release();musicPlayer=null;}
        setOnApplyWindowInsetsListener((v,insets)->{
            DisplayCutout d=insets.getDisplayCutout();
            cutL=d==null?0:d.getSafeInsetLeft();cutR=d==null?0:d.getSafeInsetRight();
            cutT=d==null?0:d.getSafeInsetTop();cutB=d==null?0:d.getSafeInsetBottom();layoutGame();return insets;
        });
    }
    private void loadClip(Context context,int i){
        try(AssetFileDescriptor af=context.getAssets().openFd(Calls.FILES[i]+".wav")){
            effects[i]=pool.load(af,1);
        }catch(Exception ignored){effects[i]=0;}
    }
    private void setLanguage(){
        Locale locale=Locale.getDefault();
        lang=language;
        if(lang==0){
            String c=locale.getCountry();
            lang=!locale.getLanguage().equals("zh")?3:
                (c.equals("TW")||c.equals("HK")||c.equals("MO")||"Hant".equals(locale.getScript()))?2:1;
        }
    }
    String t(String s,String tr,String en){return lang==3?en:lang==2?tr:s;}
    void sound(int index,float volume){
        if(!catchingUp && sound && pool!=null && loaded[index])pool.play(effects[index],volume,volume,1,0,1);
    }
    void call(boolean preview){
        int kind=preview?Calls.LIFT:Calls.launch(f);
        if(preview){
            while(kind<Calls.PER_PET&&(mask&(1<<kind))==0)kind++;
            if(kind==Calls.PER_PET)return;
        }
        speak(preview,kind);
    }
    boolean speak(boolean preview,int kind){
        if(!preview&&catchingUp)return false;
        int clip=preview?Calls.preview(animal,kind,audition[animal*5+kind]):Calls.index(animal,kind);
        if(!preview){
            int variant=Calls.phrase(f,animal,kind,played[kind],previousClip[kind]);
            if(loaded[variant])clip=variant;
        }
        if(pool==null||!voice||!active)return false;
        if(effects[clip]==0){if(preview){stopVoice();pendingPreview=clip;}return false;}
        if(!preview&&(!cadence.allow(f,kind,mask)||!cadence.character(f,animal,kind)))return false;
        if(!loaded[clip]){
            if(preview){stopVoice();pendingPreview=clip;}
            else if(!waitingCall&&kind<=Calls.CLOUD){
                waitingCall=true;waitingKind=kind;waitUntil=f.time+.069;
            }
            return false;
        }
        stopVoice();
        syllable=kind;playingClip=clip;voicePitch=preview?1:Calls.rate(f,kind);
        float gain=preview?.42f:Calls.gain(f,kind);
        if(!preview){
            float accent=sn(f.jumps*2.38+played[kind]*1.57);
            voicePitch=max(.90f,min(1.12f,voicePitch+.017f*accent));
            gain*=.91f+.055f*accent;
            if(animal==2){
                if(clip==Calls.index(2,Calls.STREAK))gain*=.82f;
                gain*=kind==Calls.IMPACT?.49f:kind==Calls.STREAK?.67f:.78f;
                voicePitch=max(.91f,min(1.025f,voicePitch-.028f));
            }
            if(animal==1&&kind==Calls.HIGH)gain*=.86f;
            if(animal==3&&kind==Calls.LIFT)gain*=.90f;
        }
        if(preview&&animal==2)gain*=kind==Calls.IMPACT?.48f:kind==Calls.STREAK?.60f:.77f;
        fadeStart=-1;voiceGain=gain;
        voiceStream=pool.play(effects[clip],gain,gain,3,0,voicePitch);
        if(voiceStream==0){playingClip=-1;return false;}
        if(preview)audition[animal*5+kind]++;
        else{
            previousClip[kind]=clip;
            cadence.accepted(f,kind,clip);
            lastVoice=f.time;played[kind]++;
            cadence.until=f.time+Calls.duration(clip)/voicePitch;
        }
        return true;
    }
    double fadeStart=-1;
    float voiceGain;
    void quietCall(int k){
        int clip=Calls.alternate(animal,k);
        if(!voice||pool==null||!active||!loaded[clip]||mask==0)return;
        stopVoice();syllable=k;playingClip=clip;voicePitch=1;
        voiceStream=pool.play(effects[clip],.23f,.23f,2,0,1);
    }
    boolean endPhrase(boolean pressed){
        if(!Calls.interrupted(f,syllable,pressed))return false;
        // Preserve a short voiced syllable across the apex, with an
        // immediate response on impact. Do not trigger a second sample.
        if(f.onGround)return true;
        if(syllable==Calls.STREAK)return f.time-lastVoice>.125;
        if(syllable!=Calls.CLOUD)return true;
        return f.time-lastVoice>=(animal==2?.163:.146);
    }
    void syncVoice(){
        if(voiceStream==0||pool==null||state!=RUN)return;
        if(syllable>=Calls.WAKE){if(waking<=0)stopVoice();return;}
        if(f.time>=cadence.until){stopVoice();return;}
        if(fadeStart<0&&endPhrase(inputCount>0?f.held:down))fadeStart=f.time;
        if(fadeStart>=0){
            float v=voiceGain*(1-Daylight.ease((f.time-fadeStart)/(syllable==Calls.CLOUD?.104:.079)));
            if(v<.002f){cadence.until=f.time;stopVoice();}
            else pool.setVolume(voiceStream,v,v);
        }
    }
    void stopVoice(){
        if(pool!=null&&voiceStream!=0)pool.stop(voiceStream);
        fadeStart=-1;waitingCall=false;voiceStream=0;pendingPreview=playingClip=-1;
    }
    float beak(){
        if(!voice||voiceStream==0||syllable>=Calls.WAKE||fadeStart>=0||
            (syllable!=Calls.IMPACT&&(down||f.onGround)))return 0;
        return Calls.envelope(playingClip,(f.time-lastVoice)*voicePitch);
    }
    void musicLevel(float v){
        if(musicReady&&musicPlayer!=null && abs(appliedVolume-v)>.001f){
            try{musicPlayer.setVolume(v,v);appliedVolume=v;}
            catch(IllegalStateException lostPlayer){musicReady=false;}
        }
    }
    void syncMusic(){
        if(musicReady&&musicPlayer!=null){
            musicLevel(atRest()?rest.volume():.32f);
            boolean play=active&&music&&state!=PAUSE&&!(state==MISSIONS&&journalParent==PAUSE)&&!(state==OPTIONS&&under==PAUSE);
            if(!musicReady)return;
            try{
                boolean playing=musicPlayer.isPlaying();
                if(play&&!playing)musicPlayer.start();
                if(!play&&playing)musicPlayer.pause();
            }catch(IllegalStateException lostPlayer){musicReady=false;}
        }
    }
    void savePrefs(){
        prefs.edit().putInt("pet",animal).putInt("quality",quality).putInt("fps",limit).putInt("locale",language)
             .putBoolean("cameraLockV2",fixedLens).putBoolean("voice",voice).putBoolean("music",music).putBoolean("effect",sound).putBoolean("haptic",vibe).putBoolean("hints",tips).apply();
    }
    void persistJournal(){
        if(!progressModified)return;
        android.content.SharedPreferences.Editor edit=prefs.edit().putInt("roost",journal.rank).putInt("card0",journal.best[0])
            .putInt("card1",journal.best[1]).putInt("card2",journal.best[2]);
        for(int i=0;i<Special.COUNT;i++)edit.putInt("seal"+i,special.best[i]);
        edit.apply();
        progressModified=false;
    }
    void saveRun(){
        if(runSaved)return;
        if(f.over)runSaved=true;
        if(f.over&&f.classic()){
            for(int i=0;i<rankings.length;i++)positions[i]=rankings[i].submit(f,animal,mapDay,prefs);
            lastRank=positions[0];
        }
        records.save(f,prefs);
        collectGoals();
        persistJournal();
        if(f.race){
            if(f.over){
                int ms=(int)round(f.time*1000);
                if(recordMs==0||ms<recordMs)recordMs=ms;
                int pb=Safe.number(prefs,nightKey()+"All",prevMs);
                prefs.edit().putInt(nightKey()+"."+daily,recordMs)
                    .putInt(nightKey()+"Day",daily).putInt(nightKey()+"Ms",recordMs)
                    .putInt(nightKey()+"All",pb==0?recordMs:min(pb,recordMs)).apply();
                if(place()==1)won++;
            }
        }else if(f.free)freeBest=max(f.meters(),freeBest);
        else{best=max(f.meters(),best);if(f.over){personalBest=f.score()>maxScore;maxScore=max(maxScore,f.score());}}
        // Replaying a practice arc cannot debit or farm the lifetime totals.
        savedStars+=max(0,f.stars-earnedStars);savedLetters+=max(0,f.letters-earnedLetters);
        earnedStars=max(earnedStars,f.stars);earnedLetters=max(earnedLetters,f.letters);
        recordChain=max(f.maxChain,recordChain);
        sections=max(f.gates,sections);
        prefs.edit().putInt("freebest",freeBest).putInt("best",best).putInt("score",max(maxScore,Safe.number(prefs,"score",0)))
            .putInt("chain",recordChain).putInt("won",won)
            .putInt("areas",sections).putInt("stars",savedStars).putInt("mail",savedLetters).apply();
    }
    void dispose(){
        if(disposed)return;
        focus(false);disposed=true;musicReady=false;
        if(musicPlayer!=null){musicPlayer.release();musicPlayer=null;}
        if(pool!=null){pool.release();pool=null;}
    }
    void focus(boolean value){
        if(disposed)return;
        if(!value){
            controlPointer=-1;down=false;buttonsOnDown=-1;stopVoice();
            if(active&&state==RUN)pause();
            else if(active&&(state==PAUSE||(state==OPTIONS&&under==PAUSE)||(state==MISSIONS&&journalParent==PAUSE)))ResumeRun.save(this);
            scheduler.removeFrameCallback(this);active=false;
            if(pool!=null)pool.autoPause();
        }else if(!active){
            active=true;deadline=lastDraw=0;lastSim=SystemClock.uptimeMillis();refreshLoop();
        }
        syncMusic();
    }
    @Override protected void onSizeChanged(int width,int height,int oldWidth,int oldHeight){layoutGame();}
    void layoutGame(){
        int width=getWidth(),height=getHeight();if(width==0||height==0)return;
        float safeWidth=max(1,width-2*max(cutL,cutR));
        float safeHeight=max(1,height-2*max(cutT,cutB));
        unit=max(.01f,min(safeHeight/540f,safeWidth/770f));w=width/unit;h=height/unit;mx=w*.5f;my=h*.5f;
        side=max(24,max(cutL,cutR)/unit+10);top=max(16,cutT/unit+6);bottom=max(18,cutB/unit+4);
        // The world fills the glass while controls respect symmetric hardware cutouts.
        // A folded window can resize mid-gesture. Never activate a menu in the new position.
        buttonsOnDown=-1;dragged=true;
        invalidate();
    }
    int drawFrames,drawRate;long drawStart;
    float refresh=60,lastHz;
    int priorDiv;
    static int divisor(float hz,int cap){
        if(cap==0||hz<=0)return 1;
        return max(1,(int)ceil((hz-.6f)/cap));
    }
    private void refreshLoop(){
        scheduler.removeFrameCallback(this);
        if(active&&(state==HOME||state==RUN||state==READY||state==SLEEP||state==ANIMALS))
            scheduler.postFrameCallback(this);
    }
    @Override public void doFrame(long stamp){
        if(!active)return;
        if(state==PAUSE||state==STATS||state==OPTIONS||state==BOOK||state==BOARD||state==MISSIONS||state==MIX){
            return;
        }
        Display display=getDisplay();
        if(display!=null)refresh=display.getRefreshRate();
        int fps=state==RUN?CAPS[limit]:state==SLEEP?(rest.ready()?15:limit==1?30:60):30;
        if(state==RUN&&fps==0&&lowRam)fps=60;
        int div=divisor(refresh,fps);
        if(div!=priorDiv||abs(refresh-lastHz)>.6f){deadline=0;lastHz=refresh;}
        priorDiv=div;
        // If the display declined a mode switch, present every Nth vsync
        // rather than alternating short and long intervals.
        long period=div==1?0:round(1e9*div/refresh);
        if(period==0||deadline==0||stamp+500000>=deadline){
            if(period==0)deadline=0;
            else deadline=(deadline==0||stamp-deadline>period?stamp:deadline)+period;
            frameStamp=stamp;invalidate();
        }
        scheduler.postFrameCallback(this);
    }
    void requestRate(){
        Display display=getDisplay();if(display==null)return;
        int fps=CAPS[limit];if(fps==0&&lowRam)fps=60;
        float wanted=0,peak=0;
        Display.Mode at=display.getMode();
        if(at==null)return;
        for(Display.Mode m:display.getSupportedModes()){
            if(m.getPhysicalWidth()!=at.getPhysicalWidth()||m.getPhysicalHeight()!=at.getPhysicalHeight())continue;
            peak=max(peak,m.getRefreshRate());
            float rate=m.getRefreshRate();
            if(fps>0&&abs(wanted-fps)>=.6f&&(abs(rate-fps)<.6f||
                    rate/divisor(rate,fps)>wanted/divisor(wanted,fps)+.1f))wanted=rate;
        }
        WindowManager.LayoutParams lp=app.getWindow().getAttributes();
        float target=state==RUN?(fps==0||wanted==0?peak:wanted):0;
        if(lp.preferredRefreshRate!=target){
            lp.preferredRefreshRate=target;
            app.getWindow().setAttributes(lp);
        }
    }
    void change(int next){
        if(next!=RUN||state!=RUN)stopVoice();
        if(!restoring&&(next==READY||next==SLEEP||next==STATS||next==HOME))ResumeRun.clear(prefs);
        state=next;drawFrames=0;drawStart=0;lastDraw=0;deadline=frameStamp=0;buttonsOnDown=-1;down=false;
        refreshLoop();
        setKeepScreenOn(state==RUN || state==READY || (state==SLEEP&&!rest.ready()));
        lastSim=SystemClock.uptimeMillis();
        requestRate();syncMusic();invalidate();
    }
    void practiceState(Checkpoint c)throws java.io.IOException{
        f.checkpoint(c);f.motionState(c);lens.checkpoint(c);cadence.checkpoint(c);
        f.heldRoll=c.value(f.heldRoll);f.steered=c.value(f.steered);f.pressed=c.value(f.pressed);
        angle=c.value(angle);wingPose=c.value(wingPose);tuckBlend=c.value(tuckBlend);
    }
    boolean canRetry(){return f.free&&state==PAUSE&&practice!=null&&practice.size()>0;}
    void retryHill(){
        if(!canRetry())return;
        try{practiceState(practice.reader());}
        catch(java.io.IOException invalid){practice.reset();start(true,false);return;}
        lens.setFixed(fixedLens,f);scene.reset(f,lens);
        zoom=(float)scene.scale;cam=(float)scene.origin-270;
        remaining=0;inputHead=inputCount=0;
        lastBackup=f.time;trailHead=trailCount=trailTick=0;java.util.Arrays.fill(life,0);
        doubleFlash=squash=recoil=boost=0;forecastJump=-1;pointsTime=oldTime=slipTime=-10;
        cloudDepth=0;lastCloud=lastVoice=lastPickup=-10;stopVoice();
        change(RUN);ResumeRun.save(this);
    }
    void start(boolean free,boolean race){start(free,race,day());}
    void start(boolean free,boolean race,int routeDay){
        if(free&&practice==null)practice=new Practice();
        if(practice!=null)practice.reset();
        persistJournal();rest.reset();runSaved=false;freeChoice=free;raceChoice=race;prevBest=free?freeBest:best;
        medals=medalCount();earnedStars=earnedLetters=0;
        if(race){
            if(daily!=routeDay){
                if(daily>0&&recordMs>0){
                    int pb=Safe.number(prefs,nightKey()+"All",recordMs);
                    prefs.edit().putInt(nightKey()+"."+daily,recordMs).putInt(nightKey()+"All",(pb==0?recordMs:min(pb,recordMs))).apply();
                }
                daily=routeDay;recordMs=Safe.number(prefs,nightKey()+"."+daily,0);
            }

            prevMs=recordMs;
        }
        mapDay=routeDay;
        oldCardHint=false;
        f.terrain.widthVersion(restoring&&priorWidths);
        f.terrain.layout(restoring&&restoringLegacy);
        if(race)for(Pilot p:rivals)p.runner.terrain.layout(f.terrain.legacy);
        f.reset(race?daily:free?719L:DayRoute.seed(mapDay),free,race);
        if(race)for(Pilot p:rivals){
            p.runner.terrain.copyCourse(f.terrain);
            p.reset(daily);
        }
        if(race)setDistance(marathon?Flight.LONG_FINISH:Flight.FINISH);
        if(f.classic()){
            a.dayOffset=DayRoute.first(mapDay);
            beginChallenge(mapDay);
        }
        forecastJump=-1;lastRank=0;records.begin(f);cadence.reset();
        fromHome=false;waking=0;noticeOut=noticeIn=0;special.begin();journal.begin(f);lens.reset(fixedLens);scene.reset(f,lens);zoom=(float)lens.scale;cam=(float)lens.origin-270;
        personalBest=refreshSnapshot=false;extraIcon=awardSum=0;pointsTime=oldTime=slipTime=-10;cloudDepth=0;java.util.Arrays.fill(played,0);lastCloud=lastVoice=-10;lastPickup=-9;wingPose=8;doubleFlash=0;squash=boost=angle=0;
        trailTick=trailCount=trailHead=pHead=0;java.util.Arrays.fill(life,0);
        awardMask=oldMask=0;tuckBlend=recoil=0;lastBackup=0;
        remaining=0;inputHead=inputCount=0;slow=false;dtSlow=0;
        change(READY);
    }
    boolean atRest(){return state==SLEEP||(state==BOARD&&boardParent==SLEEP)||(state==MISSIONS&&journalParent==SLEEP);}
    void pause(){if(state==RUN){
        // Retire only timestamped input already received. New gestures must
        // never be used to fill the gap while paused.
        if(inputCount>0)advance(inputCount,true);
        if(state!=RUN)return;
        remaining=max(0,remaining);inputHead=inputCount=0;
        scene.sample(f,lens,1);zoom=(float)scene.scale;cam=(float)scene.origin-270;
        saveRun();change(PAUSE);ResumeRun.save(this);
    }}
    void finish(){
        if(state!=RUN&&state!=PAUSE)return;
        saveRun();
        if(f.classic()&&f.over){
            rest.reset();lastDraw=0;
            scene.sample(f,lens,1);
            zoom=(float)scene.scale;cam=(float)scene.origin-270;
            float gap=(float)(f.terrain.height(scene.cx)-scene.cy-Flight.BODY*Math.hypot(1,f.terrain.d));
            rest.place(f.onGround?0:gap*zoom/h,journal.advanced);
            change(SLEEP);
        }else change(STATS);
    }
    float resultScale(){return Nightfall.scale(w,h,side,top,bottom);}
    void tickRest(float dt){
        if(state!=SLEEP||!active)return;
        boolean ready=rest.ready();double prior=rest.age;
        rest.tick(dt,true);
        if(prior<rest.land+.09&&rest.age>=rest.land+.09)quietCall(Calls.REST);
        if(!ready&&rest.ready()){buttonsOnDown=-1;setKeepScreenOn(false);deadline=0;}
    }
    void prepareHome(){
        f.terrain.widthVersion(false);f.terrain.layout(false);mapDay=day();a.dayOffset=DayRoute.first(mapDay);
        f.reset(DayRoute.seed(mapDay),false);
        lens.reset(fixedLens);scene.reset(f,lens);
        zoom=(float)lens.scale;cam=(float)lens.origin-270;
        waking=0;fromHome=false;trailCount=0;boost=0;lastCloud=-10;
        java.util.Arrays.fill(life,0);
    }
    void home(){prepareHome();change(HOME);}
    boolean back(){
        switch(state){
            case RUN:pause();break;
            case PAUSE:change(RUN);break;
            case BOARD:if(boardDetail>=0){boardDetail=-1;invalidate();}else change(boardParent);break;
            case MISSIONS:change(journalParent);break;
            case MIX:change(ANIMALS);break;
            case BOOK:if(recordsPage){recordsPage=false;invalidate();break;}prefs.edit().putInt("read",medalCount()).apply();home();break;
            case OPTIONS:case ANIMALS:change(under);break;
            case SLEEP:if(rest.ready())home();break;
            case STATS:case READY:home();break;
            default:return false;
        }
        return true;
    }
    boolean near(float x,float y,float cx,float cy,float rx,float ry){
        return abs(x-cx)<=rx&&abs(y-cy)<=ry;
    }
    float leftPet(){return max(side+90,min(w*.154f,217));}
    float actionY(){return my+min(205,132+.32f*max(0,h-top-bottom-506));}
    float panelRow(int i){return my-148+i*37;}
    float petSlot(int i){return mx+(i-1.5f)*148;}
    void key(boolean press){
        if(press && state==HOME){start(false,false);fromHome=true;}
        if(press&&state==READY)wake(SystemClock.uptimeMillis());
        if(state==RUN){simulate(SystemClock.uptimeMillis());down=state==RUN&&press;}
    }
    @Override public boolean onTouchEvent(android.view.MotionEvent e){
        int event=e.getActionMasked();
        if(disposed||unit<=0)return true;
        // A second finger must neither extend a dive nor activate a menu
        // button on release. Only the first contact owns this gesture.
        if(event==MotionEvent.ACTION_CANCEL || (event==MotionEvent.ACTION_POINTER_UP
                && e.getPointerId(e.getActionIndex())==controlPointer)){
            if(state==RUN)simulate(e.getEventTime());
            down=false;controlPointer=-1;buttonsOnDown=-1;return true;
        }
        if(event==MotionEvent.ACTION_MOVE){
            if(buttonsOnDown==state&&state!=RUN){
                int i=e.findPointerIndex(controlPointer);
                if(i<0||abs(e.getX(i)/unit-touchX)>17||abs(e.getY(i)/unit-touchY)>17)dragged=true;
            }
            return true;
        }
        if(event==MotionEvent.ACTION_DOWN)controlPointer=e.getPointerId(0);
        else if(event!=MotionEvent.ACTION_UP||e.getPointerId(0)!=controlPointer)return true;
        else controlPointer=-1;
        float x=e.getX()/unit,y=e.getY()/unit;
        if(event==MotionEvent.ACTION_DOWN){
            dragged=false;touchX=x;touchY=y;
            if(state==HOME&&near(x,y,leftPet(),my-24,90,74)){start(false,false);fromHome=true;}
            buttonsOnDown=state==SLEEP&&!rest.ready()?-1:state;
            if(state==SLEEP&&!rest.ready()&&rest.age>=rest.land+.10){
                rest.age=Nightfall.READY+rest.delay();setKeepScreenOn(false);deadline=0;invalidate();return true;
            }
            if(state==READY||state==RUN){
                if(state==READY&&f.race&&near(x,y,mx,my-179,152,29))return true;
                if(state==READY&&f.classic()&&near(x,y,mx,my-172,126,24))return true;
                if(near(x,y,w-side-28,top+28,40,40)){
                    if(state==RUN){simulate(e.getEventTime());if(state!=RUN)return true;pause();}else home();sound(0,.5f);return true;
                }
                requestUnbufferedDispatch(e);
                if(state==READY)wake(e.getEventTime());
                simulate(e.getEventTime());down=state==RUN;syncVoice();
            }
            return true;
        }
        if(event==MotionEvent.ACTION_UP){
            if(state==RUN){simulate(e.getEventTime());down=false;}
            else if(buttonsOnDown==state&&!dragged&&abs(x-touchX)<=17&&abs(y-touchY)<=17
                    &&((state!=PAUSE&&state!=STATS)||pauseAction(x,y)==pauseAction(touchX,touchY))){
                tap(x,y);performClick();
            }
            buttonsOnDown=-1;
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    void beginChallenge(int date){
        challenge.begin(date,(Safe.number(prefs,"dailyStamp",0)==date||Safe.number(prefs,"daily."+date,0)==1));
    }
    void openBoard(){
        boardMode=0;boardDetail=-1;boardParent=state;boardPage=state==SLEEP&&lastRank>0?(lastRank-1)/5:0;change(BOARD);
    }
    void openJournal(){
        if(state==HOME)beginChallenge(day());
        bookTab=sealPage=0;previewRank=journal.rank;journalParent=state;change(MISSIONS);
    }
    void tap(float x,float y){
        switch(state){
            case READY:
                if(f.race&&near(x,y,mx,my-179,152,29)){
                    boolean longer=x>=mx;
                    if(marathon!=longer){raceLength(longer);start(false,true);}
                }else if(f.classic()&&near(x,y,mx,my-172,126,24))openJournal();else return;
                break;
            case MISSIONS:
                if(near(x,y,mx+278,my-174,35,35)||!near(x,y,mx,my,319,211))change(journalParent);
                else if(near(x,y,mx-9,my-167,252,29)){
                    bookTab=x<mx-94?0:x<mx+76?1:2;previewRank=journal.rank;invalidate();
                }else if(bookTab==1&&near(x,y,mx,my+96,155,23)){
                    int pages=Special.COUNT/Special.PAGE;
                    if(Math.abs(x-mx)<52)sealPage=Math.max(0,Math.min(pages-1,1+Math.round((x-mx)/34)));
                    else sealPage=(sealPage+(x<mx?-1:1)+pages)%pages;
                    invalidate();
                }else if(bookTab==2&&near(x,y,mx,my+83,247,25)){
                    previewRank=max(0,min(Journal.COUNT,round((x-mx)/43)+5+growthStart()));invalidate();
                }else if(bookTab==2&&near(x,y,mx,my-40,253,84)){
                    previewRank=max(0,min(Journal.COUNT,previewRank+(x<mx?-1:1)));invalidate();
                }else if(journalParent==HOME&&near(x,y,mx,my+154,122,29))start(false,false);
                else return;
                break;
            case HOME:
                if(near(x,y,w-side-28,top+28,39,38)){under=HOME;change(OPTIONS);}
                else if(near(x,y,side+28,top+28,39,38)){under=HOME;change(ANIMALS);}
                else if(near(x,y,side+96,top+28,33,38)){recordsPage=false;change(BOOK);}
                else if(near(x,y,side+186,top+28,54,33))openJournal();
                else if(near(x,y,side+279,top+28,34,36))openBoard();
                else if(near(x,y,w-side-111,top+31,41,37)){openJournal();bookTab=2;}
                else if(near(x,y,mx-220,actionY(),107,42))start(false,false);
                else if(near(x,y,mx,actionY(),107,42))start(true,false);
                else if(near(x,y,mx+220,actionY(),107,42))start(false,true);
                else return;
                break;
            case BOOK:
                prefs.edit().putInt("read",medalCount()).apply();
                if(near(x,y,mx+278,my-174,35,35)||!near(x,y,mx,my,319,212))home();
                else if(near(x,y,mx,my+168,recordsPage?119:92,28)){recordsPage=!recordsPage;invalidate();}
                else return;
                break;
            case BOARD:
                if(boardDetail>=0){boardDetail=-1;invalidate();break;}
                if(near(x,y,mx-10,my-170,248,22)){
                    boardMode=max(0,min(4,round((x-mx+210)/100)));
                    boardPage=boardParent==SLEEP&&positions[boardMode]>0?(positions[boardMode]-1)/5:0;
                    invalidate();break;
                }
                if(boardMode==0&&boardParent==HOME&&near(abs(x-mx),y,216,my+166,51,24)){
                    transferBoard(x<mx);return;
                }
                int picked=Math.round((y-my+84)/48);
                if(picked>=0&&picked<5&&picked+boardPage*5<shown().size&&near(x,y,mx,my-84+picked*48,288,22)){
                    boardDetail=picked+boardPage*5;invalidate();break;
                }
                if(near(x,y,mx+278,my-174,35,35)||!near(x,y,mx,my,319,212))change(boardParent);
                else if(shown().pages()>1&&near(abs(x-mx),y,100,my+166,45,26)){
                    boardPage=(boardPage+(x<mx?-1:1)+shown().pages())%shown().pages();invalidate();
                }
                else return;
                break;
            case SLEEP:
                float k=resultScale();
                if(rest.ready()&&near(x,y,mx+Nightfall.X*k,my-95*k,192*k,57*k)){openBoard();break;}
                int hit=rest.hit((x-mx)/k,(y-my)/k);
                if(hit==1)openJournal();
                else if(hit==2)start(false,false);
                else if(hit==3)home();
                else return;
                break;
            case PAUSE:case STATS:
                if(canRetry()&&near(x,y,mx,my+29,101,18))retryHill();
                else if(f.classic()&&near(x,y,mx,my+29,101,18))openJournal();
                else if(near(x,y,mx-105,my+77,99,32)){if(state==PAUSE)change(RUN);else start(freeChoice,raceChoice);}
                else if(near(x,y,mx+105,my+77,99,32)){if(state==PAUSE)finish();else home();}
                else if(state==PAUSE&&near(x,y,mx-97,my+143,85,25)){under=PAUSE;change(OPTIONS);}
                else if(state==PAUSE&&near(x,y,mx+97,my+143,85,25))start(freeChoice,raceChoice);
                else return;
                break;
            case OPTIONS:
                if(near(x,y,mx+227,my-191,36,35)||!near(x,y,mx,my,265,230)){change(under);break;}
                int row=Math.round((y-panelRow(0))/37f);
                if(row<0||row>8||abs(y-panelRow(row))>18.5f)return;
                switch(row){
                    case 0:language=(language+1)%4;setLanguage();break;
                    case 1:quality=(quality+1)%3;break;
                    case 2:limit=(limit+1)%CAPS.length;break;
                    case 3:tips=!tips;break;
                    case 4:sound=!sound;break;
                    case 6:music=!music;syncMusic();break;
                    case 7:
                        voice=!voice;
                        if(voice)call(true);else stopVoice();
                        savePrefs();invalidate();return;
                    case 8:
                        fixedLens=!fixedLens;
                        if(under==HOME)prepareHome();
                        if(under==PAUSE){
                            lens.setFixed(fixedLens,f);scene.reset(f,lens);
                            zoom=(float)lens.scale;cam=(float)lens.origin-270;
                        }
                        break;
                    case 5:vibe=!vibe;if(vibe&&!catchingUp)performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);break;
                }
                savePrefs();invalidate();break;
            case MIX:
                if(near(x,y,mx+278,my-174,35,35)||!near(x,y,mx,my,319,212)){
                    change(ANIMALS);return;
                }
                if(near(x,y,mx,my+168,132,23)){
                    mask=CallTiming.ALL;prefs.edit().putInt("calls."+animal,mask).apply();
                    stopVoice();invalidate();return;
                }
                int action=round((y-my+96)/53f);
                if(action<0||action>=Calls.PER_PET||abs(y-my+96-53*action)>24||abs(x-mx)>266)return;
                if(x>=mx+90){
                    mask^=1<<action;
                    prefs.edit().putInt("calls."+animal,mask).apply();
                    stopVoice();
                    if((mask&(1<<action))!=0)speak(true,action);
                }else speak(true,action);
                invalidate();return;
            case ANIMALS:
                if(near(x,y,mx,my+124,131,28)){change(MIX);return;}
                if(near(x,y,mx+278,my-125,35,35)||!near(x,y,mx,my,319,163)){change(HOME);break;}
                for(int i=0;i<4;i++)if(near(x,y,petSlot(i),my+12,72,92)){
                    animal=i;mask=Safe.number(prefs,"calls."+animal,CallTiming.ALL)&CallTiming.ALL;
                    savePrefs();change(HOME);if(voice)call(true);else sound(0,.4f);return;
                }
                return;
            default:return;
        }
        sound(0,.43f);
    }
    @Override public void event(int type){
        // Keep routine slope contacts quiet.
        if(type==Flight.CHIRP){call(false);return;}
        if(type==Flight.ANSWER){speak(false,Calls.CLOUD);return;}
        if(type==Flight.CLOUD){cloudDepth=0;lastCloud=f.time;reward(type,f.cloudAward);return;}
        
        if(type==Flight.STAR){
            if(f.time-lastPickup>.68&&doubleFlash<=0&&f.time>cadence.until+.21)sound(1,.11f);
            lastPickup=f.time;burst(3,true,true);return;
        }
        if(type==Flight.LETTER){
            reward(type,f.mailValue);burst(21,true,true);if(doubleFlash<=0&&f.time>cadence.until+.34)sound(2,.16f);return;
        }
        if(type==Flight.DOUBLE){
            doubleFlash=1.17f;burst(24,true);
            if(!speak(false,Calls.STREAK)&&f.time>cadence.until+.18)sound(3,.145f);return;
        }
        if(type==Flight.DEPART){
            lastCloud=-10;waitingCall=false;burst(10,true);return;
        }
        if(type==Flight.ARRIVE){
            refreshSnapshot=true;oldCardHint=false;
            if(!f.shoreBump&&f.time>cadence.until+.35)sound(4,.10f);burst(10,true);return;
        }
        if(type==Flight.WIND)return;
        if(type==Flight.GUST){reward(type,f.doubled()?40:20);burst(6,false);return;}
        if((type==Flight.TOUCH||type==Flight.BUMP)&&f.incomingChain>=3&&!f.doubled())slip();
        if(type==Flight.CONTACT||type==Flight.BUMP||type==Flight.TOUCH)
            recoil=(float)Flight.bound(f.impactLoss/1150,.06,1);
        if(type==Flight.CONTACT){squash=(float)(.045+.047*Flight.bound(f.impactLoss/400,0,1));burst(5,false);return;}
        if(type==Flight.LIFT){recoil*=.20f;burst(6,false);return;}
        if(f.onGround)squash=type==Flight.BUMP?.135f+.060f*(float)Flight.bound(f.impactLoss/850,0,1):.075f;
        if(type==Flight.SMOOTH){
            if(f.chain==4)doubleFlash=max(doubleFlash,.92f);
            burst(f.chain==4?21:14,true);boost=.74f;
            if(!f.crossing)reward(type,f.landingValue);
            if(vibe&&!catchingUp)performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }else if(type==Flight.BUMP){
            if(f.lastAir>.62)speak(false,Calls.IMPACT);
            burst(10,false);
            if(vibe&&!catchingUp)performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        }else burst(6,false);
    }
    void burst(int count,boolean gleam){
        burst(count,gleam,false);
    }
    void burst(int count,boolean gleam,boolean pickup){
        if(!a.rich)count/=2;
        for(int i=0;i<count;i++){
            int k=pHead;pHead=(pHead+1)%px.length;
            px[k]=(float)(pickup?f.grabX:f.x);py[k]=(float)(pickup?f.grabY:f.y-6);
            dx[k]=rnd.nextFloat()*300-123;dy[k]=-rnd.nextFloat()*290-35;
            life[k]=.24f+rnd.nextFloat()*.32f;
            shades[k]=gleam?((i&1)==0?GOLD:PAPER):(i%2==0?0xffeff694:0xfff9c15c);
        }
    }
    boolean catchingUp;
    final boolean[] queued=new boolean[110];
    int inputHead,inputCount;
    private static double easingContact(Flight r){
        if(r.vy<85||r.crossing)return 0;
        return 1-Daylight.ease((r.terrain.height(r.x)-r.y)/max(65,r.vy*.145));
    }
    void simulate(long now){
        if(state!=RUN||now<=lastSim)return;
        double elapsed=(now-lastSim)*.001;
        // A background-length stall resumes under user control. Short stalls keep
        // every input and tick, suppressing time-expired sounds during catch-up.
        if(elapsed>=.45||remaining+elapsed>=.45){lastSim=now;pause();return;}
        lastSim=now;
        if(waking>0){
            double dt=min(elapsed,waking);
            double before=waking;
            waking-=dt;elapsed-=dt;
            if(before>WAKE-.089&&waking<=WAKE-.089&&waking>.245)quietCall(Calls.WAKE);
            if(waking>0)return;
        }
        // Queue the whole sub-threshold interval, including 301..449 ms.
        remaining+=elapsed;
        advance(24,false);
    }
    private void advance(int budget,boolean draining){
        // Sample held state on the input timeline. Older debt must keep
        // its original input even if a release arrives while catching up.
        int pendingSteps=(int)floor((remaining+1e-12)/Flight.STEP);
        while(inputCount<pendingSteps){
            queued[(inputHead+inputCount)%queued.length]=down;
            inputCount++;
        }
        while(remaining+1e-12>=Flight.STEP&&!f.over&&budget-->0){
            remaining-=Flight.STEP;
            scene.save(f,lens);
            catchingUp=draining||remaining>.060;
            boolean linked=f.doubled();
            boolean heldStep=queued[inputHead];
            inputHead=(inputHead+1)%queued.length;inputCount--;
            int jumpsBefore=f.jumps;
            f.step(heldStep);
            if(linked&&!f.doubled()&&slipTime!=f.time)slip();
            if(f.inCloudJump)cloudDepth=max(cloudDepth,Flight.CLOUD_LINE-f.y);
            if(voiceStream!=0&&syllable<Calls.WAKE&&fadeStart<0&&endPhrase(heldStep))
                fadeStart=f.time;
            special.observe(f);
            if(f.classic()&&journal.advanced&&(f.onGround||f.chain>0)&&journal.rank<Journal.COUNT)collectGoals();
            if(oldCardHint&&f.activeSlides>challenge.startSlides)oldCardHint=false;
            if(f.classic()&&!challenge.won&&!challenge.failed){
                challenge.step(f);
                if(challenge.won){prefs.edit().putInt("dailyStamp",challenge.day).putInt("daily."+challenge.day,1).apply();notifyGoal(3);refreshSnapshot=true;}
            }
            if(waitingCall){
                if(f.time>waitUntil||f.held||f.onGround||(f.crossing&&waitingKind!=Calls.CLOUD)||f.vy>=0)waitingCall=false;
                else if(loaded[Calls.index(animal,waitingKind)]){waitingCall=false;speak(false,waitingKind);}
            }
            if(f.race){rivals[0].step();rivals[1].step();}
            if(++trailTick>=3){
                trailTick=0;
                tx[trailHead]=(float)f.cx;ty[trailHead]=(float)f.cy;trailHead=(trailHead+1)%tx.length;trailCount=min(trailCount+1,tx.length);
            }
            lens.step(f);
            // Fixed-step pitch and shoulder movement survive frame drops and pause.
            boolean tuck=heldStep&&!f.onGround;
            tuckBlend+=((tuck?1f:0f)-tuckBlend)*(tuck?.095f:.060f);
            recoil*=animal==1?.966f:animal==2?.961f:.953f;
            float pitch=(float)toDegrees(atan2(f.vy,f.vx));
            float want=pitch*(f.onGround?.86f:.68f+.24f*tuckBlend);
            if(!f.onGround&&!tuck)want-=(float)(4*exp(-f.air*4));
            if(!f.onGround){
                if(animal==2)want*=tuck?.84f:.68f;
                if(animal==3&&!tuck)want*=.53f;
                if(animal==1&&tuck)want*=1.05f;
            }
            angle+=(want-angle)*(f.onGround?.16f:tuck?.135f:animal==2?.071f:.083f);
            double lift=f.air;
            double atTop=1-min(1,abs(f.vy)/225);
            double sweep=f.onGround?7:tuck?2:f.crossing?54+9*sin(f.time*5):
                36+26*atTop+31*exp(-lift*4)*sin(lift*24)+5*sin(9*lift);
            if(!f.onGround&&!tuck){
                if(animal==0)sweep+=10*sin(lift*26)*exp(-lift*1.8);
                if(animal==1)sweep=23+17*sin(lift*15)+12*atTop;
                if(animal==2)sweep=10+17*atTop+12*sin(lift*5)+16*exp(-lift*4);
                if(animal==3)sweep=58+24*atTop+4*sin(lift*7);
            }
            if(!f.onGround){
                // Begin to brace above the surface, without changing collision geometry.
                double near=easingContact(f);
                double open=animal==0?41:animal==1?24:animal==2?14:47;
                sweep+=(open-sweep)*near*(1-.60*tuckBlend);
                sweep+=(4-sweep)*tuckBlend*.50;
            }else sweep+=recoil*(animal==1?16:animal==2?-7:animal==3?12:19);
            wingPose+=((float)sweep-wingPose)*(tuck?.19f:animal==2?.075f:.104f);
            if(f.free&&practice!=null&&f.jumps!=jumpsBefore){
                practice.reset();
                try{practiceState(practice.writer);}catch(java.io.IOException invalid){practice.reset();}
            }
            float s=(float)Flight.STEP;
            doubleFlash=max(0,doubleFlash-s);squash*=animal==1?.952f:animal==2?.936f:animal==3?.945f:.926f;boost=max(0,boost-s);
            for(int i=0;i<life.length;i++)if(life[i]>0){
                life[i]-=s;px[i]+=dx[i]*s;py[i]+=dy[i]*s;dy[i]+=610*s;
            }
        }
        catchingUp=false;
        syncVoice();
        collectGoals();
        if(noticeOut<noticeIn&&f.time-noticeStart>=1.30){noticeOut++;noticeStart=f.time;}
        if(f.over)finish();
        else if(!draining&&inputCount==0&&(refreshSnapshot||f.time-lastBackup>=12||
                  f.time-lastBackup>=7&&f.onGround)){
            refreshSnapshot=false;lastBackup=f.time;persistJournal();ResumeRun.save(this);
        }
    }
    @Override protected void onDraw(Canvas c){
        if(w==0||h==0)return;
        long now=SystemClock.uptimeMillis();
        float dt=lastDraw==0?0:min((now-lastDraw)*.001f,.16f);
        lastDraw=now;
        if(state==RUN){
            if(drawStart==0)drawStart=now;
            else{
                drawFrames++;
                if(now-drawStart>=1000){drawRate=round(drawFrames*1000f/(now-drawStart));drawStart=now;drawFrames=0;}
            }
            float threshold=max(.014f,1.55f*max(1,priorDiv)/max(30f,refresh));
            dtSlow=(float)Flight.bound(dtSlow+(dt>threshold?dt:-dt*.48f),0,2);
            if(dtSlow>1.1f)slow=true;else if(dtSlow<.18f)slow=false;
            // Choreographer and MotionEvent share Android's uptime base.
            // Use vsync time, independent of how long Canvas took to start.
            long ms=frameStamp/1000000L;
            boolean fresh=ms>0 && ms<=now && now-ms<=48 && ms>=lastSim;
            simulate(fresh?ms:now);
            double sub=fresh?(frameStamp%1000000L)*1e-9:0;
            scene.sample(f,lens,f.over?1:(remaining+sub)/Flight.STEP);
            zoom=(float)scene.scale;cam=(float)scene.origin-270;
        }
        if(state==SLEEP){
            tickRest(lastDraw==0?0:dt);
            musicLevel(rest.volume());
        }
        if(state==RUN||state==HOME||state==READY||state==ANIMALS)anim+=dt;
        a.c=c;a.t=anim;a.rich=quality==2||(quality==0&&!lowRam&&!slow);
        c.save();c.scale(unit,unit);
        boolean menu=state==HOME||state==BOOK||state==ANIMALS||state==MIX||(state==OPTIONS&&under==HOME);
        if(state==MISSIONS)menu=journalParent==HOME;
        if(state==BOARD)menu=boardParent==HOME;
        if(menu){drawWorld(true);drawHome();}
        else if(atRest()){
            drawWorld(false);
            Bedtime.draw(this);
        }else drawWorld(false);
        if((state==RUN||state==SLEEP)&&noticeOut<noticeIn)drawNotice();
        if(state==BOARD)shown().draw(this);
        if(state==MISSIONS)drawJournal();
        if(state==PAUSE||state==STATS)drawStats();
        if(state==OPTIONS)drawOptions();
        if(state==ANIMALS)drawPets();
        if(state==BOOK){if(recordsPage)records.draw(this);else drawBook();}
        if(state==MIX)drawMixer();
        c.restore();a.c=null;
    }
    void drawHome(){drawHeader();drawActions();}
    void drawHeader(){
        // The title sits below the home controls on a compact landscape.
        float extra=max(0,h-top-bottom-506);
        float span=w-2*side;
        float titleY=max(top+130,my-150-min(82,.36f*extra));
        a.logo(mx,titleY,min(span*.54f,495),t("云  跃","雲  躍","云  跃"));
        a.paw(side+28,top+28);a.gear(w-side-28,top+28);
        float bx=side+96,by=top+28;
        a.circleButton(bx,by,26);a.pill(bx,by,27,29,5,TEAL);a.line(bx-8,by-12,bx-8,by+12,2,PAPER);a.star(bx+2,by,9,GOLD);
        if(medalCount()>Safe.number(prefs,"read",0))a.dot(bx+19,by-18,6,RED);
        missionPill(side+186,top+28,false);
        a.circleButton(side+279,top+28,26);Leaderboard.trophy(a,side+279,top+28);
        Roost.draw(a,w-side-111,top+31,79,journal.rank,anim);
        if(special.total()==Special.COUNT)a.star(w-side-80,top+12,8,GOLD);
    }
    void drawActions(){
        a.button(mx+220,actionY(),204,62,false,t("夜航","夜航","Night"),3);
        a.button(mx-220,actionY(),204,62,true,t("经典","經典","Classic"),1);
        a.button(mx,actionY(),204,62,false,t("自由","自由","Free"),2);
    }
    String islandName(int n){
        switch(n%8){
            case 0:return t("麦穗岛","麥穗島","Wheat Key");
            case 1:return t("杏霞岛","杏霞島","Apricot");
            case 2:return t("薄荷岛","薄荷島","Mint Bay");
            case 3:return t("紫藤岛","紫藤島","Wisteria");
            case 4:return t("白鹭岛","白鷺島","Egret");
            case 5:return t("枫糖岛","楓糖島","Maple");
            case 6:return t("风铃岛","風鈴島","Bluebell");
            default:return t("月见岛","月見島","Moonrise");
        }
    }
    // Distance-based island marker. Fade before the shore comes into view.
    void seaLabel(){
        float p=(float)f.progress();
        if(p<.1f||p>.70f)return;
        float fade=(float)min(1,min((p-.1)*7,(.70-p)*7));
        float y=h-bottom-115+(1-fade)*12;
        String title=(f.gates+2)+"  ·  "+islandName(f.gates+1+a.dayOffset);
        a.label(title,mx,y+2,25,alpha(0xff245058,fade));
        a.label(title,mx,y,25,alpha(PAPER,fade));
        a.line(mx-57,y+23,mx+57,y+23,3,alpha(0x995c8189,fade*.72f));
        a.line(mx-57,y+23,mx-57+114*p,y+23,3,alpha(PAPER,fade));
        a.star(mx-57+114*p,y+23,8,alpha(GOLD,fade));
    }
    // Leave a clear silhouette around each coin, including the full sweep
    // of the mill blades. Placement is unaffected by which coins were taken.
    void placeMill(Flight.Ridge r,float target,float z){
        float x=target,margin=55*z+30;
        for(int j=0;j<8;j++){
            int i=r.visibleStart(f.first,x-margin+34);
            double pickup=r.itemX(i);
            if(pickup>x+margin){
                a.mill(x,(float)r.height(x)+6,z);return;
            }
            x=(float)pickup-margin-2;
        }
    }
    void surroundings(float left,float right,float zero){
        Flight.Ridge r=f.terrain;
        if(!f.classic()){
            float section=Flight.GATE*10;
            double next=(floor((left-Flight.START)/section)+1)*section+Flight.START;
            if(next<=right&&next>Flight.START+1){
                placeMill(r,(float)next-76,1.25f);
                a.gate((float)next,(float)r.height(next),(int)((next-Flight.START)/10));
            }
            if(f.race&&right>f.finish*10+Flight.START){
                float goal=f.finish*10+(float)Flight.START;a.finishFlag(goal,(float)r.height(goal));
            }
        }else{
            for(int i=max(0,f.gates-1);i<=f.gates+1;i++){
                float x=(float)r.rim(i)+50;
                if(x>left-70&&x<right+70)a.beacon(x,(float)r.height(x)+5);
                x=(float)r.rim(i)-690;
                if(x>left-70&&x<right+520)placeMill(r,x,.91f);
            }
        }
        float floor=(h-zero+46)/zoom;
        if(f.classic()){
            // Keep the land pigment attached to the world. The seam lies
            // in open water and remains hidden even on a panoramic display.
            float skySeason=a.season;
            int index=f.gates;
            double seam=(r.rim(index)+r.coast(index))*.5;
            double last=index==0?-1e12:(r.rim(index-1)+r.coast(index-1))*.5;
            if(left<last){seam=last;index--;}
            float change=(float)seam;
            if(right<=change||left>=change){
                a.season=index+(left>=change?1:0);
                a.meadow(r,left,right,floor,zoom);
            }else{
                a.season=index;
                a.c.save();a.c.clipRect(left-3,-900,change,floor+5);
                a.meadow(r,left,change,floor,zoom);a.c.restore();
                a.season=index+1;
                a.c.save();a.c.clipRect(change,-900,right+3,floor+5);
                a.meadow(r,change,right,floor,zoom);a.c.restore();
            }
            a.season=skySeason;
        }else a.meadow(r,left,right,floor,zoom);
        if(f.classic()){
            for(int i=max(0,f.gates-1);i<=f.gates+1;i++){
                float rim=(float)r.rim(i),shore=(float)r.coast(i);
                if(right>rim&&left<shore)a.water(r,left,right,rim,shore,floor);
            }

        }
    }
    void drawWorld(boolean menu){
        float anchor=max(side+61,min(w*.126f,198)),zero=my+cam;
        boolean sleeping=atRest();
        boolean atStart=menu||state==READY||(state==MISSIONS&&journalParent==READY);
        boolean nestled=f.classic()&&(atStart||waking>0);
        a.calm=state==RUN?Daylight.ease((f.speed-635)/495):0;
        if(f.classic()&&!sleeping&&f.time<1.22){
            float blend=1-Daylight.ease(f.time/1.22);
            float first=leftPet()+(Departure.LEFT-6.35f)*zoom;
            anchor+=(first-anchor)*blend+zoom*Departure.tracking(f.time,214);
        }
        if(nestled)departure.sample(atStart?0:WAKE-waking,anim,f.vx,f.vy);
        if(sleeping){
            float end=h-bottom-34-(float)f.terrain.height(scene.cx)*zoom;
            zero+=min(0,end-zero)*Daylight.ease(rest.age/.57);
        }
        a.climate(scene.x-Flight.START,f.race?1:0);
        if(f.classic())a.route(f,scene.x,w);
        a.sky(w,h,scene.x-Flight.START,0,a.amber);
        float x=(float)scene.x,y=(float)scene.y;
        float sx=anchor-zoom*x,left=-sx/zoom,right=(w-sx)/zoom;
        if(skyBank!=null)skyBank.behind(a,f,scene,w,anchor,zero,zoom);
        else if(y<-240){
            float line=zero+Flight.CLOUD_LINE*zoom;
            int tint=alpha(PAPER,.21f*Daylight.mist(y));
            // A restrained haze until the cloud atlas has been decoded.
            a.fill(tint);a.c.drawRect(0,0,w,max(0,line-18),a.p);
        }
        a.c.save();a.c.translate(sx,zero);a.c.scale(zoom,zoom);
        surroundings(left,right,zero);
        Flight.Ridge r=f.terrain;
        float fade=sleeping?1-Daylight.ease(rest.age/.34):1;
        if(fade>0){
        if(fade<1)a.c.saveLayerAlpha(left,-zero/zoom,right,(h-zero)/zoom,(int)(255*fade));
        for(int i=r.visibleStart(f.first,left);r.itemX(i)<right+35;i++){
            int slot=i%r.count;
            if(r.taken[slot]==i)continue;
            boolean letter=r.post[slot];
            if(r.gust[slot])a.gust((float)r.itemX(i),(float)r.iy[slot],anim);
            else a.stamp((float)r.itemX(i),(float)r.iy[slot],1,letter);
        }
        if(f.race)for(int i=0;i<2;i++){
            Flight other=rivals[i].runner;
            if(!other.over && other.x>left-45&&other.x<right+45){
                float ox=(float)other.cx,oy=(float)other.cy;
                // Project closely spaced opponents onto adjoining lanes so that
                // the focal player remains visible during starts and passes.
                float overlap=(float)Flight.bound(1-abs(other.x-f.x)/125,0,1);
                oy-=overlap*(i==0?52:99);ox+=overlap*(i==0?9:21);
                oy=max(oy,((float)(top+100)-zero)/zoom);
                a.critter(ox,oy,.635f,(animal+i+1)%4,(float)toDegrees(atan2(other.vy,other.vx))*.74f,other.onGround?9:40+sn(anim*18)*22,0,other.held);
                a.dot(ox,oy-36,6,i==0?0xff73e1e8:0xfff1aaca);
            }
        }
        if(tips&&f.free&&f.pending&&f.onGround&&f.x<f.crest){
            float cx=(float)f.valley,cy=(float)r.height(cx);
            float gap=(float)(f.valley-f.x);
            if(gap>-125&&gap<360){
                a.dot(cx,cy+33,15,0xcd174550);
                a.arrow(cx,cy+33,-90,.86f,gap<100?GOLD:PAPER);
            }
        }
        if(tips&&f.free&&!f.onGround&&f.air>.115){
            if(forecastJump!=f.jumps||down!=forecastDown||f.time>forecastUntil){
                releaseCue=false;
                forecastX=f.forecast(down);
                if(down&&f.guide<2){
                    int heldGuide=f.guide;
                    releaseX=f.forecast(false);releaseCue=f.guide==2;f.guide=heldGuide;
                }
                forecastDown=down;forecastJump=f.jumps;
                forecastUntil=f.time+.065;
            }
            if(releaseCue&&down&&releaseX-x>62&&releaseX<right){
                float u=(float)releaseX,v=(float)r.height(u);
                a.dot(u,v-35,15,TEAL);a.arrow(u,v-35,-90,.90f,GOLD);
                a.ring(u,v,9,3,PAPER);
            }
            float hit=(float)forecastX,hy=(float)r.height(hit);
            if(hit-x>53&&hit<right){
                int tint=f.guide==2?0xff006b65:f.guide==1?0xffc2760e:0xffc34529;
                a.c.save();a.c.translate(hit,hy);a.c.rotate((float)toDegrees(atan(r.d)));
                a.line(-27,0,27,0,12,PAPER);a.line(-27,0,27,0,7,tint);
                a.c.restore();
                if(f.guide!=2||hit-x<320){
                    a.dot(hit,hy-48,12,PAPER);a.arrow(hit,hy-48,90,.78f,tint);
                }
            }
        }
        if(f.classic()&&!nestled&&left<56){
            // Persist the empty nest in world space as the camera moves on.
            double yStart=r.height(Flight.START),tilt=atan(r.d);
            float nx=(float)(Flight.START+24*sin(tilt)-Departure.LEFT),ny=(float)(yStart-24*cos(tilt)-Departure.UP);
            Roost.draw(a,nx,ny,Departure.WIDTH,journal.startRank,anim,-2,null);
        }
        boolean wind=f.wind>0||f.doubled()||f.rush>0;
        if(trailCount>1 && (!f.onGround||wind||boost>0||f.speed>455)){
            float heat=f.doubled()?.20f+.80f*Daylight.ease(f.currentDouble/9):0;
            int n=min(trailCount,f.doubled()?42+(int)(29*heat):wind?46:boost>0?38:f.onGround?10:22);
            int stride=a.rich&&!slow&&!(f.inCloudJump&&f.doubled())?1:2;
            for(int i=n-1;i>=stride;i-=stride){
                int k=(trailHead-1-i+tx.length)%tx.length,j=(k+stride)%tx.length;
                float z=1f-i/(float)n;
                int hue=f.rush>0?0xff81ffff:f.doubled()?0xffffb52d:wind?0xff8af5eb:boost>0?GOLD:PAPER;
                if(f.doubled()){
                    a.line(tx[k],ty[k],tx[j],ty[j],(17+8*heat)*z,alpha(RED,(.28f+.16f*heat)*z));
                    if(a.rich&&!slow&&a.nightMix<.64f&&(i&1)==0){
                        float sweep=sn(anim*8+i*.35)*(5+7*heat)*z;
                        a.line(tx[k],ty[k]+sweep,tx[j],ty[j]+sweep,5*z,alpha(0xfffe797a,.86f*z));
                    }
                    if(i%(heat>.64f?5:9)==0)a.star(tx[k],ty[k]-sn(i*3+anim*7)*22,3+z*6,alpha(PAPER,z));
                }
                if(wind&&i%6==0)a.star(tx[k],ty[k]+sn(i+anim*6)*18,4*z+3,alpha(GOLD,z));
                a.line(tx[k],ty[k],tx[j],ty[j],(wind?14:boost>0?9:5)*z,alpha(hue,.71f*z));
                if(boost>0&&i%5==0)a.star(tx[k],ty[k]+sn(i*3)*11,4*z+2,alpha(PAPER,z));
            }
        }
        float ground=(float)f.terrain.height(x),spread=(float)Flight.bound(1-(ground-y)/380,.04,1);
        a.c.save();a.c.translate(x,ground);a.c.rotate((float)toDegrees(atan(f.terrain.d)));
        a.oval(0,2,26*spread+4,4,alpha(0xff224339,spread*.38f*(nestled?departure.shadow:1)));a.c.restore();
        for(int i=0;i<life.length;i++)if(life[i]>0 && py[i]+8<r.height(px[i]))a.star(px[i],py[i],2+life[i]*8,alpha(shades[i],min(1,life[i]*4)));
        float sz=(float)lens.size(f);
        float rot=state==READY?5:angle;
        if(state==RUN&&f.time-slipTime<.36)rot+=sn((f.time-slipTime)*PI/.36)*(animal==2?5:9);
        float ox=(float)scene.cx-x,oy=(y-(float)scene.cy)/sz;
        boolean diving=tuckBlend>.50f&&!f.onGround;
        float wing=wingPose;
        float age=(float)(f.time-lastCloud);
        float deep=Daylight.ease(cloudDepth/88);
        if(skyBank!=null)skyBank.wake(a,x+ox,y-oy*sz,age,sz,deep);
        a.opening=beak();
        a.singing=syllable!=Calls.IMPACT&&a.opening>.48f;
        if(!sleeping&&a.opening>0){
            if(syllable==Calls.IMPACT)rot+=6*a.opening;
            else if(!diving&&!f.onGround){
                wing+=(syllable==Calls.CLOUD?15:8)*a.opening;
                rot-=3*a.opening;
            }
        }
        if(!diving && !f.onGround && age<.55f && f.celebrate)wing+=(9+deep*11)*sn(PI*age/.55f);
        if(f.doubled()&&!sleeping&&!menu)a.flare(x+ox,y-oy*sz,sz,doubleFlash,(float)f.currentDouble);
        if(nestled){
            Departure d=departure;
            float cx=x+ox,cy=y-oy*sz;
            Roost.draw(a,cx-Departure.LEFT,cy-Departure.UP+d.recoil,Departure.WIDTH,
                    menu?journal.rank:journal.startRank,anim,animal,d);
            if(d.exit>0){
                float px=cx+d.x,py=cy+d.y;
                if(d.inside)a.c.saveLayerAlpha(px-91,py-91,px+91,py+91,(int)(255*d.exit));
                a.critter(px,py,d.size,animal,d.angle,d.wing,0,false);
                if(d.inside)a.c.restore();
            }
        }else if(!sleeping)a.critter(x+ox,y-oy*sz,sz,animal,rot,wing,squash*.78f+tuckBlend*.027f,diving);
        a.singing=false;a.opening=0;
        if(fade<1)a.c.restore();
        }
        a.c.restore();
        if(fade>0&&skyBank!=null){
            skyBank.strength*=fade;skyBank.near(a,f,scene,w,anchor,zero,zoom);
        }
        if(f.classic()){
            float warm=a.amber*(1-a.nightMix)*.045f,cool=a.nightMix*.135f;
            float coverage=cool+warm*(1-cool);
            if(coverage>.004f)a.c.drawColor(alpha(mix(0xffd94f27,0xff20265b,cool/coverage),coverage));
        }
        if(sleeping){
            if(fade>0){
                fadedHud(fade);
            }
            a.nightFront(w,h,rest.sky());
            Bedtime.land(this,sx+(float)scene.cx*zoom,zero);
            return;
        }
        if(menu)return;
        if(fromHome&&waking>0&&state==RUN){
            float p=Daylight.ease((WAKE-waking)/.16);
            if(p<1){
                a.c.saveLayerAlpha(0,0,w,my+8,(int)(255*(1-p)));drawHeader();a.c.restore();
                a.c.saveLayerAlpha(mx-340,actionY()-52,mx+340,actionY()+52,(int)(255*(1-p)));drawActions();a.c.restore();
                if(p==0)return;
                fadedHud(p);
                return;
            }
        }
        drawHud();
        if(state==READY){
            float cy=my-116;
            if(f.classic())missionPill(mx,my-172,true);
            a.chip(mx,cy,lang==3?192:148,42,0);
            float bx=mx-(lang==3?73:49);
            a.ring(bx,cy,9+2*sn(anim*4),1.6f,TEAL);a.dot(bx,cy,4,RED);
            if(f.race){
                a.pill(mx,my-179,292,50,25,0xdf25335c);
                float selected=mx+(marathon?71:-71);
                a.pill(selected,my-179,140,42,21,0xffffd87c);
                a.label("4.8 km",mx-71,my-179,21,marathon?PAPER:INK);
                a.label("9.6 km",mx+71,my-179,21,marathon?INK:PAPER);
                int pb=Safe.number(prefs,nightKey()+"All",prevMs);
                if(pb>0)a.label(t("今日  ","今日  ","Today  ")+(prevMs>0?seconds(prevMs):"—")+
                    t("    历史  ","    歷史  ","    Best  ")+seconds(pb),mx,my-218,16,PAPER);
            }
            a.label(f.classic()?t("轻点唤醒","輕點喚醒","Tap to wake"):t("按住出发","按住出發","Hold to launch"),mx+14,cy,20,TEAL);
        }else if(state==RUN && f.crossing)seaLabel();
    }
    static String seconds(int ms){
        int tail=(ms%1000)/10;
        return ms/1000+"."+(tail<10?"0":"")+tail+" s";
    }
    void fadedHud(float opacity){
        if(opacity<=.005f)return;
        int k=(int)(255*opacity);
        a.c.saveLayerAlpha(0,h-bottom-109,w,h,k);drawFooter();a.c.restore();
        a.c.saveLayerAlpha(0,0,w,top+78,k);drawTop();a.c.restore();
    }
    String scoreString="";int cachedPoints=-1;
    void drawHud(){drawFooter();drawTop();}
    void drawFooter(){
        float y=top+25;

        int total=f.score();
        if(total!=cachedPoints){cachedPoints=total;scoreString=Integer.toString(total);}
        String score=scoreString;
        a.p.setTextAlign(android.graphics.Paint.Align.CENTER);
        a.p.setTypeface(a.bold);a.p.setTextSize(34);
        float len=a.p.measureText(score),sx=side+(f.classic()?61:9)+len/2;
        // Fixed footer keeps the whole ascent and the cloud line clear.
        y=h-bottom-20;
        if(f.classic()){
            double left=Daylight.left(f);
            a.dial(max(0,side-24),h-max(0,bottom-18),Daylight.sun(left,f.time),a.nightMix);
            if(f.crossing){
                float v=sn(PI*f.progress());
                a.ring(max(0,side-24),h-max(0,bottom-18),65+v*3,2,alpha(GOLD,v*.72f));
            }
        }
        a.p.setTypeface(a.bold);a.p.setTextSize(34);a.pen(0xbd174356,5);a.c.drawText(score,sx,y-(a.p.ascent()+a.p.descent())*.5f+1,a.p);
        a.label(score,sx,y,34,f.doubled()?0xffffd455:PAPER);
        float x0=sx+len/2+20;
        if(f.doubled()){
            float bloom=1+.22f*sn(PI*min(1,(1.17-doubleFlash)/.38));
            a.c.save();a.c.translate(x0+14,y);a.c.scale(bloom,bloom);a.c.translate(-x0-14,-y);
            a.pill(x0+14,y+2,56,32,16,0x7a81452b);
            a.pill(x0+14,y,54,31,16,0xffffcb4e);
            a.label("×2",x0+14,y,21,0xff8e4017);a.c.restore();
            String live=streakText(f.currentDouble);
            float lx=max(sx,side+(f.classic()?98:35));
            a.pill(lx,y-31,76,20,10,0x99154552);
            a.label(live,lx,y-31,16,0xffffe897);
        }else if(f.time-slipTime<.57){
            float z=(float)Daylight.ease((f.time-slipTime)/.57);
            float u=x0+15,v=y-10*z;
            int tone=alpha(PAPER,1-z);
            if(f.breakKind==Flight.IMPACT){
                a.star(u,v,13+z*5,alpha(RED,1-z));a.star(u,v,7,tone);
            }else if(f.breakKind==Flight.CREST){
                a.line(u-16,v+6,u-1,v-5,3,tone);a.line(u-1,v-5,u+14,v+5,3,tone);
                a.arrow(u+7,v-13,-55,.65f,tone);
            }else if(f.breakKind==Flight.STALL){
                for(int j=-1;j<=1;j++)a.dot(u+j*10,v,4-j,tone);
            }else{
                for(int j=-1;j<=1;j++)a.ring(u+j*(12+z*8),v+j*6,4+z*2,2,tone);
            }
        }else if(f.chain>0||f.pending){
            for(int j=0;j<3;j++){
                a.dot(x0+16*j,y,6.1f,0x88204a59);
                if(f.chain>j)a.dot(x0+16*j,y,4.4f,GOLD);
                else if(f.pending&&f.chain==j)a.ring(x0+16*j,y,4.5f,1.7f,PAPER);
            }
        }
        drawAwards();
    }
    void drawTop(){
        float y=top+25;
        if(f.race){
            a.line(mx-96,y,mx+96,y,4,0x88fff8df);
            for(int i=1;i<4;i++)a.dot(mx-96+48*i,y,2.6f,0xbafff8df);
            for(int i=0;i<2;i++){
                Flight peer=rivals[i].runner;
                float pos=mx-96+min(1,peer.meters()/(float)f.finish)*192;
                a.dot(pos,y+(i==0?-5:5),5,i==0?0xff73e1e8:0xfff1aaca);
            }
            a.star(mx-96+min(1,f.meters()/(float)f.finish)*192,y,12,GOLD);
            a.label("#"+place(),mx+132,y,20,PAPER);
            a.label(max(0,f.finish-f.meters())+" m",mx-147,y,17,PAPER);
        }
        if(f.stars>0&&!(f.speed>960&&noticeIn>noticeOut&&w<980)){
            a.stamp(w-side-125,y,.93f,false);
            a.pill(w-side-91,y,51,25,12,0x80204450);a.label(""+f.stars,w-side-91,y,18,PAPER);
        }
        float x=w-side-28;
        a.circleButton(x,y,25);
        if(state==READY)a.arrow(x,y,180,1.25f,INK);
        else{
            a.line(x-5,y-8,x-5,y+8,5,INK);a.line(x+5,y-8,x+5,y+8,5,INK);
        }
    }
    void drawAwards(){
        double behind=f.time-oldTime;
        if(behind>=0&&behind<.83&&state==RUN){
            float fade=Daylight.ease(behind/.07)*(1-Daylight.ease((behind-.52)/.31));
            a.award(mx-70,h-bottom-31-11*Daylight.ease(behind/.83),oldIcon,oldMask,oldText,fade,.94f,oldHot);
        }
        double age=f.time-pointsTime;
        if(age>=0&&age<.83&&state==RUN){
            float v=Daylight.ease(age/.085)*(1-Daylight.ease((age-.46)/.37));
            float yy=h-bottom-21-10*Daylight.ease(age/.83);
            float pop=.82f+.18f*Daylight.ease(age/.14)+.12f*sn(min(1,age/.26)*PI);
            a.award(mx+(behind<.83?58*(1-Daylight.ease((behind-.54)/.29)):0),yy,awardKind,awardMask,awardText,v,pop,awardHot);
        }
    }
    int lastTenth=-1;
    String cachedTime="";
    String streakText(double value){
        int tick=(int)floor(value*10+1e-7);
        if(lastTenth!=tick){cachedTime=tenths(value);lastTenth=tick;}
        return cachedTime;
    }
    String tenths(double value){
        int tenth=(int)(value*10+1e-7);
        return tenth/10+"."+tenth%10+" s";
    }
    String factor(int rank){return "×"+(10+rank)/10+"."+(10+rank)%10;}
    void missionPill(float x,float y,boolean large){
        String task=t("任务","任務","Goals");
        a.chip(x,y,large?202:101,large?39:45,0);
        if(large){
            a.label(task+"  ·  "+factor(journal.rank)+"   ›",x,y,19,TEAL);
        }else{
            a.dot(x-28,y,14,TEAL);a.star(x-28,y,11,GOLD);
            a.label(task,x+14,y,17,TEAL);
        }
    }
    String missionName(int k){
        switch(k){
            case Journal.METRES:return t("飞行距离（米）","飛行距離（米）","Distance in metres");
            case Journal.STARS:return t("收集星币","收集星幣","Gather coins");
            case Journal.SLIDES:return t("顺坡滑行","順坡滑行","Clean slides");
            case Journal.MAIL:return t("收集风之信","收集風之信","Collect wind letters");
            case Journal.CHAIN:return t("连续顺坡","連續順坡","Linked slides");
            case Journal.ISLAND:return t("抵达岛屿","抵達島嶼","Reach island");
            case Journal.CLOUD:return t("触碰云层","觸碰雲層","Touch the clouds");
            case Journal.SECONDS:return t("连续双倍（秒）","連續雙倍（秒）","Unbroken ×2 in seconds");
            default:return t("进入双倍状态","進入雙倍狀態","Start a ×2 streak");
        }
    }
    String specialTitle(int n){
        switch(n){
            case 0:return t("顺坡并收集 3 枚风轮","順坡並收集 3 枚風輪","Slide and collect 3 jets");
            case 1:return t("不拿风轮飞抵第 2 岛","不拿風輪飛抵第 2 島","Reach island 2 without a jet");
            case 2:return t("拿风轮并在同一谷顺坡起飞","拿風輪並在同一谷順坡起飛","Grab a jet during a clean slide");
            case 3:return t("未开双倍时触云","未開雙倍時觸雲","Touch a cloud outside ×2");
            case 4:return t("单局过海后再完成 2 次顺坡","單局過海後再完成 2 次順坡","Slide twice after the first sea");
            case 5:return t("带着双倍落上新岛","帶著雙倍落上新島","Land on a new island with ×2");
            case 6:return t("双倍时收集 40 枚星币","雙倍時收集 40 枚星幣","Collect 40 coins during ×2");
            case 7:return t("双倍时收集 3 封风之信","雙倍時收集 3 封風之信","Collect 3 letters during ×2");
            case 8:return t("双倍时拾取 3 枚风轮","雙倍時拾取 3 枚風輪","Grab 3 jets during ×2");
            case 9:return t("双倍时触云 2 次","雙倍時觸雲 2 次","Touch clouds twice during ×2");
            case 10:return t("一座岛上收集 2 封信","一座島上收集 2 封信","Collect 2 letters on one island");
            case 11:return t("同岛拿风轮、收信并触云","同島拿風輪、收信並觸雲","Jet, letter and cloud on one island");
            case 12:return t("一座岛上顺坡起飞 8 次","一座島上順坡起飛 8 次","8 clean slides on one island");
            case 13:return t("连续两次带双倍落上新岛","連續兩次帶雙倍落上新島","Land on 2 new islands in a row at ×2");
            case 14:return t("顺坡且前 1500 米无重摔","順坡且前 1500 米無重摔","Slide + 1500 m without crashing");
            case 15:return t("抵达第 4 岛","抵達第 4 島","Reach island 4");
            case 16:return t("连续双倍 22 秒","連續雙倍 22 秒","Keep ×2 for 22 seconds");
            default:return t("单局进入双倍 4 次","單局進入雙倍 4 次","Start 4 separate ×2 streaks");
        }
    }
    String roostName(int r){
        switch(r){
            case 0:return t("柳篮","柳籃","Willow");case 1:return t("新芽","新芽","Sprout");
            case 2:return t("苔绒","苔絨","Moss");case 3:return t("杏花","杏花","Blossom");
            case 4:return t("花簇","花簇","Bouquet");case 5:return t("飘带","飄帶","Ribbon");
            case 6:return t("星徽","星徽","Star");case 7:return t("晨旗","晨旗","Pennant");
            case 8:return t("双帆","雙帆","Twin sails");case 9:return t("伴星","伴星","Orbit");
            case 10:return t("星冠","星冠","Crown");
            case 11:return t("金绦","金絛","Gilded braid");
            case 12:return t("垂珠","垂珠","Pearl drops");
            case 13:return t("青羽","青羽","Jade feathers");
            case 14:return t("霞翎","霞翎","Coral plumes");
            case 15:return t("月桂","月桂","Laurel");
            case 16:return t("琉璃","琉璃","Sea glass");
            case 17:return t("繁花","繁花","Wild roses");
            case 18:return t("虹桥","虹橋","Rainbow");
            case 19:return t("星河","星河","Milky Way");
            default:return t("日冕天宫","日冕天宮","Sun palace");
        }
    }
    void drawNotice(){
        double age=f.time-noticeStart+(state==SLEEP?rest.age:0);
        int slot=noticeOut+(int)(age/1.30);
        if(slot>=noticeIn)return;
        age%=1.30;
        int id=notices[slot];
        if(state==RUN&&(f.inCloudJump||f.speed>890||doubleFlash>0||f.time-pointsTime<.4)){
            float k=Daylight.ease(age/.10)*(1-Daylight.ease((age-.95)/.35));
            a.dot(mx,top+22,15,alpha(TEAL,.84f*k));a.star(mx,top+22,10,alpha(GOLD,k));return;
        }
        String title;
        if(id<0){
            int slotId=-1-id;id=slotId%3;
            int[] route=Journal.ROUTES[slotId/3];
            title=missionName(route[2*id])+"  "+route[2*id+1];
        }else title=id==3?t("今日挑战完成","今日挑戰完成","Daily challenge complete"):specialTitle(id-4);
        float v=Daylight.ease(age/.12)*(1-Daylight.ease((age-.99)/.31));
        float y=top+21-5*(1-v);
        a.p.setTypeface(Art.containsHan(title)?a.cn:a.bold);a.p.setTextSize(17);
        float width=a.p.measureText(title)+67;
        a.pill(mx,y,width,34,17,alpha(0xff16474f,.87f*v));
        float x=mx-width/2+19;
        if(id>=4)a.star(x,y,11,alpha(GOLD,v));
        else{
            a.line(x-6,y,x-2,y+4,2.7f,alpha(GOLD,v));a.line(x-2,y+4,x+6,y-5,2.7f,alpha(GOLD,v));
        }
        a.label(title,mx+10,y,17,alpha(PAPER,v));
    }
    void drawSeals(){
        a.label(t("经典单局  ·  星章  ","經典單局  ·  星章  ","Single run   ·   Seals  ")+special.total()+" / "+Special.COUNT,mx,my-122,18,TEAL);
        for(int row=0;row<Special.PAGE;row++){
            int i=sealPage*Special.PAGE+row;
            float y=my-90+30*row;
            boolean hit=(special.mask&(1<<i))!=0;
            a.pill(mx,y,530,27,12,hit?0xffffe9b8:0x13136469);
            a.star(mx-240,y,10,hit?RED:0x5a136469);
            a.label(specialTitle(i),mx-30,y,16,INK);
            a.label(special.best[i]+" / "+Special.GOALS[i],mx+206,y,15,hit?RED:TEAL);
        }
        a.arrow(mx-91,my+96,180,1.1f,TEAL);a.arrow(mx+91,my+96,0,1.1f,TEAL);
        for(int j=0;j<Special.COUNT/Special.PAGE;j++){
            float x=mx+34*(j-1);
            a.dot(x,my+96,13,j==sealPage?TEAL:0xffe9e6c9);
            a.label(""+(j+1),x,my+96,15,j==sealPage?PAPER:INK);
        }
    }
    void drawGrowth(){
        int r=previewRank;
        a.label(t("云巢 ","雲巢 ","Roost ")+r+" / "+Journal.COUNT+"   ·   "+roostName(r)+"    "+factor(r),mx,my-119,21,INK);
        Roost.draw(a,mx,my-34,190,r,anim);
        for(int i=0;i<Special.COUNT;i++){
            float u=mx+(i%6<3?-1:1)*(110+23*(i/6)),v=my-66+(i%3)*32;
            a.star(u,v,9,(special.mask&(1<<i))!=0?0xffe59239:0x30136469);
        }
        if(r>0)a.arrow(mx-197,my-40,180,1.35f,TEAL);
        if(r<Journal.COUNT)a.arrow(mx+197,my-40,0,1.35f,TEAL);
        a.label(r>journal.rank?t("预览  ·  完成每组任务升一级","預覽  ·  完成每組任務升一級","Preview   ·   Finish a set to grow"):
            r==journal.rank?t("当前云巢","當前雲巢","Current roost"):t("已解锁","已解鎖","Unlocked"),mx,my+46,17,TEAL);
        a.line(mx-215,my+84,mx+215,my+84,4,0x30136469);
        for(int start=growthStart(),i=start;i<=start+10;i++){
            float x=mx+43*(i-start-5);
            if(i==r)a.ring(x,my+84,18,2,RED);
            a.dot(x,my+84,14,i<=journal.rank?TEAL:0xffd9e2cf);
            a.label(""+i,x,my+84,14,i<=journal.rank?PAPER:INK);
        }
    }
    void drawJournal(){
        panel(642,434);a.close(mx+278,my-174);
        int rank=journal.rank;
        boolean done=rank==Journal.COUNT;
        for(int i=0;i<3;i++){
            float x=mx-179+170*i;
            if(bookTab==i)a.pill(x,my-167,154,40,20,TEAL);
            a.label(i==0?t("云巢任务","雲巢任務","Goals"):i==1?t("特殊任务","特殊任務","Special"):t("云巢成长","雲巢成長","Growth"),x,my-167,21,bookTab==i?PAPER:TEAL);
        }
        if(bookTab==1)drawSeals();
        else if(bookTab==2)drawGrowth();
        else{
        Roost.draw(a,mx-220,my-122,62,rank,anim);
        a.label(t("经典基础倍率  ","經典基礎倍率  ","Classic multiplier  ")+factor(rank)+(done?t("   全部完成","   全部完成","   Complete"):"   →   "+factor(rank+1)),mx,my-126,18,TEAL);
        for(int i=0;i<3;i++){
            float y=my-68+63*i;
            int best=journal.best[i],target=journal.goal(i);
            boolean hit=best>=target;
            a.pill(mx,y,526,55,14,hit?0xffffe8b7:0x10136469);
            a.dot(mx-230,y,16,hit?RED:0x26136469);
            a.star(mx-230,y,11,hit?PAPER:0x82136469);
            a.label(missionName(journal.type(i)),mx-60,y-6,19,INK);
            a.label(best+" / "+target,mx+181,y-6,19,hit?RED:TEAL);
            if(journal.type(i)==Journal.SECONDS&&!hit)
                a.label("−"+(target-best)+" s",mx+72,y-6,16,TEAL);
            a.line(mx-192,y+15,mx+220,y+15,5,0x2218656a);
            if(best>0)a.line(mx-192,y+15,mx-192+412f*best/target,y+15,5,hit?RED:TEAL);
        }
        String dailyGoal=challenge.type==0?t("顺坡且无双倍到第 2 岛","順坡且無雙倍到第 2 島","Slide to island 2, no ×2"):
            challenge.type==1?t("单岛顺坡","單島順坡","Slides on one island"):t("单岛星币＋顺坡","單島星幣＋順坡","Island coins + slide");
        String status=oldCardHint&&challenge.type==2&&!challenge.won?t("补滑一次","補滑一次","Slide once"):challenge.won?t("已达成","已達成","Done"):challenge.failed?t("下局再试","下局再試","Retry"):
            challenge.type==2?challenge.progress+"/12   "+(challenge.slide?"1/1":"0/1"):
                challenge.progress+" / "+challenge.goal;
        a.pill(mx,my+108,528,31,14,challenge.won?0xffffe5a7:0xffdceadc);
        a.label(t("今日挑战","今日挑戰","Daily"),mx-200,my+108,16,TEAL);
        a.label(dailyGoal,mx-4,my+108,16,INK);
        a.label(status,mx+196,my+108,16,TEAL);
        }
        if(journalParent==HOME)a.button(mx,my+155,222,50,true,t("经典出发","經典出發","Fly Classic"),1);
        else a.label(t("本局最长双倍   ","本局最長雙倍   ","Longest streak   ")+tenths(f.longest)+"    ·    "+factor(journal.startRank),mx,my+158,19,TEAL);
    }
    void drawBook(){
        panel(642,435);a.close(mx+278,my-174);
        a.label(t("飞行手记","飛行手記","Flight journal")+"   "+medalCount()+"/6",mx,my-169,28,INK);
        String[] names={t("拾取星光","拾取星光","Gather stars"),t("收集风之信","收集風之信","Catch letters"),
                t("连续顺坡","連續順坡","Land in a row"),t("经典里程","經典里程","Classic meters"),
                t("单局通过航段","單局通過航段","Legs in one run"),t("夜航夺冠","夜航奪冠","Win a night race")};
        for(int i=0;i<6;i++){
            float x=mx+(i%2-.5f)*289,y=my-95+i/2*73;
            int n=value(i);boolean done=n>=goals[i];
            a.pill(x,y,272,61,17,done?0xffffe3a9:0x16136469);
            a.dot(x-107,y,17,done?RED:0x26136469);
            a.star(x-107,y,12,done?PAPER:0x98136469);
            a.label(names[i],x-14,y-6,16,INK);
            a.label(min(n,goals[i])+"/"+goals[i],x+85,y-6,15,TEAL);
            a.line(x-71,y+14,x+105,y+14,5,0x3018656a);
            if(n>0)a.line(x-71,y+14,x-71+176*min(1,n/(float)goals[i]),y+14,5,done?RED:TEAL);
        }
        a.label(t("顺坡落地，谷底松开。连续起飞三次后得分翻倍","順坡落地，谷底鬆開。連續起飛三次後得分翻倍","Link three clean takeoffs for ×2. A miss breaks it."),mx,my+103,17,TEAL);
        a.label(t("过海时轻点可提前落地，顺坡接上可以保留双倍","過海時輕點可提前落地，順坡接上可以保留雙倍","Tap at sea to land sooner. A smooth arrival keeps ×2."),mx,my+131,16,TEAL);
        a.label((marathon?"9.6 km  ":"4.8 km  ")+(daily==day()&&recordMs!=0?seconds(recordMs):"—"),mx-171,my+171,16,TEAL);
        a.label(t("最高分  ","最高分  ","Best  ")+maxScore,mx+177,my+171,16,TEAL);
        a.chip(mx,my+171,174,39,2);
        a.label(t("经典纪录   ›","經典紀錄   ›","Classic records  ›"),mx,my+171,19,TEAL);
    }
    void panel(float width,float height){
        a.c.drawColor(0x60103240);a.pill(mx,my+7,width,height,37,0x67153b46);
        a.pill(mx,my,width+4,height+4,39,0xff956141);
        a.pill(mx,my,width,height,37,0xfffff7df);
        a.pen(0x50c49e59,1.6f);a.c.drawRoundRect(mx-width/2+8,my-height/2+8,mx+width/2-8,my+height/2-8,31,31,a.p);
    }
    void drawStats(){
        boolean pause=state==PAUSE;
        panel(534,405);
        String str=pause?t("稍作休息","稍作休息","Paused"):f.over?t("日落归巢","日落歸巢","Sundown"):t("飞行记录","飛行紀錄","Flight log");
        if(f.classic())str+="   ·   "+t("第 "+f.island()+" 岛","第 "+f.island()+" 島","Island "+f.island());
        if(f.race&&!pause)str=f.over?t("冲线  第 ","衝線  第 ","Finish   #")+place()+t(" 名"," 名",""):t("提前返航","提前返航","Retired");
        a.label(str,mx,my-154,30,TEAL);
        a.label(f.race?seconds((int)round(f.time*1000)):f.meters()+" m",mx,my-101,43,INK);
        a.stamp(mx-182,my-61,.72f,false);a.label(""+f.stars,mx-148,my-61,18,INK);
        a.stamp(mx-89,my-61,.52f,true);a.label(""+f.letters,mx-54,my-61,18,INK);
        a.pill(mx+102,my-61,224,27,14,0xffffdfa3);
        a.label("×2   "+tenths(f.doubleTime)+"   +"+f.scaled(f.extra),mx+102,my-61,16,INK);
        for(int i=0;i<4;i++){
            float x=mx+(i-1.5f)*119;
            a.label(i==0?t("得分","得分","Score"):i==1?t("顺坡滑行","順坡滑行","Smooth"):i==3?t("触云次数","觸雲次數","Touches"):t("最长连击","最長連擊","Best chain"),x,my-25,17,TEAL);
            a.label(i==0?""+f.score():i==1?""+f.clean:i==3?""+f.clouds:"×"+f.maxChain,x,my+3,25,INK);
        }
        if(f.eligibleArcs>0)a.label(t("触云 ","觸雲 ","Cloud ")+f.clouds+"/"+f.eligibleArcs+"  "+Math.round(100f*f.clouds/f.eligibleArcs)+"%",mx+173,my+28,14,TEAL);
        if(f.classic()){
            a.pill(mx,my+30,194,26,12,0xffd6e9d7);
            a.label((special.earned!=0?t("新星章","新星章","New seal"):journal.advanced?t("已升级","已升級","Level up"):t("任务","任務","Goals"))+"  "+factor(journal.rank)+"  ›",mx,my+30,16,TEAL);
        }
        if(canRetry()){
            a.pill(mx,my+30,194,28,12,0xffd6e9d7);
            a.label(t("重练这一跳","重練這一跳","Retry last jump"),mx,my+30,16,TEAL);
        }
        a.button(mx-105,my+77,192,55,true,pause?t("继续","繼續","Resume"):t("再飞一次","再飛一次","Again"),0);
        a.button(mx+105,my+77,192,55,false,pause?t("结束本局","結束本局","Finish"):t("返回主页","返回主頁","Home"),0);
        if(pause){
            a.label(t("设置","設定","Settings"),mx-97,my+143,19,TEAL);
            a.label(t("重新开始","重新開始","Restart"),mx+97,my+143,19,TEAL);
        }else{
            String rec=f.meters()>prevBest?t("新纪录！","新紀錄！","New record!"):t("最远  ","最遠  ","Best  ")+(f.free?freeBest:best)+" m";
            if(f.race)rec=recordMs==0?t("未完赛","未完賽","No finish"):t("今日最快  ","今日最快  ","Day best  ")+seconds(recordMs);
            if(medalCount()>medals)rec+=t("    徽章 +","    徽章 +","    Badges +")+(medalCount()-medals);
            a.label(rec,mx,my+143,20,(f.race?f.over&&(prevMs==0||recordMs<prevMs):f.meters()>prevBest)?RED:TEAL);
        }
    }
    void drawOptions(){
        panel(531,464);a.close(mx+227,my-191);a.label(t("设置","設定","Settings"),mx,my-185,29,INK);
        String on=t("开启","開啟","On"),off=t("关闭","關閉","Off"),auto=t("自动","自動","Auto");
        for(int i=0;i<9;i++){
            String key,value;
            switch(i){
                case 0:key=t("语言","語言","Language");value=language==0?t("跟随系统","跟隨系統","System"):language==1?"简体中文":language==2?"繁體中文":"English";break;
                case 1:key=t("画质","畫質","Graphics");value=quality==0?auto:quality==1?t("流畅","流暢","Light"):t("精细","精細","High");break;
                case 2:key=t("帧率上限","幀率上限","FPS limit");value=limit==0?auto:CAPS[limit]+" FPS";break;
                case 3:key=t("自由模式落点","自由模式落點","Free flight guide");value=tips?on:off;break;
                case 4:key=t("游戏音效","遊戲音效","Effects");value=sound?on:off;break;
                case 8:key=t("镜头缩放","鏡頭縮放","Camera zoom");value=fixedLens?t("固定","固定","Fixed"):t("自然","自然","Natural");break;
                case 7:key=t("飞行叫声","飛行叫聲","Flight calls");value=voice?on:off;break;
                case 6:key=t("背景音乐","背景音樂","Music");value=music?on:off;break;
                default:key=t("触感反馈","觸感回饋","Haptics");value=vibe?on:off;
            }
            float y=panelRow(i);
            a.label(key,mx-125,y,20,INK);a.pill(mx+104,y,213,33,17,0x18136264);
            a.label(value,mx+91,y,19,TEAL);a.arrow(mx+187,y,0,.75f,TEAL);
        }
        a.label("Cloud Hopper   ·   v0.6.40"+(drawRate>0?t("    最近绘制 ","    最近繪製 ","    Last draw ")+drawRate+" FPS":""),mx,my+199,16,0xff5a7976);
    }
    void drawPets(){
        panel(642,331);a.close(mx+278,my-125);a.label(t("选择旅伴","選擇旅伴","Choose a friend"),mx,my-112,29,INK);
        for(int i=0;i<4;i++){
            float x=petSlot(i),y=my+12;
            a.petCard(x,y,i==animal);
            a.critter(x+6,y-13+sn(i+anim*3)*3,1.42f,i,-4,7+sn(i+anim*4)*7,0,false);
            String name=i==0?t("小雀","小雀","Finch"):i==1?t("企鹅","企鵝","Penguin"):i==2?t("花猫","花貓","Calico"):t("飞鼠","飛鼠","Squirrel");
            a.label(name,x,y+54,20,INK);
        }
        a.chip(mx,my+124,226,42,2);
        a.label(t("当前旅伴叫声  ›","當前旅伴叫聲  ›","Current calls  ›"),mx,my+124,19,TEAL);
    }
    void drawMixer(){
        panel(642,435);a.close(mx+278,my-174);
        a.critter(mx-136,my-169,.94f,animal,-5,6,0,false);
        a.label(t("旅伴叫声","旅伴叫聲","Friend's calls"),mx,my-169,28,INK);
        a.label(voice?t("点左侧试听，右侧开关只对当前旅伴生效","點左側試聽，右側開關只對當前旅伴生效","Tap left to listen. Switches apply to this friend."):
            t("飞行叫声已在设置中关闭","飛行叫聲已在設定中關閉","Flight calls are off in settings."),mx,my-134,15,TEAL);
        for(int i=0;i<Calls.PER_PET;i++){
            float y=my-96+i*53;
            String label=i==0?t("顺势起飞","順勢起飛","Glide"):i==1?t("高飞","高飛","Climb"):
                i==2?t("触云","觸雲","Cloud"):i==3?t("连滑双倍","連滑雙倍","Double"):t("重撞","重撞","Hard landing");
            boolean on=(mask&(1<<i))!=0;
            a.pill(mx,y,528,46,18,0x11136469);
            a.dot(mx-227,y,15,voice?TEAL:0x59264649);
            a.move(mx-231,y-7);a.l(mx-220,y);a.l(mx-231,y+7);a.wash(PAPER);
            a.label(label,mx-76,y,19,INK);
            a.pill(mx+189,y,129,33,16,on?0xff1d7369:0xffd5d5c8);
            a.dot(mx+(on?235:143),y,12,PAPER);
            a.label(on?t("开启","開啟","On"):t("关闭","關閉","Off"),mx+(on?175:203),y,16,on?PAPER:INK);
        }
        a.label(t("恢复全部叫声","恢復全部叫聲","Restore all calls"),mx,my+168,17,TEAL);
    }
}

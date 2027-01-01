package studio.cloudhopper.game;

import android.content.SharedPreferences;
import static studio.cloudhopper.game.Art.*;

/** Independent single-run highs for Classic. Saving again on resume is idempotent. */
final class Records {
    private static final int SCORE=0, DISTANCE=1, STREAK=2, ISLAND=3,
            SLIDES=4, CHAIN=5, CLOUDS=6, COINS=7;
    private static final String[] KEYS={
        "classic.score","classic.metres","classic.streakTicks","classic.island",
        "classic.slides","classic.chain","classic.touches","classic.coins"
    };
    private static final String[][] LABELS={
        {"最高得分","最高得分","High score"},
        {"最远距离","最遠距離","Distance"},
        {"最长双倍","最長雙倍","Longest ×2"},
        {"最远岛屿","最遠島嶼","Island"},
        {"顺坡起飞","順坡起飛","Smooth slides"},
        {"最长连击","最長連擊","Best chain"},
        {"触碰云层","觸碰雲層","Cloud touches"},
        {"收集星币","收集星幣","Coins"}
    };
    private final int[] best=new int[KEYS.length];
    private final String[] display=new String[KEYS.length];
    private Flight active;

    void load(SharedPreferences p){
        active=null;
        for(int i=0;i<KEYS.length;i++){
            int n=Math.max(-1,Safe.number(p,KEYS[i],-1));
            // Legacy stars, chain and areas combine modes. Only these two
            // previous highs belonged exclusively to Classic.
            if(i==SCORE||i==DISTANCE){
                int legacy=Safe.number(p,i==SCORE?"score":"best",0);
                if(legacy>n && legacy>0)n=legacy;
            }
            set(i,n);
        }
    }

    void begin(Flight f){active=f.classic()?f:null;}

    private void set(int i,int n){
        best[i]=n;
        if(n<0)display[i]="—";
        else if(i==DISTANCE)display[i]=n+" m";
        else if(i==STREAK){
            // Keep the full tick count on disk, truncate to tenths like the HUD.
            int tenths=(int)Math.floor(n*Flight.STEP*10+1e-7);
            display[i]=tenths/10+"."+tenths%10+" s";
        }else display[i]=Integer.toString(n);
    }

    void save(Flight f,SharedPreferences p){
        if(active!=f||!f.classic()||f.time<=0)return;
        SharedPreferences.Editor edit=null;
        for(int i=0;i<KEYS.length;i++){
            int n;
            switch(i){
                case SCORE:if(!f.over)continue;n=f.score();break;
                case DISTANCE:n=f.meters();break;
                case STREAK:n=(int)Math.min(Integer.MAX_VALUE,Math.round(f.longest/Flight.STEP));break;
                case ISLAND:n=f.island();break;
                case SLIDES:n=f.clean;break;
                case CHAIN:n=f.maxChain;break;
                case CLOUDS:n=f.clouds;break;
                default:n=f.stars;
            }
            if(n<=best[i])continue;
            if(edit==null)edit=p.edit();
            set(i,n);
            edit.putInt(KEYS[i],n);
        }
        if(edit!=null)edit.apply();
    }

    void draw(Game g){
        Art a=g.a;
        float mx=g.mx,my=g.my;
        g.panel(642,435);
        a.close(mx+278,my-174);
        a.label(g.t("经典模式 · 单局纪录","經典模式 · 單局紀錄","Classic · Personal bests"),mx,my-169,28,INK);
        a.star(mx-185,my-169,11,GOLD);
        a.star(mx+185,my-169,11,GOLD);
        for(int i=0;i<KEYS.length;i++){
            float x=mx+(i%2==0?-144:144),y=my-99+65*(i/2);
            boolean featured=i<2;
            a.pill(x,y,273,55,15,featured?0xffffe8b7:0x14136469);
            String[] text=LABELS[i];
            a.label(g.t(text[0],text[1],text[2]),x-59,y,17,INK);
            a.line(x+9,y-11,x+9,y+11,2,0x28186469);
            String value=i==SCORE?(g.maxScore==0?"—":Integer.toString(g.maxScore)):display[i];
            a.p.setTypeface(a.bold);
            a.p.setTextSize(22);
            float width=a.p.measureText(value);
            float size=width>103?22*103/width:22;
            a.label(value,x+68,y,size,best[i]<0?0x86186469:featured?0xff9b4127:TEAL);
        }
        if(best[SCORE]>g.maxScore)a.label(g.t("旧版历史分  ","舊版歷史分  ","Legacy best  ")+best[SCORE],mx+198,my+168,15,TEAL);
        a.button(mx,my+168,212,46,false,g.t("返回徽章 ‹","返回徽章 ‹","Badges ‹"),0);
    }
}

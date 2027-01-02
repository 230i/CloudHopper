package studio.cloudhopper.game;

import static java.lang.Math.*;
import static studio.cloudhopper.game.Art.*;
import static studio.cloudhopper.game.Nightfall.*;

/** The final hillside and the animal share the camera of the last flight frame. */
final class Bedtime {
    static void land(Game g,float x,float zero){
        Art a=g.a; Nightfall n=g.rest;
        float start=(float)g.scene.cy;
        Flight.Ridge r=g.f.terrain;
        float surface=(float)r.height(g.scene.cx);
        float slope=(float)atan(r.d);
        float size=(float)g.lens.size(g.f);
        float radius=24*size;
        float target=g.f.onGround?start:surface-radius/(float)cos(slope);
        float q=Daylight.ease(n.age/n.land);
        float y=zero+g.zoom*n.y(start,target);
        float tuck=g.animal==2?7:g.animal==1?-3:g.animal==3?4:0;
        float angle=g.angle+q*((float)toDegrees(slope)*.65f+tuck-g.angle);
        float scale=size*g.zoom;
        a.sleeping=n.age>=min(.12,n.land);
        a.t=g.anim+(float)n.age;
        a.c.save();a.c.translate(x,zero+surface*g.zoom);
        a.c.rotate((float)toDegrees(slope));
        a.oval(0,1,28*scale,5*scale,alpha(0xff091537,q*.54f));
        a.c.restore();
        a.critter(x,y,scale,g.animal,angle,g.wingPose*(1-q)+(n.foldedWing()*(g.animal==2?.42f:g.animal==3?1.4f:1))*q,0,false);
        a.sleeping=false;
        float t=(float)(n.age-n.land);
        for(int i=0;i<3;i++){
            float v=(t-.08f-i*.59f)/1.77f;
            if(v<=0)continue;
            v%=1;
            float u=x+22*scale+v*24+6*sn(v*PI*2);
            a.text("z",u,y-19*scale-70*v,14+v*12,alpha(PAPER,sn(PI*v)*.95f),a.hand);
        }
    }
    static void draw(Game g){
        if(g.state!=Game.SLEEP)return;
        Nightfall n=g.rest;Art a=g.a;
        float k=g.resultScale(),r=n.card(),b=n.actions(),up=n.badge();
        a.c.save();a.c.translate(g.mx+X*k,g.my);a.c.scale(k,k);
        if(up>0){
            a.c.save();a.c.translate(0,18*(1-up));a.c.scale(.88f+.12f*up,.88f+.12f*up);
            a.star(0,-97,27,alpha(GOLD,up));
            a.label(g.t("云巢升级 · 下局","雲巢升級 · 下局","Next flight"),0,-37,28,alpha(PAPER,up));
            a.label(g.factor(g.journal.rank),0,14,43,alpha(0xffffd786,up));
            a.c.restore();
        }
        if(r>0){
            a.c.save();a.c.translate(0,-(1-r)*35);
            if(r<1)a.c.saveLayerAlpha(-244,-211,244,115,(int)(255*r));
            results(g);if(r<1)a.c.restore();a.c.restore();
        }
        if(b>0){
            a.c.save();a.c.translate(0,(1-b)*(g.my/k-115));
            if(!g.f.qualified())a.label(g.t("主动顺坡起飞一次，成绩和星币才会记录","主動順坡起飛一次，成績和星幣才會記錄","Slide and launch once to save scores and coins"),0,199,14,alpha(PAPER,b*.94f));
            else if(g.noticeIn>0)a.label(g.goalRecap(),0,199,14,alpha(PAPER,b*.90f));
            a.button(-164,151,154,53,true,g.t("原图再飞","原圖再飛","Same map"),0);
            a.button(0,151,154,53,false,g.t("换张地图","換張地圖","New map"),0);
            a.button(164,151,154,53,false,g.t("返回主页","返回主頁","Home"),0);
            a.c.restore();
        }
        a.c.restore();
    }
    private static void results(Game g){
        Art a=g.a;Flight f=g.f;
        Leaderboard scores=f.night?g.nightRanks[0]:g.board;
        if(f.night)a.pill(0,-41,462,306,35,0xd6274053);
        final int soft=0xffd5e7fa,honey=0xffffd786;
        String title=g.t("第 "+f.island()+" 岛","第 "+f.island()+" 島","Island "+f.island());
        a.label((f.night?g.t("破晓   ·   ","破曉   ·   ","Dawn   ·   "):"")+title+"   ·   "+f.meters()+" m",0,-167,20,soft);
        a.label(""+f.score(),0,-119,52,0x990f1b3e);a.label(""+f.score(),0,-122,52,honey);
        String best=g.personalBest?g.t("新得分纪录","新得分紀錄","New high score"):f.meters()>g.prevBest?g.t("新距离纪录","新距離紀錄","New distance record"):
            g.t("最远 ","最遠 ","Best ")+(f.night?g.nightBest:g.best)+" m";
        int extra=g.medalCount()-g.medals;
        if(extra>0)best+=g.t("   徽章 +","   徽章 +","   Badges +")+extra;
        String rank=!f.qualified()?g.t("本局未上榜","本局未上榜","Unranked"):g.lastRank>0?g.t("本机 #","本機 #","Local #")+g.lastRank:g.t("未进前 20","未進前 20","Outside top 20");
        a.label(best+"    ·    "+rank+"  ›",0,-82,15,g.personalBest?honey:soft);
        if(g.personalBest){
            float r=6+1.4f*sn(g.rest.age*4);
            a.star(-139,-123,r,honey);a.star(139,-123,r,honey);
        }
        // A window onto the actual score table. Keep #1 and #20 and
        // sparse first-run tables centred without duplicating any entry.
        int count=min(scores.size,3);
        int first=max(0,min(scores.size-count,(g.lastRank>0?g.lastRank:scores.size)-2));
        for(int j=0;j<count;j++){
            int row=first+j;
            boolean active=row+1==g.lastRank;
            float x=120*(j-(count-1)*.5f);
            a.pill(x,-52,115,29,14,active?0xffffd786:0x8820385b);
            a.label("#"+(row+1)+"  "+scores.rows[row].score,x,-52,15,active?0xff263e54:soft);
        }
        a.c.save();a.c.translate(0,24);
        for(int i=0;i<3;i++){
            float x=(i-1)*115;
            a.label(i==0?g.t("顺坡滑行","順坡滑行","Smooth"):i==1?g.t("最长连击","最長連擊","Best chain"):g.t("触云次数","觸雲次數","Touches"),x,-40,15,soft);
            a.label(i==0?""+f.clean:i==1?"×"+f.maxChain:""+f.clouds,x,-16,22,PAPER);
        }
        a.stamp(-158,15,.57f,false);a.label(""+g.shop.credit(f),-127,15,16,PAPER);
        a.stamp(-72,15,.44f,true);a.label(""+f.letters,-42,15,16,PAPER);
        boolean polar=f.auroraTime>0||f.aurora();
        a.label(g.bonusSummary(),84,15,polar?13:15,honey);
        String record=g.t("连续加倍 ","連續加倍 ","Best streak ")+g.tenths(f.longest);
        if(polar)record+="   ·   "+g.t("极光 ","極光 ","Aurora ")+g.tenths(f.auroraTime);
        a.label(record+"   ·   "+g.t("触云 ","觸雲 ","Clouds ")+f.clouds+"/"+f.eligibleArcs,0,39,polar?13:15,soft);
        a.c.restore();
        a.pill(0,92,238,35,18,0xff274969);
        a.label((g.special.earned!=0?g.t("新星章","新星章","New seal"):g.journal.advanced?g.t("下局","下局","Next flight"):g.t("任务","任務","Goals"))+"   "+g.factor(g.journal.rank)+"    ›",0,92,18,honey);
    }
}

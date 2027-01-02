package studio.cloudhopper.game;

import static studio.cloudhopper.game.Art.*;
import static studio.cloudhopper.game.Wardrobe.*;
import static java.lang.Math.*;

/** One catalogue and one large preview. No currency writes on preview or Back. */
final class DressingRoom {
    private static int cols(int tab){return tab==SET?3:4;}
    static float cx(int tab,int k){return 111+((k%cols(tab))-(cols(tab)-1)*.5f)*(tab==SET?116:89);}
    static float cy(int tab,int k){return -59+69*(k/cols(tab))+(tab==SET||tab==BACK?31:0);}
    static int at(int tab,float x,float y){
        for(int id=START[tab];id<START[tab+1];id++){
            int k=id-START[tab];
            if(abs(x-cx(tab,k))<=(tab==SET?54:41)&&abs(y-cy(tab,k))<=31)return id;
        }
        return 0;
    }
    static void touch(Game g,float x,float y){
        Wardrobe w=g.closet;
        if(w.confirm!=0){
            if(abs(y-55)<27&&abs(x-88)<78)w.apply(g,w.confirm);
            w.confirm=0;return;
        }
        if(abs(x-278)<34&&abs(y+174)<32||abs(x)>321||abs(y)>217){w.back();return;}
        if(abs(y+119)<23&&abs(x)<291){
            w.choose(max(0,min(4,(int)((x+292)/117))));return;
        }
        int id=at(w.tab,x,y);
        if(id>0){w.pick=id;return;}
        if(abs(y-158)<26){
            if(abs(x+186)<97){if(!tabEmpty(w.tab,w.looks[w.pet])){w.apply(g,0);w.pick=0;}return;}
            if(abs(x-111)<155&&w.looks[w.pet]!=w.preview()){
                if(w.available(g,w.pick))w.apply(g,w.pick);
                else if(COST[w.pick]>0&&g.wallet()>=COST[w.pick])w.confirm=w.pick;
            }
        }
    }
    static String tab(Game g,int i){
        switch(i){
            case HEAD:return g.t("头饰","頭飾","Head");
            case NECK:return g.t("颈饰","頸飾","Neck");
            case BACK:return g.t("背饰","背飾","Back");
            case TRAIL:return g.t("尾迹","尾跡","Trails");
            default:return g.t("套装","套裝","Sets");
        }
    }
    static void icon(Art a,int id,float x,float y,float scale){
        a.c.save();a.c.translate(x,y);a.c.scale(scale,scale);
        switch(slot(id)){
            case HEAD:a.c.translate(0,4);a.gear.hat(id,0);break;
            case NECK:
                a.move(-11,-4);a.q(0,4,11,-3);a.q(4,8,-11,2);a.sticker(Finery.COLORS[id],0xff74432b,.7f);
                a.gear.pendant(id,0);break;
            case BACK:a.c.translate(9,-5);a.gear.pack(id,.5f,0,0);break;
            case TRAIL:
                a.oval(0,0,13,8,0xff436575);
                for(int k=0;k<3;k++)a.gear.mote(id,7-7*k,-1+1.4f*k,6-k,k,.94f);break;
            default:
                a.oval(0,0,15,8,alpha(Finery.COLORS[id],.42f));
                a.c.translate(-4,0);a.gear.hat(base(replace(0,SET,id),HEAD),0);
                a.c.translate(10,5);a.gear.pendant(base(replace(0,SET,id),NECK),0);
        }
        a.c.restore();
    }
    static String action(Game g,boolean equipped){
        Wardrobe w=g.closet;int id=w.pick,cost=COST[id];
        if(id==0)return g.t("请选择装扮","請選擇裝扮","Choose an item");
        if(equipped)return g.t("已佩戴","已佩戴","Equipped");
        if(w.available(g,id))return g.t("佩戴","佩戴","Equip");
        if(cost<=-101)return g.t("极光 · ","極光 · ","Aurora · ")+Lights.name(g,-101-cost);
        if(cost<0)return g.t("云巢 "+(-cost)+" 级解锁","雲巢 "+(-cost)+" 級解鎖","Nest level "+(-cost));
        if(g.wallet()<cost)return g.t("还差 "+(cost-g.wallet())+" 星币","還差 "+(cost-g.wallet())+" 星幣","Need "+(cost-g.wallet())+" more coins");
        return g.t("解锁并佩戴","解鎖並佩戴","Unlock & equip")+"   "+cost;
    }
    static void draw(Game g){
        Wardrobe w=g.closet;Art a=g.a;
        g.panel(642,434);a.c.save();a.c.translate(g.mx,g.my);
        a.close(278,-174);
        a.pill(-216,-171,151,35,18,0xfff4e4be);a.stamp(-272,-171,.65f,false);
        a.label(""+g.wallet(),-201,-171,g.wallet()>=10000000?14:19,INK);
        a.label(g.petName(w.pet)+g.t("的衣橱","的衣櫥"," · Wardrobe"),0,-172,g.lang==3?22:25,INK);
        a.pill(0,-119,585,41,20,0x10136469);
        for(int i=0;i<5;i++){
            float x=(i-2)*117;
            if(i==w.tab)a.pill(x,-119,114,41,21,TEAL);
            a.label(tab(g,i),x,-119,19,i==w.tab?PAPER:TEAL);
        }
        int id=w.pick,look=w.preview(),outfit=w.looks[w.pet];
        boolean equipped=outfit==look,ready=w.available(g,id);
        a.pill(-186,8,210,195,30,0xffffe9bd);
        a.pill(-186,6,208,194,30,0xffd9eee5);
        float wave=sn(a.t*2.6f),sway=sn(a.t*1.88f);
        a.oval(-186,69,55-3*wave,6,0x1a19606a);
        a.star(-108,-66,7,0xfffff6ca);a.star(-270,36,8,0xfffff6ca);
        int trail=base(look,TRAIL);
        if(trail!=0){
            a.oval(-241,1,42,17,0x14277587);
            a.oval(-242,2,37,11,0x19277587);
            for(int k=0;k<6;k++){
                float z=(k+a.t*2.3f)%6,ratio=1-z/6;
                a.gear.mote(trail,-222-10*z,3+wave*6+sn(k*7+a.t*3)*9,5+6*ratio,k,ratio);
            }
        }
        a.gear.airflow=.56f+.24f*wave;a.gear.preview=look;
        a.critter(-171,11+wave*4,2.12f,w.pet,sway*7-3,10+14*wave,0,false);
        a.gear.preview=-1;a.gear.airflow=0;
        a.label(name(id,g.lang),-186,87,18,INK);
        for(int item=START[w.tab];item<START[w.tab+1];item++){
            int k=item-START[w.tab];
            float x=cx(w.tab,k),y=cy(w.tab,k),width=w.tab==SET?108:81;
            boolean own=w.available(g,item),on=wearing(outfit,w.tab,item),focus=id==item;
            a.pill(x,y+2,width,62,13,0x2d976233);
            a.pill(x,y,width,62,13,focus?TEAL:0xffe8d1a3);
            a.pill(x,y,width-(focus?5:2),focus?57:60,11,focus?0xffd1f1df:own?0xffffedc1:0xfffff3d9);
            icon(a,item,x,y-6,w.tab==SET?1.46f:1.59f);
            if(on){
                a.dot(x+width*.5f-11,y-19,8,TEAL);
                a.line(x+width*.5f-15,y-19,x+width*.5f-12,y-16,1.9f,PAPER);
                a.line(x+width*.5f-12,y-16,x+width*.5f-7,y-22,1.9f,PAPER);
            }
            int cost=COST[item];
            if(own)a.label(on?g.t("已佩戴","已佩戴","Worn"):g.t("已拥有","已擁有","Owned"),x,y+19,13,TEAL);
            else if(cost>0){a.stamp(x-18,y+18,.38f,false);a.label(""+cost,x+8,y+18,14,0xff955222);}
            else a.label(cost<=-101?g.t("极光","極光","Aurora"):g.t("云巢 ","雲巢 ","Nest ")+(-cost),x,y+19,13,0xff765278);
        }
        boolean clear=tabEmpty(w.tab,outfit);
        if(clear)a.pill(-186,158,190,44,22,0x142f6459);
        else a.chip(-186,158,190,44,0);
        a.label(w.tab==SET?g.t("恢复原貌","恢復原貌","Reset all"):g.t("摘下","摘下","Remove"),-186,158,19,clear?0xff72867e:INK);
        boolean enabled=!equipped&&(ready||COST[id]>0&&g.wallet()>=COST[id]);
        if(enabled)a.chip(111,158,304,45,1);
        else a.pill(111,158,304,45,22,0xffeadfbe);
        a.label(action(g,equipped),111,158,19,enabled?PAPER:INK);
        a.c.restore();
        if(w.confirm!=0){
            g.panel(440,234);float x=g.mx,y=g.my;
            a.label(name(id,g.lang),x,y-73,24,INK);
            a.label(g.t("花 "+COST[id]+" 星币解锁并佩戴？","花 "+COST[id]+" 星幣解鎖並佩戴？","Spend "+COST[id]+" coins and equip?"),x,y-27,20,TEAL);
            a.label(g.t("解锁后所有旅伴共享","解鎖後所有旅伴共享","Shared by all unlocked friends"),x,y+1,16,TEAL);
            for(int k=-1;k<=1;k+=2){
                a.chip(x+88*k,y+55,151,42,k==1?1:0);
                a.label(k==1?g.t("确认","確認","Confirm"):g.t("取消","取消","Cancel"),x+88*k,y+55,19,k==1?PAPER:INK);
            }
        }
    }
    static boolean tabEmpty(int tab,int outfit){return tab==SET?outfit==0:part(outfit,tab)==0;}
}

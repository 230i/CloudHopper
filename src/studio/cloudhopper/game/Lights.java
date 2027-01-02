package studio.cloudhopper.game;
import static studio.cloudhopper.game.Art.*;

/** The expedition lives in the journal. Keep reward order in sync with Expedition. */
final class Lights {
    static String phase(Game g,int stage){
        switch(stage){
            case 1:return g.t("极光初现","極光初現","First light");
            case 2:return g.t("星河穿行","星河穿行","Star river");
            case 3:return g.t("极夜绽放","極夜綻放","Polar bloom");
            default:return g.t("极光之巅","極光之巔","Zenith");
        }
    }
    static String name(Game g,int i){
        switch(i){
            case 0:return g.t("初见极光","初見極光","First light");
            case 1:return g.t("星河漫游","星河漫遊","Starlit glide");
            case 2:return g.t("云端之约","雲端之約","Cloud nine");
            case 3:return g.t("逐光者","逐光者","Light chaser");
            case 4:return g.t("长夜流星","長夜流星","Meteor");
            case 5:return g.t("极光桂冠","極光桂冠","Crowned");
            default:return g.t("永恒星河","永恆星河","Milky Way");
        }
    }
    static String goal(Game g,int i){
        switch(i){
            case 0:return g.t("连续加倍 30 秒","連續加倍 30 秒","30 s streak");
            case 1:return g.t("一次极光中主动顺坡 2 次","一次極光中主動順坡 2 次","2 slides in one Aurora");
            case 2:return g.t("极光中触云","極光中觸雲","Touch a cloud in Aurora");
            case 3:return g.t("极光中平稳跨岛","極光中平穩跨島","Land safely in Aurora");
            case 4:return g.t("连续加倍 40 秒","連續加倍 40 秒","40 s streak");
            case 5:return g.t("连续加倍 45 秒","連續加倍 45 秒","45 s streak");
            default:return g.t("累计极光  ","累計極光  ","Aurora  ")+g.expedition.total/240+" / 300 s";
        }
    }
    static String prize(Game g,int i){
        switch(i){
            case 0:return g.t("极光围巾","極光圍巾","Scarf");
            case 1:return g.t("星星发饰","星星髮飾","Star pin");
            case 2:return g.t("星云尾迹","星雲尾跡","Nebula trail");
            case 3:return g.t("极光披风","極光披風","Cape");
            case 4:return g.t("流星尾迹","流星尾跡","Comet trail");
            case 5:return g.t("极光皇冠","極光皇冠","Crown");
            default:return g.t("星河套装","星河套裝","Galaxy set");
        }
    }
    static void draw(Game g){
        Art a=g.a;float mx=g.mx,my=g.my;
        a.pill(mx,my-111,550,52,16,0xff25385e);
        for(int i=0;i<4;i++){
            float x=mx-206+124*i;
            a.star(x-42,my-112,7+i,i==0?SkyEffects.JADE:i==1?0xfface0ff:i==2?0xffe1c8ff:0xffffdc98);
            a.label(phase(g,i+1),x+10,my-120,15,PAPER);
            a.label(Expedition.threshold(i+1)+" s",x+10,my-101,14,0xffb1edee);
        }
        a.label("×3",mx+234,my-111,23,SkyEffects.JADE);
        for(int i=0;i<Expedition.COUNT;i++){
            float y=my-65+29*i;
            boolean hit=(g.expedition.earned&(1<<i))!=0;
            a.pill(mx,y,547,27,10,hit?0xffd3eee0:0x0f125965);
            float x=mx-254;
            a.dot(x,y,10,hit?TEAL:0x28496771);
            a.star(x,y,7,hit?GOLD:0xfffcf7dd);
            a.label(name(g,i),mx-184,y,16,INK);
            a.label(goal(g,i),mx+3,y,15,TEAL);
            a.label(prize(g,i),mx+192,y,15,hit?0xff8b5027:0xff556b73);
            if(hit){
                a.line(mx+242,y,mx+246,y+4,2.4f,TEAL);
                a.line(mx+246,y+4,mx+254,y-5,2.4f,TEAL);
            }
        }
    }
}

package studio.cloudhopper.game;

import android.content.SharedPreferences;
import static studio.cloudhopper.game.Art.*;

/** Local, completed Classic runs. Old per-field bests may come from different runs. */
final class Leaderboard {
    static final int LIMIT=20;
    private static final String PREFIX="topClassic.";
    static final class Run {
        final int score,metres,island,pet,date;
        Run(int points,int distance,int area,int animal,int day){
            score=points;metres=distance;island=area;pet=animal;date=day;
        }
        boolean ahead(Run r){return score>r.score||score==r.score&&metres>r.metres;}
    }
    final Run[] rows=new Run[LIMIT];
    int size;
    int pages(){return Math.max(1,(size+4)/5);}
    private int add(Run run){
        if(run.score<=0||run.metres<0||run.island<1||run.pet<0||run.pet>=4||
                run.date<19000101||run.date>99991231)return 0;
        int i=0;
        while(i<size&&!run.ahead(rows[i]))i++;
        if(i==LIMIT)return 0;
        if(size<LIMIT)size++;
        System.arraycopy(rows,i,rows,i+1,size-1-i);
        rows[i]=run;
        return i+1;
    }
    void load(SharedPreferences p){
        size=0;
        int n=Math.min(LIMIT,Safe.number(p,PREFIX+"size",0));
        for(int i=0;i<n;i++){
            String k=PREFIX+i+".";
            add(new Run(Safe.number(p,k+"score",-1),Safe.number(p,k+"m",-1),
                    Safe.number(p,k+"island",-1),Safe.number(p,k+"pet",-1),Safe.number(p,k+"day",-1)));
        }
    }
    int submit(Flight f,int pet,int date,SharedPreferences p){
        if(!f.over||!f.classic()||f.time<=0)return 0;
        int rank=add(new Run(f.score(),f.meters(),f.island(),pet,date));
        if(rank==0)return 0;
        SharedPreferences.Editor e=p.edit().putInt(PREFIX+"size",size);
        for(int i=rank-1;i<size;i++){
            String k=PREFIX+i+".";
            Run r=rows[i];
            e.putInt(k+"score",r.score).putInt(k+"m",r.metres).putInt(k+"island",r.island)
             .putInt(k+"pet",r.pet).putInt(k+"day",r.date);
        }
        e.apply();
        return rank;
    }
    static void trophy(Art a,float x,float y){
        int rim=0xffa9562d;
        for(int i=-1;i<=1;i+=2){
            a.pen(rim,3);a.c.drawCircle(x+i*10,y-4,6,a.p);
        }
        a.line(x,y,x,y+11,5,rim);a.pill(x,y+12,20,5,2,rim);
        a.dot(x,y-3,10,rim);a.dot(x,y-4,9,GOLD);
        a.pill(x,y-8,20,9,2,GOLD);a.pill(x,y-12,24,3,2,rim);
        a.star(x,y-4,6,PAPER);
    }
    void draw(Game g){
        Art a=g.a;float x=g.mx,y=g.my;
        g.panel(642,435);a.close(x+278,y-174);
        trophy(a,x-170,y-170);
        a.label(g.t("经典 · 本机前 20 名","經典 · 本機前 20 名","Classic · Local top 20"),x,y-170,27,INK);
        a.label(g.t("名次","名次","Rank"),x-247,y-122,16,TEAL);
        a.label(g.t("旅伴","旅伴","Pet"),x-169,y-122,16,TEAL);
        a.label(g.t("得分","得分","Score"),x-66,y-122,16,TEAL);
        a.label(g.t("岛屿","島嶼","Island"),x+42,y-122,16,TEAL);
        a.label(g.t("距离","距離","Distance"),x+142,y-122,16,TEAL);
        a.label(g.t("日期","日期","Date"),x+245,y-122,16,TEAL);
        if(size==0){
            a.star(x,y-21,24,GOLD);
            a.label(g.t("完成一局经典飞行，留下第一条纪录","完成一局經典飛行，留下第一條紀錄",
                    "Finish a Classic flight to set your first score"),x,y+38,21,TEAL);
        }
        for(int row=0;row<5;row++){
            int n=g.boardPage*5+row;
            if(n>=size)break;
            Run r=rows[n];float v=y-84+48*row;
            boolean active=g.boardParent==Game.SLEEP&&g.lastRank==n+1;
            a.pill(x,v,576,43,14,active?0xffffdc94:n==0?0xffffebbe:0x11136469);
            if(n<3)a.dot(x-247,v,16,n==0?GOLD:n==1?0xffc2d8de:0xffeab088);
            a.label(""+(n+1),x-247,v,20,INK);
            a.critter(x-166,v,.56f,r.pet,0,6,0,false);
            a.label(""+r.score,x-66,v,22,active||n==0?0xffaa4123:INK);
            a.label(""+r.island,x+42,v,19,INK);a.label(r.metres+" m",x+142,v,17,TEAL);
            a.label(r.date/100%100+"/"+r.date%100,x+245,v,16,TEAL);
            if(active)a.star(x-204,v,8,RED);
        }
        if(size>5){
            a.chip(x-100,y+166,78,42,2);a.chip(x+100,y+166,78,42,2);
            a.label("‹",x-100,y+164,30,TEAL);a.label("›",x+100,y+164,30,TEAL);
            a.label((g.boardPage+1)+" / "+pages(),x,y+166,19,INK);
        }else a.label(g.t("按得分排名，同分时距离优先","按得分排名，同分時距離優先","Higher score first, then distance"),x,y+169,17,TEAL);
    }
}

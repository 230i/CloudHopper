package studio.cloudhopper.game;

import android.content.SharedPreferences;
import java.io.*;
import java.util.zip.CRC32;
import static studio.cloudhopper.game.Art.*;

/** Local, completed Classic runs. Old per-field bests may come from different runs. */
final class Leaderboard {
    static final int LIMIT=20;
    private final String PREFIX;
    final int metric;
    Leaderboard(){this(0);}
    Leaderboard(int key){this(key,false);}
    Leaderboard(int key,boolean night){metric=key;PREFIX=night?"moonRank42."+key+".":key==0?"topClassic.":"classicRank"+key+".";}
    int value(Run r){
        switch(metric){
            case 1:return r.metres;
            case 2:return r.streak;
            case 3:return r.clouds;
            case 4:return r.chain;
            default:return r.score;
        }
    }
    boolean ahead(Run a,Run b){
        int x=value(a),y=value(b);
        return x>y||x==y&&a.ahead(b);
    }
    static final class Run {
        final int score,metres,island,pet,date;
        int aurora=-1,slides=-1,clouds=-1,streak=-1,factor=-1,coins=-1,chain=-1;
        Run(int points,int distance,int area,int animal,int day){
            score=points;metres=distance;island=area;pet=animal;date=day;
        }
        boolean ahead(Run r){return score>r.score||score==r.score&&metres>r.metres;}
    }
    final Run[] rows=new Run[LIMIT];
    int size;
    int pages(){return Math.max(1,(size+4)/5);}
    private int add(Run run){
        if(run.score<=0||run.metres<0||run.island<1||run.pet<0||run.pet>=Calls.PETS||
                run.date<19000101||run.date>99991231)return 0;
        int i=0;
        if(value(run)<0)return 0;
        while(i<size&&!ahead(run,rows[i]))i++;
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
            Run r=new Run(Safe.number(p,k+"score",-1),Safe.number(p,k+"m",-1),
                    Safe.number(p,k+"island",-1),Safe.number(p,k+"pet",-1),Safe.number(p,k+"day",-1));
            r.slides=Safe.number(p,k+"slides",-1);r.clouds=Safe.number(p,k+"clouds",-1);
            r.aurora=Safe.number(p,k+"aurora",-1);r.streak=Safe.number(p,k+"streak",-1);r.factor=Safe.number(p,k+"factor",-1);
            r.coins=Safe.number(p,k+"coins",-1);r.chain=Safe.number(p,k+"chain",-1);add(r);
        }
    }
    int submit(Flight f,int pet,int date,SharedPreferences p){
        SharedPreferences.Editor edit=p.edit();
        int position=submitBatch(f,pet,date,edit);
        if(position>0)edit.apply();
        return position;
    }
    int submitBatch(Flight f,int pet,int date,SharedPreferences.Editor edit){
        if(!f.over||!f.qualified()||!f.classic()||f.time<=0)return 0;
        Run next=new Run(f.score(),f.meters(),f.island(),pet,date);
        next.slides=f.clean;next.clouds=f.clouds;next.coins=f.coinCredit();next.chain=f.maxChain;
        next.aurora=(int)Math.round(f.auroraTime*1000);
        next.streak=(int)Math.round(f.longest*1000);next.factor=f.factor;
        int rank=add(next);
        if(rank==0)return 0;
        persist(edit,rank-1);
        return rank;
    }
    private void persist(SharedPreferences.Editor e,int start){
        e.putInt(PREFIX+"size",size);
        for(int i=start;i<size;i++){
            String k=PREFIX+i+".";
            Run r=rows[i];
            e.putInt(k+"score",r.score).putInt(k+"m",r.metres).putInt(k+"island",r.island)
             .putInt(k+"pet",r.pet).putInt(k+"day",r.date)
             .putInt(k+"slides",r.slides).putInt(k+"clouds",r.clouds)
             .putInt(k+"coins",r.coins).putInt(k+"chain",r.chain)
             .putInt(k+"aurora",r.aurora).putInt(k+"streak",r.streak).putInt(k+"factor",r.factor);
        }
    }
    // A small, versioned local backup. Only score fields are exported.
    byte[] exportData() throws IOException{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        DataOutputStream out=new DataOutputStream(bytes);
        out.writeInt(0x43483103);out.writeInt(size);
        for(int i=0;i<size;i++){
            Run r=rows[i];
            for(int x:new int[]{r.score,r.metres,r.island,r.pet,r.date,r.slides,r.clouds,
                    r.streak,r.factor,r.coins,r.chain,r.aurora})out.writeInt(x);
        }
        CRC32 crc=new CRC32();crc.update(bytes.toByteArray());out.writeLong(crc.getValue());
        return bytes.toByteArray();
    }
    // Each category keeps its own 20 entries. Old score-only files remain readable.
    static byte[] exportAll(Leaderboard[] tables)throws IOException{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        DataOutputStream out=new DataOutputStream(bytes);
        out.writeInt(0x43483102);
        for(Leaderboard table:tables){
            byte[] block=table.exportData();
            out.writeInt(block.length);out.write(block);
        }
        return bytes.toByteArray();
    }
    static Leaderboard[] readAll(InputStream source)throws IOException{
        if(source==null)throw new IOException();
        BufferedInputStream stream=new BufferedInputStream(source);
        stream.mark(4);
        DataInputStream in=new DataInputStream(stream);
        int header=in.readInt();
        if(header==0x43483101||header==0x43483103){stream.reset();return new Leaderboard[]{read(stream)};}
        if(header!=0x43483102)throw new IOException();
        Leaderboard[] result=new Leaderboard[5];
        for(int i=0;i<result.length;i++){
            int len=in.readInt();if(len<16||len>16+48*LIMIT)throw new IOException();
            byte[] block=new byte[len];in.readFully(block);
            result[i]=read(new ByteArrayInputStream(block),i);
        }
        if(in.read()!=-1)throw new IOException();
        return result;
    }
    static Leaderboard read(InputStream stream)throws IOException{return read(stream,0);}
    private static Leaderboard read(InputStream stream,int category)throws IOException{
        if(stream==null)throw new IOException();
        byte[] data=new byte[16+48*LIMIT];int len=0;
        while(len<data.length){
            int count=stream.read(data,len,data.length-len);
            if(count<0)break;
            if(count==0)throw new IOException();
            len+=count;
        }
        if(stream.read()!=-1||len<16)throw new IOException();
        DataInputStream in=new DataInputStream(new ByteArrayInputStream(data,0,len));
        int format=in.readInt();
        boolean modern=format==0x43483103;
        if(!modern&&format!=0x43483101)throw new IOException();
        int n=in.readInt();
        if(n<0||n>LIMIT||len!=16+(modern?48:44)*n)throw new IOException();
        CRC32 crc=new CRC32();crc.update(data,0,len-8);
        Leaderboard result=new Leaderboard(category);
        for(int i=0;i<n;i++){
            Run r=new Run(in.readInt(),in.readInt(),in.readInt(),in.readInt(),in.readInt());
            r.slides=in.readInt();r.clouds=in.readInt();r.streak=in.readInt();
            r.factor=in.readInt();r.coins=in.readInt();r.chain=in.readInt();
            if(modern){r.aurora=in.readInt();if(r.aurora< -1)throw new IOException();}
            if(result.add(r)!=i+1||r.factor!=-1&&(r.factor<100||r.factor>Journal.factor(Journal.COUNT))||
               r.slides< -1||r.clouds< -1||r.streak< -1||r.coins< -1||r.chain< -1)throw new IOException();
            try{DayRoute.first(r.date);}catch(RuntimeException bad){throw new IOException();}
        }
        if(in.readLong()!=crc.getValue())throw new IOException();
        return result;
    }
    private static boolean same(Run a,Run b){
        return a.score==b.score&&a.metres==b.metres&&a.date==b.date&&a.pet==b.pet&&
            a.island==b.island&&a.clouds==b.clouds&&a.slides==b.slides&&a.coins==b.coins&&
            a.chain==b.chain&&(a.aurora<0||b.aurora<0||a.aurora==b.aurora)&&a.streak==b.streak&&a.factor==b.factor;
    }
    void merge(Leaderboard backup,SharedPreferences p){
        SharedPreferences.Editor edit=p.edit();
        mergeRows(backup);persist(edit,0);edit.apply();
    }
    void mergeAll(Leaderboard[] tables,SharedPreferences.Editor edit){
        for(Leaderboard table:tables)mergeRows(table);
        persist(edit,0);
    }
    private void mergeRows(Leaderboard backup){
        // Preserve intentional ties, but importing the same file twice is idempotent.
        for(int i=0;i<backup.size;i++){
            Run r=backup.rows[i];int copies=1;
            for(int j=0;j<i;j++)if(same(r,backup.rows[j]))copies++;
            for(int j=0;j<size;j++)if(same(r,rows[j]))copies--;
            if(copies>0)add(r);
        }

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
        if(g.boardDetail>=0)trophy(a,x-187,y-170);
        if(g.boardDetail>=0&&g.boardDetail<size){
            int n=g.boardDetail;Run r=rows[n];
            a.label("#"+(n+1)+"     "+r.date/10000+" / "+r.date/100%100+" / "+r.date%100,x,y-172,23,INK);
            a.critter(x-132,y-110,.89f,r.pet,0,9,0,false);
            a.label(Integer.toString(r.score),x,y-110,38,TEAL);
            String[] keys={g.t("岛屿","島嶼","Island"),g.t("距离","距離","Distance"),
                g.t("顺坡","順坡","Slides"),g.t("触云","觸雲","Clouds"),g.t("最长加倍","最長加倍","Best streak"),
                g.t("倍率","倍率","Factor"),g.t("星币","星幣","Coins"),g.t("最长连击","最長連擊","Chain")};
            int[] values={r.island,r.metres,r.slides,r.clouds,r.streak,r.factor,r.coins,r.chain};
            for(int i=0;i<8;i++){
                float u=x+(i%2==0?-137:137),v=y-41+i/2*52;
                a.pill(u,v,264,44,13,0x15136469);
                a.label(keys[i],u-62,v,18,INK);
                String s=values[i]<0?"—":i==4?Game.seconds(r.streak):i==5?"×"+(r.factor/100f):""+values[i]+(i==1?" m":"");
                a.label(s,u+58,v,20,TEAL);
            }
            String polar=r.aurora>0?g.t("极光 ×3   ","極光 ×3   ","Aurora ×3   ")+Game.seconds(r.aurora)+"     ·     ":"";
            a.label(polar+g.t("轻点返回","輕點返回","Tap to return"),x,y+169,18,TEAL);return;
        }
        String[] tabs={g.t("得分","得分","Score"),g.t("距离","距離","Distance"),g.t("连续加倍","連續加倍","Streak"),
                g.t("触云","觸雲","Clouds"),g.t("连击","連擊","Chain")};
        for(int i=0;i<tabs.length;i++){
            float u=x-210+100*i;
            a.pill(u,y-170,95,39,19,i==metric?TEAL:0x14136469);
            a.label(tabs[i],u,y-170,16,metric==i?PAPER:INK);
        }
        a.label(g.t("名次","名次","Rank"),x-247,y-122,16,TEAL);
        a.label(g.t("旅伴","旅伴","Pet"),x-169,y-122,16,TEAL);
        a.label(tabs[metric],x-66,y-122,16,TEAL);
        a.label(g.t("岛屿","島嶼","Island"),x+42,y-122,16,TEAL);
        a.label(metric==1?tabs[0]:tabs[1],x+142,y-122,16,TEAL);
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
            boolean active=g.boardParent==Game.SLEEP&&g.f.night==g.boardNight&&g.positions[metric]==n+1;
            a.pill(x,v,576,43,14,active?0xffffdc94:n==0?0xffffebbe:0x11136469);
            if(n<3)a.dot(x-247,v,16,n==0?GOLD:n==1?0xffc2d8de:0xffeab088);
            a.label(""+(n+1),x-247,v,20,INK);
            a.critter(x-166,v,.56f,r.pet,0,6,0,false);
            a.label(metric==2?Game.seconds(r.streak):""+value(r),x-66,v,metric==2?17:21,active||n==0?0xffaa4123:INK);
            a.label(""+r.island,x+42,v,19,INK);a.label(metric==1?""+r.score:r.metres+" m",x+142,v,17,TEAL);
            a.label(r.date/100%100+"/"+r.date%100,x+245,v,16,TEAL);
            if(active)a.star(x-204,v,8,RED);
        }
        if(!g.boardNight&&metric==0&&g.boardParent==Game.HOME){
            a.pill(x-216,y+166,96,42,19,0x19136469);
            a.pill(x+216,y+166,96,42,19,0x19136469);
            a.label(g.t("导出得分","匯出得分","Export"),x-216,y+166,17,TEAL);
            a.label(g.t("导入得分","匯入得分","Import"),x+216,y+166,17,TEAL);
        }
        if(size>5){
            a.chip(x-100,y+166,78,42,2);a.chip(x+100,y+166,78,42,2);
            a.label("‹",x-100,y+164,30,TEAL);a.label("›",x+100,y+164,30,TEAL);
            a.label((g.boardPage+1)+" / "+pages(),x,y+166,19,INK);
        }else a.label(g.t("轻点成绩查看详情","輕點成績查看詳情","Tap a score for details"),x,y+169,17,TEAL);
    }
}

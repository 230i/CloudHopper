package studio.cloudhopper.game;

import android.content.SharedPreferences;

/** Stable IDs 1..48. Each of the four slots holds a piece or the corresponding
 * part of a set. Replacing a hat never undresses the rest of the animal. */
final class Wardrobe {
    static final int HEAD=0,NECK=1,BACK=2,TRAIL=3,SET=4;
    static final int[] START={1,13,25,33,43,49};
    // Zero is a gift, a negative value is a nest rank or an aurora achievement (101..107).
    static final int[] COST={
        0,0,350,500,900,600,800,1500,1200,-5,-12,-102,-106,
        0,200,300,450,650,800,900,1000,1600,-3,-10,-101,
        0,500,800,1100,1700,2300,-8,-104,
        0,300,500,700,900,1200,2000,-15,-103,-105,
        3500,4200,4800,5600,-20,-107
    };
    private static final String[] CN={
        "原貌","莓果贝雷帽","麦穗草帽","雏菊花环","飞行风镜","奶油厨师帽","橡果帽","星夜尖帽","水手帽","晴云帽","新芽","星星发饰","极光皇冠",
        "晴空围巾","蜜糖铃铛","草莓领结","雏菊项链","珊瑚丝巾","青柠领结","海盐徽章","琥珀胸针","莓紫花结","风铃","月桂项链","极光围巾",
        "小披风","邮差包","旅行背包","风车","探险卷轴","蝴蝶翅膀","云巢花篮","极光披风",
        "微光","樱花","雪花","萤火","秋叶","彩虹","泡泡","云巢金羽","星云尾迹","流星尾迹",
        "春日花匠","远洋水手","枫林邮差","暮夜魔法师","云巢守护者","星河套装"
    };
    private static final String[] TW={
        "原貌","莓果貝雷帽","麥穗草帽","雛菊花環","飛行風鏡","奶油廚師帽","橡果帽","星夜尖帽","水手帽","晴雲帽","新芽","星星髮飾","極光皇冠",
        "晴空圍巾","蜜糖鈴鐺","草莓領結","雛菊項鍊","珊瑚絲巾","青檸領結","海鹽徽章","琥珀胸針","莓紫花結","風鈴","月桂項鍊","極光圍巾",
        "小披風","郵差包","旅行背包","風車","探險卷軸","蝴蝶翅膀","雲巢花籃","極光披風",
        "微光","櫻花","雪花","螢火","秋葉","彩虹","泡泡","雲巢金羽","星雲尾跡","流星尾跡",
        "春日花匠","遠洋水手","楓林郵差","暮夜魔法師","雲巢守護者","星河套裝"
    };
    private static final String[] EN={
        "Original","Berry beret","Straw hat","Daisy wreath","Aviator","Chef hat","Acorn cap","Witch hat","Sailor cap","Cloud cap","Sprout","Star pin","Aurora crown",
        "Sky scarf","Honey bell","Berry bow","Daisy chain","Coral silk","Lime bow","Sea badge","Amber pin","Plum blossom","Chime","Laurel","Aurora scarf",
        "Little cape","Mailbag","Backpack","Pinwheel","Map roll","Butterfly","Flower basket","Aurora cape",
        "Glimmer","Sakura","Snow","Fireflies","Autumn","Rainbow","Bubbles","Gold feathers","Nebula","Comet",
        "Gardener","Sailor","Maple post","Stargazer","Nest keeper","Galaxy"
    };
    static String name(int id,int lang){return (lang==3?EN:lang==2?TW:CN)[id];}
    static int slot(int id){return id<13?HEAD:id<25?NECK:id<33?BACK:id<43?TRAIL:SET;}
    static int part(int outfit,int slot){return outfit>>>(slot*6)&63;}
    static int replace(int outfit,int slot,int id){
        if(slot==SET)return id*0x41041;
        return (outfit&~(63<<(6*slot)))|(id<<(6*slot));
    }
    static boolean wearing(int outfit,int slot,int id){
        return slot==SET?outfit==replace(0,SET,id):part(outfit,slot)==id;
    }
    static int base(int outfit,int slot){
        int id=part(outfit,slot);
        return id<43?id:THEMES[id-43][slot];
    }
    private static final int[][] THEMES={{2,16,28,34},{8,19,27,39},{6,14,26,37},
        {7,21,29,36},{3,23,30,40},{12,24,32,42}};
    final int[] looks=new int[Calls.PETS];
    final int[] purchased=new int[2];
    int pet=-1,tab,pick,confirm;
    private static String key(int n){return "closet."+n;}
    void load(Game g){
        for(int i=0;i<2;i++)purchased[i]=g.shop.readStyle(key(12+i));
        for(int i=0;i<looks.length;i++){
            int v=g.shop.readStyle(key(i));
            if(!g.owns(i))continue;
            for(int k=0;k<4;k++){
                int id=part(v,k);
                if(id>0&&id<49&&(slot(id)==k||slot(id)==SET)&&available(g,id))
                    looks[i]=replace(looks[i],k,id);
            }
        }
    }
    boolean available(Game g,int id){
        if(id<0||id>=COST.length)return false;
        int cost=COST[id];
        if(cost<=-101)return (g.expedition.earned&(1<<(-101-cost)))!=0;
        if(cost<=0)return g.journal.rank>=-cost;
        return (purchased[id/24]&(1<<(id%24)))!=0;
    }
    void open(Game g,int i){
        if(!g.owns(i))return;
        pet=i;confirm=0;
        int look=looks[i],first=part(look,HEAD);
        choose(first>=43&&wearing(look,SET,first)?SET:HEAD);
        if(look!=0&&part(look,HEAD)==0)pick=0;
    }
    void choose(int s){
        tab=s;confirm=0;
        int current=part(looks[pet],s==SET?0:s);
        pick=current!=0&&slot(current)==s&&wearing(looks[pet],s,current)?current:START[s];
    }
    int preview(){return replace(looks[pet],tab,pick);}
    boolean apply(Game g,int id){
        if(!g.owns(pet)||id<0||id>=COST.length||id!=0&&slot(id)!=tab)return false;
        int cost=COST[id];boolean buy=!available(g,id);
        if(buy&&(cost<=0||g.wallet()<cost||confirm!=id||id!=pick))return false;
        int next=replace(looks[pet],tab,id);
        SharedPreferences.Editor edit=g.prefs.edit();
        if(buy){
            int i=id/24;
            purchased[i]|=1<<(id%24);
            g.spentCoins+=cost;
            g.shop.styleDebit(edit,g.spentCoins);
            g.shop.writeStyle(edit,key(12+i),purchased[i]);
        }
        looks[pet]=next;
        g.shop.writeStyle(edit,key(pet),next);
        edit.apply();confirm=0;return true;
    }
    boolean back(){
        if(pet<0)return false;
        if(confirm!=0)confirm=0;
        else pet=-1;
        return true;
    }
}

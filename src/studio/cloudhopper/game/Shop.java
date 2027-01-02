package studio.cloudhopper.game;
import android.content.SharedPreferences;

/** Public builds use only stars earned in play and the original purchase ledger. */
final class Shop {
    private final SharedPreferences prefs;
    Shop(SharedPreferences state){prefs=state;}
    // A real release is required once. Include all earlier coins when
    // qualified, and leave the starting wallet and past purchases alone.
    int credit(Flight f){return f.coinCredit();}
    int unlocked(){return Safe.number(prefs,"flock42",5);}
    int spent(){return Safe.number(prefs,"spent42",0);}
    String selection(boolean writing){return "pet";}
    int balance(int collected,int used){return Math.max(0,collected-used);}
    void purchase(int mask,int used){
        prefs.edit().putInt("flock42",mask).putInt("spent42",used).apply();
    }
    int readStyle(String key){return Safe.number(prefs,key,0);}
    void writeStyle(SharedPreferences.Editor e,String key,int value){e.putInt(key,value);}
    void styleDebit(SharedPreferences.Editor e,int value){e.putInt("spent42",value);}
}

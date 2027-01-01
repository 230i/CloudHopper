package studio.cloudhopper.game;
import android.content.SharedPreferences;

/** Recover a single malformed entry without discarding the rest of the save. */
final class Safe {
    static int number(SharedPreferences p,String key,int fallback){
        try{return Math.max(Math.min(0,fallback),p.getInt(key,fallback));}
        catch(ClassCastException e){p.edit().remove(key).apply();return fallback;}
    }
    static boolean flag(SharedPreferences p,String key,boolean fallback){
        try{return p.getBoolean(key,fallback);}
        catch(ClassCastException e){p.edit().remove(key).apply();return fallback;}
    }
}

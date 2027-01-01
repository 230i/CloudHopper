package studio.cloudhopper.game;
import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.os.Build;
import android.media.AudioManager;

public final class MainActivity extends Activity {
    private Game game;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        if(Build.VERSION.SDK_INT<30)immersive();
        game=new Game(this);setContentView(game);
        ResumeRun.restore(game);
        if(Build.VERSION.SDK_INT>=30)immersive();
    }
    private void immersive(){
        if(Build.VERSION.SDK_INT>=30){
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController ic=getWindow().getDecorView().getWindowInsetsController();
            if(ic!=null){
                ic.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                ic.hide(WindowInsets.Type.systemBars());
            }
        }else{
            getWindow().getDecorView().setSystemUiVisibility(5894);
        }
    }
    @Override public void onWindowFocusChanged(boolean focus){
        super.onWindowFocusChanged(focus);
        if(focus)immersive();
        if(game!=null)game.focus(focus);
    }
    @Override protected void onPause(){if(game!=null)game.focus(false);super.onPause();}
    @Override protected void onResume(){super.onResume();immersive();if(game!=null && hasWindowFocus())game.focus(true);}
    @Override protected void onDestroy(){if(game!=null)game.dispose();super.onDestroy();}
    @Override public void onBackPressed(){if(game==null||!game.back())super.onBackPressed();}
    @Override public boolean onKeyDown(int key,KeyEvent e){
        if(key==KeyEvent.KEYCODE_SPACE||key==KeyEvent.KEYCODE_BUTTON_A){
            if(e.getRepeatCount()==0)game.key(true);return true;
        }
        return super.onKeyDown(key,e);
    }
    @Override public boolean onKeyUp(int key,KeyEvent e){
        if(key==KeyEvent.KEYCODE_SPACE||key==KeyEvent.KEYCODE_BUTTON_A){game.key(false);return true;}
        return super.onKeyUp(key,e);
    }
}

package studio.cloudhopper.game;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.widget.Toast;
import android.net.Uri;
import java.io.*;
import android.os.Bundle;
import android.view.*;
import android.os.Build;
import android.media.AudioManager;

public final class MainActivity extends Activity {
    private Game game;
    private static final int SAVE=6391,LOAD=6392;
    private void feedback(boolean ok){
        if(!isFinishing()&&!isDestroyed())Toast.makeText(this,ok?
            game.t("排行榜已保存","排行榜已儲存","Scores saved"):
            game.t("文件无效或不可用","檔案無效或不可用","File invalid or unavailable"),Toast.LENGTH_SHORT).show();
    }
    void selectBackup(boolean save){
        Intent pick=new Intent(save?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);
        pick.addCategory(Intent.CATEGORY_OPENABLE).setType(save?"application/octet-stream":"*/*");
        if(save)pick.putExtra(Intent.EXTRA_TITLE,"CloudHopper-Top20.chscores");
        try{startActivityForResult(pick,save?SAVE:LOAD);}catch(RuntimeException missing){feedback(false);}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(result!=RESULT_OK||data==null||data.getData()==null||request!=SAVE&&request!=LOAD)return;
        Uri uri=data.getData();
        if(!"content".equals(uri.getScheme())){feedback(false);return;}
        final byte[] payload;
        try{payload=request==SAVE?Leaderboard.exportAll(game.rankings):null;}
        catch(IOException bad){feedback(false);return;}
        new Thread(()->{
            try{
                if(payload!=null){
                    try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){out.write(payload);}
                    runOnUiThread(()->feedback(true));
                }else{
                    Leaderboard[] scores;
                    try(InputStream in=getContentResolver().openInputStream(uri)){scores=Leaderboard.readAll(in);}
                    runOnUiThread(()->{
                        if(isDestroyed()||isFinishing())return;
                        new AlertDialog.Builder(this).setTitle(game.t("导入排行榜","匯入排行榜","Import scores"))
                            .setMessage(game.t("与本机纪录合并，每项保留前 20 名。","與本機紀錄合併，每項保留前 20 名。","Merge and keep the top 20 in each category."))
                            .setNegativeButton(android.R.string.cancel,null)
                            .setPositiveButton(android.R.string.ok,(dialog,which)->{
                                scoresIntoGame(scores);
                            }).show();
                    });
                }
            }catch(IOException|RuntimeException bad){runOnUiThread(()->feedback(false));}
        },"ScoreFile").start();
    }
    private void scoresIntoGame(Leaderboard[] scores){
        android.content.SharedPreferences.Editor edit=game.prefs.edit();
        for(Leaderboard table:game.rankings)table.mergeAll(scores,edit);
        game.recoverBests(scores,edit);
        edit.apply();
        game.boardPage=0;game.boardDetail=-1;game.invalidate();
    }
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

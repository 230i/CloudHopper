package studio.cloudhopper.game;
import android.content.Context;
import android.graphics.*;
import java.io.InputStream;
import static java.lang.Math.*;

/** Independently moving layers of pigment. The lower edge follows the same
 * world-space altitude as the score trigger through all camera changes. */
final class Clouds {
    final Paint brush=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG|Paint.ANTI_ALIAS_FLAG);
    final RectF dst=new RectF();
    final Rect[] cells=new Rect[4];
    final Bitmap atlas;
    final float[] bottom={.756f,.85f,.746f,.74f};
    final Shader blue=new LinearGradient(0,0,0,381,0xff52a6b0,0x0096daca,Shader.TileMode.CLAMP);
    final Shader indigo=new LinearGradient(0,0,0,381,0xff183059,0x003b74b7,Shader.TileMode.CLAMP);
    final ColorFilter[] moon=new ColorFilter[129];
    ColorFilter shade(Art a){return moon[Math.round(128*a.cloudTone)];}
    
    final boolean small;
    float strength,fade=1;
    Clouds(Context ctx,boolean lowMemory){
        small=lowMemory;
        for(int i=1;i<=128;i++)moon[i]=new LightingColorFilter(Art.mix(0xffffffff,0xff819bca,i/128f)&0xffffff,Art.mix(0xff000000,0xff080d1b,i/128f)&0xffffff);
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=small?2:1;
        try(InputStream in=ctx.getAssets().open("cumulus.png")){
            atlas=BitmapFactory.decodeStream(in,null,opts);
        }catch(Exception ex){throw new IllegalStateException(ex);}
        int w=atlas.getWidth()/2,h=atlas.getHeight()/2;
        for(int i=0;i<4;i++){
            int x=(i&1)*w,y=(i>>1)*h;
            cells[i]=new Rect(x+2,y+2,x+w-2,y+h-2);
        }
    }
    static float ramp(double x){
        float t=(float)max(0,min(1,x));return t*t*(3-2*t);
    }
    private void band(Canvas c,float width,float pivot,double travel,float scale,float base,
                      float step,float size,float depth,float alpha,int layer){
        if(alpha<.007f)return;
        int first=(int)floor((travel*depth-pivot/scale)/step)-1;
        brush.setAlpha(min(255,(int)(255*alpha)));
        for(int i=first; ;i++){
            float x=pivot+(float)((i*step-travel*depth)*scale);
            if(x>width+size*scale*.62f)break;
            float w=size*scale*(1+.09f*Art.sn(3.7*i+layer));
            if(x+w*.5f<0)continue;
            int cell=(i*3+layer+((i>>2)&1))&3;
            float y=base+scale*(12*Art.sn(i*2.34+layer)+7*Art.cs(i*3.19));
            float h=w*(layer==2?.36f:.374f);
            float top=y-h*bottom[cell];
            dst.set(x-w*.5f,top,x+w*.5f,top+h);
            c.drawBitmap(atlas,cells[cell],dst,brush);
        }
    }
    void behind(Art a,Flight f,SceneFrame scene,float width,float pivot,float zero,float zoom){
        float base=zero+f.cloudLine()*zoom;
        strength=fade*Daylight.mist(scene.y)*ramp((base+54)/96.0);
        if(strength<.007f)return;
        Canvas c=a.c;
        for(int i=0;i<2;i++){
            float opacity=i==0?1-a.nightMix:a.nightMix;
            if(opacity<.025f)continue;
            brush.setShader(i==0?blue:indigo);brush.setAlpha((int)(strength*46*opacity));
            c.drawRect(0,0,width,390,brush);brush.setShader(null);
        }
        double travel=scene.x+f.time*13;
        if(!small&&a.rich){
            brush.setColorFilter(shade(a));
            band(c,width,pivot,travel,zoom,base-50*zoom,393,680,.19f,strength*.31f,0);
        }
        brush.setColorFilter(shade(a));
        band(c,width,pivot,travel,zoom,base+2*zoom,329,634,.47f,strength*.56f,1);
        brush.setColorFilter(null);
    }
    void near(Art a,Flight f,SceneFrame scene,float width,float pivot,float zero,float zoom){
        if(strength<.007f)return;
        float base=zero+f.cloudLine()*zoom;
        brush.setColorFilter(shade(a));
        // Let skim flights pass under a fine transparent fringe. Fade the
        // foreground against physical depth, never against camera motion.
        float depth=Daylight.cloud(scene.y+Flight.CLOUD_LINE-f.cloudLine())*ramp((scene.y-f.cloudLine()+226)/115.0);
        float veil=.055f+depth*.36f;
        band(a.c,width,pivot,scene.x+f.time*22,zoom,base+18*zoom,293,530,.78f,
                strength*veil,2);
        brush.setColorFilter(null);
        if(a.polar>0&&depth>.02f){
            float v=a.polar*strength*depth;
            for(int i=0;i<13;i++){
                float x=width*(i+.4f)/13,y=base+zoom*Art.sn(i*2+f.time)*11;
                a.oval(x,y,width*.061f,6*zoom,Art.alpha(a.reflection,v*.23f));
                if(i%3==0)a.star(x,y,4,Art.alpha(Art.PAPER,.69f*v));
            }
        }
    }
    void wake(Art a,float x,float y,float age,float scale,float depth){
        if(age<0||age>1.02f)return;
        float t=min(1,age/(.71f+.31f*depth));
        float opacity=fade*(1-ramp((t-.19)/.81))*ramp(t*8)*(.33f+.37f*depth);
        if(opacity<.002f)return;
        int n=a.rich?10:5;
        for(int j=0;j<n;j++){
            float d=t*(.66f+.34f*Art.sn(j*2.4));
            float u=x+scale*(Art.cs(j*1.7f)*(16+72*d)-d*164-20);
            float v=y+scale*(Art.sn(j*1.7f)*(19+d*72)+d*47);
            float r=(6+4*Art.sn(j*4.1f))*(.75f+t)*scale;
            a.oval(u,v,r*1.6f,r,Art.alpha(0xfff6fcff,opacity*.86f));
            if((j%3)==0&&depth>.4f)a.star(u+4,v-11,r*.91f,Art.alpha(0xffffd569,opacity));
        }
    }
}

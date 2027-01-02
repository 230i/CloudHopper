package studio.cloudhopper.game;

import android.graphics.*;
import static java.lang.Math.*;
import static studio.cloudhopper.game.Art.*;

/** Painted silk curtains. The mesh follows the flight clock, never the camera. */
final class SkyEffects {
    static final int JADE=0xff6effd7, LILAC=0xffc09bff, BLUE=0xff609efa;
    private final Path[] trails={new Path(),new Path(),new Path()};
    private final Paint wash=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Shader skyColor=new LinearGradient(0,0,0,1,
        new int[]{0xff111440,0xf818306a,0xd6445983,0x754f99aa,0x005ab6bb},
        new float[]{0,.28f,.5f,.73f,1},Shader.TileMode.CLAMP);
    private final Matrix skyMatrix=new Matrix();
    private final Paint stream=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint silk=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG);
    private final Paint dust=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap[] veils=new Bitmap[4];
    private static final int SEGMENTS=88;
    private final float[] mesh=new float[4*(SEGMENTS+1)];
    private final float[] points=new float[2*124];
    private final Path rays=new Path(),orbit=new Path();
    private final Shader halo=new RadialGradient(0,0,1,new int[]{0xfffff9c8,0xd9ffbc60,0x6eff8472,0x00ff7acf},
        new float[]{0,.12f,.49f,1},Shader.TileMode.CLAMP);
    private final Paint sun=new Paint(Paint.ANTI_ALIAS_FLAG);
    SkyEffects(){
        stream.setStyle(Paint.Style.STROKE);stream.setStrokeCap(Paint.Cap.ROUND);
        stream.setStrokeJoin(Paint.Join.ROUND);wash.setShader(skyColor);
        sun.setShader(halo);dust.setStrokeCap(Paint.Cap.ROUND);
        int[] pixels=new int[384*72];
        veils[0]=paintSilk(pixels,0xff5787ec,0xff32ecbb,0xffabffda);
        veils[1]=paintSilk(pixels,0xff9b60ed,0xff686bff,0xff63eaff);
        veils[2]=paintSilk(pixels,0xff8645d9,0xffed52b5,0xffffb0da);
        veils[3]=paintSilk(pixels,0xffe5607b,0xffffad43,0xfffff5a4);
    }
    // Bake a translucent brush full of narrow rays once. Each animated layer
    // then needs one mesh draw, with no scratch bitmaps in the game loop.
    private static Bitmap paintSilk(int[] pix,int top,int body,int hem){
        for(int x=0;x<384;x++){
            float k=.62f+.16f*sn(x*.31)+.07f*sn(x*1.76)+.09f*sn(x*.091)+.07f*sn(x*.63);
            float ray=pow4(.5f+.5f*sn(x*.83+sn(.28*x)*1.6));
            for(int y=0;y<72;y++){
                float v=(y-54)/54f,d=abs(v);
                float fall=v<0?(1+v)*(1+v):1/(1+165*v*v);
                float lip=1/(1+900*d*d);
                float power=fall*(k+.43f*ray)+lip*.30f;
                int c=mix(mix(top,body,1-2*d),hem,lip);
                pix[y*384+x]=alpha(c,power);
            }
        }
        return Bitmap.createBitmap(pix,384,72,Bitmap.Config.ARGB_8888);
    }
    private static float pow4(float x){x*=x;return x*x;}
    private float river,bloom,zenith;
    private int tint,edge,light;
    void curtains(Art a,float w,float h,float amount,boolean detail,float phase){
        a.polar=amount;
        if(amount<=.001f)return;
        river=min(1,max(0,phase-1));bloom=min(1,max(0,phase-2));zenith=min(1,max(0,phase-3));
        tint=mix(mix(mix(JADE,0xff67ddff,river),0xffff9adc,bloom),0xffffdb75,zenith);
        edge=mix(mix(0xff2beebe,0xff997bff,river),0xfff469b9,bloom);
        light=mix(0xffddfff5,0xffffe6a0,zenith);
        a.reflection=tint;
        float extent=h*(.46f+.09f*river+.065f*bloom+.035f*zenith);
        skyMatrix.setScale(w,extent);skyColor.setLocalMatrix(skyMatrix);
        wash.setAlpha(round(amount*(189+44*river+19*bloom)));
        a.c.drawRect(0,0,w,extent,wash);
        float time=a.t*.235f;
        int total=detail?52:21;
        for(int i=0;i<total;i++){
            float x=w*((i*163+91)%337)/337f,y=extent*(.033f+.53f*((i*83+15)%241)/241f);
            float v=amount*(.64f+.32f*sn(i*15+a.t*1.16f))*(i<14?1:river);
            if((i%8)==2)a.star(x,y,2.6f+zenith*1.2f,alpha(light,v));
            else a.dot(x,y,.88f+.52f*sn(23*i),alpha(PAPER,v));
        }
        if(river>0)band(a,w,h,time,1,amount*river*.93f,detail);
        band(a,w,h,time,0,amount*(.91f-.32f*bloom),detail);
        if(bloom>0)band(a,w,h,time,2,amount*bloom,detail);
        if(river>0)milkyWay(a,w,h,time,amount*river,detail);
        if(zenith>0){
            band(a,w,h,time,3,amount*zenith,detail);
            diadem(a,w,h,time,zenith*amount,detail);
        }
        if(bloom>0)meteors(a,w,h,bloom*amount,detail);
    }
    private void band(Art a,float w,float h,float t,int band,float power,boolean detail){
        int n=detail?SEGMENTS:44;
        float off=t*(band%2==0?1:-.78f)+band*2.2f;
        for(int i=0;i<=n;i++){
            float u=(float)i/n;
            float x=w*(u*1.22f-.11f),sway=sn(u*12.8+off*.81);
            float height=.16f+.043f*sway+.025f*sn(u*24-off);
            float fold=.024f*sn(17*u-off)+.009f*sn(30*u+off*1.32);
            float hem,slant=.04f*sway;
            switch(band){
                case 1:hem=.216f+.080f*sn(9*u+off)+fold; height*=1.33f;break;
                case 2:hem=.21f+.089f*sn(13*u+off)+.024f*sn(25*u-off);
                    height*=1.44f;slant+=(.5f-u)*.098f;break;
                case 3:
                    float span=abs((x/w)-.62f);
                    hem=.123f+min(.24f,span*.70f)+.038f*sn(28*span+.6*t)+fold*.38f;
                    height*=1.18f;slant=(.62f-u)*.129f;break;
                default:hem=.157f+.063f*sn(8.45*u+off)+fold+.059f*bloom;break;
            }
            int top=2*i,bottom=top+2*(n+1);
            mesh[top]=x+slant*w;mesh[top+1]=h*(hem-height);
            mesh[bottom]=x-slant*w/3;mesh[bottom+1]=h*(hem+height/3);
        }
        silk.setAlpha(round(power*255));
        a.c.drawBitmapMesh(veils[band],n,1,mesh,0,null,0,silk);
    }
    private void milkyWay(Art a,float w,float h,float t,float power,boolean detail){
        int count=detail?124:44;
        for(int i=0;i<count;i++){
            float x=(i*.618034f+t*.017f)%1;
            float y=.154f+.098f*sn(7.35*x-.51*t)+.021f*sn(17*x+t);
            float spread=(.012f+.042f*pow4(sn(i*12.56+2.7)))*sn(91*i);
            points[2*i]=x*w;points[2*i+1]=(y+spread)*h;
            if(i%13==0)a.star(x*w,y*h,3.8f+1.4f*sn(i+t*5),alpha(light,power*.94f));
        }
        dust.setColor(alpha(0xffe8fcff,.70f*power));dust.setStrokeWidth(1.65f);
        a.c.drawPoints(points,0,2*count,dust);
    }
    private void diadem(Art a,float w,float h,float t,float power,boolean detail){
        float cx=w*.62f,cy=h*.142f,r=min(h*.148f,w*.111f);
        skyMatrix.setScale(r*1.48f,r*1.48f);skyMatrix.postTranslate(cx,cy);
        halo.setLocalMatrix(skyMatrix);sun.setAlpha(round(power*228));
        a.c.drawCircle(cx,cy,r*1.48f,sun);
        rays.rewind();
        int count=detail?40:20;
        for(int i=0;i<count;i++){
            double angle=2*PI*i/count+t*.14;
            float dx=cs(angle)*r,dy=sn(angle)*r;
            float len=(i%2==0?1.15f:.69f)+.14f*sn(3*angle+t*2);
            rays.moveTo(cx+dx*.21f-dy*.024f,cy+dy*.21f+dx*.024f);
            rays.lineTo(cx+dx*len,cy+dy*len);
            rays.lineTo(cx+dx*.21f+dy*.024f,cy+dy*.21f-dx*.024f);
            rays.close();
        }
        a.fill(alpha(0xffffe393,power*.66f));a.c.drawPath(rays,a.p);
        a.ring(cx,cy,r*.47f,1.15f,alpha(0xffffd57d,power*.89f));
        a.ring(cx,cy,r*.52f,.8f,alpha(PAPER,power*.64f));
        a.star(cx,cy,r*.43f,alpha(0xffffb83d,power));
        a.star(cx,cy,r*.32f,alpha(0xfffffae3,power));
        for(int j=-1;j<=1;j+=2){
            orbit.rewind();orbit.moveTo(cx+j*r*.48f,cy);
            orbit.cubicTo(cx+j*r*1.25f,cy+r*.78f,cx+j*r*1.6f,cy+r*.94f,cx+j*r*2.65f,cy+r*.12f);
            stream.setStrokeWidth(.95f);stream.setColor(alpha(0xffffe4a0,power*.76f));
            a.c.drawPath(orbit,stream);
            for(int k=1;k<=5;k++){
                float u=k/6f,v=1-u;
                float x=cx+j*r*(.48f*v*v*v+3.75f*v*v*u+4.8f*v*u*u+2.65f*u*u*u);
                float y=cy+r*(2.34f*v*v*u+2.82f*v*u*u+.12f*u*u*u);
                a.star(x,y,(k==3?6.7f:3.2f)+sn(t*4+k),alpha(0xfffee9ad,power));
            }
        }
    }
    private void meteors(Art a,float w,float h,float power,boolean detail){
        for(int j=0;j<(detail?5:3);j++){
            float v=(a.t*.157f+.39f*j)%1;
            if(v>.32f)continue;
            v/=.32f;
            float opacity=sn(PI*v)*power*(j<3?1:zenith);
            float x=w*(.35f+.15f*j)-.39f*h*v,y=h*(.02f+.27f*v);
            for(int i=1;i<=8;i++)a.line(x+9*i,y-6.23f*i,x+9*i-9,y-6.23f*i+6.23f,1.8f,alpha(light,opacity*(9-i)*.11f));
            a.star(x,y,5.4f,alpha(PAPER,opacity));
        }
    }
    void pulse(Art a,float x,float y,float visibility,double age){
        if(age<0||age>=.56||visibility<=0)return;
        float u=(float)age/.56f,alpha=(1-u)*visibility;
        float r=24+u*45;
        a.ring(x,y,r,2.2f,alpha(tint,.64f*alpha));
        for(int i=0;i<6;i++)a.star(x+r*cs(i*PI/3+u),y+r*sn(i*PI/3+u),4.5f,alpha(light,alpha));
    }
    void streamers(Art a,float[] xs,float[] ys,int head,int n,float opacity,boolean detail){
        if(n<3||opacity<=.001f)return;
        // Connect adjacent bends with a quadratic instead of issuing one
        // Canvas draw call for every point. Each curve tapers into the wake.
        int stride=detail?2:4;
        float startX=0,startY=0;
        int ribbons=detail?3:2;
        for(int lane=0;lane<ribbons;lane++){
            Path path=trails[lane];path.rewind();
            float lastX=0,lastY=0;
            for(int i=n-1;i>=0;i-=stride){
                int k=(head-1-i+xs.length)%xs.length;
                float z=1-i/(float)n;
                float wave=sn(a.t*5.7+i*.174+lane*2.1);
                float x=xs[k],y=ys[k]+(lane-1)*12*z+wave*(5+10*z);
                if(i==n-1){path.moveTo(x,y);startX=x;startY=y;}
                else path.quadTo(lastX,lastY,(x+lastX)*.5f,(y+lastY)*.5f);
                lastX=x;lastY=y;
            }
            path.lineTo(lastX,lastY);
            int hue=lane==0?tint:lane==1?edge:light;
            if(detail){
                stream.setColor(alpha(hue,.27f*opacity));stream.setStrokeWidth(17);
                a.c.drawPath(path,stream);
            }
            stream.setColor(alpha(hue,.90f*opacity));stream.setStrokeWidth(lane==1?9:6);
            a.c.drawPath(path,stream);
            if(detail){
                stream.setColor(alpha(PAPER,opacity*.61f));stream.setStrokeWidth(1.5f);
                a.c.drawPath(path,stream);
            }
            a.star(startX,startY,3+lane,alpha(hue,.86f*opacity));
        }
    }
}

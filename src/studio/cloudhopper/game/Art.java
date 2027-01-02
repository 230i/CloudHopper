package studio.cloudhopper.game;
import android.content.Context;
import android.graphics.*;
import java.io.InputStream;
import java.util.Random;
import static java.lang.Math.*;

/** Small brush primitives shared by the menu and playing field. */
final class Art {
    static final int INK=0xff204853, TEAL=0xff186469, PAPER=0xfffff8df, RED=0xffdf5638, GOLD=0xffffc44e, LINE=0xff593b34;
    Canvas c;
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG);
    final Path path=new Path(), ridgeline=new Path();
    final RectF rect=new RectF();
    final Typeface hand,bold,cn;
    final Bitmap dawn,friends,travelers,myths,starcoin;
    Bitmap night;
    float calm;
    final BitmapShader grain;
    final Finery gear;
    float t,nightMix,season,sea,amber,stars,ground,cloudTone;
    private final Shader sunset=new LinearGradient(0,0,0,1,
        new int[]{0xff725899,0xffe47e82,0xffffa268,0xffffe3a5},new float[]{0,.36f,.68f,1},Shader.TileMode.CLAMP);
    private final Matrix heightMap=new Matrix();
    boolean dayRoute;
    float front;
    int zone,dayOffset;
    private final int[] air={0xff6dd7c6,0xffffaa67,0xff4adeca,0xffdd9fcd,
                             0xff87cff5,0xffff8467,0xff9fabeb,0xffff99ba};
    private final Shader[] paintFront=new Shader[8];
    private final Matrix drift=new Matrix();
    // Pigments run from the sunlit shoulder into the shade below the turf.
    final int[][] colors={
        {0xffffdd79,0xffb4cc65,0xff62ad77,0xff337e77},
        {0xffffdd91,0xfff9a369,0xffdd6962,0xff9b5061},
        {0xfff8ec9e,0xff7ed3ab,0xff3cb2aa,0xff316e86},
        {0xffffd9a5,0xffde9aaf,0xffaf74a8,0xff705382},
        {0xfff7eebf,0xff8cd6cc,0xff5aa7c5,0xff475f96},
        {0xffffdb78,0xfff69551,0xffd9604d,0xff904555},
        {0xffffdc9f,0xffb7afda,0xff8498d0,0xff4c639c},
        {0xffffddae,0xfff8a3a5,0xffd17599,0xff8c548b},
        {0xffb6f7de,0xff5ab1b2,0xff416a98,0xff293966}
    };
    static int mix(int x,int y,float f){
        f=min(1,max(0,f));
        return Color.rgb((int)(Color.red(x)*(1-f)+Color.red(y)*f),(int)(Color.green(x)*(1-f)+Color.green(y)*f),(int)(Color.blue(x)*(1-f)+Color.blue(y)*f));
    }
    int paintAt(int i){
        int k=((int)season+(dayRoute?dayOffset:0))%8;
        int c=mix(colors[k][i],colors[(k+1)%8][i],season-(int)season);
        return mix(mix(c,0xffc65137,amber*(.29f-.028f*i)),colors[8][i],ground);
    }
    void climate(double travel,float night){
        stars=ground=cloudTone=nightMix=night;sea=amber=0;dayRoute=false;
        double gate=travel/(Flight.GATE*10);
        season=(float)(floor(gate)+Flight.bound((gate-floor(gate)-.83)/.17,0,1));
    }
    boolean rich=true;

    static Bitmap nightImage(Context ctx,boolean lowRam){
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=lowRam?2:1;
        try(InputStream in=ctx.getAssets().open("night.png")){
            return BitmapFactory.decodeStream(in,null,opts);
        }catch(Exception e){return null;}
    }
    Art(Context ctx,boolean lowRam){this(ctx,lowRam,false);}
    private static final class Paper {
        static final Bitmap bitmap=makePaper();
    }
    private static Bitmap makePaper(){
        int[] pix=new int[128*128];
        Random r=new Random(11525);
        for(int k=0;k<pix.length;k++){
            float a=(r.nextFloat()+r.nextFloat()+r.nextFloat()-1.5f)*2;
            int alpha=(int)min(34,abs(a)*11);
            pix[k]=(alpha<<24)|(a>0?0xfffac7:0x1d514c);
        }
        return Bitmap.createBitmap(pix,128,128,Bitmap.Config.ARGB_8888);
    }
    // Reuse immutable images during activity replacement without retaining a Context.
    private static final class Images {
        final Bitmap dawn,friends,travelers,myths,starcoin;
        final boolean small;
        Images(Context ctx,boolean lowRam){
            small=lowRam;
            BitmapFactory.Options sky=new BitmapFactory.Options();
            sky.inSampleSize=lowRam?2:1;
            try(InputStream in=ctx.getAssets().open("dawn.png")){dawn=BitmapFactory.decodeStream(in,null,sky);}
            catch(Exception e){throw new IllegalStateException(e);}
            try(InputStream in=ctx.getAssets().open("friends.png")){
                friends=BitmapFactory.decodeStream(in);
                friends.setHasMipMap(true);
            } catch(Exception e){throw new IllegalStateException(e);}
            try(InputStream in=ctx.getAssets().open("travelers.png")){
                travelers=BitmapFactory.decodeStream(in);
                travelers.setHasMipMap(true);
            } catch(Exception e){throw new IllegalStateException(e);}
            try(InputStream in=ctx.getAssets().open("myths.png")){
                myths=BitmapFactory.decodeStream(in,null,sky);
                myths.setHasMipMap(true);
            } catch(Exception e){throw new IllegalStateException(e);}
            try(InputStream in=ctx.getAssets().open("starcoin.png")){
                starcoin=BitmapFactory.decodeStream(in);
                starcoin.setHasMipMap(true);
            } catch(Exception e){throw new IllegalStateException(e);}
            dawn.prepareToDraw();friends.prepareToDraw();travelers.prepareToDraw();myths.prepareToDraw();starcoin.prepareToDraw();
        }
    }
    private static java.lang.ref.WeakReference<Images> cache;
    private static synchronized Images images(Context ctx,boolean lowRam){
        Images ready=cache==null?null:cache.get();
        if(ready!=null&&ready.small==lowRam)return ready;
        Images art=new Images(ctx,lowRam);
        cache=new java.lang.ref.WeakReference<>(art);
        return art;
    }
    final Images textures;
    Art(Context ctx,boolean lowRam,boolean defer){
        for(int i=0;i<air.length;i++){
            int b=air[(i+1)%8];
            paintFront[i]=new LinearGradient(0,0,1,0,new int[]{air[i],mix(air[i],b,.13f),mix(air[i],b,.86f),b},null,Shader.TileMode.CLAMP);
        }
        hand=Typeface.createFromAsset(ctx.getAssets(),"caveat.ttf");
        bold=Typeface.createFromAsset(ctx.getAssets(),"nunito.ttf");
        cn=Typeface.create("sans-serif-medium",Typeface.BOLD);
        textures=images(ctx,lowRam);
        dawn=textures.dawn;friends=textures.friends;travelers=textures.travelers;myths=textures.myths;
        if(myths.getWidth()<1774){
            int half=myths.getWidth()/2;
            cells[10].set(0,0,half,myths.getHeight());cells[11].set(half,0,myths.getWidth(),myths.getHeight());
            for(int i=10;i<12;i++){
                ax[i]/=2;ay[i]/=2;base[i]/=2;eyeX[i]/=2;eyeY[i]/=2;lipX[i]/=2;lipY[i]/=2;
            }
        }
        starcoin=textures.starcoin;
        night=defer?null:nightImage(ctx,lowRam);
        Bitmap tooth=Paper.bitmap;gear=new Finery(this,tooth);
        grain=new BitmapShader(tooth,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);
        for(int i=0;i<Calls.PETS;i++){
            lids[i]=new RadialGradient(0,0,1,new int[]{fur[i],fur[i],alpha(fur[i],0)},
                new float[]{0,.83f,1},Shader.TileMode.CLAMP);
        }
        p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setTextAlign(Paint.Align.CENTER);
    }
    static float sn(double s){return (float)Math.sin(s);}
    static float cs(double s){return (float)Math.cos(s);}
    static int alpha(int col,float a){return (col&0xffffff)|((int)min(255,max(0,255*a))<<24);}
    void fill(int color){p.setStyle(Paint.Style.FILL);p.setColor(color);}
    void pen(int color,float width){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setColor(color);}
    void dot(float x,float y,float r,int col){fill(col);c.drawCircle(x,y,r,p);}
    void oval(float x,float y,float rx,float ry,int col){fill(col);c.drawOval(x-rx,y-ry,x+rx,y+ry,p);}
    void ring(float x,float y,float r,float sw,int col){pen(col,sw); c.drawCircle(x,y,r,p);}
    void pill(float x,float y,float w,float h,float r,int col){fill(col);c.drawRoundRect(x-w/2,y-h/2,x+w/2,y+h/2,r,r,p);}
    void line(float x,float y,float ex,float ey,float w,int col){pen(col,w);c.drawLine(x,y,ex,ey,p);}
    void move(float x,float y){path.rewind();path.moveTo(x,y);}
    void q(float x,float y,float ex,float ey){path.quadTo(x,y,ex,ey);}
    void l(float x,float y){path.lineTo(x,y);}
    void b(float a,float d,float e,float f,float x,float y){path.cubicTo(a,d,e,f,x,y);}
    void wash(int color){fill(color);c.drawPath(path,p);}
    void edge(int col,float w){pen(col,w);c.drawPath(path,p);}
    void sticker(int color,int outline,float sw){path.close();wash(color);edge(outline,sw);}
    void text(String str,float x,float y,float size,int color,Typeface face){
        fill(color); p.setTypeface(face);p.setTextSize(size);
        c.drawText(str,x,y-(p.ascent()+p.descent())*.5f,p);
    }
    void label(String str,float x,float y,float size,int color){
        text(str,x,y,size,color,containsHan(str)?cn:bold);
    }
    static boolean containsHan(String s){for(int i=0;i<s.length();i++)if(s.charAt(i)>0x2e80)return true;return false;}
    void star(float x,float y,float r,int color){
        move(x,y-r);q(x+r*.10f,y-r*.1f,x+r*.8f,y);q(x+r*.1f,y+r*.1f,x,y+r);
        q(x-r*.1f,y+r*.1f,x-r*.8f,y);q(x-r*.1f,y-r*.1f,x,y-r);wash(color);
    }
    void logo(float x,float y,float width,String sub){
        c.save();c.translate(x,y); c.rotate(-3);
        p.setTypeface(hand); p.setTextSize(106);
        String s="Cloud Hopper";
        float scale=min(1,width/p.measureText(s)); c.scale(scale,scale);
        float half=p.measureText(s)*.5f;
        pen(0x40255553,13);c.drawText(s,1,25,p);
        pen(PAPER,11);c.drawText(s,0,21,p);
        fill(0xff175861);c.drawText(s,0,21,p);
        star(-half-12,-19,13,0xffed8551);star(half+14,-18,10,0xfffffaf0);
        star(half+27,-35,6,RED);
        c.restore();
        label(sub,x,y+68,27,INK);
        for(int i=-1;i<=1;i+=2){
            c.save();c.translate(x+i*55,y+68);c.scale(i,1);
            move(0,0);q(31,-2,76,-5);q(56,0,0,2);wash(TEAL);
            star(87,-6,6,0xffdc7751);c.restore();
        }
    }
    // The second sheet uses the same contact plane as the first.
    boolean singing,sleeping;float opening;
    // All anchors measured on the 1254-square atlas. Keep the contact plane
    // at y=24 regardless of ears, tail length or the active expression.
    final Rect[] cells={new Rect(8,5,609,604),new Rect(627,57,1241,604),
        new Rect(9,637,617,1238),new Rect(625,644,1242,1236),
        new Rect(0,0,512,512),new Rect(512,0,1024,512),new Rect(1024,0,1536,512),
        new Rect(0,512,512,1024),new Rect(512,512,1024,1024),new Rect(1024,512,1536,1024),
        new Rect(0,0,887,887),new Rect(887,0,1774,887)};
    final int[] ax={353,969,369,993,300,816,1320,298,803,1320,501,1364},ay={346,342,979,987,286,282,282,773,782,789,478,477},base={580,583,1215,1210,480,480,480,974,980,981,819,816};
    final int[] eyeX={463,1101,493,1112,386,878,1411,386,886,1394,640,1503},eyeY={228,256,868,876,199,209,209,674,681,680,325,338};
    final int[] lipX={545,1177,564,1184,442,937,1479,448,945,1466,760,1613},lipY={263,286,916,917,245,248,244,713,715,711,389,396};
    final int[] fur={0xffffd933,0xffffecd7,0xffffe6c8,0xffffe6cb,0xffffefd5,0xffffe6cc,0xffffe3c4,0xffffe0c4,0xffffedd8,0xfffff4d7,0xfff9e49f,0xffffefd9};
    final Shader[] lids=new Shader[Calls.PETS];
    final Matrix lidMap=new Matrix();
    private void blink(float x,float y,float w,float h,int i){
        // Blend into the paper around the eye without covering the brow.
        lidMap.setScale(w,h);lidMap.postTranslate(x,y);
        lids[i].setLocalMatrix(lidMap);fill(Color.WHITE);p.setShader(lids[i]);
        c.drawOval(x-w,y-h,x+w,y+h,p);p.setShader(null);
    }
    void critter(float x,float y,float size,int i,float deg,float wing,float squeeze,boolean dive){
        c.save();c.translate(x,y);c.rotate(deg+(sleeping||dive?0:Math.max(-2f,Math.min(2f,(8-wing)*.067f))));
        if(sleeping)squeeze=0;else squeeze*=i==2?.60f:i==3?.73f:i==1?.76f:.89f;
        c.scale(size*(1+.40f*squeeze),size*(1-squeeze));
        Rect cell=cells[i];
        float k=24f/(base[i]-ay[i]);
        rect.set((cell.left-ax[i])*k,(cell.top-ay[i])*k,(cell.right-ax[i])*k,(cell.bottom-ay[i])*k);
        int look=gear.look(i);
        if(look!=0)gear.rear(i,look,sleeping,dive,wing);
        Bitmap atlas=i<4?friends:i<10?travelers:myths;
        fill(Color.WHITE);c.drawBitmap(atlas,cell,rect,p);
        if(look!=0)gear.cloth(atlas,rect,i,look);
        float ex=(eyeX[i]-ax[i])*k,ey=(eyeY[i]-ay[i])*k;
        if(sleeping||(t+i*.64f)%4.3f>4.18f||singing||squeeze>.092f){
            float width=(i==0?55:i==1?46:i>=10?(textures.small?31:61):49)*k;
            blink(ex,ey,width,(i==0?57:i>=10?(textures.small?31:62):52)*k,i);
            float smile=singing?-4:2.7f;
            move(ex-3.15f,ey);q(ex,ey+smile,ex+3.25f,ey-.22f);edge(0xff49221c,1.34f);
        }
        float mx=(lipX[i]-ax[i])*k,my=(lipY[i]-ay[i])*k;
        if(sleeping){
            // Tuck the lower bill / close the little smile in the resting pose.
            if(i<2){
                c.save();c.translate(mx,my);c.rotate(-19);
                move(-3.35f,-.18f);q(-3.1f,4.87f,.1f,4.42f);
                q(2.15f,4.4f,2.57f,-.44f);q(-.8f,.72f,-3.35f,-.18f);
                sticker(0xffffa124,0xff993809,.73f);
                move(-2.56f,.56f);q(-2.1f,4.3f,.45f,3.8f);q(-.88f,3.06f,-1.14f,.62f);wash(0xffffc341);
                move(-3,0);q(-1,.62f,3.2f,-.5f);edge(0xff8c370e,.95f);c.restore();
            }else{
                blink(mx,my+1.35f,2.64f,2.93f,i);
                move(mx-1.8f,my);q(mx,my+1.1f,mx+1.9f,my-.3f);edge(0xff622918,.77f);
            }
        }else if(opening>.05f){
            c.save();c.translate(mx,my);c.rotate(i<2?-20:0);
            float gap=(i<2?3.4f:2.8f)+opening*1.4f;
            float wide=i<2?2.4f:1.96f;
            move(-wide,0);q(0,.7f,wide,-.33f);
            b(wide*.91f,gap*1.35f,-wide*.84f,gap*1.37f,-wide,0);
            sticker(0xff8d251a,0xff722410,.5f);
            oval(0,gap*.69f,wide*.55f,gap*.20f,0xffff9271);c.restore();
        }
        if(look!=0)gear.front(i,look,sleeping,deg,wing,squeeze);
        c.restore();
    }
    private final Shader shade=new LinearGradient(0,0,1,0,
        new int[]{0x9b0e1844,0x870f1f53,0x3b242963,0x00162253},
        new float[]{0,.32f,.68f,1},Shader.TileMode.CLAMP);
    void nightFront(float w,float h,float progress){
        if(progress<=0)return;
        drift.setScale(.46f*w,1);drift.postTranslate(w*(1.46f*progress-.46f),0);
        shade.setLocalMatrix(drift);
        fill(Color.WHITE);p.setShader(shade);c.drawRect(0,0,w,h,p);p.setShader(null);
    }
    private float ridgePhase, ridgeShape, ridgeSpread;
    void landscape(long seed){
        ridgePhase=(float)Flight.Ridge.variation(seed,54)*3.14f;
        ridgeShape=(float)Flight.Ridge.variation(seed,55);
        ridgeSpread=(float)Flight.Ridge.variation(seed,56);
    }
    private float horizon(float u,int layer,float wave){
        // World coordinates keep the tree line attached as the camera pans.
        float a=u*(.0101f+.0019f*ridgeSpread)+layer*2.6f+ridgePhase;
        float b=u*(.0176f+.0023f*ridgeShape)-layer-ridgePhase;
        return sn(a)*(25+8*wave)+cs(b)*(13-5*wave)+sn(a*.46+b*.17)*(10+5*ridgeShape);
    }
    void route(Flight f,double focus,float w){
        double day=Daylight.left(f);
        dayRoute=true;nightMix=.80f*Daylight.night(day);
        amber=Daylight.dusk(day);stars=Daylight.stars(day);ground=Daylight.ground(day);cloudTone=Daylight.clouds(day);
        if(f.night){
            float dawn=Daylight.ease((30-day)/30);
            float dark=.78f+.21f*Daylight.ease(f.spent/13);
            nightMix=dark*(1-dawn);
            ground=nightMix;cloudTone=nightMix*.98f;
            stars=Daylight.ease((day-6)/20);
            amber=(1-Daylight.ease(f.spent/12))*.33f+3.16f*dawn*(1-dawn);
        }
        double rim=f.terrain.rim(f.gates),coastline=f.terrain.coast(f.gates);
        double after=f.gates==0?5000:focus-f.terrain.coast(f.gates-1);
        double gap=focus<rim?min(rim-focus,after):max(0,focus-coastline);
        sea=Daylight.coast(gap);
        double p=Flight.bound((focus-rim)/(coastline-rim),0,1);
        zone=(f.gates+dayOffset)%8;season=f.gates+Daylight.palette(p);
        // New pigment moves in from the horizon. The ends stay completely
        // outside the frame, so the palette rolls over without a flash.
        front=(float)(w*(1.31-1.62*Daylight.ease(p)));
    }
    void starlight(float w,float h,double dist){
        if(stars>0){
            for(int i=0;i<35;i++){
                float x=(float)((i*137.5-dist*.011)%(w+42));if(x<0)x+=w+42;
                star(x-21,(i*.618f%1)*h*.46f,2+sn(i+t*1.8),alpha(PAPER,stars*(.66f+.32f*sn(i+t*2))));
            }
        }

    }
    void skyRect(float w,float h,double dist,float lift){
        float sw=max(w,h*2.05f),sh=max(h,w/2.14f);
        float ox=(w-sw)*.52f+(w-sw)*.2f*sn(dist*.00012);
        float oy=(h-sh)*.5f+lift*.16f;
        rect.set(ox,min(0,oy),ox+sw,max(h,sh+oy));
    }
    void sky(float w,float h,double dist,float lift,float dusk){
        skyRect(w,h,dist,lift);
        if(nightMix<1||night==null){fill(Color.WHITE);c.drawBitmap(dawn,null,rect,p);}
        if(nightMix>0){
            if(night!=null){fill(alpha(Color.WHITE,nightMix));c.drawBitmap(night,null,rect,p);}
            else c.drawColor(alpha(0xff1d2553,.86f*nightMix));
        }
        if(dayRoute && nightMix<1){
            Shader layer=paintFront[zone];
            drift.setScale(w*.48f,1);drift.postTranslate(front-w*.24f,0);layer.setLocalMatrix(drift);
            fill(alpha(Color.WHITE,.255f*(1-nightMix)));
            p.setShader(layer);c.drawRect(0,0,w,h,p);p.setShader(null);
        }else if(!dayRoute&&nightMix<1)c.drawColor(alpha(paintAt(1),.038f*(1-nightMix)));
        if(dusk>0 && nightMix<1){
            heightMap.setScale(1,h);sunset.setLocalMatrix(heightMap);
            fill(alpha(Color.WHITE,dusk*.74f*(1-nightMix)));p.setShader(sunset);
            c.drawRect(0,0,w,h,p);p.setShader(null);
        }
        if(nightMix>.02f&&dayRoute)c.drawColor(alpha(0xff253465,.21f*nightMix));
        // One sky stays anchored across a crossing; the low waterline
        // replaces the foot of the hills as the cape drops out of view.
        if(sea>.001f){
            float y=h*.773f;
            float sun=rect.left+rect.width()*.786f;
            int tide=mix(mix(0xff8ad6cf,0xffeaa388,amber),0xff596598,nightMix);
            fill(alpha(tide,sea));c.drawRect(0,y,w,h,p);
            // Sheltered headlands and warm reflections sit below the sky disk.
            int cape=mix(tide,0xff405584,.48f);
            for(int j=0;j<2;j++){
                c.save();c.translate(j==0?0:w,y);c.scale(j==0?1:-1,1);
                float reach=w*(j==0?.24f:.113f);
                move(0,0);l(0,-13);q(reach*.18f,-25,reach*.37f,-12);
                q(reach*.48f,-16,reach*.67f,-7);q(reach*.7f,-9,reach,0);
                wash(alpha(cape,.45f*sea));c.restore();
            }
            line(0,y,w,y,2,alpha(PAPER,.78f*sea));
            for(int j=0;j<(rich?22:9);j++){
                float v=y+4+j*h*.0097f;
                float u=sun+sn(j*7.8+t*.46f)*(14+j*2.7f);
                float len=14+11*cs(j*4.9+t)+j*.59f;
                line(u-len,v,u+len,v,2+j%3,alpha(PAPER,sea*(.55f-.018f*j)));
            }
            if(rich){
                fill(alpha(Color.WHITE,.67f*sea));p.setShader(grain);
                c.drawRect(0,y,w,h,p);p.setShader(null);
            }
            if(rich)for(int i=0;i<31;i++){
                float u=(float)((i*161.9-dist*.021)%(w+120));if(u<0)u+=w+120;
                float v=y+6+h*.14f*(i*.618f%1);
                line(u-60,v,u-28+18*sn(2*i+t),v,1.5f,alpha(PAPER,sea*(.19f+.09f*cs(i+t))));
            }
        }
        starlight(w,h,dist);

        { // A single distant flock
            float cx=w*.87f-(float)((dist*.039+t*4)%(w+200));
            if(cx< -110)cx+=w+200;
            float cy=.225f*h+lift*.12f;
            for(int i=0;i<3;i++){
                float u=cx+i*18, v=cy+sn(i*1.7)*10,fl=sn(t*4+i*2)*3;
                move(u-6,v+fl);q(u-3,v-2,u,v+2);q(u+3,v-2,u+6,v+fl);edge(alpha(mix(0xff516871,0xffb0dbec,nightMix),.32f),1.55f);
            }
        }
        float bx=w*.677f-(float)((dist*.087+t*2)%(w+180));
        if(bx< -75)bx+=w+180;
        if(nightMix<.96f){
            float k=(1-Daylight.ease(nightMix))*(1-.48f*calm);
            if(k>.008f)balloon(bx,h*(.455f-.115f*sea)+sn(t*1.2f)*5+lift*.14f,(.395f-sea*.14f)*k);
        }
        if(nightMix>.01f)for(int i=-2;i<3;i++){
            float cx=bx+i*77,cy=h*.455f+sn(i*9.3+t*.7)*31;
            dot(cx,cy,16,alpha(GOLD,nightMix*.15f));dot(cx,cy,10,alpha(GOLD,nightMix*.27f));pill(cx,cy,9,14,4,alpha(0xffffd395,nightMix));
            dot(cx,cy+3,3,alpha(PAPER,nightMix));
        }
        for(int j=0;j<2;j++){
            float y0=h*(.69f+j*.087f+.32f*sea)+lift*.26f;
            float phase=(float)(dist*(j==0?.075:.154));
            float wave=dayRoute?sn(season*1.3f+dayOffset*.5f):0;
            int ridge=mix(paintAt(j+1),mix(0xffffefcd,0xff8994d5,nightMix),j==0?.49f:.26f);
            move(-10,h);
            for(int i=-12;i<=w+24;i+=12){
                float u=i+phase;
                l(i,y0+horizon(u,j,wave));
            }
            l(w+20,h);wash(alpha(ridge,(j==0?.49f:.62f)*(1-sea)*(1-.36f*calm)));
            // Keep little pairs of round trees out of the flight path.
            if(rich&&j==1&&sea<1)for(int i=-1;i<=w/176+1;i++){
                float x=i*176-(phase%176),u=x+phase;
                float y=y0+horizon(u,j,wave);
                int ink=alpha(ridge,.56f*(1-sea)*(1-.64f*calm));
                oval(x,y-8,7,14+cs(u*.051)*4,ink);oval(x+10,y-5,5,9,ink);
            }
        }
    }
    void balloon(float x,float y,float size){
        c.save();c.translate(x,y);c.scale(size,size);c.rotate(sn(t)*3);
        line(-10,24,-7,41,2,0xffa56747);line(10,24,7,41,2,0xffa56747);
        pill(0,43,16,12,3,0xffa6603a);line(-8,39,8,39,3,0xffe6a451);
        move(-9,31);b(-14,18,-35,6,-35,-16);b(-35,-60,35,-60,35,-16);b(35,6,14,18,9,31);sticker(0xffe99a70,0xffcf876c,1.8f);
        move(-7,30);b(-11,4,-40,-36,-5,-48);q(-17,-29,-2,30);wash(0xfff9ebbf);
        move(7,30);b(11,4,40,-36,5,-48);q(17,-29,2,30);wash(0xfff9ebbf);
        move(-32,0);q(0,11,32,0);edge(0xe1ecae5d,4);line(-9,30,9,30,4,0xff975942);
        c.restore();
    }
    // Reuse height samples in world space as the viewport slides. A
    // generation change invalidates all slots even when a Ridge is reused.
    private final int[] sampleX=new int[4096];
    private final double[] sampleY=new double[4096];
    private Flight.Ridge lastRidge;
    private int generation;
    // The world wraps behind x=0. Give the launch hill a real back slope
    // instead of drawing the last sea channel from the end of the course.
    static double groundHeight(Flight.Ridge r,double x){
        return x<0 ? 77*(1-Math.cos(x*Math.PI/319)) : r.height(x);
    }
    private float terrainY(Flight.Ridge r,int x){
        int slot=x&4095;
        if(sampleX[slot]!=x){sampleX[slot]=x;sampleY[slot]=groundHeight(r,x);}
        return (float)sampleY[slot];
    }
    void meadow(Flight.Ridge ridge, float left, float right, float floor, float scale) {
        if(lastRidge!=ridge||generation!=ridge.generation){
            generation=ridge.generation;lastRidge=ridge;
            java.util.Arrays.fill(sampleX,Integer.MIN_VALUE);
        }
        if(right<=left)return;
        int step=rich?6:10;
        int from=(int)Math.floor(left/step)*step-step,to=(int)Math.ceil(right/step)*step+step;
        move(from,floor);
        ridgeline.rewind();
        for(int i=from;i<=to;i+=step){
            float y=terrainY(ridge,i);
            l(i,y);
            if(i==from)ridgeline.moveTo(i,y);else ridgeline.lineTo(i,y);
        }
        l(to,floor);path.close();
        int upper=paintAt(0),leaf=paintAt(1),shade=paintAt(2),dark=paintAt(3);
        wash(dark);
        c.save();c.clipPath(path);
        // Offset strokes follow each bend. Vary the edge of the pigment so that
        // a slope keeps its contour even when zoomed all the way out.
        int style=dayRoute?DayRoute.texture(dayOffset,(int)season):0;
        // Irregular, wide colour fields. Use the same contours at both
        // detail settings so an automatic quality change cannot move a band.
        for(int k=4;k>=0;k--){
            float u=k*.25f;
            float depth=k==0?14:k==1?37:k==2?82:k==3?101:175;
            move(from-3,-390);l(to+3,-390);
            for(int i=to;i>=from-18;i-=rich?9:15){
                float at=i-u*(style==1?-23:style==2?10:34);
                int tick=(int)floor(at);
                float d=terrainY(ridge,tick);
                if(at!=tick)d+=(terrainY(ridge,tick+1)-d)*(at-tick);
                float edge=depth+(2+u*16)*sn(.013*i+style+u*2)+(1+u*8)*cs(.021*i-u);
                if(style==1)edge+=7*u*cs(i*.011+u*4);
                if(style==2)edge-=u*16;
                if(style==3)edge+=10*u*sn(i*.023+u*2);
                l(i,d+edge);
            }
            l(from-8,-390);
            wash(k==0?upper:k==1?mix(upper,leaf,.62f):k==2?leaf:k==3?mix(leaf,shade,.45f):shade);
        }
        if(rich){
            for(int i=(int)floor(left/54);i<=right/54;i++){
                float x=i*54f+8*sn(i*7.5),y=(float)groundHeight(ridge,x)+36+98*abs(sn(i*6.865));
                int color=i%2==0?alpha(upper,.22f):0x31fffaac;
                if(style==1){
                    dot(x,y,2.6f,color);dot(x+9,y+9,1.7f,color);
                }else if(style==2){
                    line(x-3,y-3,x+2,y+1,2.6f,color);line(x+2,y+1,x+6,y-5,2.6f,color);
                }else if(style==3){
                    oval(x,y,3.9f,1.9f,color);line(x+7,y+4,x+11,y+2,2,color);
                }else{
                    line(x,y,x+7,y-2,2.6f,color);
                    line(x+10,y+11,x+13,y+9,2,color);
                }
            }
        }
        pen(alpha(mix(leaf,PAPER,.57f),.51f),42);c.drawPath(ridgeline,p);
        pen(upper,19);c.drawPath(ridgeline,p);
        if(rich){fill(Color.WHITE);p.setShader(grain);c.drawRect(from,-390,to,floor,p);p.setShader(null);}
        c.restore();
        pen(mix(dark,shade,.3f),5.3f);c.drawPath(ridgeline,p);
        pen(mix(upper,PAPER,.81f),3.5f);c.drawPath(ridgeline,p);
        int stride=rich?139:198;
        for(int i=(int)floor(left/stride);i<right/stride+1;i++){
            float x=i*stride+12*cs(i*21.56), y=(float)groundHeight(ridge,x);
            if(abs(x-34)<40||y>211)continue;
            float size=(.48f+.36f*abs(sn(i*19.25)));
            c.save();c.translate(x,y);c.scale(size,size);
            line(-1,2,-6,-6,2.2f,shade);
            line(0,0,4,-8,2,leaf);
            line(1,0,9,-3,2,leaf);
            if((i&3)!=0){
                float py=-12-6*abs(sn(i*3.747f)),px=sn(t*2+i)*1.6f;
                line(0,0,px,py,1.6f,shade);
                int petals=(i%3==0)?0xffff9662:0xfffff9d6;
                for(int k=0;k<5;k++)dot(px+cs(k*1.257f)*3,py+sn(k*1.257f)*3,2.55f,petals);
                dot(px,py,2.3f,0xffefac30);
            }
            c.restore();
        }
    }
    // A beacon marks the last crest. At low tide the green edge continues
    // below the surface, partly hidden by layers of moving pigment.
    float polar;
    int reflection=0xff8deed2;
    void beacon(float x,float y){
        c.save();c.translate(x,y);
        float glow=.25f+.13f*cs(t*3);
        move(-18,3);l(-11,-73);l(11,-73);l(18,3);sticker(0xfffff0d0,0xff754951,2);
        move(-16,-17);l(-14,-35);l(14,-35);l(16,-17);wash(0xffdd6241);
        move(-12,-54);l(-11,-70);l(11,-70);l(12,-54);wash(0xffdd6241);
        pill(1,-6,8,20,3,0xff435470);
        dot(0,-45,4,INK);dot(0,-45,2,GOLD);
        pill(0,-83,23,24,3,INK);pill(0,-83,17,17,3,0xffffd568);
        if(polar>0){
            dot(0,-83,39,alpha(reflection,.24f*polar));dot(0,-83,22,alpha(PAPER,.46f*polar));
            star(0,-83,16,alpha(reflection,polar));
        }
        dot(0,-83,24,alpha(GOLD,glow));star(0,-83,9,PAPER);
        pill(0,-72,34,5,2,INK);
        move(-17,-94);q(-6,-108,0,-108);q(10,-105,17,-94);sticker(RED,0xff994842,2);
        line(0,-108,0,-119,2.4f,INK);
        move(1,-119);l(23,-113+sn(t*5)*3);l(1,-108);wash(RED);
        c.restore();
    }
    void skiff(float x,float y,float scale){
        c.save();c.translate(x,y+sn(x+t*2.4)*3);c.scale(scale,scale);c.rotate(sn(x+t*2.4)*4);
        oval(0,8,38,5,0x60235c6d);
        move(-36,-4);l(32,-4);l(23,7);l(-24,7);sticker(0xffd77143,0xff77454a,2);
        line(0,-5,0,-64,2.5f,INK);
        move(-4,-60);q(-20,-31,-32,-11);l(-4,-11);sticker(PAPER,0xffc09259,1.4f);
        move(4,-53);q(24,-39,28,-11);l(4,-11);sticker(0xffffc15c,0xffba744e,1.4f);
        move(4,-37);q(18,-28,22,-23);l(4,-23);wash(PAPER);
        line(-19,12,17,12,2.2f,0xb3fff3c6);
        c.restore();
    }
    private final Matrix tideMap=new Matrix();
    private final Shader[] shallows=new Shader[4];
    private final int[] seaColors=new int[4];
    void water(Flight.Ridge ridge,float left,float right,float rim,float coast,float floor){
        // Mask the surf with a submerged continuation of each headland.
        // The moving foam meets the cosine at the actual height of the tide.
        float lo=max(rim+12,left-26),hi=min(coast-12,right+26);
        if(hi<=lo||floor<203)return;
        c.save();
        float out=ridge.outlet(),in=ridge.inlet();
        // A soft edge under the tide exposes the real bank through shallow
        // water. The opaque area covers the palette seam in the channel.
        float west=rim+out*.61f,east=coast-in*.59f;
        float bx1=rim+out*1.12f,bx2=coast-in*1.12f;
        move(west,191);l(east,191);l(east,floor+6);l(west,floor+6);path.close();
        c.clipPath(path);
        int surface=mix(0xff56bfbd,0xff36477e,nightMix);
        for(int i=0;i<4;i++){
            float y=208+24*i+8*i*i;
            move(lo,floor+4);
            for(float x=12*(float)floor(lo/12);x<hi+13;x+=12){
                l(x,y+(i+1)*1.6f*sn(.04*x+t*1.8+i)+i*2*cs(.009*x-t));
            }
            l(hi+15,floor+4);path.close();
            int water=mix(surface,0xff14406a,i*.22f);
            c.save();c.clipRect(bx1,190,bx2,floor+6);wash(water);c.restore();
            if(i>0&&lo>=bx1&&hi<=bx2)continue;
            if(seaColors[i]!=water){
                seaColors[i]=water;
                shallows[i]=new LinearGradient(0,0,1,0,new int[]{alpha(water,0),alpha(water,.44f),alpha(water,.85f),water},
                    new float[]{0,.15f,.62f,.90f},Shader.TileMode.CLAMP);
            }
            for(int j=0;j<2;j++){
                if(j==0?lo>=bx1:hi<=bx2)continue;
                float start=j==0?west:east,end=j==0?bx1:bx2;
                float slope=j==0?.82f:-.82f;
                float reach=(end-start)*.58f;
                c.save();c.clipRect(min(start,end),190,max(start,end),floor+6);
                tideMap.setScale(reach,1);
                tideMap.postSkew(slope,0);tideMap.postTranslate(start-202*slope,0);
                shallows[i].setLocalMatrix(tideMap);fill(water);
                p.setShader(shallows[i]);c.drawPath(path,p);
                p.setShader(null);c.restore();
            }
            if(i==0){c.save();c.clipRect(rim+out*.65f,190,coast-in*.63f,floor+5);edge(0xc8fff8d0,4);c.restore();}
        }
        lo=max(lo,rim+out*.68f);hi=min(hi,coast-in*.68f);
        c.clipRect(lo,190,hi,floor+5);
        if(polar>0){
            for(int i=0;i<9;i++){
                float x=rim+(coast-rim)*(.1f+.1f*i)+28*sn(t*.93f+i*7);
                if(x<lo-90||x>hi+90)continue;
                for(int j=0;j<(rich?6:3);j++){
                    float y=219+15*j+4*cs(i+j+t);
                    float span=(61-7*j)*(1+.23f*sn(i*21+j+t*2));
                    oval(x+j*4,y,span,3+cs(i+j+t),alpha((i&1)==0?reflection:0xffc6b1ff,polar*(.42f-j*.06f)));
                }
            }
        }
        if(rich){fill(0x82ffffff);p.setShader(grain);c.drawRect(lo,215,hi,floor,p);p.setShader(null);}
        for(int i=(int)floor(lo/18);i<=hi/18+2;i++){
            float x=i*18+14*sn(i*7.14+t*.7),y=217+abs(sn(i*5.377))*116;
            line(x,y,x+4+14*abs(sn(i*17+t)),y,1.5f+cs(i*2.11),alpha(PAPER,.43f+.3f*cs(i*4.3+t*2.3)));
            if((i&3)==0)star(x,y-2,3+sn(t*2.1+i)*2,0xcafff2cd);
        }
        // A small line of foam softens the meeting of the hill and surf.
        for(int j=0;j<2;j++){
            float pos=j==0?rim+out*.68f:coast-in*.68f;
            for(int k=0;k<6;k++){
                float u=pos+(j==0?1:-1)*(k*9+5*sn(t*1.4+k));
                oval(u,213+3*cs(t+k),10,2+sn(t+k),alpha(PAPER,.54f-.06f*k));
            }
        }
        float bx=rim+max(819,out+155);
        if(bx>left-50&&bx<right+50)skiff(bx,233,.85f);
        bx=coast-max(615,in+120);
        if(bx>left-50&&bx<right+50)skiff(bx,259,1.21f);
        c.restore();
    }
    void mill(float x,float y,float z){
        c.save();c.translate(x,y);c.scale(z,z);
        move(-24,1);l(-14,-73);l(14,-73);l(25,2);sticker(0xffffe5bb,0xffa16b58,2);
        move(0,-73);l(13,-72);l(24,1);l(3,1);wash(0x45bd6948);
        pill(-3,-34,10,16,4,mix(TEAL,GOLD,nightMix));
        move(-22,-69);l(-1,-93);l(23,-69);sticker(0xffcd5b42,0xff905345,2);
        c.translate(0,-69);c.rotate(t*38);
        for(int i=0;i<4;i++){
            c.rotate(90);line(0,0,0,-52,2.5f,LINE);
            move(0,-15);l(0,-52);l(11,-52);l(6,-15);sticker(0xfffff3cd,0xffad7751,1.4f);
            line(0,-41,9,-41,1.6f,0xffe9aa68);
        }
        dot(0,0,6,RED);dot(0,0,3,PAPER);c.restore();
    }
    // A hollow turquoise jet, visually distinct from a coin and the high mail.
    void gust(float x,float y,float t){
        float wave=sn(t*4+x*.01);
        dot(x,y,23+wave*1.6f,0x4246eee1);
        for(int j=-1;j<=1;j++){
            float v=y+j*7;
            line(x-17,v,x-25-6*(1-abs(j))-wave*2,v,3.2f,0xffe9fff3);
        }
        dot(x,y+1,18.8f,0xff135670);dot(x,y,17,PAPER);
        dot(x,y,14.6f,0xff129aae);dot(x+1,y-2,12.7f,0xff20bdc5);
        for(int i=0;i<2;i++){
            float u=x-7+i*8;
            line(u,y-6,u+5,y,3.8f,PAPER);line(u+5,y,u,y+6,3.8f,PAPER);
        }
        dot(x-8,y-11,2.3f,PAPER);
    }
    void stamp(float x,float y,float r,boolean post){
        c.save();c.translate(x,y);c.scale(r,r);
        if(post){
            c.rotate(-16+sn(t*3)*8);
            dot(0,0,27,0x3538bfc8);dot(0,0,21,0x90fffbe6);
            pill(0,1,39,28,4,0xff134864);pill(0,0,36,25,3,0xff6dd7dc);
            move(-17,-11);l(0,3);l(17,-11);sticker(PAPER,TEAL,1.6f);dot(0,1,4,RED);
        }else{
            // Fixed opaque radius ~10.5. The painted face remains legible
            // through zoom changes; only a single glint travels over the rim.
            float shine=max(0,(sn(t*3.1+x*.009)-.67f)*3);
            dot(0,0,12.2f,0x4cfff4b9);
            rect.set(-12.38f,-12.22f,12.38f,12.22f);
            fill(Color.WHITE);c.drawBitmap(starcoin,null,rect,p);
            if(rich&&shine>.06f)star(-6.8f+shine*2,-7,4.1f*shine,0xfffffff1);
        }
        c.restore();
    }
    void finishFlag(float x,float y){
        line(x,y,x,y-240,5,LINE);
        for(int i=0;i<6;i++)for(int j=0;j<4;j++){
            fill(((i+j)&1)==0?INK:PAPER);c.drawRect(x+3+i*12,y-239+j*12,x+15+i*12,y-227+j*12,p);
        }
    }
    void gate(float x,float y,int count){
        line(x,y,x,y-86,4,0xff855037);dot(x,y-86,5,GOLD);
        move(x+1,y-83);q(x+24,y-76,x+52,y-84+4*sn(t*5));l(x+42,y-67);l(x+53,y-52);q(x+21,y-45,x+1,y-51);sticker(RED,0xffa84431,1.6f);
        label(Integer.toString(count),x+21,y-66,18,PAPER);
    }
    void circleButton(float x,float y,float r){
        chip(x,y,r*2,r*2,0);
    }
    void gear(float x,float y){
        circleButton(x,y,26);
        for(int i=0;i<8;i++){
            float dx=sn(i*.7854),dy=cs(i*.7854);
            line(x+dx*10,y+dy*10,x+dx*13,y+dy*13,5,INK);
        }
        ring(x,y,8.3f,5,INK);
    }
    // Glazed quadrant. The horizon continues into the two screen edges.
    void dial(float x,float y,float phase,float night,float corner,boolean toDawn){
        c.save();c.translate(x,y);
        // The backing remains flush. Increase the usable arc only for a large round corner.
        float dialSize=1+.09f*Daylight.ease((corner-46)/28);
        c.scale(dialSize,dialSize);
        int blue=mix(0xff58b5c3,0xff343d73,night);
        int deep=mix(0xff2a8b98,0xff192d55,night);
        c.clipRect(0,-75,75,0);
        dot(0,0,73,0x50123342);dot(0,0,70,PAPER);dot(0,0,67,blue);
        for(int i=0;i<14;i++){
            double theta=-i*PI/26;
            line(8*cs(theta),8*sn(theta),66*cs(theta),66*sn(theta),1.1f,0x35fff7d6);
        }
        dot(0,0,33,deep);ring(0,0,54,1.4f,0x61fff7eb);
        float dusk=toDawn?1-Daylight.ease((phase-.69)/.215):Daylight.ease((phase-.73)/.20);
        for(int i=1;i<12;i++){
            double t=-i*PI/24;
            dot(61*cs(t),61*sn(t),i%3==0?1.8f:1,0xfaffefbd);
        }
        // Keep the whole sun, including the tips of its rays, in the quadrant.
        float trim=.133f*Daylight.ease((corner-46)/32);
        double angle=-1.188+trim+(.813-2*trim)*Flight.bound(phase/.93,0,1);
        float u=48*cs(angle),v=48*sn(angle);
        dot(u,v,16,alpha(0xffffe277,.29f*(1-dusk)));
        if(dusk<1)sun(u,v,13,alpha(0xffffdf69,1-dusk));
        if(dusk>0){
            float q=(float)angle;
            float a=47*cs(q),b=47*sn(q);
            dot(a,b,8,alpha(PAPER,dusk));dot(a+3,b-3,7,alpha(blue,dusk));
        }
        move(0,-29);q(10,-20,19,-23);q(29,-19,33,0);l(0,0);wash(0x6834627a);
        c.restore();
    }
    void award(float x,float y,int kind,int sources,String text,float v,float pop,boolean hot){
        c.save();c.translate(x,y);c.scale(pop,pop);
        int ink=alpha(0xff583245,.84f*v),milk=alpha(0xfffff8db,v);
        int lemon=alpha(hot?0xffffcf4a:0xff92eadf,v);
        c.rotate(-3);
        p.setTextSize(28);p.setTypeface(bold);p.setTextAlign(Paint.Align.CENTER);
        p.setTextSkewX(-.105f);
        pen(ink,4.3f);c.drawText(text,0,10,p);
        pen(milk,1.1f);c.drawText(text,0,8.5f,p);
        fill(hot?alpha(0xffffe07a,v):milk);c.drawText(text,0,8.5f,p);
        p.setTextSkewX(0);
        c.translate(0,-26);
        int count=Integer.bitCount(sources);
        if(count==0){sources=1<<kind;count=1;}
        if(count>2)c.scale(.78f,.78f);
        c.translate(-19*(count-1),0);
        while(sources!=0){
            int icon=Integer.numberOfTrailingZeros(sources);sources&=sources-1;
            awardIcon(icon,ink,milk,lemon);if(sources!=0)c.translate(38,0);
        }
        star(23,-7,4,lemon);if(count==1)star(-24,5,3,milk);c.restore();
    }
    void awardIcon(int kind,int ink,int milk,int lemon){
        c.save();
        if(kind==Flight.CLOUD){
            move(-11,6);b(-22,5,-19,-6,-11,-6);b(-8,-16,6,-15,8,-6);
            b(20,-9,23,7,11,7);l(-11,6);sticker(milk,ink,2.5f);
            line(-8,2,9,2,2,lemon);
        }else if(kind==Flight.LETTER){
            pill(0,0,30,20,5,ink);pill(0,-1,26,16,3,milk);
            move(-11,-6);l(0,1);l(11,-6);edge(ink,2);dot(0,1,3,lemon);
        }else if(kind==Flight.GUST){
            for(int i=0;i<4;i++){
                move(0,0);q(-4,-7,4,-15);l(10,-7);l(0,0);sticker(i%2==0?milk:lemon,ink,1.8f);c.rotate(90);
            }dot(0,0,3,ink);
        }else{
            move(-19,-4);q(-3,9,6,-6);l(0,-9);l(17,-13);l(15,4);l(11,0);
            q(-3,18,-19,-4);sticker(milk,ink,2.6f);
            star(-11,-7,5,lemon);
        }
        c.restore();
    }
    void flare(float x,float y,float scale,float remaining,float duration){
        c.save();c.translate(x,y);c.scale(scale,scale);
        float phase=1-remaining/1.17f;
        float level=Daylight.ease((duration-Flight.AURORA_TIME)/.65);
        double clock=duration-Flight.AURORA_TIME;
        if(clock>=0&&clock<.82){
            float bloom=Daylight.ease(clock/.82);
            ring(0,0,33+50*bloom,3.1f,alpha(0xff76ffdc,1-bloom));
            ring(0,0,31+37*bloom,1.6f,alpha(PAPER,1-bloom));
        }
        for(int i=0;i<7;i++){
            float heat=Daylight.ease(duration/9);
            double a=t*2.6+i*2*PI/7;
            if(duration>1.55&&i%2==0){
                float r=39+heat*6;
                star(r*cs(-a),r*sn(-a),2.4f+1.6f*heat,alpha(0xffaceffa,Daylight.ease((duration-1.55)/1.2)));
            }
            float r=35+sn(a*3+t*3)*3;
            star(r*cs(a),r*sn(a),3+2*sn(i+5*t),mix(i%2==0?0xffffe277:0xfffff1c1,i%2==0?0xff77ffdf:0xfff3d6ff,level));
        }
        if(phase<.45){
            float k=phase/.45f;
            ring(0,0,30+47*k,3*(1-k),alpha(GOLD,.75f*(1-k)));
        }
        c.restore();
    }
    void sun(float x,float y,float r,int color){
        dot(x,y,r*.6f,color);
        for(int i=0;i<8;i++){
            float dx=r*sn(i*.7854),dy=r*cs(i*.7854);
            line(x+dx*.81f,y+dy*.81f,x+dx*1.02f,y+dy*1.02f,r*.14f,color);
        }
    }
    void infinity(float x,float y,int col){
        move(x,y);b(x-17,y-27,x-24,y+27,x,y);b(x+24,y-27,x+17,y+27,x,y);edge(col,3.6f);
    }
    void paw(float x,float y){
        circleButton(x,y,26);oval(x,y+5,10,7,INK);dot(x,y+1,6,INK);
        for(int i=0;i<4;i++)oval(x-11+i*7.4f,y-4-(i==1||i==2?5:0),3,4.3f,INK);
    }
    void arrow(float x,float y,float angle,float size,int col){
        c.save();c.translate(x,y);c.rotate(angle);c.scale(size,size);
        line(-9,0,9,0,4,col);line(2,-7,9,0,4,col);line(2,7,9,0,4,col);
        c.restore();
    }
    void close(float x,float y){
        dot(x,y,18,0x171e5a54);line(x-5,y-5,x+5,y+5,3,INK);line(x+5,y-5,x-5,y+5,3,INK);
    }
    // The same paper, ink edge and upper-left light apply to every control.
    private final Shader[] glaze={
        enamel(0xfffffdf0,0xfffff1ce,0xffffdfaa),
        enamel(0xffff8145,0xffeb5032,0xffcd3626),
        enamel(0xffe0fae4,0xfface4cb,0xff7dcdbc),
        enamel(0xff6575af,0xff47538a,0xff35396b)
    };
    private final int[] edgeInk={0xff9c6642,0xff9e3521,0xff276c67,0xff2f365b};
    private final int[] baseInk={0xffedbb7a,0xffbb3822,0xff58a99a,0xff303667};
    private final Matrix lacquer=new Matrix();
    private static Shader enamel(int a,int b,int c){
        return new LinearGradient(0,0,0,1,new int[]{a,b,c},null,Shader.TileMode.CLAMP);
    }
    void chip(float x,float y,float w,float h,int style){
        float r=h*.5f,half=w*.5f,d=h*.062f;
        int rim=edgeInk[style];
        pill(x,y+d+2.5f,w+2,h+2,r+1,0x39244351);
        pill(x,y+d,w+2.8f,h+2.8f,r+1.4f,rim);
        pill(x,y+d,w-.7f,h-1,r,baseInk[style]);
        pill(x,y,w+2.8f,h+2.8f,r+1.4f,rim);
        lacquer.setScale(1,h);lacquer.postTranslate(0,y-r);
        Shader tint=glaze[style];tint.setLocalMatrix(lacquer);
        fill(Color.WHITE);p.setShader(tint);
        c.drawRoundRect(x-half,y-r,x+half,y+r,r,r,p);
        if(rich){
            p.setShader(grain);p.setAlpha(170);
            c.drawRoundRect(x-half,y-r,x+half,y+r,r,r,p);
        }
        p.setShader(null);
        pen(style==0?0x69e8b169:0x6afff5b4,1.25f);
        c.drawRoundRect(x-half+3.6f,y-r+3.6f,x+half-3.6f,y+r-3.6f,r-3.6f,r-3.6f,p);
        float cx=x-half+r;
        move(x-half+5,y-5);q(x-half+10,y-r+4,cx,y-r+4);
        l(cx+(w-h)*.28f,y-r+4);q(cx,y-r+5.4f,cx-5,y-r+6.2f);q(x-half+11,y-r+7,x-half+5,y-5);
        wash(0xbafffbee);
        if(w>h*2)dot(cx+(w-h)*.32f,y-r+4.7f,1.12f,0xd8fffbe3);
    }
    void petCard(float x,float y,boolean selected){
        pill(x,y+3,132,164,26,selected?0xffca8945:0xffe4d9ba);
        pill(x,y,132,164,26,selected?0xffffdfa0:0xfff4ebcf);
        pen(selected?0xffb56b31:0x67c89d65,selected?2.5f:1.4f);
        c.drawRoundRect(x-66,y-82,x+66,y+82,26,26,p);
        pen(0xaffffbe7,1.5f);c.drawRoundRect(x-62,y-78,x+62,y+78,22,22,p);
        oval(x,y+23,35,4.2f,0x1b8a502b);
        if(selected){
            dot(x+45,y-60,11,0xff9b451e);dot(x+45,y-61,10,0xffdf4c2c);
            line(x+40.6f,y-61,x+44,y-57.7f,2.6f,PAPER);
            line(x+44,y-57.7f,x+49.4f,y-64.2f,2.6f,PAPER);
            star(x-44,y-34,6,0xfff7a325);
        }
    }
    void button(float x,float y,float w,float h,boolean hot,String str,int symbol){
        int style=hot?1:symbol;
        chip(x,y,w,h,style);
        float u=x-w*.5f+36;
        if(symbol>0){
            float scale=min(1,(h-8)/50);
            c.save();c.translate(u,y);c.scale(scale,scale);
            if(symbol==1){
                dot(0,1,21.5f,0x5baf3128);
                sun(0,0,17,0xfffff5bc);dot(0,0,10,0xffffbd2d);
                dot(-1,-1,8.5f,0xffffdc54);oval(-4,-4,3,2,0xfffffbd6);
            }else if(symbol==2){
                dot(0,1,21.5f,0x72fffde2);
                infinity(0,0,0xff146764);
                star(12,-11,5,0xffd46b2e);star(-13,10,3,0xffeb9626);
            }else{
                dot(0,1,21.5f,0x80303669);
                move(5,-13);b(-17,-17,-19,14,1,14);q(9,14,13,6);
                b(2,11,-7,-5,5,-13);wash(0xffffdc7e);
                move(-4,-12);q(-16,0,-5,10);q(-19,1,-4,-12);wash(PAPER);
                star(9,-6,7,0xfffff5c3);star(15,-12,3,0xffffcf70);
            }
            c.restore();
        }
        int fg=style==3||hot?PAPER:style==2?0xff125658:INK;
        float size=containsHan(str)?22:23;
        p.setTypeface(containsHan(str)?cn:bold);p.setTextSize(size);
        size*=min(1,(w-(symbol==0?28:82))/max(1,p.measureText(str)));
        float tx=x+(symbol==0?0:19);
        label(str,tx,y+1.35f,size,style==3||hot?0x722e2331:0xaffff9df);
        label(str,tx,y,size,fg);
    }
}

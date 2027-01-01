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
    final Bitmap dawn,night,coast,friends;
    final BitmapShader grain;
    float t,nightMix,season,sea,amber,stars,ground,cloudTone;
    private final Shader sunset=new LinearGradient(0,0,0,1,
        new int[]{0xff584d8e,0xffb45a79,0xffff9957,0xffffd68e},new float[]{0,.36f,.68f,1},Shader.TileMode.CLAMP);
    private final Matrix heightMap=new Matrix();
    boolean dayRoute;
    float front;
    int zone,dayOffset;
    private final int[] air={0xff88d1bb,0xffffb370,0xff4acbad,0xffc297dc,
                             0xff75c2de,0xfff18666,0xff95acca,0xffdd85aa};
    private final Shader[] paintFront=new Shader[8];
    private final Matrix drift=new Matrix();
    // Pigments run from the sunlit shoulder into the shade below the turf.
    final int[][] colors={
        {0xffefdb74,0xff8bbf5b,0xff479767,0xff16676c},
        {0xffffca86,0xffe98962,0xffb84d5a,0xff683e60},
        {0xffc4efd0,0xff54bfae,0xff288898,0xff234d75},
        {0xffffce98,0xffc98aa3,0xff865a92,0xff4a427b},
        {0xffddf9df,0xff77b8cc,0xff4280ab,0xff353f74},
        {0xffffdc83,0xffdd7354,0xffb14347,0xff622954},
        {0xffffe1aa,0xff939cdc,0xff5a76ba,0xff30466b},
        {0xffffcbcd,0xffdd84aa,0xffa25796,0xff543771},
        {0xff82e0d8,0xff4695a2,0xff325a86,0xff253659}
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

    Art(Context ctx){
        for(int i=0;i<air.length;i++){
            int b=air[(i+1)%8];
            paintFront[i]=new LinearGradient(0,0,1,0,new int[]{air[i],mix(air[i],b,.13f),mix(air[i],b,.86f),b},null,Shader.TileMode.CLAMP);
        }
        hand=Typeface.createFromAsset(ctx.getAssets(),"caveat.ttf");
        bold=Typeface.createFromAsset(ctx.getAssets(),"nunito.ttf");
        cn=Typeface.create("sans-serif-medium",Typeface.BOLD);
        try(InputStream in=ctx.getAssets().open("dawn.png")){dawn=BitmapFactory.decodeStream(in);}
        catch(Exception e){throw new IllegalStateException(e);}
        try(InputStream in=ctx.getAssets().open("night.png")){night=BitmapFactory.decodeStream(in);}
        catch(Exception e){throw new IllegalStateException(e);}
        try(InputStream in=ctx.getAssets().open("coast.png")){coast=BitmapFactory.decodeStream(in);}
        catch(Exception e){throw new IllegalStateException(e);}
        try(InputStream in=ctx.getAssets().open("friends.png")){
            friends=BitmapFactory.decodeStream(in);
            friends.setHasMipMap(true);
        } catch(Exception e){throw new IllegalStateException(e);}
        int[] pix=new int[256*256];
        Random r=new Random(11525);
        for(int k=0;k<pix.length;k++){
            float a=(float)r.nextGaussian();
            int alpha=(int)min(52,abs(a)*18);
            pix[k]=(alpha<<24)|(a>0?0xfffac7:0x1d514c);
        }
        grain=new BitmapShader(Bitmap.createBitmap(pix,256,256,Bitmap.Config.ARGB_8888),Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);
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
    // Four different silhouettes: sun finch, penguin, calico and flying squirrel.
    boolean singing,sleeping;float opening;
    // Pivot at the body centre, excluding scarf and crest. The ground contact
    // is 24 units from the pivot for every companion.
    final Rect[] cells={new Rect(0,0,626,600),new Rect(627,0,1254,600),
        new Rect(0,625,627,1254),new Rect(627,625,1254,1254)};
    final int[] ax={372,984,372,995},ay={336,337,970,978},base={565,574,1204,1199};
    final int[] eyeX={492,1125,506,1136},eyeY={250,273,874,889};
    final int[] fur={0xffffda55,0xffffedda,0xffffeed4,0xffffebd1};
    final int[] vane={0xffffbc33,0xff384473,0xfff39736,0xffb06538};
    final int[] rim={0xffcd6a14,0xff1c2140,0xffa44918,0xff703322};
    final int[] light={0xffffe575,0xff6774a0,0xffffbf5d,0xffd6925b};
    void critter(float x,float y,float size,int animal,float deg,float wing,float squeeze,boolean dive){
        int i=animal;
        c.save();c.translate(x,y);c.rotate(deg);
        c.scale(size*(1+.40f*squeeze),size*(1-squeeze));
        Rect cell=cells[i];
        float k=24f/(base[i]-ay[i]);
        rect.set((cell.left-ax[i])*k,(cell.top-ay[i])*k,(cell.right-ax[i])*k,(cell.bottom-ay[i])*k);
        fill(Color.WHITE);c.drawBitmap(friends,cell,rect,p);
        float ex=(eyeX[i]-ax[i])*k,ey=(eyeY[i]-ay[i])*k;
        if(sleeping||(t+i*.64f)%4.3f>4.18f||singing||squeeze>.145f){
            oval(ex,ey,sleeping?4.95f:i==0?4.4f:3.94f,sleeping?5.1f:4.75f,fur[i]);
            float smile=singing?-4:2;
            move(ex-3.3f,ey);q(ex,ey+smile,ex+3.2f,ey-.2f);edge(0xff502916,1.24f);
        }
        if(opening>.05f){
            float px=i==0?20:i==1?21:22,py=i==0?-6:i==1?-3:-5;
            c.save();c.translate(px,py);c.rotate(i==0?-21:i==1?-13:0);
            float gap=2+opening*3;
            move(-2.4f,0);q(-.5f,.6f,2,0);q(-.2f,gap*1.9f,-2.4f,0);
            sticker(0xff963820,0xff713322,.48f);oval(-.3f,gap*.62f,1,gap*.22f,0xffff9470);c.restore();
        }
        // A joint at the shoulder keeps the wing independent of body pitch.
        c.save();c.translate(-7.2f,8.8f);
        c.rotate((wing-8)*(i<2?.91f:.44f)-(dive?9:0));
        if(i==0){
            move(1,3);b(-4,7,-11,7,-13,4);q(-11,4,-9,3);
            q(-16,4,-18,-1);q(-16,-.5f,-14,-1);q(-20,-2,-20,-6);
            b(-13,-6,-2,-6,1,0);q(2,2,1,3);
            sticker(vane[i],rim[i],.83f);
            move(-18,-5);q(-8,-6,-3,-1);q(-11,1,-18,-5);wash(light[i]);
            move(-13,0);q(-9,2,-5,1);q(-10,4,-13,0);wash(0xffffdb62);
        }else{
            float tip=i==1?-21:-15;
            move(1,-3);b(-3,-7,tip,-6,tip,-2);b(tip,3,-5,8,1,3);q(3,0,1,-3);
            sticker(vane[i],rim[i],.85f);
            move(tip+2,-2);q(-10,-6,-4,-3);q(-9,-3,tip+2,-1);wash(light[i]);
            if(i>=2){oval(-12,-.5f,3.5f,3.3f,0xffffe2af);line(-14,0,-13,.2f,.6f,rim[i]);}
        }
        c.restore();c.restore();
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
    void route(Flight f,double focus,float w){
        double day=Daylight.left(f);
        dayRoute=true;nightMix=.80f*Daylight.night(day);
        amber=Daylight.dusk(day);stars=Daylight.stars(day);ground=Daylight.ground(day);cloudTone=Daylight.clouds(day);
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
        if(nightMix<1){
            if(sea<1){fill(Color.WHITE);c.drawBitmap(dawn,null,rect,p);}
            if(sea>0){fill(alpha(Color.WHITE,sea));c.drawBitmap(coast,null,rect,p);}
        }
        if(nightMix>0){fill(alpha(Color.WHITE,nightMix));c.drawBitmap(night,null,rect,p);}
        if(dayRoute && nightMix<1){
            Shader layer=paintFront[zone];
            drift.setScale(w*.48f,1);drift.postTranslate(front-w*.24f,0);layer.setLocalMatrix(drift);
            fill(alpha(Color.WHITE,.33f*(1-nightMix)));
            p.setShader(layer);c.drawRect(0,0,w,h,p);p.setShader(null);
        }else if(!dayRoute&&nightMix<1)c.drawColor(alpha(paintAt(1),.11f*(1-nightMix)));
        if(dusk>0 && nightMix<1){
            heightMap.setScale(1,h);sunset.setLocalMatrix(heightMap);
            fill(alpha(Color.WHITE,dusk*.66f*(1-nightMix)));p.setShader(sunset);
            c.drawRect(0,0,w,h,p);p.setShader(null);
        }
        if(nightMix>0&&dayRoute)c.drawColor(alpha(0xff253966,.14f*nightMix));
        starlight(w,h,dist);

        for(int j=0;j<2;j++){
            float cx=w*(j==0?.16f:.83f)-(float)((dist*.039+t*4)%(w+200));
            if(cx< -110)cx+=w+200;
            float cy=(j==0?.27f:.39f)*h+lift*.12f;
            for(int i=0;i<5;i++){
                float u=cx+i*18, v=cy+sn(i*1.7)*10,fl=sn(t*4+i*2)*3;
                move(u-6,v+fl);q(u-3,v-2,u,v+2);q(u+3,v-2,u+6,v+fl);edge(alpha(mix(0xff516871,0xffb0dbec,nightMix),.45f),1.7f);
            }
        }
        float bx=w*.717f-(float)((dist*.087+t*2)%(w+180));
        if(bx< -75)bx+=w+180;
        if(nightMix<.96f){
            float k=1-Daylight.ease(nightMix);
            if(k>.008f)balloon(bx,h*(.425f-.115f*sea)+sn(t*1.2f)*5+lift*.14f,(.56f-sea*.22f)*k);
        }
        if(nightMix>.01f)for(int i=-2;i<3;i++){
            float cx=bx+i*77,cy=h*.455f+sn(i*9.3+t*.7)*31;
            dot(cx,cy,16,alpha(GOLD,nightMix*.15f));dot(cx,cy,10,alpha(GOLD,nightMix*.27f));pill(cx,cy,9,14,4,alpha(0xffffd395,nightMix));
            dot(cx,cy+3,3,alpha(PAPER,nightMix));
        }
        for(int j=0;j<2;j++){
            float y0=h*(.765f+j*.056f+.354f*sea)+lift*.26f;
            move(-10,h);float phase=(float)(dist*(j==0?.14:.29));
            for(int i=-12;i<=w+24;i+=12){
                float u=i+phase;
                float top=y0+sn(u*.008+j*2.6)*27+cs(u*.016-j)*18+sn(u*.033f)*4;
                l(i,top);
            }
            l(w+20,h);wash(j==0?alpha(mix(0xff91bcaa,paintAt(2),.38f+.5f*nightMix),.66f):alpha(paintAt(2),.83f));
            if(rich){int tree=paintAt(2);for(int i=0;i<(w+90)/21;i++){
                float x=i*21-(phase%21)-22, u=x+phase,ht=8+abs(cs(u*.062))*24;
                float y=y0+sn(u*.008+j*2.6)*27+cs(u*.016-j)*18+sn(u*.033f)*4;
                move(x-ht*.22f,y+4); l(x+2,y-ht); l(x+ht*.24f,y+5);wash(alpha(tree,j==0?.4f:.68f));}
            }
        }
    }
    void balloon(float x,float y,float size){
        c.save();c.translate(x,y);c.scale(size,size);c.rotate(sn(t)*3);
        line(-10,24,-7,41,2,0xffa56747);line(10,24,7,41,2,0xffa56747);
        pill(0,43,16,12,3,0xffa6603a);line(-8,39,8,39,3,0xffe6a451);
        move(-9,31);b(-14,18,-35,6,-35,-16);b(-35,-60,35,-60,35,-16);b(35,6,14,18,9,31);sticker(0xffdc7251,0xffb96045,1.8f);
        move(-7,30);b(-11,4,-40,-36,-5,-48);q(-17,-29,-2,30);wash(0xfff9ebbf);
        move(7,30);b(11,4,40,-36,5,-48);q(17,-29,2,30);wash(0xfff9ebbf);
        move(-32,0);q(0,11,32,0);edge(0xe1ecae5d,4);line(-9,30,9,30,4,0xff975942);
        c.restore();
    }
    void meadow(Flight.Ridge ridge, float left, float right, float floor, float scale) {
        int step=rich?6:10;
        int from=(int)Math.floor(left/step)*step-step,to=(int)Math.ceil(right/step)*step+step;
        move(from,floor);
        ridgeline.rewind();
        for(int i=from;i<=to;i+=step){
            float y=(float)ridge.height(i);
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
        for(int k=rich?7:5;k>=0;k--){
            float u=k/(rich?7f:5f);
            move(from-3,-72);l(to+3,-72);
            for(int i=to;i>=from-12;i-=rich?12:18){
                float d=(float)ridge.height(i-u*(style==1?-30:style==2?16:45));
                float edge=14+u*173+(4+u*19)*sn(.016*i+k*.64)+(u*10+2)*cs(.028*i-k*.31);
                if(style==1)edge+=8*u*cs(i*.011+u*4);
                if(style==2)edge=17+u*155+sn(.023*i+u*3)*(3+9*u);
                if(style==3)edge+=11*u*sn(i*.035+u*8);
                l(i,d+edge);
            }
            l(from-8,-72);
            wash(u<.32f?mix(upper,leaf,u/.32f):u<.78f?mix(leaf,shade,(u-.32f)/.46f):mix(shade,dark,(u-.78f)/.35f));
        }
        if(rich){
            for(int i=(int)floor(left/22);i<=right/22;i++){
                float x=i*22f+8*sn(i*7.5),y=(float)ridge.height(x)+36+98*abs(sn(i*6.865));
                int color=i%2==0?alpha(upper,.29f):0x45fffaac;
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
        pen(alpha(upper,.39f),33);c.drawPath(ridgeline,p);
        pen(upper,17);c.drawPath(ridgeline,p);
        if(rich){fill(Color.WHITE);p.setShader(grain);c.drawRect(from,-40,to,floor,p);p.setShader(null);}
        c.restore();
        pen(dark,6);c.drawPath(ridgeline,p);
        pen(mix(upper,PAPER,.81f),4);c.drawPath(ridgeline,p);
        int stride=rich?65:116;
        for(int i=(int)floor(left/stride);i<right/stride+1;i++){
            float x=i*stride+12*cs(i*21.56), y=(float)ridge.height(x);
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
    void beacon(float x,float y){
        c.save();c.translate(x,y);
        float glow=.25f+.13f*cs(t*3);
        move(-18,3);l(-11,-73);l(11,-73);l(18,3);sticker(0xfffff0d0,0xff754951,2);
        move(-16,-17);l(-14,-35);l(14,-35);l(16,-17);wash(0xffdd6241);
        move(-12,-54);l(-11,-70);l(11,-70);l(12,-54);wash(0xffdd6241);
        pill(1,-6,8,20,3,0xff435470);
        dot(0,-45,4,INK);dot(0,-45,2,GOLD);
        pill(0,-83,23,24,3,INK);pill(0,-83,17,17,3,0xffffd568);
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
    void water(float left,float right,float rim,float coast,float floor){
        // The capes use their own fixed-width half-cosines. Stop the surf
        // just short of the sloping rock so it covers the submerged terrain.
        float lo=max(rim+129,left-19),hi=min(coast-139,right+19);
        if(hi<=lo||floor<206)return;
        c.save();c.clipRect(lo,191,hi,floor+2);
        int surface=mix(0xff4dbfbe,0xff254680,nightMix);
        for(int i=0;i<4;i++){
            float y=208+24*i+8*i*i;
            move(lo,floor+4);
            for(float x=lo;x<hi+13;x+=12){
                l(x,y+(i+1)*1.6f*sn(.04*x+t*1.8+i)+i*2*cs(.009*x-t));
            }
            l(hi+15,floor+4);path.close();
            wash(mix(surface,0xff14406a,i*.22f));
            if(i==0)edge(0xc8fff8d0,5);
        }
        if(rich){fill(0x82ffffff);p.setShader(grain);c.drawRect(lo,215,hi,floor,p);p.setShader(null);}
        for(int i=(int)floor(lo/18);i<=hi/18+2;i++){
            float x=i*18+14*sn(i*7.14+t*.7),y=217+abs(sn(i*5.377))*116;
            line(x,y,x+4+14*abs(sn(i*17+t)),y,1.5f+cs(i*2.11),alpha(PAPER,.43f+.3f*cs(i*4.3+t*2.3)));
            if((i&3)==0)star(x,y-2,3+sn(t*2.1+i)*2,0xcafff2cd);
        }
        float bx=rim+819;
        if(bx>left-50&&bx<right+50)skiff(bx,233,.85f);
        bx=coast-615;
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
            float gleam=max(0,sn(t*4.2+x*.012));
            dot(0,0,12.5f,0x33fff4a1);
            dot(0,0,10.5f,0xff9c4517);dot(0,-.65f,9.4f,0xffffad12);
            ring(0,-.4f,8.1f,1.45f,0xffffe580);
            dot(0,-.45f,6.7f,0xffed800d);dot(.18f,.22f,6.1f,0xffffbc15);
            star(0,.05f,5.8f,0xffca6715);star(0,-.9f,5.4f,0xfffff7b7);
            move(-8,-4);q(-5,-10,2,-9);edge(0xfffff8c3,1.45f);
            if(gleam>.4f)star(5,-6,4*gleam,0xfffffdeb);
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
        dot(x,y+3,r,0x56255251);dot(x,y,r,0xfafff8df);ring(x,y,r-3,1.3f,0x30bc884a);
    }
    void gear(float x,float y){
        circleButton(x,y,26);
        for(int i=0;i<8;i++){
            float dx=sn(i*.7854),dy=cs(i*.7854);
            line(x+dx*10,y+dy*10,x+dx*13,y+dy*13,5,INK);
        }
        ring(x,y,8.3f,5,INK);
    }
    void dial(float x,float y,float phase,float night){
        int sky=mix(0xff348f9c,0xff23375d,night);
        dot(x,y+2,39,0x50224450);dot(x,y,38,PAPER);dot(x,y,35,sky);
        for(int i=0;i<=12;i++){
            double a=PI+i*PI/12.;
            dot(x+30*cs(a),y+30*sn(a),i%3==0?1.9f:.94f,0xdafff7d6);
        }
        c.save();c.translate(x,y);c.rotate(180*phase);
        dot(-20,0,14,0x41ffdf73);sun(-20,0,11,0xffffd64a);
        dot(20,0,8,0xfffff6c1);dot(23,-3,7,sky);
        c.restore();
        move(x-34,y+6);q(x-17,y-7,x-2,y+4);q(x+11,y+11,x+33,y+6);
        q(x+25,y+34,x,y+35);q(x-28,y+33,x-34,y+6);wash(mix(0xff155964,0xff182646,night));
        line(x-16,y+14,x+13,y+14,2,0xa6fff0ac);
        line(x-7,y+20,x+6,y+20,1.6f,0x74ffedb5);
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
    void button(float x,float y,float w,float h,boolean hot,String str,int symbol){
        int fg=hot?PAPER:INK;
        pill(x,y+5,w,h,h/2,hot?0xffa5472b:0xffbfaa74);
        pill(x,y,w,h,h/2,hot?RED:PAPER);
        pen(hot?0x6affd697:0x5ec09851,1.5f);
        c.drawRoundRect(x-w*.5f+4,y-h*.5f+4,x+w*.5f-4,y+h*.5f-4,h*.5f,h*.5f,p);
        float textSize=containsHan(str)?22:23;
        if(symbol==1)sun(x-w*.5f+36,y,14,0xffffe397);
        if(symbol==2)infinity(x-w*.5f+37,y,TEAL);
        if(symbol==3){
            float xx=x-w*.5f+35;
            dot(xx,y,13,0xff415582);dot(xx+5,y-4,10,PAPER);star(xx+9,y-4,5,RED);
        }
        label(str,x+(symbol==0?0:16),y,textSize,fg);
    }
}

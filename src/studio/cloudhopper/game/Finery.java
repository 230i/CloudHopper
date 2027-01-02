package studio.cloudhopper.game;

import android.graphics.*;
import static studio.cloudhopper.game.Art.*;
import static studio.cloudhopper.game.Wardrobe.*;
import static java.lang.Math.*;

/** Local coordinates of the painted bodies, in units of a 24-unit belly radius.
 * All parts share the pose, bank and contact transform used by Art.critter.
 * The back layer sits under the sprite. The collar is coloured on its actual folds. */
final class Finery {
    private static final float[] HX={2,1,3,2,-2,-1,0,-2,1,-1,-1,0};
    private static final float[] HY={-24,-22,-24,-25,-22,-20,-20,-23,-22,-26,-20,-21};
    private static final float[] TILT={-9,2,5,10,-10,8,-3,-5,9,-4,-10,-14};
    private static final float[] WIDTH={1,.98f,.84f,.86f,.92f,.75f,.72f,.98f,.86f,.91f,.75f,.77f};
    // The knot, the arc below the cheek, the far tip and the two loose ends.
    private static final float[][] TIE={
        {-13.7f,-1.6f, 6,7.6f,16,-1, -31,-14,-32,5},
        {-14.5f,.1f, 5,10,21,.9f, -31,-8,-32,3},
        {-14.7f,-3.9f, 5,5,16,2.5f, -32,-14,-33,-2},
        {-17.2f,-5, 3,6,17,2, -35,-16,-36,-1},
        {-17,-3, 7,7.5f,19,-1, -33,-10,-34,1},
        {-14,-1, 2,7.2f,15,1, -31,-12,-34,0},
        {-13,-1, 3,7,17,1, -30,-12,-32,0},
        {-13,-2, 1,7.7f,16,0, -30,-11,-32,1},
        {-12.4f,-3, 2,7,17,-1, -31,-13,-33,0},
        {-13,-3.6f, 5,8,18,-2, -32,-14,-35,0},
        {-10.8f,-1, 4,9,18,-1, -26,-10,-27,3},
        {-10.5f,-.8f, 5,9,18,-1,-26,-10,-28,4}
    };
    static final int[] COLORS={
        PAPER,0xffd64b49,0xfff3bc56,0xffffdf89,0xff51adc0,0xfffff6d9,0xffb9633b,0xff685395,0xffe6fbf5,0xff99cee7,0xff89c53e,0xffffbc31,0xffffd263,
        0xff449cde,0xffed793d,0xffdc4052,0xff629453,0xffed6356,0xff83ba40,0xff3187a4,0xff874742,0xff9d5189,0xff5eb2ab,0xff41896a,0xff2fcab5,
        0xffdc5346,0xffbf6333,0xff4b9594,0xffed9146,0xffffce75,0xffa78ae9,0xffd9954e,0xff269e9e,
        0xfffee998,0xffffa6bd,0xffdbffff,0xffdcff6e,0xffff8c4a,0xffff878a,0xff9efcff,0xffffca47,0xffb7afff,0xff8fffe1,
        0xff9fba4a,0xff379ab1,0xffd86d34,0xff805296,0xffffac34,0xff8464c8
    };
    private final Art a;
    private final Bitmap[] scarf=new Bitmap[Calls.PETS];
    private final RectF band=new RectF();
    private final Matrix sweep=new Matrix();
    private final LinearGradient velvet=new LinearGradient(0,0,.18f,1,
        new int[]{0x78fff4be,0x16fff5db,0x04001934,0x390f132a},new float[]{0,.29f,.54f,1},Shader.TileMode.CLAMP);
    private final RectF fold=new RectF();
    private final Paint silk=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ColorMatrixColorFilter[] dye=new ColorMatrixColorFilter[12*Calls.PETS];
    private final Matrix fiber=new Matrix();
    private final BitmapShader tooth;
    private final Paint paper=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final int DARK=0xff6c3627,BRASS=0xffffc34b;
    // Hue of each original scarf. Sample the scarf itself, retaining all its fine
    // brushwork, seams and highlights. Colour is applied to this region only.
    private static final float[] HUE={5,27,91,202,357,169,239,190,39,286,6,181};
    private static final float[] RANGE={19,22,33,32,17,32,33,30,19,32,17,34};
    int[] outfits;
    int preview=-1;
    float airflow;
    Finery(Art brush,Bitmap texture){
        a=brush;
        tooth=new BitmapShader(texture,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);
        fiber.setScale(.21f,.23f);tooth.setLocalMatrix(fiber);paper.setShader(tooth);
        silk.setShader(velvet);
    }
    int look(int pet){return preview>=0?preview:outfits==null?0:outfits[pet];}
    // Cache at most one neutral fabric swatch per animal, never per colour.
    // The sampler uses the contact plane, so a downsampled atlas has the same fit.
    void warm(int i){
        if(scarf[i]==null)scarf[i]=sample(i<4?a.friends:i<10?a.travelers:a.myths,i);
    }
    private Bitmap sample(Bitmap atlas,int i){
        float scale=24f/(a.base[i]-a.ay[i]);
        Rect cell=a.cells[i];
        int x0=max(cell.left,a.ax[i]-(int)(38/scale)),x1=min(cell.right,a.ax[i]+(int)(23/scale));
        int y0=max(cell.top,a.ay[i]-(int)(19/scale)),y1=min(cell.bottom,a.ay[i]+(int)(10/scale));
        int w=x1-x0,h=y1-y0;
        int[] row=new int[w*h];atlas.getPixels(row,0,w,x0,y0,w,h);
        float[] hsv=new float[3],k=TIE[i];float knee=k[0],cy=k[1];
        for(int v=0,r=0;v<h;v++){
            float y=(v+y0-a.ay[i])*scale;
            for(int u=0;u<w;u++,r++){
                int col=row[r];row[r]=0;
                if(Color.alpha(col)<30)continue;
                float x=(u+x0-a.ax[i])*scale;
                float f=max(0,min(1,(x-knee)/(k[4]-knee)));
                float mid=(1-f)*(1-f)*cy+2*(1-f)*f*k[3]+f*f*k[5];
                if(x>k[4]+2||x>knee+2&&abs(y-mid)>5.5f||x<=knee+2&&y>cy+8)continue;
                Color.colorToHSV(col,hsv);
                float diff=abs(hsv[0]-HUE[i]);diff=min(diff,360-diff);
                float mask=min(1,min((RANGE[i]-diff)*.24f,(hsv[1]-.14f)*5.6f));
                if(i==0&&x>13&&y< -1.9f)continue;
                if(i==1||i==8){
                    // Both faces have the same warm hue as the scarf. Restrict
                    // the tint to saturated fabric, away from cheeks and bill.
                    mask*=min(1,max(0,(hsv[1]-(i==1?.62f:.75f))*6));
                    if(i==1&&x>-5&&y<.3f+.08f*x)continue;
                    if(i==8&&(y>5||x>-14&&x<-6&&y< -6||x>16||x<-16&&y>1.5f))continue;
                }
                if(i==4&&x<-2.5f&&x>-15&&y<2.7f)mask=0;
                if(mask<=0)continue;
                int tone=(int)min(255,255*hsv[2]*(i==2||i==5||i==6||i==7?1.19f:1));
                // Red and yellow fabric retains folds primarily in the green channel.
                float accent=i==1||i==8?Color.green(col)*.62f:tone*(1-hsv[1]);
                int glint=(int)min(255,accent);
                row[r]=Color.argb((int)(mask*Color.alpha(col)),tone,glint,0);
            }
        }
        Bitmap fabric=Bitmap.createBitmap(row,w,h,Bitmap.Config.ARGB_8888);
        fabric.setHasMipMap(true);fabric.prepareToDraw();
        return fabric;
    }
    void cloth(Bitmap atlas,RectF dest,int i,int look){
        int n=base(look,NECK);if(n==0)return;
        int id=(n-13)*Calls.PETS+i;
        if(scarf[i]==null)scarf[i]=sample(atlas,i);
        if(dye[id]==null){
            float[] m=new float[20];
            for(int j=0;j<3;j++){
                float c=(COLORS[n]>>>(16-8*j)&255)/255f;
                m[j*5]=c*.79f;m[j*5+1]=.41f;
            }
            m[18]=1;dye[id]=new ColorMatrixColorFilter(m);
        }
        float scale=24f/(a.base[i]-a.ay[i]);
        float left=max(dest.left,-(int)(38/scale)*scale),top=max(dest.top,-(int)(19/scale)*scale);
        band.set(left,top,left+scarf[i].getWidth()*scale,top+scarf[i].getHeight()*scale);
        a.p.setColorFilter(dye[id]);a.c.drawBitmap(scarf[i],null,band,a.p);a.p.setColorFilter(null);
    }
    private int shadow(int c){return mix(c,0xff50220f,.68f);}
    private void paint(int c){
        a.path.close();a.wash(c);
        a.path.computeBounds(fold,true);
        sweep.setScale(max(.1f,fold.width()),max(.1f,fold.height()));
        sweep.postTranslate(fold.left,fold.top);velvet.setLocalMatrix(sweep);
        a.c.drawPath(a.path,silk);
        if(a.rich)a.c.drawPath(a.path,paper);
        a.edge(shadow(c),.93f);
    }
    private void glaze(float x,float y,float w,float h,int c){
        a.oval(x,y,w,h,shadow(c));a.oval(x,y-.08f,w-.66f,h-.65f,c);
        a.oval(x+.24f*w,y+.38f*h,w*.56f,h*.28f,mix(c,shadow(c),.31f));
        a.oval(x-.28f*w,y-.36f*h,w*.32f,h*.18f,mix(c,PAPER,.67f));
    }
    private void leaf(float x,float y,float angle,float s,int c){
        a.c.save();a.c.translate(x,y);a.c.rotate(angle);a.c.scale(s,s);
        a.move(0,0);a.q(-5,-4,0,-9);a.q(5,-3,0,0);paint(c);
        a.move(0,-.8f);a.q(-.7f,-3,0,-6.4f);a.edge(mix(PAPER,c,.42f),.84f);a.c.restore();
    }
    private void flower(float x,float y,float s,int c){
        a.c.save();a.c.translate(x,y);a.c.scale(s,s);
        for(int k=0;k<5;k++){a.oval(0,-2.4f,1.85f,2.53f,shadow(c));a.oval(0,-2.4f,1.33f,2,c);a.c.rotate(72);}
        glaze(0,0,2.01f,2.01f,BRASS);a.c.restore();
    }
    private void star(float x,float y,float r,int c){
        a.c.save();a.c.translate(x,y);
        a.move(0,-r);for(int k=1;k<=9;k++){
            float d=(k%2==0?1:.55f)*r;
            a.l(d*sn(k*PI/5),-d*cs(k*PI/5));
        }
        paint(c);a.line(-.22f*r,-.25f*r,0,-.62f*r,.78f,PAPER);a.c.restore();
    }
    private void clothBand(int c){
        a.move(-10,-1);a.q(-2,.65f,10,-1.1f);a.l(10,1);a.q(2,3.2f,-10,1);paint(c);
        a.move(-9,-.4f);a.q(-4,.5f,2,.17f);a.edge(mix(PAPER,c,.42f),.75f);
    }
    void hat(int id,float swing){
        int c=COLORS[id];
        switch(id){
            case 1:
                a.line(-3,-7,-5,-11,2,DARK);
                a.move(-9,0);a.b(-21,-9,-2,-13,8,-7);a.q(17,-1,8,0);paint(c);
                a.move(-11,-4);a.q(-8,-8,-3,-8);a.edge(0xfffd9580,1.4f);
                clothBand(0xffb13d3d);leaf(-6,0,-58+swing,.73f,0xff849942);break;
            case 2:case 8:
                a.move(-10,0);a.q(id==8?-16:-10,-10,-4,-10);a.q(10,-13,10,0);paint(c);
                a.move(-7,-6);a.q(-4,-10,3,-9);a.edge(PAPER,1.3f);
                if(id==2){
                    a.move(-8,-7);a.q(0,-6,9,-7);a.edge(0xffd79a3e,.6f);
                    glaze(0,.5f,16,3.35f,c);a.c.save();a.c.translate(0,-2);clothBand(RED);a.c.restore();
                    flower(-7,-1,.93f,PAPER);
                }else {clothBand(0xff357895);star(3,-3,3,BRASS);a.line(-9,-1,-14,3,2,TEAL);}
                break;
            case 3:case 10:
                if(id==3){
                    for(int k=-2;k<=2;k++){int x=k*5;
                        leaf(x,2,-48,.60f,0xff749e3c);flower(x,1-abs(k)*.75f,k==0?1:.78f,k%2==0?PAPER:0xffffa2a1);
                    }
                }else{
                    a.move(0,1);a.q(2,-6,0,-8);a.edge(0xff5c6529,1.6f);
                    leaf(0,-5,-57+swing,1.26f,0xff77a736);leaf(0,-6,49+swing,.93f,0xffa3d744);
                }
                break;
            case 4:
                clothBand(0xffa25d36);
                for(int k=-1;k<=1;k+=2){float x=k*5.7f;
                    glaze(x,0,6.24f,5.93f,0xffeaa343);glaze(x,0,4.75f,4.66f,c);
                    a.line(x-2,.6f,x+.6f,-2,1.2f,PAPER);}
                break;
            case 5:
                a.move(-8,0);a.l(-9,-5);a.b(-18,-6,-13,-17,-5,-14);
                a.q(0,-21,5,-14);a.b(14,-17,17,-6,9,-5);a.l(8,0);paint(c);
                a.line(-5,-4,-6,-8,1,0xffdbb99c);a.line(3,-4,4,-9,1,0xffdbb99c);clothBand(0xffffdbaf);break;
            case 6:
                a.move(-9,0);a.q(-9,-10,-1,-13);a.q(9,-10,9,0);paint(c);glaze(0,-1,11,4,0xffa75828);
                leaf(-1,-10,48+swing,1.07f,0xff95ad36);
                for(int k=-2;k<=2;k++)a.line(k*3-1,-2,k*3+.4f,-.4f,.8f,0xfff0b654);break;
            case 7:
                a.move(-9,0);a.q(-6,-11,-12,-14);a.q(0,-20,10,0);paint(c);
                glaze(0,0,15,2.6f,0xff594585);star(-11,-14,3,BRASS);a.star(1,-6,3,PAPER);
                a.move(-7,-4);a.q(0,-1,8,-5);a.edge(0xffffaf48,2);break;
            case 9:
                a.move(-11,0);a.b(-15,-6,-9,-11,-5,-8);a.b(-2,-17,9,-13,8,-7);a.q(16,-8,12,0);paint(c);
                clothBand(PAPER);star(5,-4,3.5f,BRASS);break;
            case 11:
                leaf(-1,0,-75,.8f,0xff59967a);leaf(-1,0,-15,.7f,0xff85c564);
                star(2,0,5.65f,BRASS);break;
            default:
                a.move(-10,0);a.l(-13,-11);a.l(-6,-6);a.l(-1,-15);a.l(5,-6);a.l(11,-12);a.l(9,0);paint(c);
                a.move(-8,-8);a.l(-7,-4);a.l(-4,-5);a.edge(PAPER,1.13f);
                clothBand(0xffffbd41);glaze(-1,-3,3.2f,4.1f,0xff34c6c2);
                for(int k=0;k<3;k++)glaze(k==1?-1:k==0?-13:11,k==1?-15:k==0?-11:-12,1.7f,1.7f,BRASS);
        }
    }
    void pendant(int n,float swing){
        int c=COLORS[n];
        if(n==14||n==22){
            a.c.save();a.c.rotate(swing);a.line(0,-2,0,1,1.6f,DARK);
            glaze(0,3.35f,4,4.25f,n==14?BRASS:c);
            a.line(-2,4,2,4,1,DARK);a.line(0,4,0,7,.85f,DARK);a.dot(0,4,1,DARK);a.c.restore();
        }else if(n==15||n==18){
            for(int k=-1;k<=1;k+=2){
                a.c.save();a.c.scale(k,1);a.move(0,0);a.b(9,-10,10,-4,8,3);a.q(7,6,0,1);paint(c);
                a.line(1,0,5,-1.5f,.75f,mix(c,PAPER,.45f));a.c.restore();
            }glaze(0,0,3,3,c);
        }else if(n==16||n==21||n==23){
            leaf(-1,1,-62+swing,.86f,0xff77aa51);leaf(2,2,53+swing,.83f,0xffa6c144);
            flower(0,0,1.15f,n==21?0xffffadbb:PAPER);
        }else if(n==24){
            star(0,0,6.1f,BRASS);glaze(0,0,2.6f,2.65f,c);
        }else{
            glaze(0,0,4.85f,4.85f,BRASS);glaze(0,0,3.8f,3.8f,c);a.star(.32f,.28f,2.3f,PAPER);
        }
    }
    void pack(int id,float wind,float flutter,float t){
        int c=COLORS[id];float h=7-9*wind+flutter;
        switch(id){
            case 25:case 32:
                a.move(3,2);a.b(-6,0,-11,h-5,-21,h+2);a.q(-18,h+2,-22,h+9);
                a.b(-14,h+5,-7,17,2,8);paint(c);
                a.move(1,7);a.b(-11,15,-12,h+4,-20,h+8);a.edge(mix(c,PAPER,.68f),1.2f);
                a.move(-1,4);a.q(-8,7,-14,h+2);a.edge(shadow(c),.86f);
                if(id==32){a.star(-14,h+3,2.6f,GOLD);a.star(-8,7,2,PAPER);}break;
            case 26:case 27:case 31:
                a.c.save();a.c.rotate(8+2*flutter);
                if(id==31){leaf(-11,6,-45,1.35f,0xff72b255);flower(-12,2,1f,0xfff49199);flower(-7,1,.9f,PAPER);}
                if(id==27){a.ring(-6,2,3,2,DARK);a.pill(-7,7,15,18,5,shadow(c));a.pill(-7,7,13,16,4,c);}
                a.move(-15,4);a.q(-7,2,1,4);a.l(.55f,12);a.q(.2f,15,-3,15);a.l(-12,15);a.q(-15,15,-15,12);paint(c);
                a.move(-13,9);a.q(-13,14,-11,13.6f);a.l(-4,13.5f);a.edge(mix(PAPER,c,.62f),.74f);
                a.move(-14,5);a.q(-7,3,0,5);a.edge(mix(PAPER,c,.64f),.94f);
                if(id==31){for(int k=0;k<3;k++)a.line(-14,6+3*k,0,6+3*k,.85f,0xfff4c563);}
                else{a.move(-15,4);a.q(-7,15,1,4);a.q(-7,1,-15,4);paint(mix(c,GOLD,.34f));
                    if(id==26)a.star(-7,7,3.4f,PAPER);else glaze(-7,9,2.4f,2.4f,BRASS);}
                a.c.restore();break;
            case 28:
                a.line(1,1,-14,8,2.25f,0xff99573a);a.c.save();a.c.translate(-13,8);a.c.rotate(t*136+flutter*3);
                for(int k=0;k<4;k++){
                    a.move(0,0);a.q(3,-6,0,-9);a.l(6,-9);a.q(8,-2,0,0);paint(k%2==0?c:0xff61c3bb);a.c.rotate(90);
                }glaze(0,0,2.8f,2.8f,BRASS);a.c.restore();break;
            case 29:
                a.c.save();a.c.rotate(14+flutter);a.pill(-9,7,20,8,4,shadow(c));a.pill(-9,7,18,6,3,c);
                glaze(-16,7,3,3.8f,PAPER);a.line(-8,3,-8,11,2.3f,RED);a.line(-13,5,0,5,.9f,PAPER);a.c.restore();break;
            default:
                a.c.save();a.c.rotate(flutter*4-12*wind);
                a.move(3,5);a.b(-12,-20,-29,-10,-14,3);a.b(-25,13,-6,20,3,5);paint(c);
                a.move(-2,5);a.q(-9,0,-14,-5);a.edge(PAPER,1);
                a.oval(-12,6,2.8f,2,PAPER);a.dot(-15,-4,2,BRASS);a.c.restore();
        }
    }
    void rear(int i,int outfit,boolean resting,boolean diving,float wing){
        int id=base(outfit,BACK);if(id==0)return;
        if(id!=25&&id!=32&&id!=30)return;
        float[] anchor=TIE[i];float wind=resting?0:airflow;
        float wobble=sn(a.t*4.8f+i)*(.48f+wind*1.14f)+sn(a.t*7.7f)*wind*.44f;
        a.c.save();a.c.translate(anchor[0]-1,anchor[1]+2);
        a.c.scale(i==4?1.08f:1.18f,1);
        a.c.rotate(resting?-9:-(wing-8)*.13f+(diving?6:0));
        pack(id,wind,resting?.18f*wobble:wobble,a.t);
        a.c.restore();
    }
    void front(int i,int outfit,boolean sleeping,float deg,float wing,float squeeze){
        int id=base(outfit,HEAD),n=base(outfit,NECK);
        float[] anchor=TIE[i];
        float flutter=sleeping?0:sn(a.t*4.2f+i)*1.75f+(wing-8)*.06f+6*squeeze;
        int r=base(outfit,BACK);
        if(r!=0&&r!=25&&r!=32&&r!=30){
            a.c.save();
            float knot=i==4?-18:anchor[0];
            a.c.translate(knot+1,anchor[1]+1);
            float drift=sleeping?0:sn(a.t*5+i)*airflow;
            a.c.rotate(-7+flutter+drift*3);
            if(r!=28)a.oval(-6,10,8,5,0x37652919);
            a.move(0,0);a.q(-5,1,-7,10);a.edge(0xff69371c,2.65f);
            a.move(0,0);a.q(-5,1,-7,10);a.edge(0xffffc475,1.05f);
            if(r==28)a.c.translate(-1,1);
            else {a.c.translate(-1,3);a.c.scale(.93f,.93f);}
            pack(r,airflow,drift,sleeping?0:a.t);a.c.restore();
        }
        if(n>0){
            a.c.save();a.c.translate(i==4?2:anchor[0],i==4?4:anchor[1]);
            a.oval(0,1.4f,4.1f,3.55f,0x4255291b);
            a.c.scale(.90f,.90f);
            pendant(n,flutter-13*sn(deg*PI/180));a.c.restore();
        }
        if(id>0){
            a.c.save();
            float side=id==11?-7:i==10?-3.5f:i==11?-4:0;
            float offset=id==4?3:i==1||i==7?1.1f:0;
            a.c.translate(HX[i]+side,HY[i]+offset+(side<0?3:0));
            a.c.rotate(TILT[i]+flutter*.46f);
            float s=WIDTH[i];a.c.scale(s,s);
            if(id!=10&&id!=11)a.oval(0,1.55f,id==3?10:9,2.05f,0x3c6f2522);
            hat(id,flutter);a.c.restore();
        }
    }
    void mote(int id,float x,float y,float scale,int index,float light){
        int c=COLORS[id];
        float z=scale*(.76f+.21f*sn(index*3+a.t*5));
        int ink=alpha(c,light);
        if(id==38)ink=alpha(COLORS[13+Math.abs(index%9)],light);
        if(id==34||id==37||id==40){
            a.c.save();a.c.translate(x,y);a.c.rotate(index*93+a.t*112);
            a.oval(0,0,z*.61f,z,ink);a.line(0,0,0,z*.81f,z*.17f,alpha(PAPER,light));a.c.restore();
        }else if(id==35){
            for(int j=0;j<3;j++){
                float dx=cs(j*PI/3)*z,dy=sn(j*PI/3)*z;
                a.line(x-dx,y-dy,x+dx,y+dy,z*.29f,ink);}
        }else if(id==36||id==39){
            if(id==36)a.dot(x,y,z*1.5f,alpha(c,light*.2f));
            else a.ring(x,y,z,z*.25f,ink);
            a.dot(x-z*.2f,y-z*.25f,z*.42f,alpha(PAPER,light));
        }else{
            if(id==42)a.line(x-2*z,y+z,x,y,z*.38f,ink);
            if(id==41)a.dot(x,y,z*1.3f,alpha(c,light*.26f));
            a.star(x,y,z,ink);
        }
    }
}

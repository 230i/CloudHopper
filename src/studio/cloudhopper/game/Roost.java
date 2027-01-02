package studio.cloudhopper.game;

import static studio.cloudhopper.game.Art.*;

/** A woven cradle on a cloud. All twenty upgrades accumulate. The coordinate
 * frame is 200 by 148, centred at the supplied point, including the flags. */
final class Roost {
    private static final int TWIG=0xff793e2a, STEM=0xff286550, SUN=0xffffe992;
    private Roost(){}

    static void draw(Art a,float x,float y,float size,int rank,float t){
        draw(a,x,y,size,rank,t,-1,null);
    }
    static void draw(Art a,float x,float y,float size,int rank,float t,int pet,Departure pose){
        if(!(size>0))return;
        boolean fine=size>=112 && a.rich;
        float breeze=sn(2.7*t);
        a.c.save();
        a.c.translate(x,y);a.c.scale(size/200,size/200);
        // Raise the early silhouettes so the empty space above the
        // branches doesn't shift the optical centre away from the menu title.
        if(pet==-1)a.c.translate(0,rank==0?-17:rank<=2?-11:rank<7?-6:0);
        if(rank>=15)halo(a,rank,t,pet==-1);
        cloud(a,fine);
        if(rank>=13)for(int side=-1;side<=1;side+=2){
            a.c.save();a.c.scale(side,1);
            plume(a,77,23,1,0xff39bdb1,0xffbcf7dc);
            if(rank>=14)plume(a,77,33,.81f,0xffed7864,0xffffd890);
            if(rank>=20)plume(a,72,43,.68f,0xffeda634,0xffffed9b);
            a.c.restore();
        }
        if(rank>=7)flag(a,-1,breeze);
        if(rank>=8)flag(a,1,-breeze);
        if(rank>=1)sprig(a,-1,rank>=3,fine,breeze);
        if(rank>=2)sprig(a,1,rank>=4,fine,-breeze);
        // The darker hollow sits behind the rolled willow rim.
        a.oval(0,26,56,14,0x426d4d3d);
        a.oval(0,-4,68,19,TWIG);
        a.oval(-1,-5,65,15,0xfff4b757);
        a.oval(0,-2,58,13,0xffa05832);
        a.oval(0,0,49,11,0xff763829);
        if(rank>=2){
            a.move(-51,-1);a.q(-45,-15,-30,-11);a.q(-16,-24,-1,-15);
            a.q(13,-24,24,-13);a.q(42,-16,52,0);a.q(0,29,-51,-1);
            a.sticker(0xffb3ca57,STEM,2);
            a.move(-42,-6);a.q(-33,-11,-26,-5);a.q(-19,-16,-9,-13);a.q(-25,-5,-22,0);a.wash(0xffeff294);
        }
        if(rank>=9&&pet==-1)gem(a,rank>=10,breeze);
        // Keep one opaque pet. Fade only the short overlap with the foreground rim.
        if(pose!=null&&pose.exit==0)occupant(a,pet,pose,t);
        front(a,rank,fine,breeze);
        if(pose!=null&&pose.exit>0){
            occupant(a,pet,pose,t);
            if(pose.exit<1){
                a.c.saveLayerAlpha(-62,-32,84,56,(int)(255*(1-pose.exit)));
                front(a,rank,fine,breeze);
                a.c.restore();
            }
        }
        if(rank>=9 && pet==-1){
            a.star(-26,-32,6+breeze,0xffe99125);
            a.star(26,-27,6-breeze,0xffe99125);
        }
        a.c.restore();
    }

    private static void front(Art a,int rank,boolean fine,float breeze){
        basket(a,fine);
        if(rank>=11)for(int side=-1;side<=1;side+=2){
            a.c.save();a.c.scale(side,1);
            a.move(8,24);a.q(45,51,69,6);a.edge(TWIG,6);a.edge(0xffffcd57,3.6f);
            if(rank>=12)for(int j=0;j<4;j++){
                float u=24+10*j,v=34-1.41f*j*j;
                a.dot(u,v,4.8f,TWIG);a.dot(u,v,3.3f,0xfffff8d5);
            }
            if(rank>=16){
                a.line(44,30,44,44,2.3f,TWIG);
                a.move(44,34);a.l(51,43);a.l(44,53+breeze);a.l(37,43);
                a.sticker(0xff129eae,TWIG,2.3f);a.line(41,42,44,38,2,0xffc4fff9);
            }
            if(rank>=17)bloom(a,79,3,.69f,0xffef7c77,fine);
            a.c.restore();
        }
        if(rank>=5)ribbon(a,rank>=6,fine);
        if(rank>=3)bloom(a,-59,-9,1.03f,0xffef6742,fine);
        if(rank>=4){
            bloom(a,55,-4,.96f,0xffffedba,fine);
            bloom(a,69,-15,.70f,0xfff48d51,fine);
        }
    }
    private static void occupant(Art a,int pet,Departure pose,float t){
        if(pose!=null){
            a.sleeping=pose.sleep>.45f;
            float z=Departure.SCALE;
            a.critter((pose.x+Departure.LEFT)/z,(pose.y+Departure.UP-pose.recoil)/z,
                    pose.size/z,pet,pose.angle,pose.wing,0,false);
            a.sleeping=false;
            if(pose.sleep>0)for(int j=0;j<2;j++){
                float v=(t*.62f+j*.5f)%1;
                a.text("z",41+v*18,-50-32*v,17+6*v,alpha(INK,sn(v*Math.PI)*.82f*pose.sleep),a.hand);
            }
        }
    }
    private static void plume(Art a,float x,float y,float size,int dye,int light){
        a.c.save();a.c.translate(x,y);a.c.scale(size,size);
        a.move(-14,1);a.q(5,-5,24,-21);a.q(23,10,-14,9);
        a.sticker(dye,TWIG,2.5f);
        a.move(-8,4);a.q(5,3,18,-10);a.edge(light,2.7f);
        a.c.restore();
    }

    private static void halo(Art a,int rank,float t,boolean icon){
        // Keep the ribbon and rays behind both the animal and the woven rim.
        if(rank>=18){
            a.move(-64,-1);a.b(-63,-99,63,-99,64,-1);
            a.edge(TWIG,14);a.edge(0xffff9372,10);a.edge(SUN,6);
            a.move(-59,-2);a.b(-58,-91,58,-91,59,-2);a.edge(0xff4ac7bc,4);
        }
        for(int s=-1;s<=1;s+=2){
            a.c.save();a.c.scale(s,1);
            a.move(54,3);a.q(84,-42,28,-63);a.edge(TWIG,4);a.edge(GOLD,2);
            for(int j=0;j<4;j++){
                a.c.save();a.c.translate(60-j*j*2.9f,-17-j*13);
                a.c.rotate(-17*j);
                a.move(0,1);a.q(0,-12,14,-16);a.q(15,-2,0,1);
                a.sticker(0xffe7b039,TWIG,1.8f);a.c.restore();
            }
            if(rank>=19)for(int j=0;j<3;j++){
                float y=(j==0?-28:j==1?-65:-58);
                a.star(j==0?91:j==1?40:21,y,5.2f+1.6f*sn(t*2.45+j*2+s),SUN);
            }
            a.c.restore();
        }
        if(rank>=20){
            a.c.save();a.c.translate(0,icon?-34:-36);
            a.c.rotate(4*sn(.9*t));
            for(int i=0;i<16;i++){
                if(i<=4||i>=12){
                    a.move(-8,-27);a.l(0,i%2==0?-49:-41);a.l(8,-27);
                    a.sticker(i%2==0?0xfff1a63b:SUN,TWIG,1.9f);
                }
                a.c.rotate(22.5f);
            }
            a.dot(0,0,32,TWIG);a.dot(0,0,30,0xffffbf39);a.dot(0,0,25,SUN);
            a.c.restore();
        }
    }

    private static void cloud(Art a,boolean fine){
        a.move(-77,46);
        a.b(-101,46,-97,17,-77,18);a.q(-66,-2,-42,10);
        a.q(-8,-8,35,10);a.q(62,-6,73,14);
        a.b(96,10,102,41,78,43);a.q(71,57,49,53);
        a.q(26,70,9,59);a.q(-12,73,-31,57);
        a.q(-47,65,-56,51);a.q(-72,55,-77,46);
        a.sticker(0xff95ccce,0xff44848a,2.7f);
        a.move(-76,42);a.b(-98,38,-92,16,-72,22);
        a.q(-59,5,-39,16);a.q(1,4,34,14);a.q(58,-3,72,18);
        a.b(92,12,99,40,75,38);a.q(64,51,45,46);
        a.q(30,60,11,53);a.q(-7,64,-29,50);
        a.q(-46,59,-55,45);a.q(-73,49,-76,42);
        a.wash(0xfff5ffff);
        if(fine){
            a.move(-85,31);a.q(-83,24,-71,25);a.q(-81,26,-85,31);
            a.wash(0xffade6e4);
            a.move(68,37);a.q(63,44,50,41);a.q(61,41,68,37);a.wash(0xffaedddb);
            a.oval(-64,35,6,2,0xffffe3d0);a.oval(66,30,5,2,0xffffe3d0);
        }
    }

    private static void basket(Art a,boolean fine){
        // Bent ends of two branches project past the edge of the cup.
        a.move(-38,19);a.q(-63,13,-78,-3);a.edge(TWIG,4.5f);
        a.move(-38,18);a.q(-61,12,-78,-3);a.edge(0xffe8973b,1.8f);
        a.move(39,19);a.q(63,17,77,0);a.edge(TWIG,5.5f);
        a.move(42,18);a.q(63,16,77,0);a.edge(0xffefaf43,2);
        a.move(-68,-4);a.q(-62,28,-20,34);a.b(13,40,59,32,68,-4);
        a.q(0,21,-68,-4);a.sticker(0xffb15b30,TWIG,3);
        a.move(-60,1);a.q(-4,20,55,2);a.q(38,32,-9,28);a.q(-48,24,-60,1);
        a.wash(0xffdf893b);
        // Crossed strands turn gradually with the bowl instead of following
        // straight parallel bands on the screen.
        a.move(-63,7);a.q(-17,34,54,15);a.edge(TWIG,5);
        a.move(-61,6);a.q(-16,30,54,14);a.edge(0xffffbd5d,4);
        a.move(-49,21);a.q(9,35,64,5);a.edge(0xff904222,6);
        a.move(-50,19);a.q(9,32,65,3);a.edge(0xffffb650,4);
        a.move(-69,-5);a.q(-4,21,69,-6);a.edge(TWIG,10);a.edge(0xffefa541,6);
        if(fine){
            a.move(-68,-7);a.q(-35,5,3,5);a.edge(0xffffe892,2.5f);
            a.move(-49,-10);a.q(-31,-17,-11,-16);a.edge(0xffffdb83,2);
            a.move(-34,27);a.q(-7,37,19,30);a.edge(0xffe89147,2.5f);
            a.move(-49,13);a.q(-48,17,-47,18);a.edge(TWIG,1.7f);
            a.move(-25,17);a.q(-24,22,-21,25);a.edge(0xff9f512c,2);
            a.move(38,18);a.q(36,19,35,22);a.edge(0xff9f512c,2);
            a.move(19,23);a.q(16,27,12,28);a.edge(0xff9f512c,2);
            a.move(-48,7);a.q(-34,14,-13,14);a.edge(0xfffdc45b,1.3f);
            for(int j=-1;j<=1;j+=2){
                a.move(6*j,4);a.q(15*j,5,18*j,1);a.edge(0xffbe6a2e,1.3f);
                a.move(26*j,2);a.q(37*j,2,41*j,-3);a.edge(0xffbb652a,1.4f);
                a.move(49*j,-1);a.q(55*j,-1,59*j,-8);a.edge(0xff944b25,1.5f);
            }
        }
        for(int i=-2;i<=2;i++){
            int x=i*22,y=7-5*i*i/3;
            a.line(x-3,y+4,x+2,y-5,4.7f,TWIG);
            a.line(x-3,y+3,x+1,y-5,2.4f,SUN);
        }
    }

    private static void sprig(Art a,int side,boolean grown,boolean fine,float breeze){
        a.c.save();a.c.scale(side,1);a.c.translate(54,-4);
        a.c.rotate((side==1?7:-3)+breeze*2.6f);
        a.move(-7,14);a.q(17,-11,19,-27);a.edge(STEM,5);
        a.move(11,-15);a.q(8,-37,34,-41);a.q(32,-19,11,-15);
        a.sticker(0xff79b954,STEM,2.5f);
        a.move(6,-7);a.q(18,-25,40,-12);a.q(23,2,6,-7);
        a.sticker(0xffb7d450,STEM,2.5f);
        a.move(8,-7);a.q(-8,-9,-4,-31);a.q(13,-23,8,-7);
        a.sticker(0xff53ac75,STEM,2.5f);
        if(fine){
            a.move(12,-17);a.q(11,-35,31,-39);a.q(21,-32,12,-17);a.wash(0xffbbd967);
            a.line(12,-15,25,-31,2,0xffd7e379);
            a.line(11,-9,29,-12,2,0xfff3f0a1);
            a.line(6,-13,0,-23,2,0xffb7de78);
        }
        if(grown){
            a.move(-12,4);a.q(-23,-33,-13,-41);a.edge(STEM,3.5f);
            a.move(-17,-20);a.q(-31,-20,-34,-34);a.q(-20,-35,-17,-20);
            a.sticker(0xff79b954,STEM,2);
            bloom(a,-13,-39,side==1?.81f:.95f,side==1?0xffffdb63:0xffffecbf,fine);
        }
        a.c.restore();
    }

    private static void bloom(Art a,float x,float y,float scale,int col,boolean fine){
        a.c.save();a.c.translate(x,y);a.c.scale(scale,scale);
        a.move(0,-8);a.b(6,-20,15,-12,9,-4);
        a.b(21,-4,18,10,8,7);a.b(12,18,-1,21,-3,10);
        a.b(-10,20,-20,8,-10,3);a.b(-21,-2,-11,-14,0,-8);
        a.sticker(col,0xffa15130,2.2f);
        a.dot(0,1,6,TWIG);a.dot(0,1,4.3f,0xffffac29);
        if(fine)a.dot(-1,-1,1.8f,0xffffed8b);
        a.c.restore();
    }

    private static void ribbon(Art a,boolean badge,boolean fine){
        a.move(-61,14);a.q(2,40,61,14);a.q(56,22,47,25);
        a.q(0,44,-47,25);a.q(-56,22,-61,14);a.sticker(0xffcc3e30,TWIG,2);
        for(int side=-1;side<=1;side+=2){
            a.c.save();a.c.scale(side,1);
            a.move(2,24);a.q(17,32,27,49);a.l(16,46);a.l(12,55);
            a.q(8,35,0,31);a.sticker(0xffee5940,TWIG,2.2f);
            a.move(1,24);a.b(30,-9,36,33,23,34);a.q(10,34,1,28);
            a.sticker(0xffff7049,TWIG,2.4f);
            a.move(6,26);a.q(28,10,21,26);a.q(10,25,6,26);a.wash(0xffbf372a);
            a.c.restore();
        }
        a.dot(0,25,8,TWIG);a.dot(0,25,6,0xffff8851);
        if(badge){
            a.dot(0,25,15,TWIG);a.dot(0,25,12.8f,GOLD);
            a.dot(0,25,10,TEAL);a.star(0,25,9,0xffffdf6f);
            if(fine)a.dot(-9,17,1.7f,PAPER);
        }
    }

    private static void flag(Art a,int side,float breeze){
        a.c.save();a.c.scale(side,1);
        a.line(50,-1,57,-63,5,TWIG);a.line(50,-3,57,-63,2.3f,0xffe9a950);
        a.move(56,-59);a.q(74,-68,96,-55+breeze*3);
        a.l(82,-51+breeze*2);a.l(86,-43+breeze*3);a.q(63,-50,54,-39);
        a.sticker(side<0?0xffef5d3d:0xff36b7ac,side<0?TWIG:TEAL,2.6f);
        a.star(67,-52,7,SUN);
        a.dot(57,-63,5,TWIG);a.dot(57,-63,3.4f,GOLD);
        a.c.restore();
    }

    private static void gem(Art a,boolean crown,float breeze){
        float top=-26+breeze*1.45f;
        a.c.save();a.c.translate(0,top);
        if(crown){
            a.move(-16,-18);a.l(-21,-34);a.l(-9,-27);a.l(0,-41);
            a.l(9,-27);a.l(21,-34);a.l(16,-18);a.q(0,-13,-16,-18);
            a.sticker(GOLD,TWIG,2.8f);
            a.move(-16,-18);a.q(0,-13,16,-18);a.edge(TWIG,3);
            a.line(-11,-21,11,-21,3,SUN);
            a.dot(0,-29,4,RED);
        }
        a.move(0,-15);a.q(1,-16,7,-5);a.q(30,-3,11,7);
        a.q(17,29,0,16);a.q(-20,26,-12,7);a.q(-30,-5,-7,-5);a.q(-3,-15,0,-15);
        a.sticker(0xffffbf34,TWIG,2.6f);
        a.move(-14,-2);a.l(-5,-2);a.l(0,-12);a.q(-2,0,-14,-2);a.wash(0xfffff6a8);
        a.dot(-5,5,1.9f,TWIG);a.dot(5,5,1.9f,TWIG);
        a.move(-2,8);a.q(0,11,2,8);a.edge(TWIG,1.3f);
        a.c.restore();
    }
}

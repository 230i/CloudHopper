package studio.cloudhopper.game;

/** Each species owns a contiguous bank. No cross-species fallback. */
final class Calls {
    static final int START=5, PER_PET=5;
    static final int LIFT=0,HIGH=1,CLOUD=2,STREAK=3,IMPACT=4;
    static final String[] FILES={
        "wood","drop","glass","gold","shore",
        "finch1","finch2","finch3","finch4","finch5",
        "gentoo1","gentoo2","gentoo3","gentoo4","gentoo5",
        "cat1","cat2","cat3","cat4","cat5",
        "glider1","glider2","glider3","glider4","glider5",
        // Alternate
        "finchalt1", "finchalt2", "finchalt3", "finchalt4", "finchalt5", "finchwake", "finchrest", "gentooalt1", "gentooalt2", "gentooalt3", "gentooalt4", "gentooalt5", "gentoowake", "gentoorest", "catalt1", "catalt2", "catalt3", "catalt4", "catalt5", "catwake", "catrest", "glideralt1", "glideralt2", "glideralt3", "glideralt4", "glideralt5", "gliderwake", "gliderrest"
    };
    static final int[][] LEVELS={
        {9,15,27,60,28,61,98,95,18,9,2,0,0}, // finch1
        {4,17,39,37,12,10,22,34,51,35,98,65,23,14,9,14,21,8,1,0,0}, // finch2
        {11,34,65,37,50,0,0,0,8,22,44,62,53,89,98,39,23,20,30,39,2,0,0}, // finch3
        {6,30,33,24,37,54,18,13,10,10,14,41,48,14,12,10,20,30,36,23,63,98,60,8,1,0,0}, // finch4
        {28,49,98,89,52,55,46,36,16,0,0}, // finch5
        {2,69,88,98,77,53,46,5,0,0,0}, // gentoo1
        {20,66,18,10,54,98,51,10,3,2,2,3,64,61,75,94,55,28,1,0,0}, // gentoo2
        {42,68,75,51,23,1,0,0,0,42,69,92,98,88,24,53,2,0,0}, // gentoo3
        {2,42,8,23,30,3,34,3,9,17,2,2,40,72,89,95,98,84,68,11,19,3,0,0,0}, // gentoo4
        {3,45,70,37,98,48,51,56,7,0,0}, // gentoo5
        {15,52,80,90,91,87,91,90,98,91,75,29,2,0}, // cat1
        {2,22,41,94,83,98,78,82,83,78,89,90,90,89,91,84,86,80,78,86,63,61,31,7,0,0,0}, // cat2
        {16,52,80,83,82,69,28,0,0,0,12,41,60,80,85,89,94,94,88,98,98,94,95,92,87,70,62,27,9,2,0,0,0}, // cat3
        {3,6,39,71,67,83,98,87,80,92,84,81,74,72,72,65,77,90,82,74,71,64,52,71,74,78,50,32,31,24,17,6,0,0,0}, // cat4
        {17,38,38,60,56,87,66,98,74,61,13,0,0}, // cat5
        {5,70,76,15,98,66,68,70,37,71,7,0}, // glider1
        {2,34,42,62,9,72,59,54,65,82,98,48,55,71,52,46,33,41,40,37,22,16,13,7,1,0,0}, // glider2
        {44,65,10,87,49,14,0,0,0,12,6,34,79,86,78,70,82,67,98,25,82,65,42,11,0,0}, // glider3
        {13,98,56,65,53,9,69,52,62,51,10,62,45,51,49,56,29,22,34,39,32,24,15,27,27,10,2,0,0,0}, // glider4
        {31,61,50,50,75,90,98,45,17,0,0}, // glider5
        // Alternate
        {29,25,10,15,35,51,49,98,38,5,0,0}, // finchalt1
        {22,29,49,82,79,25,20,17,19,33,98,47,22,18,25,46,53,24,23,12,1,0}, // finchalt2
        {11,43,64,55,94,98,37,24,21,33,47,4,0,0}, // finchalt3
        {19,45,14,11,33,49,52,98,97,32,17,11,20,16,4,0,0,0}, // finchalt4
        {98,74,57,53,48,35,15,2,0,0}, // finchalt5
        {9,11,32,52,23,56,68,98,14,6,2,0,0}, // finchwake
        {37,98,59,47,43,38,27,11,1,0,0}, // finchrest
        {35,20,11,59,98,45,6,3,2,1,0,0}, // gentooalt1
        {9,28,6,39,5,23,27,3,19,4,2,22,62,87,97,98,75,45,11,1,0,0}, // gentooalt2
        {22,62,86,98,94,42,55,8,0,0,0}, // gentooalt3
        {20,17,10,33,98,53,11,3,2,2,18,65,62,81,78,34,10,0,0,0}, // gentooalt4
        {3,82,42,98,58,30,38,2,0,0}, // gentooalt5
        {3,70,86,98,91,31,68,6,3,0,0,0}, // gentoowake
        {2,91,62,86,98,43,89,28,19,51,4,2,0,0}, // gentoorest
        {24,84,82,98,78,84,83,81,45,4,0}, // catalt1
        {11,51,75,68,98,86,78,91,78,76,71,71,62,70,76,52,25,6,0,0}, // catalt2
        {1,15,49,66,83,85,90,97,90,92,98,83,52,15,0,0}, // catalt3
        {7,59,98,82,82,76,78,76,80,86,85,85,89,81,80,78,63,51,23,7,0,0}, // catalt4
        {33,45,64,67,98,52,20,0,0}, // catalt5
        {13,30,63,97,98,94,78,52,18,1,0}, // catwake
        {9,43,34,60,54,88,63,98,57,54,20,5,0,0}, // catrest
        {35,47,9,77,45,62,61,98,36,16,1,0}, // glideralt1
        {22,53,98,30,24,94,70,88,26,62,61,64,64,75,48,28,27,27,14,3,0,0}, // glideralt2
        {2,8,78,74,91,49,92,64,98,40,73,70,42,23,1,0,0}, // glideralt3
        {9,55,17,69,68,59,68,98,93,53,63,69,57,47,37,47,40,32,17,9,5,1,0,0}, // glideralt4
        {33,54,78,98,79,56,26,7,0,0}, // glideralt5
        {41,73,63,9,98,67,56,78,14,40,12,1,0}, // gliderwake
        {26,47,58,77,98,71,63,53,61,51,29,6,1,0}, // gliderrest
    };
    static int index(int pet,int take){
        if(pet<0||pet>=4||take<0||take>=PER_PET)throw new IllegalArgumentException();
        return START+PER_PET*pet+take;
    }
    static final int WAKE=5, REST=6;
    static int alternate(int pet,int kind){return START+4*PER_PET+7*pet+kind;}
    static int choose(Flight f,int pet,int k,int count){
        boolean shortAnswer=k==CLOUD&&-f.vy<(pet==2?338:pet==3?290:256);
        boolean lightTap=k==IMPACT&&f.impactLoss<(pet==2?1030:775);
        boolean alternate;
        if(k==CLOUD)alternate=shortAnswer||f.crossing||f.time-f.lastChirp<1.2;
        else if(k==IMPACT)alternate=lightTap||f.incomingChain==0;
        else if(k==HIGH)alternate=f.launchUp<755||f.time-f.lastAnswer<3;
        else if(k==STREAK)alternate=f.rush<=0&&f.launchUp<720&&count%3!=2;
        else alternate=!f.cleanRelease||count%3==1;
        if(f.jumps==0&&k==LIFT)alternate=false;
        return alternate?alternate(pet,k):index(pet,k);
    }
    // Prefer the variant suited to the motion. Rotate equivalent phrases
    // when the previous accepted event would otherwise repeat verbatim.
    static int phrase(Flight f,int pet,int k,int count,int last){
        int target=choose(f,pet,k,count);
        if(last!=target)return target;
        if(k==CLOUD&&-f.vy<162||k==IMPACT&&f.impactLoss<580)return target;
        return target==index(pet,k)?alternate(pet,k):index(pet,k);
    }
    static int preview(int pet,int k,int number){
        return (number&1)==0?index(pet,k):alternate(pet,k);
    }
    static boolean interrupted(Flight f,int k,boolean press){
        if(k==IMPACT)return false;
        if(f.onGround&&!f.classic()&&k==STREAK)return false;
        return press||f.onGround||(k==CLOUD&&f.vy>68)||(k==HIGH&&f.vy>80);
    }
    static int launch(Flight f){return f.launchUp>=685?HIGH:LIFT;}
    // Use the actual arc for phrasing. Small playback changes preserve the
    // natural formants and leave the species-specific recordings recognizable.
    static float rate(Flight f,int kind){
        float rise=(float)Flight.bound((f.launchUp-580)/270,0,1);
        switch(kind){
            case LIFT:return (f.cleanRelease?1.055f:.985f)+.052f*rise;
            case HIGH:return 1.062f-.124f*rise;
            case CLOUD:return 1.062f-.096f*(float)Flight.bound((-f.vy-48)/240,0,1);
            case STREAK:return f.rush>0?1.045f:f.entries<=1?1.02f:.98f;
            default:return 1.028f-.119f*(float)Flight.bound((f.impactLoss-310)/890,0,1);
        }
    }
    static float gain(Flight f,int kind){
        switch(kind){
            case LIFT:return f.cleanRelease?.44f:.35f;
            case HIGH:return .38f+.075f*(float)Flight.bound((f.launchUp-685)/160,0,1);
            case CLOUD:return f.crossing?.29f:f.time-f.lastChirp<1.5?.32f:.39f;
            case STREAK:return f.entries<=1?.43f:.37f;
            default:return .28f+.095f*(float)Flight.bound((f.impactLoss-310)/890,0,1);
        }
    }
    static double duration(int clip){return (LEVELS[clip-START].length-1)*.02;}
    static float envelope(int sound,double seconds){
        if(sound<START||sound>=FILES.length||seconds<0)return 0;
        int[] a=LEVELS[sound-START];
        double x=seconds*50;
        int i=(int)x;
        if(i>=a.length-1)return 0;
        return (float)Flight.bound((a[i]+(x-i)*(a[i+1]-a[i])-6)/86,0,1);
    }
}

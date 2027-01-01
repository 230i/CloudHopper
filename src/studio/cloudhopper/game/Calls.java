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
        "glider1","glider2","glider3","glider4","glider5"
    };
    static final int[][] LEVELS={
        {12,17,25,52,29,55,58,93,25,19,16,17,31,94,99,49,28,11,5,0,0}, // finch1
        {9,30,50,33,16,19,40,58,45,99,68,28,20,15,27,25,12,4,0,0}, // finch2
        {20,31,68,62,69,99,97,45,32,29,42,75,22,1,0}, // finch3
        {12,40,37,34,47,56,22,18,15,17,24,58,40,19,17,18,33,42,36,47,73,99,44,11,2,0}, // finch4
        {33,52,99,68,54,50,48,41,24,2,0}, // finch5
        {4,74,90,99,89,45,70,10,10,1,0}, // gentoo1
        {39,76,27,24,92,98,46,10,6,5,5,54,77,78,99,96,63,35,4,0,0}, // gentoo2
        {4,64,83,98,99,80,49,50,3,0,0}, // gentoo3
        {6,50,13,40,30,15,41,6,25,14,4,5,61,84,94,99,96,84,60,8,31,3,0,0}, // gentoo4
        {10,68,80,73,99,48,83,30,70,40,24,45,2,0,0}, // gentoo5
        {4,30,59,80,93,86,87,87,87,87,94,88,93,91,98,99,93,86,80,77,69,59,39,14,2,0,0}, // cat1
        {5,29,48,93,84,99,78,86,82,86,89,94,93,92,93,88,86,85,80,86,73,71,47,27,9,1,0,0}, // cat2
        {4,16,20,61,73,84,86,92,93,97,92,97,98,99,94,94,90,79,67,55,19,13,4,0,0}, // cat3
        {7,27,48,67,61,84,84,87,99,88,88,80,76,68,74,94,85,79,74,69,59,81,84,71,42,39,33,26,14,3,0,0}, // cat4
        {6,41,43,43,61,62,82,72,87,82,78,81,82,86,87,99,86,98,76,73,64,47,33,14,2,0,0}, // cat5
        {9,69,75,28,85,74,58,81,27,99,66,63,75,82,56,49,45,45,27,9,0,0}, // glider1
        {5,42,53,55,12,80,51,69,58,99,64,54,65,61,54,45,41,47,42,38,26,21,21,14,3,0,0}, // glider2
        {19,13,33,87,85,93,61,96,73,99,61,77,80,63,59,10,1,0}, // glider3
        {24,99,60,78,43,16,77,60,75,34,49,60,56,59,65,46,32,32,45,46,38,27,26,37,31,12,5,1,0}, // glider4
        {42,67,56,62,82,99,74,67,68,84,91,75,69,59,55,29,5,0}, // glider5
    };
    static int index(int pet,int take){
        if(pet<0||pet>=4||take<0||take>=PER_PET)throw new IllegalArgumentException();
        return START+PER_PET*pet+take;
    }
    static int launch(Flight f){return f.launchUp>=685?HIGH:LIFT;}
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

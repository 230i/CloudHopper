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
        "finchalt1", "finchalt2", "finchalt3", "finchalt4", "finchalt5", "finchwake", "finchrest", "gentooalt1", "gentooalt2", "gentooalt3", "gentooalt4", "gentooalt5", "gentoowake", "gentoorest", "catalt1", "catalt2", "catalt3", "catalt4", "catalt5", "catwake", "catrest", "glideralt1", "glideralt2", "glideralt3", "glideralt4", "glideralt5", "gliderwake", "gliderrest",
        "finchsoar", "gentoosoar", "catsoar", "glidersoar",
        "bunny1",
        "bunny2",
        "bunny3",
        "bunny4",
        "bunny5",
        "bunnyalt1",
        "bunnyalt2",
        "bunnyalt3",
        "bunnyalt4",
        "bunnyalt5",
        "bunnywake",
        "bunnyrest",
        "bunnysoar",
        "corgi1",
        "corgi2",
        "corgi3",
        "corgi4",
        "corgi5",
        "corgialt1",
        "corgialt2",
        "corgialt3",
        "corgialt4",
        "corgialt5",
        "corgiwake",
        "corgirest",
        "corgisoar",
        "fox1",
        "fox2",
        "fox3",
        "fox4",
        "fox5",
        "foxalt1",
        "foxalt2",
        "foxalt3",
        "foxalt4",
        "foxalt5",
        "foxwake",
        "foxrest",
        "foxsoar",
        "otter1",
        "otter2",
        "otter3",
        "otter4",
        "otter5",
        "otteralt1",
        "otteralt2",
        "otteralt3",
        "otteralt4",
        "otteralt5",
        "otterwake",
        "otterrest",
        "ottersoar",
        "panda1",
        "panda2",
        "panda3",
        "panda4",
        "panda5",
        "pandaalt1",
        "pandaalt2",
        "pandaalt3",
        "pandaalt4",
        "pandaalt5",
        "pandawake",
        "pandarest",
        "pandasoar",
        "owl1",
        "owl2",
        "owl3",
        "owl4",
        "owl5",
        "owlalt1",
        "owlalt2",
        "owlalt3",
        "owlalt4",
        "owlalt5",
        "owlwake",
        "owlrest",
        "owlsoar",
        "dragon1",
        "dragon2",
        "dragon3",
        "dragon4",
        "dragon5",
        "dragonalt1",
        "dragonalt2",
        "dragonalt3",
        "dragonalt4",
        "dragonalt5",
        "dragonwake",
        "dragonrest",
        "dragonsoar",
        "unicorn1",
        "unicorn2",
        "unicorn3",
        "unicorn4",
        "unicorn5",
        "unicornalt1",
        "unicornalt2",
        "unicornalt3",
        "unicornalt4",
        "unicornalt5",
        "unicornwake",
        "unicornrest",
        "unicornsoar"
    };
    static final int[][] LEVELS={
        {9,15,29,64,28,61,98,92,18,9,2,0,0}, // finch1
        {4,17,41,39,12,10,22,34,49,32,98,67,24,14,9,13,20,7,1,0,0}, // finch2
        {11,36,68,34,49,3,0,0,8,23,43,62,51,87,98,40,24,21,31,40,3,0,0}, // finch3
        {6,29,33,23,35,52,17,13,10,10,14,38,47,14,12,10,19,29,35,24,64,98,60,8,1,0,0}, // finch4
        {28,49,98,90,54,56,47,37,16,1,0}, // finch5
        {2,69,90,98,74,53,45,5,0,0,0}, // gentoo1
        {20,66,18,10,54,98,49,9,3,2,2,3,64,63,74,97,53,26,2,0,0}, // gentoo2
        {42,68,76,55,24,2,0,0,0,42,70,93,98,85,25,53,3,0,0}, // gentoo3
        {2,43,9,24,31,4,35,4,9,17,2,2,42,74,93,96,98,84,73,12,19,4,0,0,0}, // gentoo4
        {3,45,70,37,98,48,51,56,7,0,0}, // gentoo5
        {15,52,80,91,91,87,90,90,98,91,76,28,3,0}, // cat1
        {2,22,41,94,82,98,77,82,83,78,89,90,89,89,90,83,86,80,78,85,62,60,30,6,0,0,0}, // cat2
        {16,54,82,84,84,70,29,2,0,0,12,41,62,83,86,89,94,97,92,98,96,93,95,95,88,70,62,27,10,2,0,0,0}, // cat3
        {3,6,39,70,66,82,98,85,78,91,85,81,73,70,73,66,75,87,81,72,69,64,52,70,73,75,47,32,30,24,17,5,0,0,0}, // cat4
        {16,38,38,60,55,86,67,98,73,60,13,1,0}, // cat5
        {5,70,76,15,98,66,69,70,38,70,7,0}, // glider1
        {2,34,43,63,10,72,59,55,65,83,98,48,54,71,52,46,32,41,40,38,23,16,13,6,0,0,0}, // glider2
        {43,64,10,86,49,15,1,0,0,12,6,34,78,85,77,69,81,67,98,24,81,65,42,11,1,0}, // glider3
        {13,98,56,64,53,11,69,51,62,51,10,62,44,51,49,55,29,22,34,39,32,25,15,27,26,10,2,0,0,0}, // glider4
        {31,60,50,49,75,92,98,45,18,1,0}, // glider5
        {30,26,10,15,35,48,45,98,39,6,0,0}, // finchalt1
        {23,29,48,82,79,26,21,17,20,33,98,49,23,19,25,44,53,25,24,12,1,0}, // finchalt2
        {11,40,63,53,91,98,35,26,22,35,50,5,0,0}, // finchalt3
        {19,46,14,11,32,48,48,93,98,33,18,11,19,15,3,0,0,0}, // finchalt4
        {98,73,58,55,49,37,15,2,0,0}, // finchalt5
        {9,12,34,55,23,57,69,98,15,6,2,0,0}, // finchwake
        {36,98,59,48,44,39,27,11,2,0,0}, // finchrest
        {35,20,11,59,98,43,6,3,2,1,0,0}, // gentooalt1
        {9,28,6,39,6,23,27,3,19,4,2,23,63,88,95,98,75,44,12,1,0,0}, // gentooalt2
        {22,64,90,98,94,44,56,9,1,0,0}, // gentooalt3
        {20,17,10,33,98,52,12,3,2,2,18,66,59,83,80,34,9,1,0,0}, // gentooalt4
        {3,82,42,98,58,30,38,2,0,0}, // gentooalt5
        {3,70,84,98,96,32,69,7,2,0,0,0}, // gentoowake
        {2,91,62,87,98,42,89,28,20,51,5,2,0,0}, // gentoorest
        {24,84,83,98,79,84,84,84,44,4,0}, // catalt1
        {11,51,75,68,98,84,80,89,78,75,72,71,60,69,76,51,24,6,0,0}, // catalt2
        {1,15,49,65,82,85,91,97,91,92,98,83,52,14,1,0}, // catalt3
        {7,58,98,83,81,75,78,76,79,84,85,85,87,81,81,78,62,50,22,7,0,0}, // catalt4
        {33,45,64,67,98,53,22,1,0}, // catalt5
        {13,30,63,98,98,95,77,53,17,2,0}, // catwake
        {9,43,33,59,54,87,64,98,56,53,20,5,0,0}, // catrest
        {35,47,9,77,45,62,61,98,36,17,2,0}, // glideralt1
        {21,53,98,30,24,94,72,89,25,61,61,64,63,74,48,29,27,27,14,3,0,0}, // glideralt2
        {2,8,77,74,89,49,92,65,98,39,73,70,44,22,1,0,0}, // glideralt3
        {9,56,17,70,69,59,70,98,94,54,64,69,57,48,37,47,41,32,17,9,4,1,0,0}, // glideralt4
        {34,55,78,98,82,58,26,8,0,0}, // glideralt5
        {41,73,63,10,98,67,59,78,15,40,12,1,0}, // gliderwake
        {25,45,55,74,98,68,61,52,62,51,28,6,1,0}, // gliderrest
        {5,18,28,23,40,43,16,12,10,17,21,2,0,0,13,39,19,26,45,44,14,12,9,11,15,45,43,14,12,10,19,28,38,16,57,82,98,18,3,0,0,0}, // finchsoar
        {11,33,45,50,50,21,28,3,0,0,0,12,40,7,37,11,11,33,3,16,11,2,2,44,74,89,94,98,85,78,32,8,19,1,0,0,0}, // gentoosoar
        {11,38,37,44,34,37,37,37,18,1,0,5,25,41,76,64,90,98,87,83,94,83,83,79,68,75,62,73,93,89,80,74,71,63,48,75,76,80,57,29,33,26,22,10,3,0,0,0}, // catsoar
        {1,4,41,39,48,25,49,34,52,19,39,38,22,11,1,0,0,5,41,61,39,9,84,48,68,56,98,83,51,56,70,54,46,33,40,42,37,27,19,14,11,3,0,0,0}, // glidersoar
        {38,96,87,89,98,82,45,3,0,0,0}, // bunny1
        {38,73,91,82,93,85,98,88,69,9,3,2,1,1,1,0,0}, // bunny2
        {1,2,36,64,69,81,87,91,98,83,63,16,3,1,1,1,1,1,1,1,1,0,0,0}, // bunny3
        {28,63,68,74,54,15,1,5,44,66,69,98,97,82,67,17,1,0}, // bunny4
        {40,98,94,91,65,29,2,0}, // bunny5
        {40,88,91,98,39,5,2,1,0,0}, // bunnyalt1
        {12,45,81,40,87,98,10,4,2,1,1,1,0,0,0}, // bunnyalt2
        {10,53,81,81,80,85,93,98,90,84,27,3,3,2,2,1,1,0,0,0}, // bunnyalt3
        {32,83,85,93,98,95,73,36,4,2,2,2,2,0,0,0}, // bunnyalt4
        {37,84,98,97,78,31,2,0}, // bunnyalt5
        {20,50,67,66,98,93,73,81,37,3,0,0}, // bunnywake
        {33,76,89,79,94,98,72,37,5,4,2,2,1,0,0,0}, // bunnyrest
        {20,41,46,42,49,44,35,5,1,0,0,0,1,2,4,53,62,68,76,81,85,87,98,76,33,4,2,1,1,1,1,1,1,1,1,1,1,0,0,0}, // bunnysoar
        {20,42,67,98,86,59,55,36,14,1,0}, // corgi1
        {30,62,57,61,70,84,98,68,41,48,77,70,56,37,17,3,0}, // corgi2
        {0,0,0,0,0,0,10,56,98,86,45,88,66,59,24,35,16,10,8,9,4,2,0,0}, // corgi3
        {16,59,86,72,47,20,2,3,25,39,59,89,83,98,88,48,9,0}, // corgi4
        {3,26,90,98,79,55,12,0}, // corgi5
        {23,60,77,98,83,64,43,17,1,0}, // corgialt1
        {0,14,66,84,92,98,87,78,80,74,50,18,5,0,0}, // corgialt2
        {11,28,35,44,52,75,96,98,81,54,32,25,13,13,6,5,2,1,0,0}, // corgialt3
        {0,13,22,41,72,98,97,82,59,22,15,11,7,3,0,0}, // corgialt4
        {22,70,98,86,58,16,2,0}, // corgialt5
        {12,28,36,52,84,80,86,98,82,36,5,0}, // corgiwake
        {13,35,55,61,72,93,98,68,68,68,62,42,34,15,1,0}, // corgirest
        {15,32,38,44,52,37,22,24,29,11,2,0,0,0,0,0,0,0,0,7,39,98,94,68,71,89,68,50,24,38,18,16,7,11,5,4,3,2,0,0}, // corgisoar
        {27,76,87,97,98,73,45,13,2,0,0}, // fox1
        {0,1,7,26,70,88,98,88,59,69,52,53,44,35,21,5,0}, // fox2
        {36,62,58,57,72,56,59,65,83,95,82,93,83,98,90,88,78,73,59,46,30,12,4,0}, // fox3
        {32,67,84,78,49,19,1,3,53,56,98,91,90,89,59,19,3,0}, // fox4
        {42,84,98,74,70,40,9,0}, // fox5
        {6,56,88,98,69,55,40,12,1,0}, // foxalt1
        {39,87,97,91,87,97,88,75,73,98,70,54,18,2,0}, // foxalt2
        {1,2,2,29,51,97,89,98,95,90,56,64,59,32,16,6,1,0,0,0}, // foxalt3
        {2,10,31,59,81,98,63,89,53,39,56,47,40,7,0,0}, // foxalt4
        {37,79,98,96,64,23,2,0}, // foxalt5
        {8,58,57,96,98,96,91,73,39,11,2,0}, // foxwake
        {3,9,34,56,79,98,60,59,51,56,37,42,26,10,1,0}, // foxrest
        {3,17,47,59,68,61,40,46,25,12,1,1,49,64,58,53,56,69,53,55,58,64,98,74,86,88,77,92,82,82,74,69,59,51,38,27,27,18,3,0}, // foxsoar
        {6,17,43,95,98,69,25,53,23,1,0}, // otter1
        {17,55,61,41,43,82,98,85,31,26,38,69,75,39,23,7,0}, // otter2
        {24,52,47,61,54,79,85,98,98,88,81,57,78,90,95,95,83,93,81,85,73,34,8,0}, // otter3
        {10,40,90,89,45,9,3,7,61,79,76,98,90,93,66,38,9,0}, // otter4
        {38,63,60,98,52,19,4,0}, // otter5
        {17,35,65,98,84,32,19,9,1,0}, // otteralt1
        {32,67,78,79,75,98,89,98,79,88,77,59,20,1,0}, // otteralt2
        {24,85,80,31,10,25,73,98,77,33,62,82,58,16,33,81,72,25,2,0}, // otteralt3
        {25,51,83,79,89,98,75,81,54,80,94,79,61,20,2,0}, // otteralt4
        {8,53,98,94,63,18,1,0}, // otteralt5
        {33,74,80,80,98,96,97,82,74,42,12,0}, // otterwake
        {33,53,33,40,70,98,94,84,35,30,10,44,36,25,1,0}, // otterrest
        {21,34,37,68,86,73,29,23,20,15,3,1,34,49,49,49,58,50,79,82,88,90,98,72,71,53,82,89,86,89,85,89,85,72,80,84,68,33,10,0}, // ottersoar
        {19,31,35,87,98,83,46,19,7,1,0}, // panda1
        {36,40,29,21,44,75,98,84,33,32,46,89,95,58,26,4,0}, // panda2
        {8,20,18,17,16,17,13,31,98,91,62,23,15,25,42,30,56,49,48,39,16,18,6,0}, // panda3
        {10,28,74,76,56,14,1,5,28,25,87,98,67,67,61,25,5,0}, // panda4
        {11,57,90,98,30,12,3,0}, // panda5
        {10,33,66,98,88,35,20,11,2,0}, // pandaalt1
        {7,14,14,16,68,98,82,33,18,17,23,26,7,0,0}, // pandaalt2
        {19,62,53,42,30,38,98,88,66,72,68,70,51,52,46,46,27,11,1,0}, // pandaalt3
        {44,98,44,30,37,93,96,83,50,30,28,29,32,18,1,0}, // pandaalt4
        {11,37,91,98,69,24,1,0}, // pandaalt5
        {21,31,25,81,98,60,69,71,48,25,5,0}, // pandawake
        {15,26,21,43,70,91,98,84,35,33,38,48,59,23,2,0}, // pandarest
        {7,11,23,39,51,45,18,16,16,14,2,0,11,17,19,17,15,15,17,12,21,80,98,83,33,19,15,26,41,30,44,54,43,41,29,19,43,19,3,0}, // pandasoar
        {10,42,72,92,98,74,71,50,23,3,0}, // owl1
        {37,50,38,44,50,89,98,94,77,83,87,89,97,62,9,4,0}, // owl2
        {15,46,75,98,81,64,49,23,10,15,21,45,77,91,98,84,77,79,73,51,41,21,6,0}, // owl3
        {23,74,83,61,36,14,7,28,54,90,98,71,51,40,29,17,4,0}, // owl4
        {23,74,98,83,59,34,9,0}, // owl5
        {11,46,75,98,79,72,56,24,2,0}, // owlalt1
        {19,57,80,80,85,98,77,51,45,44,42,14,3,0,0}, // owlalt2
        {3,7,19,24,46,77,94,98,98,76,86,83,76,63,51,45,24,6,0,0}, // owlalt3
        {2,8,30,47,90,98,62,47,32,23,49,81,57,24,1,0}, // owlalt4
        {22,74,98,75,44,23,3,0}, // owlalt5
        {34,90,80,46,22,28,85,98,61,37,10,0}, // owlwake
        {6,21,42,64,91,98,87,64,50,45,33,21,21,10,1,0}, // owlrest
        {3,13,35,67,78,84,91,77,74,73,55,40,21,7,2,2,10,18,23,22,33,46,78,97,89,98,77,79,88,80,74,77,62,27,7,4,2,1,0,0}, // owlsoar
        {23,51,62,95,12,19,98,8,0,0}, // dragon1
        {24,67,8,59,98,11,16,63,4,12,0}, // dragon2
        {2,6,66,7,74,16,73,9,78,26,90,9,98,15,89,82,38,3,0,0,0}, // dragon3
        {3,19,96,30,94,83,75,49,98,96,12,51,27,2,0}, // dragon4
        {27,48,51,98,12,5,1,0}, // dragon5
        {4,20,22,98,22,93,88,69,22,45,1,0}, // dragonalt1
        {7,78,40,98,65,10,93,14,91,10,83,78,80,98,80,59,12,1,0,0}, // dragonalt2
        {0,32,30,59,8,4,71,22,59,51,21,98,67,8,55,6,9,0,0}, // dragonalt3
        {6,63,98,75,48,21,97,19,96,90,45,3,1,0}, // dragonalt4
        {38,90,50,12,6,49,98,17,2,0}, // dragonalt5
        {0,31,27,68,8,4,73,30,29,74,9,62,98,12,14,59,4,11,0,0}, // dragonwake
        {63,60,9,81,19,5,98,48,68,87,74,64,38,8,1,0,0,0}, // dragonrest
        {1,3,14,34,63,64,17,78,20,78,20,69,9,58,72,70,21,33,73,55,57,90,59,14,88,12,82,7,98,52,86,91,74,41,4,0,0,0}, // dragonsoar
        {0,28,65,86,93,98,96,69,37,9,0,0,0}, // unicorn1
        {4,95,98,88,74,82,81,82,80,72,48,21,3,0}, // unicorn2
        {2,8,98,96,89,85,78,83,81,85,79,80,80,76,69,69,68,66,60,51,31,10,0,0,0}, // unicorn3
        {0,38,65,84,92,98,86,57,28,7,1,1,21,63,61,48,25,6,1,0}, // unicorn4
        {1,1,21,85,92,98,90,59,23,4,0,0,0}, // unicorn5
        {1,5,80,98,91,73,50,16,2,0}, // unicornalt1
        {66,98,95,97,95,93,93,90,90,86,83,86,77,63,39,12,1,0,0}, // unicornalt2
        {0,27,64,87,93,98,97,72,44,17,2,1,1,42,70,68,53,27,8,1,0,0}, // unicornalt3
        {73,98,82,83,79,86,84,87,86,85,83,80,74,64,44,20,2,0}, // unicornalt4
        {65,98,96,80,53,34,15,2,0,0}, // unicornalt5
        {2,31,98,81,76,73,76,77,76,78,71,71,70,70,66,62,63,59,39,18,3,0,0}, // unicornwake
        {1,13,83,98,95,87,70,48,25,7,2,0,0}, // unicornrest
        {0,1,13,59,67,88,90,95,98,90,75,56,29,10,3,1,1,20,66,68,62,47,35,16,7,2,1,0,0,1,15,22,22,12,1,1,0,0,0,0}, // unicornsoar
    };
    static final int PETS=12;
    private static int offset(int pet){return 57+(pet-4)*13;}
    static int index(int pet,int take){
        if(pet<0||pet>=PETS||take<0||take>=PER_PET)throw new IllegalArgumentException();
        return pet>=4?offset(pet)+take:START+PER_PET*pet+take;
    }
    static final int WAKE=5, REST=6;
    static int alternate(int pet,int kind){return pet>=4?offset(pet)+5+kind:START+4*PER_PET+7*pet+kind;}
    static int soar(int pet){return pet>=4?offset(pet)+12:START+4*PER_PET+4*7+pet;}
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
        if(k==CLOUD&&f.celebrate&&f.doubled()&&(f.aurora()||f.vy<=-183))return soar(pet);
        int target=choose(f,pet,k,count);
        if(last!=target)return target;
        if(k==CLOUD&&-f.vy<162||k==IMPACT&&f.impactLoss<580)return target;
        return target==index(pet,k)?alternate(pet,k):index(pet,k);
    }
    static int preview(int pet,int k,int number){
        if(k==CLOUD){number%=3;if(number==2)return soar(pet);}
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

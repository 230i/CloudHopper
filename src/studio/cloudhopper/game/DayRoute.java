package studio.cloudhopper.game;

/** Local calendar only. Each classic run retains its starting date through midnight. */
final class DayRoute {
    static long seed(int day){
        return (long)day*1000003L+52343L;
    }
    static int first(int day){
        return (int)(java.time.LocalDate.of(day/10000,day/100%100,day%100).toEpochDay()&7L);
    }
    static int texture(int offset, int island){
        return (offset+island*3)&3;
    }
}

package studio.cloudhopper.game;

/** Interpolate the world and the body from the same pair of simulation steps.
 * This never changes collision state, scoring, forecasts or the audio clock. */
final class SceneFrame {
    private double x0,y0,cx0,cy0,z0,o0;
    double x,y,cx,cy,scale,origin;

    void save(Flight f,Lens lens){
        x0=f.x;y0=f.y;cx0=f.cx;cy0=f.cy;z0=lens.scale;o0=lens.origin;
    }
    void reset(Flight f,Lens lens){
        save(f,lens);
        sample(f,lens,0);
    }
    void sample(Flight f,Lens lens,double fraction){
        double u=Flight.bound(fraction,0,1);
        x=x0+u*(f.x-x0);y=y0+u*(f.y-y0);
        cx=cx0+u*(f.cx-cx0);cy=cy0+u*(f.cy-cy0);
        scale=z0+u*(lens.scale-z0);origin=o0+u*(lens.origin-o0);
    }
}

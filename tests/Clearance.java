package studio.cloudhopper.game;
import static java.lang.Math.*;
/** Cross-version terrain check. Counts only hill intersections, independent of flower decoration. */
public final class Clearance {
 public static void main(String[] args) {
  Flight f=new Flight();
  int n=0,buried=0,cut=0;double minGap=Double.POSITIVE_INFINITY;
  for(int i=0;i<36;i++){
    f.reset(i,i%3==1,i%3==2); Flight.Ridge r=f.terrain;
    for(int j=0;j<r.count;j++)if(!r.post[j]){
      n++;double x=r.ix[j],y=r.iy[j],v=Double.POSITIVE_INFINITY;
      if(y>=r.height(x))buried++;
      for(int k=-21;k<=21;k++){
         double dx=k*.5;
         v=min(v,r.height(x+dx)-y-sqrt(10.5*10.5-dx*dx));
      }
      minGap=min(minGap,v);
      if(v<=0)cut++;
    }
  }
  System.out.printf("%d positions, %d centres buried, %d discs intersect terrain, min vertical rim gap %.3f%n",n,buried,cut,minGap);
 }
}

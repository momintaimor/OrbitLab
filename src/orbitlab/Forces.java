package orbitlab;

import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

/** Direct, softened gravity. Parallel tasks own disjoint result rows. */
final class Forces {
    private static final double EPS2 = Engine.EPS * Engine.EPS;
    private static final int THREADS = Math.max(1, Math.min(8, Runtime.getRuntime().availableProcessors()));
    private static final int MIN_ROWS = 16;
    private static final int FALLBACK = 32;
    private static final ForkJoinPool POOL = new ForkJoinPool(THREADS);

    static int workers() { return THREADS; }

    static double[][] compute(List<Body> bodies, Engine.Solver solver) {
        int n = bodies.size();
        double[][] result = new double[n][2];
        if (solver == Engine.Solver.PAIRWISE) {
            for (int i=0; i<n; i++) {
                Body p=bodies.get(i);
                for (int j=i+1; j<n; j++) {
                    Body q=bodies.get(j);
                    double dx=q.x-p.x, dy=q.y-p.y;
                    double r2=dx*dx+dy*dy+EPS2, k=Engine.G/(r2*Math.sqrt(r2));
                    result[i][0]+=k*q.mass*dx;result[i][1]+=k*q.mass*dy;
                    result[j][0]-=k*p.mass*dx;result[j][1]-=k*p.mass*dy;
                }
            }
            return result;
        }
        // Capture a stable snapshot on the caller thread. Workers never touch mutable bodies.
        double[] x=new double[n], y=new double[n], mass=new double[n];
        for (int i=0; i<n; i++) {
            Body b=bodies.get(i);
            x[i]=b.x;y[i]=b.y;mass[i]=b.mass;
        }
        if (solver == Engine.Solver.ROWS_PARALLEL && n>=FALLBACK && THREADS>1) {
            int grain=Math.max(MIN_ROWS,n/(4*THREADS));
            POOL.invoke(new Rows(x,y,mass,result,0,n,grain));
        } else {
            rows(x,y,mass,result,0,n);
        }
        return result;
    }

    private static void rows(double[] x,double[] y,double[] mass,double[][] out,int first,int end) {
        for (int i=first;i<end;i++) {
            double ax=0,ay=0,px=x[i],py=y[i];
            for (int j=0;j<x.length;j++) {
                if (j==i) continue;
                double dx=x[j]-px,dy=y[j]-py;
                double r2=dx*dx+dy*dy+EPS2,k=Engine.G/(r2*Math.sqrt(r2));
                ax+=k*mass[j]*dx;ay+=k*mass[j]*dy;
            }
            out[i][0]=ax;out[i][1]=ay;
        }
    }

    private static final class Rows extends RecursiveAction {
        private static final long serialVersionUID=1L;
        private final double[] x,y,mass;
        private final double[][] out;
        private final int first,end,grain;
        Rows(double[] x,double[] y,double[] mass,double[][] out,int first,int end,int grain) {
            this.x=x;this.y=y;this.mass=mass;this.out=out;this.first=first;this.end=end;this.grain=grain;
        }
        @Override protected void compute() {
            if(end-first<=grain) {rows(x,y,mass,out,first,end);return;}
            int mid=(first+end)>>>1;
            invokeAll(new Rows(x,y,mass,out,first,mid,grain),new Rows(x,y,mass,out,mid,end,grain));
        }
    }
}

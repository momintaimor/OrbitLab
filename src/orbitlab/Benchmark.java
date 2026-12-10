package orbitlab;

import java.util.Arrays;
import java.util.Locale;

/** Warmed median wall time of one force evaluation, not a graphics or integration benchmark. */
final class Benchmark {
    private static final long SEED=42L;
    @SuppressWarnings("unused") // Volatile checksum makes the benchmark consume its result.
    private static volatile double sink;

    record Result(int bodies,int samples,double pairwise,double serial,double parallel,double maxDifference,double classicError,
                  boolean exact) {}

    static Result measure(int bodies,int samples) {
        if(samples<3||samples>100) throw new IllegalArgumentException("Samples must be 3–100");
        Engine e=Engine.seededSwarm(bodies,SEED);
        e.solver=Engine.Solver.ROWS_SERIAL; double[][] serial=e.acceleration();
        e.solver=Engine.Solver.ROWS_PARALLEL; double[][] parallel=e.acceleration();
        e.solver=Engine.Solver.PAIRWISE; double[][] classic=e.acceleration();
        double difference=0, classicError=0;
        boolean exact=true;
        for(int i=0;i<bodies;i++) for(int axis=0;axis<2;axis++) {
            double a=serial[i][axis],b=parallel[i][axis],c=classic[i][axis];
            if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(c))
                throw new IllegalStateException("Benchmark produced a non-finite force.");
            difference=Math.max(difference,Math.abs(a-b));
            classicError=Math.max(classicError,Math.abs(a-c));
            exact &= Double.doubleToLongBits(a)==Double.doubleToLongBits(b);
        }
        Engine.Solver[] solvers=Engine.Solver.values();
        int inner=Math.max(1,Math.min(40,120000/(bodies*bodies)));
        for(int w=0;w<8;w++)for(Engine.Solver solver:solvers) {
            e.solver=solver;run(e,inner);
        }
        double[][] times=new double[solvers.length][samples];
        for(int s=0;s<samples;s++)for(int j=0;j<solvers.length;j++) {
            int k=(s+j)%solvers.length;e.solver=solvers[k];
            long start=System.nanoTime();run(e,inner);
            times[k][s]=(System.nanoTime()-start)/(inner*1e6);
        }
        return new Result(bodies,samples,median(times[0]),median(times[1]),median(times[2]),difference,classicError,exact);
    }
    private static void run(Engine e,int count) {
        double checksum=0;
        for(int i=0;i<count;i++) {
            double[][] result=e.acceleration();
            checksum += result[result.length-1][1];
        }
        sink=checksum;
    }
    private static double median(double[] values) {
        Arrays.sort(values);int n=values.length;
        return n%2==1?values[n/2]:(values[n/2-1]+values[n/2])*.5;
    }
    static String format(Result r) {
        return String.format(Locale.ROOT,
          "OrbitLab v2.0 • %d bodies / %d timed samples%nPool: up to %d workers; deterministic seed %d%n%n"+
          "Classic symmetric pairwise: %8.4f ms%nSerial rows:               %8.4f ms%nParallel rows:             %8.4f ms%n"+
          "Same-kernel speedup:       %8.2fx%n%nRows bitwise equal: %s%nMax row difference: %.3g AU/yr²%n"+
          "Max difference vs classic: %.3g AU/yr²%n%nMedian force evaluation; lower is better. Scheduling can make small workloads slower.",
          r.bodies,r.samples,Forces.workers(),SEED,r.pairwise,r.serial,r.parallel,
          r.serial/r.parallel,r.exact,r.maxDifference,r.classicError);
    }
    static String csv(Result r) {
        return String.format(Locale.ROOT,"%d,%d,%d,%.8f,%.8f,%.8f,%.6f,%s,%.8g,%.8g",
            r.bodies,r.samples,Forces.workers(),r.pairwise,r.serial,r.parallel,r.serial/r.parallel,
            r.exact,r.maxDifference,r.classicError);
    }
}

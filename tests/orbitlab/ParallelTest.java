package orbitlab;

public final class ParallelTest {
    private static void bitwise(double a,double b) {
        if(Double.doubleToLongBits(a)!=Double.doubleToLongBits(b))
            throw new AssertionError(a+" differs from "+b);
    }
    private static void same(double[][] a,double[][] b) {
        if(a.length!=b.length)throw new AssertionError("Force array shapes differ.");
        for(int i=0;i<a.length;i++)for(int axis=0;axis<2;axis++)bitwise(a[i][axis],b[i][axis]);
    }
    public static void main(String[] args) {
        for(int n:new int[]{1,2,31,32,63,256}) {
            Engine e=Engine.seededSwarm(n,42);
            e.solver=Engine.Solver.ROWS_SERIAL;
            double[][] serial=e.acceleration();
            e.solver=Engine.Solver.ROWS_PARALLEL;
            for(int repeat=0;repeat<6;repeat++)same(serial,e.acceleration());
            e.solver=Engine.Solver.PAIRWISE;
            same(serial,e.acceleration());
        }
        System.out.println("PASS: classic, serial rows, and parallel rows agree exactly across threshold and repeat runs");
        Engine a=Engine.seededSwarm(96,42),b=Engine.seededSwarm(96,42);
        a.solver=Engine.Solver.ROWS_SERIAL;b.solver=Engine.Solver.ROWS_PARALLEL;
        for(int i=0;i<45;i++) {a.step(.00025);b.step(.00025);}
        for(int i=0;i<a.bodies.size();i++) {
            Body p=a.bodies.get(i),q=b.bodies.get(i);
            bitwise(p.x,q.x);bitwise(p.y,q.y);bitwise(p.vx,q.vx);bitwise(p.vy,q.vy);
        }
        bitwise(a.energy(),b.energy());bitwise(a.angularMomentum(),b.angularMomentum());
        System.out.println("PASS: complete Verlet trajectory and telemetry exactly match over 45 multi-body steps");
        Benchmark.Result result=Benchmark.measure(32,3);
        if(!result.exact()||result.maxDifference()!=0||result.parallel()<=0||result.samples()!=3)
            throw new AssertionError("Invalid benchmark report");
        System.out.println("PASS: benchmark records real timing and reports exact numerical agreement");
    }
}

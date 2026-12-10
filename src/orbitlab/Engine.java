package orbitlab;
import java.util.*;
import java.awt.Color;
/** AU, solar masses, Julian years. Pairwise gravity with Plummer softening. */
public final class Engine {
    public static final double G=4*Math.PI*Math.PI, EPS=0.0001;
    public enum Method { VERLET, EULER }
    public final List<Body> bodies=new ArrayList<>();
    public double time;
    public Method method=Method.VERLET;
    public enum Solver {
        PAIRWISE("Pairwise (classic)"),
        ROWS_SERIAL("Row kernel (serial)"),
        ROWS_PARALLEL("Row kernel (parallel)");
        private final String label;
        Solver(String label) {this.label=label;}
        @Override public String toString(){return label;}
    }
    public Solver solver=Solver.PAIRWISE;
    public double[][] acceleration(){return Forces.compute(bodies,solver);}
    public void step(double dt){
        if(!(dt>0)||!Double.isFinite(dt))throw new IllegalArgumentException("Invalid time step");
        double[][] a=acceleration();
        for(int i=0;i<bodies.size();i++){Body b=bodies.get(i);b.x+=b.vx*dt;b.y+=b.vy*dt;if(method==Method.VERLET){b.x+=.5*a[i][0]*dt*dt;b.y+=.5*a[i][1]*dt*dt;}}
        double[][] next=method==Method.VERLET?acceleration():a;
        for(int i=0;i<bodies.size();i++){Body b=bodies.get(i);b.vx+=.5*(a[i][0]+next[i][0])*dt;b.vy+=.5*(a[i][1]+next[i][1])*dt;}
        merge();time+=dt;
    }
    private void merge(){
        for(int i=0;i<bodies.size();i++)for(int j=i+1;j<bodies.size();){
            Body p=bodies.get(i),q=bodies.get(j);
            if(Math.hypot(p.x-q.x,p.y-q.y)>p.radius+q.radius){j++;continue;}
            double m=p.mass+q.mass;
            Body r=new Body(p.name+" + "+q.name,m,Math.cbrt(Math.pow(p.radius,3)+Math.pow(q.radius,3)),p.mass>=q.mass?p.color:q.color,(p.x*p.mass+q.x*q.mass)/m,(p.y*p.mass+q.y*q.mass)/m,(p.vx*p.mass+q.vx*q.mass)/m,(p.vy*p.mass+q.vy*q.mass)/m);
            bodies.set(i,r);bodies.remove(j);j=i+1;
        }
    }
    public double energy(){double e=0;for(int i=0;i<bodies.size();i++){Body p=bodies.get(i);e+=.5*p.mass*(p.vx*p.vx+p.vy*p.vy);for(int j=i+1;j<bodies.size();j++){Body q=bodies.get(j);double x=p.x-q.x,y=p.y-q.y;e-=G*p.mass*q.mass/Math.sqrt(x*x+y*y+EPS*EPS);}}return e;}
    public double angularMomentum(){double l=0;for(Body b:bodies)l+=b.mass*(b.x*b.vy-b.y*b.vx);return l;}
    public void centerMomentum(){double m=0,x=0,y=0;for(Body b:bodies){m+=b.mass;x+=b.mass*b.vx;y+=b.mass*b.vy;}for(Body b:bodies){b.vx-=x/m;b.vy-=y/m;}}
    public static Engine preset(String name){Engine e=new Engine();
        if(name.equals("Performance swarm")) return seededSwarm(256, 42L);
        if(name.equals("Binary stars")){double v=Math.sqrt(G*.5/2);e.bodies.add(new Body("A",.5,.006,Color.ORANGE,-.5,0,0,-v));e.bodies.add(new Body("B",.5,.006,Color.CYAN,.5,0,0,v));}
        else {e.bodies.add(new Body("Sun",1,.00465,new Color(255,192,76),0,0,0,0));
        if(name.equals("Earth–Sun")) planet(e,"Earth",3.003e-6,1,4.26e-5,new Color(83,169,255),0);
        else {planet(e,"Mercury",1.66e-7,.387,1.63e-5,Color.LIGHT_GRAY,.5);planet(e,"Venus",2.45e-6,.723,4.05e-5,new Color(232,187,120),2);planet(e,"Earth",3.003e-6,1,4.26e-5,new Color(83,169,255),0);planet(e,"Mars",3.23e-7,1.524,2.27e-5,new Color(239,112,91),3);}}
        e.centerMomentum();return e;}
    /** Reproducible, lightly perturbed disk. The benchmark never advances the simulation. */
    static Engine seededSwarm(int count,long seed) {
        if (count<1||count>2048) throw new IllegalArgumentException("Body count must be 1–2048");
        Engine e=new Engine();
        if(count==1) {
            e.bodies.add(new Body("Central star",1,.003,Color.ORANGE,0,0,0,0));
            return e;
        }
        java.util.Random random=new java.util.Random(seed);
        e.bodies.add(new Body("Central star",1,.003,Color.ORANGE,0,0,0,0));
        double golden=Math.PI*(3-Math.sqrt(5));
        for (int i=1;i<count;i++) {
            double fraction=(i-.5)/(count-1);
            double r=.2+1.6*Math.sqrt(fraction)+random.nextDouble()*.012;
            double angle=i*golden+random.nextDouble()*.04;
            double v=Math.sqrt(G/r),m=2e-8+random.nextDouble()*2e-7;
            e.bodies.add(new Body("Particle "+i,m,1e-5,Color.getHSBColor((float)(.5+.28*fraction),.48f,1f),
                    r*Math.cos(angle),r*Math.sin(angle),-v*Math.sin(angle),v*Math.cos(angle)));
        }
        e.centerMomentum();
        return e;
    }
    private static void planet(Engine e,String n,double m,double r,double rad,Color c,double a){double v=Math.sqrt(G/r);e.bodies.add(new Body(n,m,rad,c,r*Math.cos(a),r*Math.sin(a),-v*Math.sin(a),v*Math.cos(a)));}
}

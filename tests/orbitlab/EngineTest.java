package orbitlab;
import java.awt.Color;
public class EngineTest {
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);System.out.println("PASS: "+name);}
 public static void main(String[] args){
  Engine e=Engine.preset("Earth–Sun");double initial=e.energy(),l=e.angularMomentum();for(int i=0;i<4000;i++)e.step(.00025);
  check(Math.abs((e.energy()-initial)/initial)<1e-6,"Verlet energy conservation over one year");check(Math.abs((e.angularMomentum()-l)/l)<1e-10,"Angular momentum conservation");check(Math.abs(e.bodies.get(1).x-1)<.002 && Math.abs(e.bodies.get(1).y)<.002,"Earth returns near initial position");
  double verlet=Math.abs((e.energy()-initial)/initial);Engine f=Engine.preset("Earth–Sun");f.method=Engine.Method.EULER;double start=f.energy();for(int i=0;i<4000;i++)f.step(.00025);double err=Math.abs((f.energy()-start)/start);check(err>verlet,"Verlet outperforms explicit Euler");System.out.printf("Relative energy error: Verlet %.3g, Euler %.3g%n",verlet,err);
  Engine c=new Engine();c.bodies.add(new Body("A",1,.01,Color.RED,0,0,1,0));c.bodies.add(new Body("B",2,.01,Color.BLUE,.001,0,-.5,0));c.step(1e-10);check(c.bodies.size()==1 && c.bodies.get(0).mass==3 && Math.abs(c.bodies.get(0).vx)<1e-12,"Collision conserves mass and momentum");
 }
}

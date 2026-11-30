package orbitlab;
import java.awt.Color;
public final class Body {
    public final String name;
    public final double mass, radius;
    public final Color color;
    public double x,y,vx,vy;
    public Body(String name,double mass,double radius,Color color,double x,double y,double vx,double vy) {
        if (!(mass>0 && radius>0) || !Double.isFinite(mass) || !Double.isFinite(radius) || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(vx) || !Double.isFinite(vy)) throw new IllegalArgumentException("Invalid body");
        this.name=name;this.mass=mass;this.radius=radius;this.color=color;this.x=x;this.y=y;this.vx=vx;this.vy=vy;
    }
}

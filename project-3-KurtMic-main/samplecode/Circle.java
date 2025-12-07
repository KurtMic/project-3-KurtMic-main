
import java.awt.*;

public class Circle extends Item {
    // p1 = circle center, p2 = any point on circumference
    private Point p1, p2;

    public Circle(Point p1, Point p2) {
        this.p1 = p1;
        this.p2 = p2;
    }

    public void setPoint2(Point p) {
        p2 = p;
    }

    public Point getP1() { 
        return p1; 
    }
    
    public Point getP2() { 
        return p2; 
    }

    public boolean includes(Point point) {
        if (p1 == null || p2 == null) return false;
        double r = p1.distance(p2);
        double distFromCenter = point.distance(p1.x, p1.y);
        return Math.abs(distFromCenter - r) <= 5.0; 
    }

    public void render(UIContext ui) {
        if (p1 == null || p2 == null) return;
        int cx = p1.x;
        int cy = p1.y;
        int r  = (int) Math.round(p1.distance(p2));
        ui.drawOval(cx - r, cy - r, 2 * r, 2 * r);
    }

    public void translate(int dx, int dy) {
        if (p1 != null) p1.translate(dx, dy);
        if (p2 != null) p2.translate(dx, dy);
    }
}

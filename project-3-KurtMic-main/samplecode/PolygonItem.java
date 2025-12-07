
import java.awt.*;
import java.util.*;

public class PolygonItem extends Item {
    private ArrayList<Point> points = new ArrayList<>();
    private boolean closed = false;

    public void addPoint(Point p) {
        points.add(p);
    }

    public ArrayList<Point> getPoints() { return points; }

    public void setClosed(boolean closed) { this.closed = closed; }
    public boolean isClosed() { return closed; }

    public boolean includes(Point p) {
        for (Point q : points) {
            if (p.distance(q) < 8) return true;
        }
        return false;
    }

    public void render(UIContext ui) {
        int n = points.size();
        if (n == 0) return;

        if (n == 1) {
            // Show the first point (small circle)
            Point p = points.get(0);
            ui.drawOval(p.x - 2, p.y - 2, 4, 4);
            return;
        }

        // Draw all edges for the polyline
        for (int i = 0; i < n - 1; i++) {
            ui.drawLine(points.get(i), points.get(i + 1));
        }

        // Close the polygon only when requested via right-click
        if (closed && n >= 3) {
            ui.drawLine(points.get(n - 1), points.get(0));
        }
    }

    public void translate(int dx, int dy) {
        for (Point p : points)
            p.translate(dx, dy);
    }
}

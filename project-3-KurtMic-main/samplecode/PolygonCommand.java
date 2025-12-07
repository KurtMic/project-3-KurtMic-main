import java.awt.*;

public class PolygonCommand extends Command {
    private PolygonItem poly = new PolygonItem();

    public void addPoint(Point p) {
        poly.addPoint(p);
        model.setChanged();
    }

    public void finish() {
        poly.setClosed(true);
        model.setChanged();
    }

    public void execute() {
        model.addItem(poly);
    }

    public boolean undo() {
        model.removeItem(poly);
        return true;
    }

    public boolean redo() {
        execute();
        return true;
    }

    public boolean end() {
        // Must have at least a triangle and be explicitly closed by right-click
        return poly.getPoints().size() >= 3 && poly.isClosed();
    }
}

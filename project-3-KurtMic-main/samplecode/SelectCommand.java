
import java.awt.*;
import java.util.*;

public class SelectCommand extends Command {
    private Item singleItem;                // for single-click selection
    private ArrayList<Item> batchSelect = new ArrayList<>(); // for drag-select

    public SelectCommand() { }

    // --- Existing single-click selection ---
    public boolean setPoint(Point point) {
        boolean found = false;
        Enumeration enumeration = model.getItems();
        while (enumeration.hasMoreElements()) {
            Item item = (Item) (enumeration.nextElement());
            if (item.includes(point)) {
                singleItem = item;
                model.markSelected(item);
                found = true;
                break;
            }
        }
        return found;
    }

    // --- NEW: drag-select inside rectangle ---
    public boolean selectWithin(Rectangle rect) {
        batchSelect.clear();
        boolean found = false;

        // Iterate all items in the non-selected list
        Enumeration enumeration = model.getItems();
        while (enumeration.hasMoreElements()) {
            Item item = (Item) enumeration.nextElement();
            if (isInsideSelection(item, rect)) {
                batchSelect.add(item);
                found = true;
            }
        }

        // Mark them selected
        for (Item i : batchSelect) {
            model.markSelected(i);
        }
        return found;
    }

    // Simple inclusion rules:
    //  - Label: starting point inside rect
    //  - Line: endpoint1 OR endpoint2 inside rect
    //  - Circle: center inside rect (per “center + perimeter” semantics)
    //  - Polygon: any vertex inside rect
    private boolean isInsideSelection(Item item, Rectangle rect) {
        if (item instanceof Label) {
            Point p = ((Label) item).getStartingPoint();
            return p != null && rect.contains(p);
        } else if (item instanceof Line) {
            Line l = (Line) item;
            Point p1 = l.getPoint1(), p2 = l.getPoint2();
            return (p1 != null && rect.contains(p1)) || (p2 != null && rect.contains(p2));
        } else if (item instanceof Circle) {
            Circle c = (Circle) item;
            Point center = c.getP1();        // p1 = center (per your updated circle)
            return center != null && rect.contains(center);
        } else if (item instanceof PolygonItem) {
            PolygonItem poly = (PolygonItem) item;
            for (Point p : poly.getPoints()) {
                if (rect.contains(p)) return true;
            }
            return false;
        }
        // default fallback: no inclusion
        return false;
    }

    // Command lifecycle
    public void execute() {
        // No-op for drag-select: actual selection is performed from setPoint/selectWithin before endCommand.
        // Keeping this as a no-op avoids side effects when beginCommand() calls execute().
    }

    public boolean undo() {
        // Undo single-click selection
        if (singleItem != null) {
            model.unSelect(singleItem);
        }
        // Undo drag-select batch
        for (Item i : batchSelect) {
            model.unSelect(i);
        }
        return true;
    }

    public boolean redo() {
        execute(); // we re-apply the prior selection state
        if (singleItem != null) {
            model.markSelected(singleItem);
        }
        for (Item i : batchSelect) {
            model.markSelected(i);
        }
        return true;
    }
}

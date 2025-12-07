
import java.util.*;

public class MoveCommand extends Command {
    private ArrayList<Item> items = new ArrayList<>();
    private int dx, dy;

    public MoveCommand() {
        Enumeration e = model.getSelectedItems();
        while (e.hasMoreElements()) {
            items.add((Item) e.nextElement());
        }
    }

    // NEW: report if we have any items to move
    public boolean hasItems() {
        return !items.isEmpty();
    }

    public void setDelta(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public void execute() {
        for (Item i : items)
            i.translate(dx, dy);
        model.setChanged();
    }

    public boolean undo() {
        for (Item i : items)
            i.translate(-dx, -dy);
        model.setChanged();
        return true;
    }

    public boolean redo() {
        execute();
        return true;
    }
}

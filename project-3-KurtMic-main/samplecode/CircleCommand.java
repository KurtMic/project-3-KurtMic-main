
import java.awt.*;

public class CircleCommand extends Command {
    private Circle circle;

    public CircleCommand(Point center) {
        circle = new Circle(center, null); // first click is center
    }

    public void setSecondPoint(Point perimeter) {
        circle.setPoint2(perimeter);
        // Trigger repaint for live preview while dragging/moving
        model.setChanged();
    }

    public void execute() {
        model.addItem(circle);
    }

    public boolean undo() {
        model.removeItem(circle);
        return true;
    }

    public boolean redo() {
        execute();
        return true;
    }

    public boolean end() {
        if (circle.getP2() == null) {
            // No radius chosen; cancel
            undo();
            return false;
        }
        return true;
    }
}

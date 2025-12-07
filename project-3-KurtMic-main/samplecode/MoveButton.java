
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MoveButton extends JButton implements ActionListener {
    private JPanel panel;
    private View view;
    private UndoManager undo;
    private MoveCommand cmd;
    private MouseAdapter handler;

    public MoveButton(UndoManager undo, View v, JPanel p) {
        super("Move");
        this.undo = undo;
        this.view = v;
        this.panel = p;
        addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        // Create command and verify selection exists
        cmd = new MoveCommand();
        if (!cmd.hasItems()) {
            // Nothing selected: no effect, restore cursor if needed
            view.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            return;
        }

        handler = new MouseAdapter() {
            Point start;

            @Override
            public void mousePressed(MouseEvent e) {
                start = e.getPoint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                Point end = e.getPoint();
                int dx = end.x - start.x;
                int dy = end.y - start.y;

                // Require an actual drag distance
                if (dx == 0 && dy == 0) {
                    // No movement → cancel
                    undo.cancelCommand();
                    cleanup();
                    return;
                }

                cmd.setDelta(dx, dy);
                undo.beginCommand(cmd); // executes translation
                undo.endCommand(cmd);   // makes it undoable/redoable
                cleanup();
            }

            private void cleanup() {
                panel.removeMouseListener(this);
                panel.removeMouseMotionListener(this);
                view.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        };

        // Set move cursor & attach listeners
        view.setCursor(new Cursor(Cursor.MOVE_CURSOR));
        panel.addMouseListener(handler);
        panel.addMouseMotionListener(handler);
    }
}


import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.MouseInputAdapter;

public class CircleButton extends JButton implements ActionListener {
    private JPanel panel;
    private View view;
    private UndoManager undo;
    private CircleCommand cmd;

    private MouseInputAdapter handler = new MouseHandler();

    public CircleButton(UndoManager undo, View v, JPanel p) {
        super("Circle");
        this.undo = undo;
        this.view = v;
        this.panel = p;
        addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        view.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
        panel.addMouseListener(handler);
        panel.addMouseMotionListener(handler);
    }

    private class MouseHandler extends MouseInputAdapter {
        int count = 0;

        @Override
        public void mouseClicked(MouseEvent e) {
            if (++count == 1) {
                // First click → center
                cmd = new CircleCommand(View.mapPoint(e.getPoint()));
                undo.beginCommand(cmd); // adds circle to model
            } else if (count == 2) {
                // Second click → finalize with perimeter point
                cmd.setSecondPoint(View.mapPoint(e.getPoint()));
                undo.endCommand(cmd);

                // Cleanup
                panel.removeMouseListener(this);
                panel.removeMouseMotionListener(this);
                view.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                count = 0;
            }
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            // Live preview between first and second click
            if (count == 1 && cmd != null) {
                cmd.setSecondPoint(View.mapPoint(e.getPoint()));
                // model.setChanged() is called inside setSecondPoint()
            }
        }
    }
}

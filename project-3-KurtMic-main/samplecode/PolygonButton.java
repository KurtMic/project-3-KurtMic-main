import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class PolygonButton extends JButton implements ActionListener {
    private JPanel panel;
    private View view;
    private UndoManager undo;
    private PolygonCommand cmd;
    private MouseHandler handler = new MouseHandler();

    public PolygonButton(UndoManager undo, View v, JPanel p) {
        super("Polygon");
        this.undo = undo;
        this.view = v;
        this.panel = p;
        addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        view.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
        cmd = new PolygonCommand();
        undo.beginCommand(cmd);
        panel.addMouseListener(handler);
    }

    private class MouseHandler extends MouseAdapter {
        public void mouseClicked(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                cmd.addPoint(View.mapPoint(e.getPoint()));
            } else if (SwingUtilities.isRightMouseButton(e)) {
                cmd.finish();                // <-- now sets closed = true
                undo.endCommand(cmd);        // finalize the undoable command
                panel.removeMouseListener(this);
                view.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        }
    }

    
}


import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.MouseInputAdapter;

public class SelectButton extends JButton implements ActionListener {
    protected JPanel drawingPanel;
    protected View view;
    private MouseInputAdapter handler;
    private SelectCommand selectCommand;
    private UndoManager undoManager;

    // XOR preview bookkeeping
    private Point startPt;
    private Rectangle lastRect;

    public SelectButton(UndoManager undoManager, View jFrame, JPanel jPanel) {
        super("Select");
        addActionListener(this);
        view = jFrame;
        drawingPanel = jPanel;
        this.undoManager = undoManager;
    }

    public void actionPerformed(ActionEvent event) {
        view.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));

        selectCommand = new SelectCommand();
        undoManager.beginCommand(selectCommand); // execute() is a no-op

        handler = new MouseInputAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                startPt = e.getPoint();
                lastRect = null;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                // Draw XOR rubber band
                Graphics g = drawingPanel.getGraphics();
                if (g == null) return;
                g.setXORMode(Color.WHITE);

                // Erase previous rect by drawing it again
                if (lastRect != null) {
                    g.drawRect(lastRect.x, lastRect.y, lastRect.width, lastRect.height);
                }

                // New rect from start to current
                Point cur = e.getPoint();
                int x = Math.min(startPt.x, cur.x);
                int y = Math.min(startPt.y, cur.y);
                int w = Math.abs(cur.x - startPt.x);
                int h = Math.abs(cur.y - startPt.y);
                Rectangle r = new Rectangle(x, y, w, h);

                // Draw new rect and remember it
                g.drawRect(r.x, r.y, r.width, r.height);
                lastRect = r;
                g.dispose();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                // Clear rubber band if present
                if (lastRect != null) {
                    Graphics g = drawingPanel.getGraphics();
                    if (g != null) {
                        g.setXORMode(Color.WHITE);
                        g.drawRect(lastRect.x, lastRect.y, lastRect.width, lastRect.height);
                        g.dispose();
                    }
                }

                // Compute final rectangle
                Point end = e.getPoint();
                int x = Math.min(startPt.x, end.x);
                int y = Math.min(startPt.y, end.y);
                int w = Math.abs(end.x - startPt.x);
                int h = Math.abs(end.y - startPt.y);

                // Ignore zero-sized drags
                if (w == 0 && h == 0) {
                    undoManager.cancelCommand();
                    cleanup();
                    return;
                }

                // Map to model coordinates (in case mapping changes later)
                Rectangle selectionRect = new Rectangle(x, y, w, h);
                boolean found = selectCommand.selectWithin(selectionRect);

                if (found) {
                    undoManager.endCommand(selectCommand);
                } else {
                    undoManager.cancelCommand();
                }

                // Refresh and cleanup
                view.refresh();
                cleanup();
            }

            private void cleanup() {
                drawingPanel.removeMouseListener(this);
                drawingPanel.removeMouseMotionListener(this);
                view.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                startPt = null;
                lastRect = null;
            }
        };

        // Attach listeners
        drawingPanel.addMouseListener(handler);
        drawingPanel.addMouseMotionListener(handler);
    }
}

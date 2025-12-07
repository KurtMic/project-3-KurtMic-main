import java.awt.event.*;
import javax.swing.*;
public class UndoButton  extends JButton implements ActionListener {
  private UndoManager undoManager;
  public UndoButton(UndoManager undoManager) {
    super("Undo");
    this.undoManager = undoManager;
    addActionListener(this);
  }
  public void actionPerformed(ActionEvent event) {
    undoManager.undo();
  }
}
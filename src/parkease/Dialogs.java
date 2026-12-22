package parkease;

import java.awt.Component;
import javax.swing.*;

// Keep modal prompts separate so tests can exercise button actions without a desktop.
class Dialogs {
    int confirm(Component parent, Object message, String title, int choices) {
        return confirm(parent,message,title,choices,JOptionPane.QUESTION_MESSAGE);
    }
    int confirm(Component parent, Object message, String title, int choices, int style) {
        return JOptionPane.showConfirmDialog(parent,message,title,choices,style);
    }
    int choose(Component parent, Object message, String title, int options, int style,
               Icon icon, Object[] labels, Object initial) {
        return JOptionPane.showOptionDialog(parent,message,title,options,style,icon,labels,initial);
    }
    void message(Component parent, Object message, String title, int style) {
        JOptionPane.showMessageDialog(parent,message,title,style);
    }
}

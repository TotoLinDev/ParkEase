package parkease;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.*;

final class UI {
    static final Color INK = new Color(0x123342), BG = new Color(0xF1F5F6),
            TEAL = new Color(0x006C62), MUTED = new Color(0x536B76), WHITE = Color.WHITE,
            MINT = new Color(0xACF3CD), RED = new Color(0xAC3940);
    static final ZoneId ZONE = ZoneId.of("Asia/Kuala_Lumpur");
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yy, HH:mm:ss", Locale.UK).withZone(ZONE);

    static JPanel box(LayoutManager layout, Color color, int pad) {
        JPanel p = new JPanel(layout);
        p.setBackground(color);
        p.setBorder(BorderFactory.createEmptyBorder(pad,pad,pad,pad));
        return p;
    }

    static JPanel row(Component... items) {
        JPanel p = box(new FlowLayout(FlowLayout.LEFT, 8, 5), WHITE, 4);
        for (Component item : items) p.add(item);
        return p;
    }

    static JLabel label(String text, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", size >= 17 ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBackground(TEAL);
        b.setForeground(WHITE);
        b.setBorder(BorderFactory.createEmptyBorder(11,16,11,16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            try { action.run(); }
            catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(b, ex.getMessage(), "ParkEase", JOptionPane.WARNING_MESSAGE);
            }
        });
        return b;
    }

    static JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setColumnHeaderView(table.getTableHeader());
        pane.setBorder(BorderFactory.createEmptyBorder());
        return pane;
    }

    static JTable table(String empty, String... headers) {
        JTable t = new JTable(new DefaultTableModel(headers,0) {
            public boolean isCellEditable(int r, int c) { return false; }
        }) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount()==0) {
                    g.setColor(MUTED);
                    g.setFont(getFont());
                    g.drawString(empty,(getWidth()-g.getFontMetrics().stringWidth(empty))/2,getHeight()/2);
                }
            }
        };
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setHorizontalAlignment(SwingConstants.CENTER);
        t.setDefaultRenderer(Object.class,cell);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(42);
        t.setShowVerticalLines(false);
        t.setGridColor(BG);
        t.setSelectionBackground(MINT);
        t.setSelectionForeground(INK);
        t.setForeground(INK);
        t.setFont(new Font("SansSerif", Font.PLAIN, 14));
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0,36));
        return t;
    }

    static void addRow(JTable t, Object... values) {
        ((DefaultTableModel)t.getModel()).addRow(values);
    }

    static Object selected(JTable t) {
        if (t.getSelectedRow()<0) throw new IllegalArgumentException("Select a row first.");
        return t.getValueAt(t.getSelectedRow(),0);
    }

    static JPanel stats(String... values) {
        JPanel p = box(new GridLayout(1,values.length/2,14,0),BG,0);
        for (int i=0; i<values.length; i+=2) {
            JPanel card = box(new BorderLayout(0,4),WHITE,16);
            card.add(label(values[i],14,MUTED),BorderLayout.NORTH);
            card.add(label(values[i+1],25,INK));
            p.add(card);
        }
        return p;
    }
}

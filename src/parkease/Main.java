package parkease;

import static parkease.UI.*;
import java.awt.*;
import java.io.IOException;
import java.nio.channels.*;
import java.nio.file.*;
import java.time.*;
import javax.swing.*;

public final class Main {
    final ParkingLot lot;
    final JPanel root = new JPanel(new BorderLayout());
    final Dialogs dialogs;
    private final JPanel content = box(new BorderLayout(0,18), BG, 26);
    private final JButton[] tabs = new JButton[5];
    private static final String[] NAMES = {"Parking map","Vehicles","Entry & exit","Payments","Reports"};
    private static FileChannel channel;
    private static FileLock lock;
    int page;
    String bay = "A01";
    String plate = "";
    int ticket;

    Main(ParkingLot lot, Dialogs dialogs) {
        this.dialogs = dialogs;
        this.lot = lot;
        JPanel top = box(new BorderLayout(), INK, 14);
        top.add(label("  P / ParkEase     ",23,MINT),BorderLayout.WEST);
        JPanel nav = box(new FlowLayout(FlowLayout.LEFT,4,0),INK,0);
        for (int i=0;i<tabs.length;i++) {
            final int index = i;
            tabs[i] = button(NAMES[i], () -> show(index));
            nav.add(tabs[i]);
        }
        top.add(nav);
        root.add(top, BorderLayout.NORTH);
        root.add(content);
        show(0);
    }

    private void open() {
        JFrame frame = new JFrame("ParkEase  /  Parking operations");
        frame.setContentPane(root);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(980,640));
        frame.setSize(1110,710);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    void show(int index) {
        page = index;
        for (int i=0;i<tabs.length;i++) {
            tabs[i].setBackground(i==index ? MINT : INK);
            tabs[i].setForeground(i==index ? INK : WHITE);
        }
        content.removeAll();
        JPanel heading = box(new BorderLayout(),BG,0);
        heading.add(label(NAMES[index],27,INK));
        heading.add(label("LEVEL 01     /     " + LocalDate.now(ZONE) + "     MYT",13,MUTED),BorderLayout.EAST);
        content.add(heading,BorderLayout.NORTH);
        content.add(switch (index) {
            case 0 -> ParkingMap.build(this);
            case 1 -> Registry.build(this);
            case 2 -> Gate.build(this);
            case 3 -> Payments.build(this);
            default -> Reports.build(this);
        });
        content.revalidate();
        content.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                UIManager.put("Button.gradient",null);
                Path folder = Path.of(System.getProperty("user.home"), "ParkEaseData");
                Files.createDirectories(folder);
                channel = FileChannel.open(folder.resolve("parking.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                lock = channel.tryLock();
                if (lock == null) throw new IOException("ParkEase is already open. Use the existing window.");
                new Main(ParkingLot.load(folder.resolve("parking.csv")), new Dialogs()).open();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,e.getMessage(),"Cannot open ParkEase",JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}

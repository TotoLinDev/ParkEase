package parkease;

import static parkease.UI.*;
import java.awt.*;
import java.time.*;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

final class Payments {
    static JPanel build(Main app) {
        JPanel panel = box(new BorderLayout(0,14),BG,0);
        JTable table = table("No pending payments.","Ticket","Plate","Bay","Entry (MYT)","Rate / hour");
        for (Visit v : app.lot.visits()) {
            if (!v.active()) continue;
            addRow(table,v.id(),v.vehicle().plate(),v.bay(),DATE.format(v.entry()),"RM "+v.vehicle().hourlyRate());
            if (v.id()==app.ticket) table.setRowSelectionInterval(table.getRowCount()-1,table.getRowCount()-1);
        }
        panel.add(row(label("Car  RM 2/h       Motorcycle  RM 1/h       Each started hour is charged, minimum 1 hour.",15,INK)),BorderLayout.NORTH);
        JScrollPane tickets = scroll(table);
        panel.add(tickets);
        if (table.getSelectedRow() >= 0) revealTicket(tickets.getViewport(), table);
        JButton pay = button("Review payment", () -> {
            Visit v = app.lot.visits().get((int)selected(table)-1);
            Instant end = Instant.now();
            JComboBox<String> method = new JComboBox<>(new String[]{"Cash","Card"});
            Object[] details = {summary(v,end),"Payment method (simulation)",method};
            int result = app.dialogs.choose(panel,details,"Confirm checkout",JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,null,new String[]{"Confirm & release bay","Cancel"},"Cancel");
            if (result != 0) return;
            app.lot.commit(copy -> copy.pay(v.id(),end,(String)method.getSelectedItem()));
            app.ticket = 0;
            app.show(3);
            receipt(app,app.lot.visits().get(v.id()-1));
        });
        pay.setEnabled(table.getRowCount()>0);
        panel.add(row(pay,label(table.getRowCount()==0 ? "No vehicles awaiting payment." :
                "The bay stays occupied until payment is confirmed.",14,MUTED)),BorderLayout.SOUTH);
        return panel;
    }

    // Wait for the initial layout, then leave manual scrolling to the operator.
    private static void revealTicket(JViewport viewport, JTable table) {
        viewport.addChangeListener(new ChangeListener() {
            @Override public void stateChanged(ChangeEvent event) {
                if (viewport.getHeight() <= 0 || table.getHeight() <= 0) return;
                viewport.removeChangeListener(this);
                int row = table.getSelectedRow();
                if (row >= 0) table.scrollRectToVisible(table.getCellRect(row, 0, true));
            }
        });
    }

    private static String summary(Visit v, Instant end) {
        return "Ticket #"+v.id()+"     /     Bay "+v.bay()+"\n"+v.vehicle()+"\n\nEntry     "+DATE.format(v.entry())+
                "\nExit       "+DATE.format(end)+"\n\n"+v.hours(end)+" h × RM "+v.vehicle().hourlyRate()+
                "     =     RM "+v.fee(end)+".00";
    }

    static void receipt(Main app, Visit v) {
        app.dialogs.message(app.root,summary(v,v.exit())+"\n\nPaid by "+v.payment()+" (simulated)",
                "ParkEase  /  Receipt #"+v.id(),JOptionPane.PLAIN_MESSAGE);
    }
}

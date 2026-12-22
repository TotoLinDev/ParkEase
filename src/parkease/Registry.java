package parkease;

import static parkease.UI.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

final class Registry {
    static JPanel build(Main app) {
        ParkingLot lot = app.lot;
        JPanel panel = box(new BorderLayout(0,12),BG,0);
        JTable table = table("No matching vehicles. Register a vehicle or clear the search.","Plate","Vehicle type","Rate per hour","Status");
        JTextField query = new JTextField(15);
        Runnable filter = () -> {
            ((DefaultTableModel)table.getModel()).setRowCount(0);
            for (Vehicle v : lot.vehicles())
                if (v.plate().contains(Vehicle.normalize(query.getText())))
                    addRow(table,v.plate(),v.type(),"RM "+v.hourlyRate(),lot.parked(v.plate()) ? "Parked" : "Off site");
        };
        filter.run();
        query.addActionListener(e -> filter.run());
        panel.add(row(label("Plate",14,INK),query,button("Search",filter),
                button("Clear", () -> { query.setText(""); filter.run(); }),
                button("Register vehicle", () -> edit(app,null))),BorderLayout.NORTH);
        panel.add(scroll(table));
        panel.add(row(button("Check in", () -> {
            String plate = (String) selected(table);
            if (lot.parked(plate)) throw new IllegalArgumentException("Already parked.");
            app.plate = plate;
            app.show(2);
        }),button("Edit", () -> edit(app,(String)selected(table))),
        button("Remove", () -> {
            String plate = (String) selected(table);
            if (app.dialogs.confirm(panel,"Remove "+plate+" from the register? Paid receipts will remain.",
                    "Remove vehicle",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                lot.commit(copy -> copy.remove(plate));
                app.show(1);
            }
        })),BorderLayout.SOUTH);
        return panel;
    }

    static void edit(Main app, String previous) {
        if (previous != null && app.lot.parked(previous))
            throw new IllegalArgumentException("Check this vehicle out before editing.");
        JTextField plate = new JTextField(previous,16);
        JComboBox<String> type = new JComboBox<>(new String[]{"Car","Motorcycle"});
        for (Vehicle v : app.lot.vehicles())
            if (v.plate().equals(previous)) type.setSelectedItem(v.type());
        Object[] fields = {"Number plate (e.g. WXY 1234)",plate,"Vehicle type",type};
        while (app.dialogs.confirm(app.root,fields,previous==null ? "Register vehicle" : "Edit vehicle",
                JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
            try {
                Vehicle vehicle = Vehicle.create(plate.getText(),(String)type.getSelectedItem());
                app.lot.commit(copy -> {
                    if (previous != null) copy.remove(previous);
                    copy.register(vehicle);
                });
                app.plate = vehicle.plate();
                app.show(app.page);
                return;
            } catch (IllegalArgumentException e) {
                app.dialogs.message(app.root,e.getMessage(),"Check vehicle",JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}

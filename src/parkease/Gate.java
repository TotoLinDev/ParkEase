package parkease;

import static parkease.UI.*;
import java.awt.*;
import java.time.Instant;
import javax.swing.*;

final class Gate {
    static JPanel build(Main app) {
        ParkingLot lot = app.lot;
        JPanel panel = box(new BorderLayout(0,12),BG,0);
        JComboBox<Vehicle> vehicles = new JComboBox<>();
        vehicles.setPreferredSize(new Dimension(230,32));
        for (Vehicle v : lot.vehicles()) {
            if (!lot.parked(v.plate())) {
                vehicles.addItem(v);
                if (v.plate().equals(app.plate)) vehicles.setSelectedItem(v);
            }
        }
        JComboBox<String> bays = new JComboBox<>();
        for (String id : ParkingLot.BAYS)
            if (!lot.closed(id) && lot.at(id)==null) {
                bays.addItem(id);
                if (id.equals(app.bay)) bays.setSelectedItem(id);
            }
        JButton enter = button("Check in", () -> {
            Vehicle v = (Vehicle)vehicles.getSelectedItem();
            String id = (String)bays.getSelectedItem();
            lot.commit(copy -> copy.enter(v.plate(),id,Instant.now()));
            app.bay = id;
            app.plate = "";
            app.show(2);
        });
        enter.setEnabled(vehicles.getItemCount()>0 && bays.getItemCount()>0);
        panel.add(row(label("Vehicle",14,INK),vehicles,button("+ Register", () -> Registry.edit(app,null)),
                label("Bay",14,INK),bays,enter),BorderLayout.NORTH);
        JTable table = table("No vehicles parked.","Ticket","Plate","Type","Bay","Entry (MYT)");
        for (Visit v : lot.visits())
            if (v.active()) addRow(table,v.id(),v.vehicle().plate(),v.vehicle().type(),v.bay(),DATE.format(v.entry()));
        panel.add(scroll(table));
        String hint = bays.getItemCount()==0 ? "No free bays." : vehicles.getItemCount()==0 ?
                "Register a vehicle to check in." : "Select a parked vehicle to check out.";
        panel.add(row(button("Review & check out", () -> {
            app.ticket = (int)selected(table);
            app.show(3);
        }),label(hint,14,MUTED)),BorderLayout.SOUTH);
        return panel;
    }
}

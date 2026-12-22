package parkease;

import static parkease.UI.*;
import java.awt.*;
import javax.swing.*;

final class ParkingMap {
    static JPanel build(Main app) {
        ParkingLot lot = app.lot;
        JPanel body = box(new BorderLayout(18,18),BG,0);
        body.add(stats("Available",""+(lot.capacity()-lot.occupied()),"Occupied",""+lot.occupied(),
                "Maintenance",""+(ParkingLot.BAYS.size()-lot.capacity()),"Total bays",""+ParkingLot.BAYS.size()),BorderLayout.NORTH);
        JPanel map = box(new GridLayout(3,6,10,24),WHITE,18);
        for (String id : ParkingLot.BAYS) {
            Visit visit = lot.at(id);
            boolean off = lot.closed(id);
            String state = off ? "Closed" : visit == null ? "Free" : "In use";
            JButton b = button("<html><center><font size=5>"+id+"</font><br>"+state+"</center></html>",
                    () -> { app.bay = id; app.show(0); });
            b.setBackground(off ? BG : visit == null ? new Color(0xE1F7EB) : new Color(0xFFE9E6));
            b.setForeground(off ? MUTED : visit == null ? TEAL : RED);
            b.setBorder(BorderFactory.createLineBorder(id.equals(app.bay) ? INK : b.getBackground(),3,true));
            b.setToolTipText(visit == null ? state : visit.vehicle().toString());
            map.add(b);
        }
        body.add(map);
        JPanel side = box(new BorderLayout(),WHITE,20);
        side.setPreferredSize(new Dimension(255,0));
        JPanel info = box(new GridLayout(5,1),WHITE,0);
        String bay = app.bay;
        Visit current = lot.at(bay);
        info.add(label("SELECTED BAY",13,MUTED));
        info.add(label(bay,30,INK));
        JPanel actions = box(new GridLayout(0,1,0,10),WHITE,0);
        if (current != null) {
            info.add(label(current.vehicle().plate(),19,RED));
            info.add(label(current.vehicle().type()+"   /   #"+current.id(),14,INK));
            info.add(label(DATE.format(current.entry()),14,MUTED));
            actions.add(button("Review & check out", () -> { app.ticket = current.id(); app.show(3); }));
        } else {
            boolean closed = lot.closed(bay);
            info.add(label(closed ? "Under maintenance" : "Available",17,TEAL));
            if (!closed) actions.add(button("Check in here", () -> app.show(2)));
            JButton toggle = button(closed ? "Reopen bay" : "Close for maintenance", () -> {
                lot.commit(copy -> copy.toggle(bay));
                app.show(0);
            });
            toggle.setBackground(INK);
            actions.add(toggle);
        }
        side.add(info,BorderLayout.NORTH);
        side.add(actions,BorderLayout.SOUTH);
        body.add(side,BorderLayout.EAST);
        return body;
    }
}

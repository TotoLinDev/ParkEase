package parkease;

import static parkease.UI.*;
import java.awt.*;
import java.time.*;
import javax.swing.*;

final class Reports {
    static JPanel build(Main app) {
        JPanel panel = box(new BorderLayout(0,16),BG,0);
        ParkingLot lot = app.lot;
        JTable history = table("Completed stays will appear here after checkout.","Receipt","Plate","Bay","Entry (MYT)","Exit (MYT)","Method","Paid");
        history.getColumnModel().getColumn(3).setPreferredWidth(165);
        history.getColumnModel().getColumn(4).setPreferredWidth(165);
        long today = 0, total = 0;
        LocalDate date = LocalDate.now(ZONE);
        var visits = lot.visits();
        for (int i=visits.size()-1;i>=0;i--) {
            Visit v = visits.get(i);
            if (v.active()) continue;
            long amount = v.fee(v.exit());
            total += amount;
            if (v.exit().atZone(ZONE).toLocalDate().equals(date)) today += amount;
            addRow(history,v.id(),v.vehicle().plate(),v.bay(),DATE.format(v.entry()),DATE.format(v.exit()),v.payment(),"RM "+amount);
        }
        String usage = lot.capacity()==0 ? "Closed" : Math.round(100.0*lot.occupied()/lot.capacity())+"%";
        panel.add(stats("Revenue today","RM "+today,"All revenue","RM "+total,
                "Completed stays",""+history.getRowCount(),"Open bays in use",usage),BorderLayout.NORTH);
        panel.add(scroll(history));
        JButton receipt = button("View receipt", () -> Payments.receipt(app,visits.get((int)selected(history)-1)));
        receipt.setEnabled(history.getRowCount()>0);
        panel.add(row(receipt,label("Paid visits only. Maintenance bays are excluded from occupancy.",14,MUTED)),BorderLayout.SOUTH);
        return panel;
    }
}

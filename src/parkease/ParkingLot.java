package parkease;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.function.Consumer;

/** One snapshot for all screens. Only publish changes after a successful save. */
final class ParkingLot {
    static final List<String> BAYS = List.of("A01","A02","A03","A04","A05","A06",
            "B01","B02","B03","B04","B05","B06","C01","C02","C03","C04","C05","C06");
    private final Map<String, Vehicle> vehicles = new LinkedHashMap<>();
    private final Set<String> closed = new LinkedHashSet<>();
    private final List<Visit> visits = new ArrayList<>();
    private final Path file;

    ParkingLot(Path file) { this.file = file.toAbsolutePath(); }

    List<Vehicle> vehicles() { return List.copyOf(vehicles.values()); }
    List<Visit> visits() { return List.copyOf(visits); }
    boolean closed(String bay) { return closed.contains(bay); }
    int capacity() { return BAYS.size() - closed.size(); }
    int occupied() { return (int) visits.stream().filter(Visit::active).count(); }

    Visit at(String bay) {
        return visits.stream().filter(v -> v.active() && v.bay().equals(bay)).findFirst().orElse(null);
    }

    boolean parked(String plate) {
        return visits.stream().anyMatch(v -> v.active() && v.vehicle().plate().equals(plate));
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }

    void register(Vehicle v) {
        require(!vehicles.containsKey(v.plate()), "That plate is already registered.");
        vehicles.put(v.plate(), v);
    }

    void remove(String plate) {
        require(!parked(plate), "Check this vehicle out first.");
        require(vehicles.remove(plate) != null, "Vehicle not found.");
    }

    void toggle(String bay) {
        require(BAYS.contains(bay) && at(bay) == null, "Select an unoccupied bay.");
        if (!closed.remove(bay)) closed.add(bay);
    }

    void enter(String plate, String bay, Instant time) {
        require(vehicles.containsKey(plate), "Register this vehicle first.");
        require(!parked(plate), "Vehicle already parked.");
        require(BAYS.contains(bay) && !closed(bay) && at(bay) == null, "Bay unavailable.");
        visits.add(new Visit(visits.size()+1, vehicles.get(plate), bay, time, null, ""));
    }

    Visit pay(int id, Instant time, String method) {
        require(id > 0 && id <= visits.size(), "Ticket not found.");
        Visit v = visits.get(id-1);
        require(v.active(), "Ticket already paid.");
        require(List.of("Cash", "Card").contains(method), "Choose a payment method.");
        v.hours(time);
        Visit paid = new Visit(id, v.vehicle(), v.bay(), v.entry(), time, method);
        visits.set(id-1, paid);
        return paid;
    }

    void commit(Consumer<ParkingLot> change) {
        ParkingLot copy = new ParkingLot(file);
        copy.vehicles.putAll(vehicles);
        copy.closed.addAll(closed);
        copy.visits.addAll(visits);
        change.accept(copy);
        copy.save();
        vehicles.clear();
        vehicles.putAll(copy.vehicles);
        closed.clear();
        closed.addAll(copy.closed);
        visits.clear();
        visits.addAll(copy.visits);
    }

    // Fields are restricted to alphanumeric values and ISO timestamps.
    private void save() {
        List<String> rows = new ArrayList<>();
        rows.add("ParkEase,1");
        for (Vehicle v : vehicles.values()) rows.add("V," + v.plate() + "," + v.type());
        for (String bay : closed) rows.add("M," + bay);
        for (Visit v : visits)
            rows.add(String.join(",", "T", v.vehicle().plate(), v.vehicle().type(), v.bay(),
                    v.entry().toString(), v.active() ? "" : v.exit().toString(), v.payment()));
        try {
            Files.createDirectories(file.getParent());
            Path tmp = Files.createTempFile(file.getParent(), "lot", ".tmp");
            try {
                Files.write(tmp, rows);
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save to " + file + ". No changes made.", ex);
        }
    }

    static ParkingLot load(Path file) throws IOException {
        ParkingLot lot = new ParkingLot(file);
        if (Files.notExists(file)) return lot;
        List<String> rows = Files.readAllLines(file);
        try {
            require(rows.get(0).equals("ParkEase,1"), "Invalid version.");
            for (String row : rows.subList(1, rows.size())) {
                String[] f = row.split(",", -1);
                switch (f[0]) {
                    case "V" -> lot.register(Vehicle.create(f[1], f[2]));
                    case "M" -> {
                        require(f.length == 2 && BAYS.contains(f[1]) && lot.at(f[1]) == null,
                                "Invalid maintenance bay.");
                        // Each row describes a closed bay, even if the row is repeated.
                        lot.closed.add(f[1]);
                    }
                    case "T" -> {
                        require(f.length == 7 && BAYS.contains(f[3]), "Invalid ticket.");
                        Instant start = Instant.parse(f[4]);
                        Vehicle v = Vehicle.create(f[1], f[2]);
                        if (f[5].isEmpty()) {
                            require(f[6].isEmpty() && lot.vehicles.get(f[1]).type().equals(f[2]), "Invalid entry.");
                            lot.enter(f[1], f[3], start);
                        } else {
                            // A paid ticket retains its original vehicle even after deregistration.
                            int id = lot.visits.size()+1;
                            lot.visits.add(new Visit(id, v, f[3], start, null, ""));
                            lot.pay(id, Instant.parse(f[5]), f[6]);
                        }
                    }
                    default -> throw new IllegalArgumentException();
                }
            }
        } catch (RuntimeException e) {
            throw new IOException("Invalid parking data. Original file preserved at " + file, e);
        }
        return lot;
    }
}

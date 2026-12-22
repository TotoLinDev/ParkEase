package parkease;

import java.nio.file.*;
import java.time.Instant;
import java.io.IOException;
import java.util.Comparator;

public final class ParkingTest {
    private static int checks;
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Failed check "+(checks+1));
        checks++;
    }
    private static void reject(Runnable operation) {
        try { operation.run(); throw new AssertionError("Expected rejection"); }
        catch (IllegalArgumentException expected) { checks++; }
    }
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("parkease-test");
        try {
            Path file = dir.resolve("parking.csv");
            ParkingLot p = ParkingLot.load(file);
            Instant start = Instant.parse("2026-12-22T15:00:00Z");
            check(p.capacity()==18 && p.occupied()==0);
            reject(() -> new Car("  "));
            reject(() -> new Car("XYZ"));
            reject(() -> new Car("X,123"));
            p.commit(l -> {
                l.register(new Car("a 01"));
                l.register(new Motorcycle("V8"));
                l.toggle("C06");
                l.enter("A01","B01",start);
            });
            check(p.capacity()==17 && p.at("A01")==null && p.parked("A01"));
            reject(() -> p.register(new Motorcycle("A01")));
            reject(() -> p.toggle("B01"));
            reject(() -> p.remove("A01"));
            reject(() -> p.enter("A01","B02",start));
            reject(() -> p.enter("V8","B01",start));
            reject(() -> p.enter("V8","C06",start));
            reject(() -> p.enter("X9","A01",start));
            reject(() -> p.commit(l -> { l.remove("V8"); l.register(new Car("A01")); }));
            check(p.vehicles().size()==2);
            Visit v = p.at("B01");
            check(v.fee(start)==2);
            check(v.fee(start.plusSeconds(3600))==2);
            check(v.fee(start.plusSeconds(3600).plusNanos(1))==4);
            reject(() -> p.pay(1,start.minusSeconds(1),"Cash"));
            reject(() -> p.pay(1,start,"Other"));
            p.commit(l -> {
                l.pay(1,start.plusSeconds(3601),"Card");
                l.remove("A01");
                l.enter("V8","B01",start.plusSeconds(3700));
            });
            reject(() -> p.pay(1,start,"Cash"));
            ParkingLot restored = ParkingLot.load(file);
            check(restored.closed("C06") && restored.occupied()==1);
            check(restored.visits().get(0).vehicle().plate().equals("A01"));
            check(restored.at("B01").fee(start.plusSeconds(7301))==2);
            restored.commit(l -> { l.pay(2,start.plusSeconds(7400),"Cash"); l.toggle("C06"); });
            check(ParkingLot.load(file).occupied()==0);
            for (String bay : ParkingLot.BAYS) restored.toggle(bay);
            check(restored.capacity()==0);
            Files.writeString(file,"ParkEase,1\nM,A01\nM,A01\n");
            ParkingLot duplicate = ParkingLot.load(file);
            check(duplicate.closed("A01") && duplicate.capacity()==17);
            duplicate.commit(l -> l.register(new Car("V123")));
            check(Files.readAllLines(file).stream().filter("M,A01"::equals).count()==1);
            reject(() -> duplicate.enter("V123","A01",start));
            duplicate.commit(l -> l.toggle("A01"));
            check(!ParkingLot.load(file).closed("A01"));
            Files.writeString(file,"bad data");
            try { ParkingLot.load(file); throw new AssertionError(); }
            catch (IOException expected) { check(Files.readString(file).equals("bad data")); }
            System.out.println(checks+" checks passed");
        } finally {
            try (var paths = Files.walk(dir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
}

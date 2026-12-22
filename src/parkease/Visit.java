package parkease;

import java.time.*;

record Visit(int id, Vehicle vehicle, String bay, Instant entry, Instant exit, String payment) {
    boolean active() { return exit == null; }

    long hours(Instant end) {
        Duration elapsed = Duration.between(entry, end);
        if (elapsed.isNegative()) throw new IllegalArgumentException("Check the computer clock.");
        long whole = elapsed.toHours();
        return Math.max(1, whole + (elapsed.minusHours(whole).isZero() ? 0 : 1));
    }

    long fee(Instant end) { return hours(end) * vehicle.hourlyRate(); }
}

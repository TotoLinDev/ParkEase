package parkease;

import java.util.Locale;

abstract class Vehicle {
    private final String plate;

    Vehicle(String input) {
        plate = normalize(input);
        if (!plate.matches("(?=.*[A-Z])(?=.*[0-9])[A-Z0-9]{2,12}"))
            throw new IllegalArgumentException("Enter 2–12 letters and digits, e.g. WXY 1234.");
    }

    static String normalize(String input) {
        return input.replace(" ", "").toUpperCase(Locale.ROOT);
    }

    static Vehicle create(String plate, String type) {
        return switch (type) {
            case "Car" -> new Car(plate);
            case "Motorcycle" -> new Motorcycle(plate);
            default -> throw new IllegalArgumentException("Unknown vehicle type.");
        };
    }

    String plate() { return plate; }
    abstract int hourlyRate();
    abstract String type();

    public String toString() { return plate + "  ·  " + type(); }
}

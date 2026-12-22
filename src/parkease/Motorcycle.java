package parkease;

final class Motorcycle extends Vehicle {
    Motorcycle(String plate) { super(plate); }

    @Override int hourlyRate() { return 1; }
    @Override String type() { return "Motorcycle"; }
}

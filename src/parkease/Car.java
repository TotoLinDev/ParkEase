package parkease;

final class Car extends Vehicle {
    Car(String plate) { super(plate); }

    @Override int hourlyRate() { return 2; }
    @Override String type() { return "Car"; }
}

# ParkEase — Smart Parking Management System

A single parking attendant manages 18 shared bays, vehicle arrivals, checkout and paid visits. All screens use Java Swing. No database, network, third-party libraries or preloaded records are required.

## Run

In IntelliJ IDEA, choose File → Open and select the extracted ParkEase directory. Select JDK 21 under File → Project Structure → Project if prompted. Open src/parkease/Main.java and run Main.main(). The same source also works on JDK 17.

For the required Eclipse project hand-in, keep .classpath, .project, .settings and src together. In Eclipse choose File → Import → General → Existing Projects into Workspace. Select the extracted ParkEase folder and finish. Run src/parkease/Main.java as a Java Application. If Eclipse requests a runtime, select an installed JDK 17 or 21 under Java Build Path. The source is UTF-8.

For the packaged build, run `java -jar ParkEase.jar` from this folder. After editing code, run Main in your IDE to use your changes. Only one copy should run at a time.

## Walkthrough

1. **Parking map** — Select B02, close it for maintenance, verify the counts, then reopen it. Select A01 and choose Check in here.
2. **Vehicles** — Use + Register to enter WXY 1234 as a car. The Vehicles tab also supports search, edit and removal. A vehicle must be off site before editing or removal.
3. **Entry & exit** — Check in to A01. Confirm the new ticket and the occupied map tile. Select the visit and choose Review & check out.
4. **Payments** — Choose Review payment. Cancel once to verify the bay stays occupied. Review again and confirm the simulated cash or card payment. The quote locks the exit time at review. Cars cost RM 2 and motorcycles RM 1 per started hour, minimum one hour. No money is transferred.
5. **Reports** — Select the paid visit and open its receipt. Review total revenue, today's payments and current occupancy among serviceable bays. Reopen the program to verify persistence.

Each feature corresponds to one class (ParkingMap, Registry, Gate, Payments, Reports). ParkingLot encapsulates the shared collections and commits changes to a local CSV snapshot. A Visit keeps an immutable Vehicle reference. Car and Motorcycle override Vehicle.hourlyRate(), so Visit.fee() uses polymorphism. Times display in Malaysia time.

Data is created automatically in ParkEaseData under the current user's home folder. Keep parking.csv when moving data to another machine. Close the application before copying it. The lock file holds no records.

## Tests

Run ParkingTest as a Java Application to check validation, state changes, pricing boundaries, persistence and error handling using a temporary directory. Test output goes to the IDE console. The application itself uses only GUI controls.

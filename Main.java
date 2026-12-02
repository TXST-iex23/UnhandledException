import common.BookingManager;
import common.features.Inventory;
import common.features.vehicles.Car;
import common.features.vehicles.Motorcycle;
import gui.GraphicUI;

/**
 * Provides the entry point that prepares sample vehicles and starts the
 * Swing interface. Rental rules remain in application classes such as
 * {@link common.BookingManager} and {@link common.features.Inventory}.
 */
public class Main{
    /** Prevents creating an instance of this static entry-point class. */
    private Main(){ }

    /**
     * Builds the starting inventory and launches the Swing window.
     *
     * @param args command-line arguments; this program does not use them
     */
    public static void main(String[] args){
        // Inventory owns the sample vehicles, which share common Vehicle behavior.
        Inventory inventory = new Inventory("Main Office");
        inventory.addVehicle(new Car(2022, "Toyota", "Camry","C"));
        inventory.addVehicle(new Car(2023, "Honda", "Civic","C"));
        inventory.addVehicle(new Motorcycle(2024, "Honda", "Rebel","M"));

        // The GUI receives one manager so every panel uses the same inventory and bookings.
        GraphicUI gui = new GraphicUI(new BookingManager(inventory));
        // GraphicUI creates and displays its JFrame on Swing's event-dispatch thread.
        gui.run();
    }
}

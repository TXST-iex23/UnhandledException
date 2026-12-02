package common.features;

import common.features.vehicles.*;
import java.util.ArrayList;

/** Starts immediate rentals and records returns in the shared booking history. */
public class Rent{
    /** Active and completed rentals for the manager's inventory. */
    private ArrayList<Booking> rentals;
    /** Date used to record rental and return history messages. */
    private Date currentDate = Date.today();


// CONSTRUCTORS ---------------------------------------------------------------------------------

    /**
     * Connects the rental service to the booking list shared by the manager.
     *
     * @param inventory inventory associated with this rental service
     * @param rentals shared list that stores rentals and reservations
     */
    public Rent(Inventory inventory, ArrayList<Booking> rentals) {
        // The manager checks inventory membership and availability before this service is called.
        this.rentals = rentals;
    }

// PUBLIC METHODS -------------------------------------------------------------------------------

    /**
     * Completes the active rental for a vehicle and records its return.
     *
     * @param asset the vehicle being returned
     * @return the completed rental, or {@code null} if there is no active rental
     */
    public Booking returnVehicle(Vehicle asset){
        // A missing vehicle cannot match any active booking.
        if(asset == null){ return null; }
        // Mark the existing rental complete instead of deleting its history.
        for(Booking rental : rentals){
            if(rental.isActive() && rental.getVehicle() == asset){
                rental.markReturned();
                asset.record(currentDate.getDate() + ": " + asset.getID() +
                    " was returned by " + rental.getRenter().getName() + ".");
                return rental;
            }
        }
        return null;
    }

    /**
     * Records a rental after BookingManager has checked inventory and availability.
     * A successful rental is saved and written to the vehicle's history.
     *
     * @param asset the vehicle to rent
     * @param renter the customer renting it
     * @param duration the rental length in days; must be positive
     * @return the new rental, or {@code null} if the request is invalid or unavailable
     */
    public Booking rentVehicle(Vehicle asset, Renter renter, int duration){
        // Basic argument checks prevent invalid data from reaching the Booking constructor.
        if(asset == null || renter == null || duration <= 0){ return null; }
        Booking rental = new Booking(asset, renter, currentDate, duration);
        rentals.add(rental);
        // The vehicle stays in inventory; its active rental makes it unavailable.
        asset.record(currentDate.getDate() + ": " + asset.getID() + " was rented by " +
            renter.getName() + " for " + duration + " days.");
        return rental;
    }

}

package common;

import common.features.*;
import common.features.vehicles.*;
import java.util.ArrayList;

/**
 * Coordinates inventory, rental, and reservation operations for one location.
 * The console menu and Swing panels use this class to reach the same backend.
 */
public class BookingManager {
    /** The location's vehicle collection and shared booking records. */
    private Inventory inventory;
    /** Creates and completes immediate rentals. */
    private Rent rent;
    /** Checks availability and manages future reservations. */
    private Reserve rsvd;
    /** Shared rental and reservation history for this location. */
    private ArrayList<Booking> bookings = new ArrayList<>();
    /** The date used for immediate rental availability checks. */
    private Date currentDate = Date.today();

    // CONSTRUCTORS ------------------------------------------------------------------

    /** Begins the manager with an empty inventory and its booking services. */
    public BookingManager() {
        inventory = new Inventory();
        bookings = inventory.getBookingRecords();
        rent = new Rent(inventory, bookings);
        rsvd = new Reserve(inventory, bookings);
    }

    /**
     * Connects the manager to an existing inventory and its booking services.
     *
     * @param inventory the vehicles and booking records owned by the lot
     */
    public BookingManager(Inventory inventory) {
        this.inventory = inventory;
        bookings = inventory.getBookingRecords();
        rent = new Rent(inventory,bookings);
        rsvd = new Reserve(inventory,bookings);
    }


    // PUBLIC METHODS -------------------------------------------------------------------
    // INVENTORY METHODS <><><><><><><><<><><><><><><><><><><><><><><><><><><><><><<><><>

    /** Returns the name of the vehicle lot.
     * @return the location name
     */
    public String getLotName(){ return inventory.getLotName(); }

    /** Changes the name of the vehicle lot.
     * @param agencyLocation the new location name
     */
    public void setLotName(String agencyLocation){ inventory.setLotName(agencyLocation); }

    /** Returns the vehicle object associated with the provided id.
     *
     * @param identifier the ID associated with a vehicle
     * @return the matching vehicle, or {@code null} when no vehicle matches
     */
    public Vehicle find(String identifier){ return inventory.findVehicle(identifier); }

    /** Adds a vehicle into the vehicle lots inventory.
     *
     * @param asset the vehicle to add to inventory
     */
    public void add(Vehicle asset){ inventory.addVehicle(asset); }

    /** Remove a vehicle from the vehicle lots inventory.
     *
     * @param identifier the ID of the vehicle to remove; rented or reserved vehicles remain
     */
    public void remove(String identifier){
        Vehicle asset = inventory.findVehicle(identifier);
        boolean isRsvd = false;
        for(Booking booking : bookings){
            if(booking.getVehicle() == asset && booking.getLifecycleState() == Booking.Status.RESERVED){
                isRsvd = true;
                break;
            }
        }
        if(rsvd.isAvailableForPeriod(asset,currentDate,1) && !isRsvd){ inventory.removeVehicle(identifier); }
    }

    /** Returns a list of the lot's owned vehicles.
     * @return the inventory's vehicle list
     */
    public ArrayList<Vehicle> list(){ return  inventory.list(); }

    /** Imports a list of vehicle to replace the lots inventory.
     *
     * @param lotStock the replacement list of vehicles
     */
    public void importList(ArrayList<Vehicle> lotStock){ inventory.importList(lotStock); }


    // RENT METHODS <><><><><><><><<><><><><><><><><><><><><><><><><>

    /** Rents a vehicle out to customer for a predetermined number of days.
     *
     * @param asset the vehicle being rented
     * @param renter the customer making the rental
     * @param duration the rental length in days
     * @return the new booking, or {@code null} when the request is invalid or unavailable
     */
    public Booking rentVehicle(Vehicle asset, Renter renter, int duration) {
        if(asset == null || renter == null || duration <= 0){ return null; }
        String identifier = asset.getID();
        if(identifier == null || inventory.findVehicle(identifier) != asset ||
        !rsvd.isAvailableForPeriod(asset, currentDate, duration)) { return null; }
        return rent.rentVehicle(asset,renter,duration);
    }

    /** Returns a vehicle that has been rented out.
     *
     * @param identifier the ID of the vehicle being returned
     * @return the completed booking, or {@code null} when no active rental exists
     */
    public Booking returnVehicle(String identifier){
        Vehicle asset = inventory.findVehicle(identifier);
        // An unknown ID cannot have an active rental in this inventory.
        if(asset == null){ return null; }
        return rent.returnVehicle(asset);
    }


    // RESERVE METHODS <><><><><><><><<><><><><><><><><><><><><><><><><>

    /** Returns a list of the vehicles not currently rented out or reserved.
     * @return available vehicles
     */
    public ArrayList<Vehicle> availableVehicles(){ return rsvd.getAvailableVehicles(); }

    /** Indicates if a specific vehicle is currently available.
     *
     * @param identifier the vehicle ID to check
     * @return {@code true} when the vehicle is available today
     */
    public boolean isAvailable(String identifier){
        Vehicle asset = inventory.findVehicle(identifier);
        return rsvd.isAvailableForPeriod(asset, currentDate, 1); }

    /** Returns a list of the vehicles currently rented out.
     * @return active rental bookings
     */
    public ArrayList<Booking> activeRentals(){ return rsvd.getActiveRentals(); }

    /** Returns a list of the vehicles currently reserved for rental.
     * @return pending reservation bookings
     */
    public ArrayList<Booking> reservations(){ return rsvd.getReservations(); }

    /** Indicates if a specific vehicle will available at a future date.
     *
     * @param identifier the vehicle ID to check
     * @param pickupDate the first requested rental date
     * @param duration the number of occupied days
     * @return {@code true} when the vehicle is free for the entire period
     */
    public boolean willBeAvailable(String identifier, Date pickupDate, int duration){
        Vehicle asset = inventory.findVehicle(identifier);
        return rsvd.isAvailableForPeriod(asset, pickupDate, duration);
    }

    /** Makes the reservation for a future rental.
     *
     * @param identifier the vehicle ID to reserve
     * @param renter the person making the reservation
     * @param pickupDate the first requested rental date
     * @param duration the number of occupied days
     * @return the new reservation, or {@code null} when the request is invalid or unavailable
     */
    public Booking reserve(String identifier, Renter renter, Date pickupDate, int duration){
            Vehicle asset = inventory.findVehicle(identifier);
            return rsvd.reserveVehicle(asset, renter, pickupDate, duration);
        }

    /** Cancels a previously made reservation for a future rental.
     *
     * @param reservationID the ID of the pending reservation
     * @return {@code true} when the reservation was cancelled
     */
    public boolean cancelReservation(String reservationID){ return rsvd.cancelReservation(reservationID); }

    /** Rents out a vehicle that was previously reserved.
     *
     * @param reservationID the ID of the reservation to activate
     * @return the active booking, or {@code null} when activation is not allowed
     */
    public Booking activate(String reservationID){ return rsvd.activateReservation(reservationID); }

    /** Returns vehicles free for the complete requested period.
     * @param pickupDate the first requested rental date
     * @param duration the number of occupied days
     * @return vehicles available throughout that period
     */
    public ArrayList<Vehicle> getAvailableVehicles(Date pickupDate, int duration)
        { return rsvd.getAvailableVehicles(pickupDate, duration); }


    // ADDITIONAL METHODS <><><><><><><><<><><><><><><><><><><><><><><><><>

    /** Returns the inventory associated with this manager.
     * @return the shared inventory object
     */
    public Inventory getInventory(){
        return inventory;
    }
}

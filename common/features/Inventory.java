package common.features;

import common.features.vehicles.*;
import java.util.ArrayList;

/** Manages the vehicles at a rental location and keeps record of inventory changes. */
public class Inventory{
    /** The human-readable location name for this inventory. */
    private String agencyLocation;
    /** Vehicles currently owned by this location. */
    private ArrayList<Vehicle> lotStock;
    /** Rental and reservation records associated with this inventory. */
    private ArrayList<Booking> bookingRecords = new ArrayList<>();
    /** Date used to add dated messages to vehicle history. */
    private Date currentDate = Date.today();


    // CONSTRUCTORS ---------------------------------------------------------------------
    /** Creates an inventory with the default location name. */
    public Inventory() {
        agencyLocation = "Unnamed Lot";
        lotStock = new ArrayList<>();
    }

    /** Creates an unnamed lot with an existing vehicle list.
     * @param lotStock the list of vehicles to manage
     */
    public Inventory(ArrayList<Vehicle> lotStock) {
        agencyLocation = "Unnamed Lot";
        this.lotStock = lotStock;
        }

    /** Creates a named rental lot with an empty inventory.
     * @param lotLocation the name of the rental location
     */
    public Inventory(String lotLocation) {
        agencyLocation = lotLocation;
        lotStock = new ArrayList<>();
    }

    /** Creates a named rental lot with an existing vehicle list.
     * @param lotLocation the name of the rental location
     * @param lotStock the list of vehicles to manage
     */
    public Inventory(String lotLocation, ArrayList<Vehicle> lotStock) {
        agencyLocation = lotLocation;
        this.lotStock = lotStock;
    }


    // PRIVATE METHODS ------------------------------------------------------------------
    /**
     * Finds the list position of a vehicle ID, ignoring surrounding spaces.
     *
     * @param identifier the vehicle ID to search for
     * @return the vehicle's index, or {@code -1} when the ID is invalid or absent
     */
        private int getIndexByID(String identifier){
        if(identifier == null){ return -1; }
        String searchID = identifier.trim();
        if(searchID.isEmpty()){ return -1; }
        int cnt = lotStock.size();
        // Search each vehicle because the inventory is stored in a simple list.
        for(int i = 0; i < cnt; i++){
            if(searchID.equals(lotStock.get(i).getID())){ return i; }
        }
        return -1;
    }

    /**
     * Checks whether the exact vehicle object is already in the inventory.
     * Reference equality is used because two distinct cars may have identical details.
     *
     * @param asset the vehicle object to check
     * @return {@code true} if this object is already present
     */
    private boolean findVehicleByObject(Vehicle asset){
        for(Vehicle vehicle : lotStock){
            if(vehicle == asset){ return true; }
        }
        return false;
    }

    // PUBLIC METHODS -------------------------------------------------------------------
    /**
     * Finds a vehicle by its ID.
     *
     * @param identifier the ID to search for; surrounding spaces are ignored
     * @return the matching vehicle, or {@code null} if no vehicle matches
     */
    public Vehicle findVehicle(String identifier){
        int index = getIndexByID(identifier);
        if(index < 0){ return null; }
        return lotStock.get(index);
    }

    /**
     * Adds a vehicle and records the addition in its history.
     * Duplicate IDs, duplicate vehicle objects, and null vehicles are ignored
     * so the inventory stays consistent.
     *
     * @param asset the vehicle to add
     */
    public void addVehicle(Vehicle asset){
        // Reject bad input before changing the vehicle or its history.
        if(asset == null){ return; }
        String vehicleID = asset.getID();
        // A vehicle ID and vehicle object should each appear only once here.
        if(getIndexByID(vehicleID) >= 0 || findVehicleByObject(asset)){ return; }
        asset.setID(vehicleID);
        asset.record(currentDate.getDate() + ": " + vehicleID + " was added to the inventory.");
        lotStock.add(asset);
    }

    /**
     * Removes the vehicle with the supplied ID and records the removal.
     * Callers such as {@link common.BookingManager} must first ensure it can be removed.
     *
     * @param identifier the ID of the vehicle to remove
     */
    public void removeVehicle(String identifier){
        int index = getIndexByID(identifier);
        // The manager checks rental and reservation status before calling this method.
        lotStock.get(index).record(currentDate.getDate() + ": " + identifier +
            " was removed from the inventory.");
        lotStock.remove(index);
    }

    /**
     * Returns the list of vehicles on the lot.
     *
     * @return the mutable list of vehicles on the lot
     */
    public ArrayList<Vehicle> list(){ return lotStock; }

    /** Returns the booking records shared by BookingManager instances for this lot.
     * @return the mutable list of this inventory's bookings
     */
    public ArrayList<Booking> getBookingRecords(){ return bookingRecords; }

    /** Replaces the current inventory list.
     * @param lotStock the new list of vehicles
     */
    public void importList(ArrayList<Vehicle> lotStock){ this.lotStock = lotStock; }


    /** Changes the name of the rental lot.
     * @param agencyLocation new name for the lot
     */
    public void setLotName(String agencyLocation){ this.agencyLocation = agencyLocation; }

    /**
     * Returns the name of the rental lot.
     *
     * @return the name of the rental location
     */
    public String getLotName(){ return agencyLocation; }

}

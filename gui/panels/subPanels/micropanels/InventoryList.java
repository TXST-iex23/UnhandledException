package gui.panels.subPanels.micropanels;

import common.BookingManager;
import common.features.vehicles.Vehicle;
import gui.panels.subPanels.DataPanel;
import java.awt.Dimension;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;

/** Displays the actual lot inventory and allows an available vehicle to be removed. */
public class InventoryList extends DataPanel{
    /** Backend that supplies and removes vehicles. */
    private final BookingManager manager;
    /** Callback that refreshes other panels after an inventory change. */
    private final Runnable onChange;
    /** Swing list containing the readable vehicle rows. */
    private final JList<String> list;
    /** Vehicle objects corresponding to the currently displayed rows. */
    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    /** Creates an inactive list for layouts that do not supply a manager. */
    public InventoryList(){ this(null, null); }

    /** Creates the list and connects it to the shared inventory backend.
     * @param manager backend that owns the vehicles
     * @param onChange callback used to refresh displayed data
     */
    public InventoryList(BookingManager manager, Runnable onChange){
        super();
        this.manager = manager;
        this.onChange = onChange == null ? () -> { } : onChange;
        list = new JList<>();
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroller = new JScrollPane(list);
        scroller.setPreferredSize(new Dimension(390, 340));
        midLevelPanel.add(scroller);

        JButton removeButton = new JButton("REMOVE SELECTED VEHICLE");
        // The listener delegates the selected-row work to a method below.
        removeButton.addActionListener(event -> removeSelectedVehicle());
        bottomLevelPanel.add(removeButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
        refreshList();
    }

    /** Rebuilds the visible rows from the current inventory.
     * The parallel vehicle list lets a selected row map back to its object.
     */
    public void refreshList(){
        vehicles = manager == null ? new ArrayList<>() : manager.list();
        String[] rows = new String[vehicles.size()];
        for(int i = 0; i < vehicles.size(); i++){
            rows[i] = vehicleDescription(vehicles.get(i));
        }
        list.setListData(rows);
    }

    /** Formats one vehicle for display.
     * @param vehicle vehicle whose details are shown
     * @return a row containing its ID, year, make, and model
     */
    private String vehicleDescription(Vehicle vehicle){
        return vehicle.getID() + " | " + vehicle.getYear() + " " +
            vehicle.getMaker() + " " + vehicle.getModel();
    }

    /** Sends the selected vehicle ID to BookingManager and reports rejected removal. */
    private void removeSelectedVehicle(){
        int index = list.getSelectedIndex();
        if(index < 0 || index >= vehicles.size()){
            JOptionPane.showMessageDialog(dataPanel, "Select a vehicle to remove.",
                "Vehicle required", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String id = vehicles.get(index).getID();
        // BookingManager applies rental and reservation rules before removing it.
        manager.remove(id);
        if(manager.find(id) != null){
            JOptionPane.showMessageDialog(dataPanel,
                "The vehicle is rented, reserved, or could not be removed.",
                "Removal rejected", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Update every screen only after the vehicle has left the inventory.
        onChange.run();
    }
}

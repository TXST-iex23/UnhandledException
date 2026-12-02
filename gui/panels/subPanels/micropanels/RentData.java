package gui.panels.subPanels.micropanels;

import common.BookingManager;
import common.features.Booking;
import common.features.vehicles.Vehicle;
import gui.panels.subPanels.DataPanel;
import java.awt.Dimension;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Displays active rentals and returns the selected vehicle through BookingManager. */
public class RentData extends DataPanel{
    /** Backend used to read active rentals and complete returns. */
    private final BookingManager manager;
    /** Callback that refreshes all lists after a return. */
    private final Runnable onChange;
    /** Swing list containing current rental details. */
    private final JList<String> list;
    /** Optional vehicle ID input when no list row is selected. */
    private final JTextField vehicleID = new JTextField(12);
    /** Booking objects matching the currently displayed rows. */
    private ArrayList<Booking> rentals = new ArrayList<>();

    /** Creates an inactive panel for layouts that do not supply a manager. */
    public RentData(){ this(null, null); }

    /** Builds the active-rental display and return control.
     * @param manager backend that stores rentals
     * @param onChange callback used to refresh displayed data
     */
    public RentData(BookingManager manager, Runnable onChange){
        super();
        this.manager = manager;
        this.onChange = onChange == null ? () -> { } : onChange;
        list = new JList<>();
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroller = new JScrollPane(list);
        scroller.setPreferredSize(new Dimension(390, 340));
        midLevelPanel.add(new JLabel("Active rentals (select one to return):"));
        midLevelPanel.add(scroller);
        topLevelPanel.add(new JLabel("Vehicle ID"));
        topLevelPanel.add(vehicleID);

        JButton returnButton = new JButton("RETURN VEHICLE");
        // The listener delegates return handling to a method that validates the selected ID.
        returnButton.addActionListener(event -> returnVehicle());
        bottomLevelPanel.add(returnButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
        refreshList();
    }

    /** Rebuilds rows from active bookings, including each booking's calculated total. */
    public void refreshList(){
        rentals = manager == null ? new ArrayList<>() : manager.activeRentals();
        String[] rows = new String[rentals.size()];
        for(int i = 0; i < rentals.size(); i++){
            Booking booking = rentals.get(i);
            Vehicle vehicle = booking.getVehicle();
            rows[i] = vehicle.getID() + " | " + vehicle.getMaker() + " " + vehicle.getModel() +
                " | renter: " + booking.getRenter().getName() + " | days: " + booking.getDuration() +
                " | total: $" + String.format("%.2f", booking.getTotalCharge());
        }
        list.setListData(rows);
    }

    /** Finds the chosen rental and asks BookingManager to complete its return. */
    private void returnVehicle(){
        int index = list.getSelectedIndex();
        String id = index >= 0 && index < rentals.size()
            ? rentals.get(index).getVehicle().getID() : vehicleID.getText().trim();
        if(id.isEmpty()){
            JOptionPane.showMessageDialog(dataPanel, "Select an active rental or enter a vehicle ID.",
                "Vehicle required", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // The manager and Rent service change the booking state and record the return.
        Booking returned = manager.returnVehicle(id);
        if(returned == null){
            JOptionPane.showMessageDialog(dataPanel, "No active rental was found for " + id + ".",
                "Return rejected", JOptionPane.ERROR_MESSAGE);
            return;
        }
        vehicleID.setText("");
        JOptionPane.showMessageDialog(dataPanel, "Vehicle " + id + " returned successfully.");
        // Refresh the active list and make the returned vehicle available again in the GUI.
        onChange.run();
    }
}

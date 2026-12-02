package gui.panels.subPanels.micropanels;

import common.BookingManager;
import common.features.Booking;
import common.features.Date;
import common.features.Renter;
import common.features.vehicles.Vehicle;
import gui.panels.subPanels.DataPanel;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Lists vehicles and creates date-based reservations through BookingManager. */
public class ReserveList extends DataPanel{
    /** Backend used to validate availability and create reservations. */
    private final BookingManager manager;
    /** Callback that refreshes reservation and inventory displays after a change. */
    private final Runnable onChange;
    /** Swing list containing the vehicles that can be selected for a reservation. */
    private final JList<String> list;
    /** Renter's first name input. */
    private final JTextField firstName = new JTextField(9);
    /** Renter's last name input. */
    private final JTextField lastName = new JTextField(9);
    /** Pickup date input in month/day/year format. */
    private final JTextField pickupDate = new JTextField("MM/DD/YYYY", 10);
    /** Reservation duration input, defaulting to one day. */
    private final JTextField duration = new JTextField("1", 4);
    /** Vehicle objects corresponding to the visible list rows. */
    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    /** Creates an inactive list for layouts that do not supply a manager. */
    public ReserveList(){ this(null, null); }

    /** Builds the vehicle list and reservation input form.
     * @param manager backend that checks dates and creates reservations
     * @param onChange callback used to refresh displayed data
     */
    public ReserveList(BookingManager manager, Runnable onChange){
        super();
        this.manager = manager;
        this.onChange = onChange == null ? () -> { } : onChange;
        list = new JList<>();
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        // Keep the vehicle choices scrollable when inventory grows.
        JScrollPane scroller = new JScrollPane(list);
        scroller.setPreferredSize(new Dimension(390, 245));
        midLevelPanel.add(scroller);

        JPanel fields = new JPanel(new GridLayout(0, 2, 5, 5));
        fields.add(new JLabel("Renter first name"));
        fields.add(firstName);
        fields.add(new JLabel("Renter last name"));
        fields.add(lastName);
        fields.add(new JLabel("Pickup date (MM/DD/YYYY)"));
        fields.add(pickupDate);
        fields.add(new JLabel("Rental days"));
        fields.add(duration);
        topLevelPanel.add(fields);

        JButton reserveButton = new JButton("RESERVE SELECTED VEHICLE");
        // The listener reads the form and sends a valid request to BookingManager.
        reserveButton.addActionListener(event -> reserveSelectedVehicle());
        bottomLevelPanel.add(reserveButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
        refreshList();
    }

    /** Re-reads inventory and refreshes the vehicle choices shown in this panel. */
    public void refreshList(){
        vehicles = manager == null ? new ArrayList<>() : manager.list();
        String[] rows = new String[vehicles.size()];
        for(int i = 0; i < vehicles.size(); i++){
            Vehicle vehicle = vehicles.get(i);
            rows[i] = vehicle.getID() + " | " + vehicle.getYear() + " " + vehicle.getMaker() +
                " " + vehicle.getModel() + " | $" +
                String.format("%.2f/day", vehicle.calculateRentalCost(1));
        }
        list.setListData(rows);
    }

    /** Validates the renter, date, and duration before requesting a reservation. */
    private void reserveSelectedVehicle(){
        int index = list.getSelectedIndex();
        if(index < 0 || index >= vehicles.size()){
            showError("Select a vehicle to reserve.");
            return;
        }
        String first = firstName.getText().trim();
        String last = lastName.getText().trim();
        if(first.isEmpty() || last.isEmpty()){
            showError("Enter the renter's first and last name.");
            return;
        }

        Date date;
        int days;
        try{
            // Split into three required pieces so missing month, day, or year is rejected.
            String[] parts = pickupDate.getText().trim().split("/", -1);
            if(parts.length != 3){ throw new IllegalArgumentException(); }
            int month = Integer.parseInt(parts[0].trim());
            int day = Integer.parseInt(parts[1].trim());
            int year = Integer.parseInt(parts[2].trim());
            date = new Date(year, month, day);
            days = Integer.parseInt(duration.getText().trim());
            if(days <= 0){ throw new IllegalArgumentException(); }
        } catch(IllegalArgumentException exception){
            showError("Enter a valid date as MM/DD/YYYY and a positive number of rental days.");
            return;
        }

        // The manager performs the final date-conflict check before creating the booking.
        Vehicle vehicle = vehicles.get(index);
        if(!manager.willBeAvailable(vehicle.getID(), date, days)){
            showError("That vehicle is unavailable for the selected dates.");
            return;
        }
        Booking booking = manager.reserve(vehicle.getID(), new Renter(first, last), date, days);
        if(booking == null){
            showError("The reservation could not be created.");
            onChange.run();
            return;
        }
        JOptionPane.showMessageDialog(dataPanel,
            "Reservation " + booking.getReservationID() + " created for " + vehicle.getID() + ".");
        // Refresh the pending-reservation list after the backend accepts the request.
        onChange.run();
    }

    /** Displays why the reservation request was rejected.
     * @param message validation or availability explanation
     */
    private void showError(String message){
        JOptionPane.showMessageDialog(dataPanel, message, "Reservation not completed",
            JOptionPane.ERROR_MESSAGE);
    }
}

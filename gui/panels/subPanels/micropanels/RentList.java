package gui.panels.subPanels.micropanels;

import common.BookingManager;
import common.features.Booking;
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

/** Lists available vehicles and sends a selected rental request to BookingManager. */
public class RentList extends DataPanel{
    /** Backend used to check availability and start rentals. */
    private final BookingManager manager;
    /** Callback that refreshes displays after a rental changes the backend. */
    private final Runnable onChange;
    /** Swing list of available vehicles. */
    private final JList<String> list;
    /** Renter's first name input. */
    private final JTextField firstName = new JTextField(10);
    /** Renter's last name input. */
    private final JTextField lastName = new JTextField(10);
    /** Rental duration input, defaulting to one day. */
    private final JTextField duration = new JTextField("1", 4);
    /** Vehicle objects matching the rows shown in the Swing list. */
    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    /** Creates an inactive list for layouts that do not supply a manager. */
    public RentList(){ this(null, null); }

    /** Builds the available-vehicle list and rental form.
     * @param manager backend that checks availability and creates bookings
     * @param onChange callback used to refresh displayed data
     */
    public RentList(BookingManager manager, Runnable onChange){
        super();
        this.manager = manager;
        this.onChange = onChange == null ? () -> { } : onChange;
        list = new JList<>();
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        // A scroll pane keeps longer inventory lists inside the panel boundaries.
        JScrollPane scroller = new JScrollPane(list);
        scroller.setPreferredSize(new Dimension(390, 270));
        midLevelPanel.add(scroller);

        JPanel renterFields = new JPanel(new GridLayout(0, 2, 5, 5));
        renterFields.add(new JLabel("First name"));
        renterFields.add(firstName);
        renterFields.add(new JLabel("Last name"));
        renterFields.add(lastName);
        renterFields.add(new JLabel("Rental days"));
        renterFields.add(duration);
        topLevelPanel.add(renterFields);

        JButton rentButton = new JButton("RENT SELECTED VEHICLE");
        // Clicking the button runs the input checks and backend rental request.
        rentButton.addActionListener(event -> rentSelectedVehicle());
        bottomLevelPanel.add(rentButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
        refreshList();
    }

    /** Re-reads available vehicles and displays their current daily prices. */
    public void refreshList(){
        vehicles = manager == null ? new ArrayList<>() : manager.availableVehicles();
        String[] rows = new String[vehicles.size()];
        for(int i = 0; i < vehicles.size(); i++){
            Vehicle vehicle = vehicles.get(i);
            rows[i] = vehicle.getID() + " | " + vehicle.getYear() + " " + vehicle.getMaker() +
                " " + vehicle.getModel() + " | $" +
                String.format("%.2f/day", vehicle.calculateRentalCost(1));
        }
        list.setListData(rows);
    }

    /** Validates renter and duration input, then asks BookingManager to rent the selection. */
    private void rentSelectedVehicle(){
        int index = list.getSelectedIndex();
        if(index < 0 || index >= vehicles.size()){
            showError("Select an available vehicle.");
            return;
        }
        String first = firstName.getText().trim();
        String last = lastName.getText().trim();
        int days;
        try{
            days = Integer.parseInt(duration.getText().trim());
            if(days <= 0){ throw new NumberFormatException(); }
        } catch(NumberFormatException exception){
            showError("Rental days must be a positive whole number.");
            return;
        }
        if(first.isEmpty() || last.isEmpty()){
            showError("Enter the renter's first and last name.");
            return;
        }

        // The selection maps to a real vehicle object; the manager owns final validation.
        Vehicle vehicle = vehicles.get(index);
        Booking booking = manager.rentVehicle(vehicle, new Renter(first, last), days);
        if(booking == null){
            showError("That vehicle is no longer available for rental.");
            onChange.run();
            return;
        }
        JOptionPane.showMessageDialog(dataPanel,
            "Rental created for " + vehicle.getID() + ". Total charge: $" +
            String.format("%.2f", booking.getTotalCharge()));
        // The callback refreshes both available vehicles and active rental details.
        onChange.run();
    }

    /** Shows why the rental request was rejected.
     * @param message validation or availability explanation
     */
    private void showError(String message){
        JOptionPane.showMessageDialog(dataPanel, message, "Rental not completed", JOptionPane.ERROR_MESSAGE);
    }
}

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
    private final BookingManager manager;
    private final Runnable onChange;
    private final JList<String> list;
    private final JTextField firstName = new JTextField(9);
    private final JTextField lastName = new JTextField(9);
    private final JTextField pickupDate = new JTextField("MM/DD/YYYY", 10);
    private final JTextField duration = new JTextField("1", 4);
    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    public ReserveList(){ this(null, null); }

    public ReserveList(BookingManager manager, Runnable onChange){
        super();
        this.manager = manager;
        this.onChange = onChange == null ? () -> { } : onChange;
        list = new JList<>();
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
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
        reserveButton.addActionListener(event -> reserveSelectedVehicle());
        bottomLevelPanel.add(reserveButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
        refreshList();
    }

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
        onChange.run();
    }

    private void showError(String message){
        JOptionPane.showMessageDialog(dataPanel, message, "Reservation not completed",
            JOptionPane.ERROR_MESSAGE);
    }
}

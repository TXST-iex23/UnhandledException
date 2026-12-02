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

/** Displays pending reservations and cancels them through BookingManager. */
public class ReserveData extends DataPanel{
    /** Backend used to read and cancel reservations. */
    private final BookingManager manager;
    /** Callback that refreshes all displays after cancellation. */
    private final Runnable onChange;
    /** Swing list containing pending reservation details. */
    private final JList<String> list;
    /** Optional reservation ID input when no list row is selected. */
    private final JTextField reservationID = new JTextField(12);
    /** Booking objects corresponding to the currently displayed rows. */
    private ArrayList<Booking> reservations = new ArrayList<>();

    /** Creates an inactive panel for layouts that do not supply a manager. */
    public ReserveData(){ this(null, null); }

    /** Builds the pending-reservation display and cancellation control.
     * @param manager backend that stores reservations
     * @param onChange callback used to refresh displayed data
     */
    public ReserveData(BookingManager manager, Runnable onChange){
        super();
        this.manager = manager;
        this.onChange = onChange == null ? () -> { } : onChange;
        list = new JList<>();
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroller = new JScrollPane(list);
        scroller.setPreferredSize(new Dimension(390, 340));
        midLevelPanel.add(new JLabel("Pending reservations:"));
        midLevelPanel.add(scroller);
        topLevelPanel.add(new JLabel("Reservation ID"));
        topLevelPanel.add(reservationID);

        JButton cancelButton = new JButton("CANCEL RESERVATION");
        // The listener delegates cancellation and its result handling to a method below.
        cancelButton.addActionListener(event -> cancelReservation());
        bottomLevelPanel.add(cancelButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
        refreshList();
    }

    /** Rebuilds the visible list from reservations that are still pending. */
    public void refreshList(){
        reservations = manager == null ? new ArrayList<>() : manager.reservations();
        String[] rows = new String[reservations.size()];
        for(int i = 0; i < reservations.size(); i++){
            Booking booking = reservations.get(i);
            Vehicle vehicle = booking.getVehicle();
            rows[i] = booking.getReservationID() + " | " + vehicle.getID() + " " +
                vehicle.getMaker() + " " + vehicle.getModel() + " | " +
                booking.getRenter().getName() + " | pickup: " +
                booking.getPickupDate().getDateString() + " | days: " + booking.getDuration();
        }
        list.setListData(rows);
    }

    /** Finds the selected reservation and asks BookingManager to cancel it. */
    private void cancelReservation(){
        int index = list.getSelectedIndex();
        String id = index >= 0 && index < reservations.size()
            ? reservations.get(index).getReservationID() : reservationID.getText().trim();
        if(id.isEmpty()){
            showError("Select a reservation or enter its ID.");
            return;
        }
        // The backend rejects IDs that are missing or no longer pending.
        if(!manager.cancelReservation(id)){
            showError("No pending reservation was found for " + id + ".");
            return;
        }
        reservationID.setText("");
        JOptionPane.showMessageDialog(dataPanel, "Reservation " + id + " cancelled.");
        // Refresh the reservation list after the backend changes its state.
        onChange.run();
    }

    /** Displays why a cancellation request was rejected.
     * @param message validation or backend explanation
     */
    private void showError(String message){
        JOptionPane.showMessageDialog(dataPanel, message, "Cancellation not completed",
            JOptionPane.ERROR_MESSAGE);
    }
}

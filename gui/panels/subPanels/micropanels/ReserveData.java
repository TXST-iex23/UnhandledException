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
    private final BookingManager manager;
    private final Runnable onChange;
    private final JList<String> list;
    private final JTextField reservationID = new JTextField(12);
    private ArrayList<Booking> reservations = new ArrayList<>();

    public ReserveData(){ this(null, null); }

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
        cancelButton.addActionListener(event -> cancelReservation());
        bottomLevelPanel.add(cancelButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
        refreshList();
    }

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

    private void cancelReservation(){
        int index = list.getSelectedIndex();
        String id = index >= 0 && index < reservations.size()
            ? reservations.get(index).getReservationID() : reservationID.getText().trim();
        if(id.isEmpty()){
            showError("Select a reservation or enter its ID.");
            return;
        }
        if(!manager.cancelReservation(id)){
            showError("No pending reservation was found for " + id + ".");
            return;
        }
        reservationID.setText("");
        JOptionPane.showMessageDialog(dataPanel, "Reservation " + id + " cancelled.");
        onChange.run();
    }

    private void showError(String message){
        JOptionPane.showMessageDialog(dataPanel, message, "Cancellation not completed",
            JOptionPane.ERROR_MESSAGE);
    }
}

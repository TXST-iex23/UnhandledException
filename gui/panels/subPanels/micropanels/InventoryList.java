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
    private final BookingManager manager;
    private final Runnable onChange;
    private final JList<String> list;
    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    public InventoryList(){ this(null, null); }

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
        removeButton.addActionListener(event -> removeSelectedVehicle());
        bottomLevelPanel.add(removeButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
        refreshList();
    }

    public void refreshList(){
        vehicles = manager == null ? new ArrayList<>() : manager.list();
        String[] rows = new String[vehicles.size()];
        for(int i = 0; i < vehicles.size(); i++){
            rows[i] = vehicleDescription(vehicles.get(i));
        }
        list.setListData(rows);
    }

    private String vehicleDescription(Vehicle vehicle){
        return vehicle.getID() + " | " + vehicle.getYear() + " " +
            vehicle.getMaker() + " " + vehicle.getModel();
    }

    private void removeSelectedVehicle(){
        int index = list.getSelectedIndex();
        if(index < 0 || index >= vehicles.size()){
            JOptionPane.showMessageDialog(dataPanel, "Select a vehicle to remove.",
                "Vehicle required", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String id = vehicles.get(index).getID();
        manager.remove(id);
        if(manager.find(id) != null){
            JOptionPane.showMessageDialog(dataPanel,
                "The vehicle is rented, reserved, or could not be removed.",
                "Removal rejected", JOptionPane.ERROR_MESSAGE);
            return;
        }
        onChange.run();
    }
}

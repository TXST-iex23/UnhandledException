package gui.panels.subPanels.micropanels;

import common.BookingManager;
import common.features.vehicles.Car;
import common.features.vehicles.Motorcycle;
import common.features.vehicles.Vehicle;
import gui.panels.subPanels.DataPanel;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Provides simple administrator controls for adding vehicles to the lot. */
public class InventoryData extends DataPanel{
    private final BookingManager manager;
    private final Runnable onChange;
    private final JComboBox<String> typeField = new JComboBox<>(new String[]{"Car", "Motorcycle"});
    private final JTextField yearField = new JTextField(8);
    private final JTextField makerField = new JTextField(10);
    private final JTextField modelField = new JTextField(10);

    public InventoryData(){ this(null, null); }

    public InventoryData(BookingManager manager, Runnable onChange){
        super();
        this.manager = manager;
        this.onChange = onChange == null ? () -> { } : onChange;

        JPanel fields = new JPanel(new GridLayout(0, 2, 5, 5));
        fields.add(new JLabel("Year"));
        fields.add(yearField);
        fields.add(new JLabel("Make"));
        fields.add(makerField);
        fields.add(new JLabel("Model"));
        fields.add(modelField);
        fields.add(new JLabel("Type"));
        fields.add(typeField);
        topLevelPanel.add(fields);

        JButton addButton = new JButton("ADD VEHICLE");
        addButton.addActionListener(event -> addVehicle());
        bottomLevelPanel.add(addButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
    }

    private void addVehicle(){
        if(manager == null){ return; }
        String yearText = yearField.getText().trim();
        String maker = makerField.getText().trim();
        String model = modelField.getText().trim();
        if(yearText.isEmpty() || maker.isEmpty() || model.isEmpty()){
            showError("Enter a year, make, and model.");
            return;
        }

        int year;
        try{
            year = Integer.parseInt(yearText);
            if(year <= 0){ throw new NumberFormatException(); }
        } catch(NumberFormatException exception){
            showError("Year must be a positive whole number.");
            return;
        }

        Vehicle vehicle = typeField.getSelectedIndex() == 0
            ? new Car(year, maker, model, "C")
            : new Motorcycle(year, maker, model, "M");
        manager.add(vehicle);
        if(manager.find(vehicle.getID()) != vehicle){
            showError("The vehicle could not be added.");
            return;
        }

        yearField.setText("");
        makerField.setText("");
        modelField.setText("");
        JOptionPane.showMessageDialog(dataPanel, "Added " + vehicle.getID() + " to inventory.");
        onChange.run();
    }

    private void showError(String message){
        JOptionPane.showMessageDialog(dataPanel, message, "Invalid vehicle", JOptionPane.ERROR_MESSAGE);
    }
}

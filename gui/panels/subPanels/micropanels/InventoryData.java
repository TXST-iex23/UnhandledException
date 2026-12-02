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
    /** Backend used to add vehicles to the shared inventory. */
    private final BookingManager manager;
    /** Refreshes all GUI lists after the inventory changes. */
    private final Runnable onChange;
    /** Lets the user choose which vehicle subclass to create. */
    private final JComboBox<String> typeField = new JComboBox<>(new String[]{"Car", "Motorcycle"});
    /** User-entered model year. */
    private final JTextField yearField = new JTextField(8);
    /** User-entered manufacturer. */
    private final JTextField makerField = new JTextField(10);
    /** User-entered model name. */
    private final JTextField modelField = new JTextField(10);

    /** Creates an inactive panel for layouts that do not supply a manager. */
    public InventoryData(){ this(null, null); }

    /** Creates the vehicle form and connects it to the application backend.
     * @param manager backend that owns the inventory
     * @param onChange callback used to refresh displayed data
     */
    public InventoryData(BookingManager manager, Runnable onChange){
        super();
        this.manager = manager;
        this.onChange = onChange == null ? () -> { } : onChange;

        // Pair each label with its input component in a two-column form.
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
        // Keep the click listener small by sending the work to a named method.
        addButton.addActionListener(event -> addVehicle());
        bottomLevelPanel.add(addButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
    }

    /** Validates the form, creates the chosen subtype, and asks BookingManager to add it. */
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

        // Subclass construction keeps each vehicle's own pricing behavior.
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
        // Refresh inventory, rental, and reservation lists after the successful add.
        onChange.run();
    }

    /** Displays a validation or backend error in a Swing dialog.
     * @param message explanation to show the user
     */
    private void showError(String message){
        JOptionPane.showMessageDialog(dataPanel, message, "Invalid vehicle", JOptionPane.ERROR_MESSAGE);
    }
}

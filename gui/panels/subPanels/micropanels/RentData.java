package gui.panels.subpanels.micropanels;

import gui.panels.subpanels.DataPanel;
import javax.swing.*;
// import java.awt.*;

/** Associated with the method that adds vehicles to the inventory  */
public class RentData extends DataPanel{
    private JButton returnButton;
    private JTextField vehicleID;

    /**
     * Associated with the method that adds vehicles to the inventory
     *
     * @param TBD  Desription is TBD.
     */
    public RentData( ){
        returnButton = new JButton("Return");
        vehicleID = new JTextField("ID    ");

        topLevelPanel.add(vehicleID);
        bottomLevelPanel.add(returnButton);
        makePanel(topLevelPanel, midLevelPanel, bottomLevelPanel);
    }
}

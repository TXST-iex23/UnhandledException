package gui.panels;

import javax.swing.*;
import java.awt.*;



/**
 * The entry point for the graphical user interface. From here all UI-based
 * operations are implemented
 */

public class Panel extends JPanel{
    /** The application inventory that this menu operates on. */
    private JPanel top;
    private JPanel bottom;
    private JLabel title;
    private ButtonGroup radio;
    private JRadioButton rentalDisplay;
    private JRadioButton reservationDisplay;
    private JRadioButton adminDisplay;


    /**
     * Initiates the graphical window of the application
     *
     * @param manager  the entry point to the backend of the application
     */
    public Panel(JPanel lBottom, JPanel rBottom ){
        this.top = new JPanel();
        // this.top.setLayout(new BorderLayout());

        title = new JLabel("Vehicle Rental System");

        // Link radio button and make them single-selection.
        radio = new ButtonGroup();
        adminDisplay = new JRadioButton("Inventory / Admin", true);
        rentalDisplay = new JRadioButton("Rentals");
        reservationDisplay = new JRadioButton("Reservations");
        radio.add(rentalDisplay);
        radio.add(reservationDisplay);
        radio.add(adminDisplay);

        // construct the top panel
        top.add(title);
        top.add(rentalDisplay);
        top.add(reservationDisplay);
        top.add(adminDisplay);

        // construct the bottom panel
        setBottomPanel(lBottom, rBottom);
    }

    public void setBottomPanel(JPanel lBottom, JPanel rBottom){
        if(this.bottom == null){ this.bottom = new JPanel(new GridLayout(1, 2, 8, 8)); }
        this.bottom.removeAll();
        bottom.add(lBottom);
        bottom.add(rBottom);
        bottom.revalidate();
        bottom.repaint();
    }

    public JPanel getTopPanel(){ return top; }
    public JPanel getBottomPanel(){ return bottom; }
    public JRadioButton getInventoryButton(){ return adminDisplay; }
    public JRadioButton getRentalsButton(){ return rentalDisplay; }
    public JRadioButton getReservationsButton(){ return reservationDisplay; }

}

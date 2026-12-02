package gui.panels;

import common.BookingManager;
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

        title = new JLabel("Lot Name:" + "  " + "date" + "     ");

        // Link radio button and make them single-selection.
        radio = new ButtonGroup();
        rentalDisplay = new JRadioButton("Rentals",true);
        reservationDisplay = new JRadioButton("Reservations");
        adminDisplay = new JRadioButton("Administration");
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
        this.bottom = new JPanel(new GridLayout(1, 2, 1, 1));
        bottom.add(lBottom);
        bottom.add(rBottom);
    }

    public JPanel getTopPanel(){ return top; }
    public JPanel getBottomPanel(){ return bottom; }

}

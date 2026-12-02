package gui.panels;

import javax.swing.*;
import java.awt.*;



/** Holds the application title, navigation controls, and the selected pair of panels. */
public class Panel extends JPanel{
    /** Top area containing the title and navigation buttons. */
    private JPanel top;
    /** Content area whose left and right panels change with navigation. */
    private JPanel bottom;
    /** Application title shown above the navigation controls. */
    private JLabel title;
    /** Ensures that only one navigation radio button is selected at a time. */
    private ButtonGroup radio;
    /** Opens the rental and return panels. */
    private JRadioButton rentalDisplay;
    /** Opens the reservation panels. */
    private JRadioButton reservationDisplay;
    /** Opens inventory and administrator panels. */
    private JRadioButton adminDisplay;


    /**
     * Creates the title, navigation buttons, and initial content panels.
     *
     * @param lBottom the initial left content panel
     * @param rBottom the initial right content panel
     */
    public Panel(JPanel lBottom, JPanel rBottom ){
        this.top = new JPanel();
        // this.top.setLayout(new BorderLayout());

        title = new JLabel("Vehicle Rental System");

        // Group the buttons so only one screen can be selected at a time.
        radio = new ButtonGroup();
        adminDisplay = new JRadioButton("Inventory / Admin", true);
        rentalDisplay = new JRadioButton("Rentals");
        reservationDisplay = new JRadioButton("Reservations");
        radio.add(rentalDisplay);
        radio.add(reservationDisplay);
        radio.add(adminDisplay);

        // Put the title and navigation controls in the top area.
        top.add(title);
        top.add(rentalDisplay);
        top.add(reservationDisplay);
        top.add(adminDisplay);

        // Start with the supplied inventory and administrator panels.
        setBottomPanel(lBottom, rBottom);
    }

    /** Replaces the left and right panels in the content area.
     * @param lBottom the new left content panel
     * @param rBottom the new right content panel
     */
    public void setBottomPanel(JPanel lBottom, JPanel rBottom){
        if(this.bottom == null){ this.bottom = new JPanel(new GridLayout(1, 2, 8, 8)); }
        this.bottom.removeAll();
        bottom.add(lBottom);
        bottom.add(rBottom);
        bottom.revalidate();
        bottom.repaint();
    }

    /** Returns the title and navigation area.
     * @return the top panel
     */
    public JPanel getTopPanel(){ return top; }
    /** Returns the current content area.
     * @return the bottom panel
     */
    public JPanel getBottomPanel(){ return bottom; }
    /** Returns the inventory navigation button.
     * @return the inventory button
     */
    public JRadioButton getInventoryButton(){ return adminDisplay; }
    /** Returns the rental navigation button.
     * @return the rentals button
     */
    public JRadioButton getRentalsButton(){ return rentalDisplay; }
    /** Returns the reservation navigation button.
     * @return the reservations button
     */
    public JRadioButton getReservationsButton(){ return reservationDisplay; }

}

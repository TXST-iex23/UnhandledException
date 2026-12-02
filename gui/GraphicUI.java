package gui;

import gui.panels.subPanels.micropanels.*;
import common.BookingManager;
import gui.panels.Panel;
import javax.swing.*;
import java.awt.*;

/**
 * Creates the Swing window and connects its panels to the rental backend.
 */
public class GraphicUI{
    /** Height of the application window in pixels. */
    private final static int HEIGHT = 560;
    /** Width of the application window in pixels. */
    private final static int WIDTH = 900;
    /** Height reserved for the title and navigation controls. */
    private final static int BANNER = 70;

    /** The application backend used by all GUI panels. */
    private final BookingManager manager;
    /** The navigation panel and changing content area. */
    private Panel panel;
    /** The main window that contains the title and panel content. */
    private JFrame main;
    /** The title and navigation area above the content panels. */
    private JPanel top;
    /** The area whose two contents change when navigation is selected. */
    private JPanel bottom;
    /** Inventory display and vehicle removal controls. */
    private InventoryList inventoryList;
    /** Vehicle creation controls. */
    private InventoryData inventoryData;
    /** Available vehicles and rental form. */
    private RentList rentList;
    /** Active rentals and return controls. */
    private RentData rentData;
    /** Vehicles and form for creating reservations. */
    private ReserveList reserveList;
    /** Pending reservations and cancellation controls. */
    private ReserveData reserveData;

// CONSTRUCTORS ==========================================================
    /** Creates a GUI with a new, empty booking manager. */
    public GraphicUI( ){
        this(new BookingManager());
    }

    /**
     * Creates a GUI connected to the supplied booking manager.
     *
     * @param manager backend shared by all GUI panels
     * @throws IllegalArgumentException if {@code manager} is {@code null}
     */
    public GraphicUI(BookingManager manager){
        if(manager == null){ throw new IllegalArgumentException("A booking manager is required."); }
        this.manager = manager;
    }

// METHODS ===============================================================

    /** Creates the window and connects its panels and navigation buttons.
     * Calling this again shows the existing window instead of building duplicates.
     */
    private void buildFrame(){
        if(main != null){
            main.setVisible(true);
            return;
        }
        main = new JFrame();
        main.setTitle("Vehicle Rental System");
        main.setLayout(new BorderLayout());

        // Every panel shares the manager and a callback for refreshing after changes.
        inventoryList = new InventoryList(manager, this::refreshAll);
        inventoryData = new InventoryData(manager, this::refreshAll);
        rentList = new RentList(manager, this::refreshAll);
        rentData = new RentData(manager, this::refreshAll);
        reserveList = new ReserveList(manager, this::refreshAll);
        reserveData = new ReserveData(manager, this::refreshAll);
        panel = new Panel(inventoryList.getPanel(), inventoryData.getPanel());

        top = panel.getTopPanel();
        top.setPreferredSize(new Dimension(WIDTH, BANNER));
        bottom = panel.getBottomPanel();

        // Each listener switches the content area to the screen chosen by the user.
        panel.getInventoryButton().addActionListener(event -> showInventory());
        panel.getRentalsButton().addActionListener(event -> showRentals());
        panel.getReservationsButton().addActionListener(event -> showReservations());

        main.add(top, BorderLayout.NORTH);
        main.add(bottom, BorderLayout.CENTER);

        main.setSize(WIDTH, HEIGHT);
        main.setLocationRelativeTo(null);
        main.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Load current backend data before displaying the finished window.
        refreshAll();
        main.setVisible(true);
    }

    /** Starts building the window on Swing's event-dispatch thread. */
    public void run( ){
        if(SwingUtilities.isEventDispatchThread()){
            buildFrame();
        } else {
            SwingUtilities.invokeLater(this::buildFrame);
        }
    }

    /** Shows inventory management panels and updates their displayed data. */
    private void showInventory(){
        panel.setBottomPanel(inventoryList.getPanel(), inventoryData.getPanel());
        refreshAll();
    }

    /** Shows rental and return panels and updates their displayed data. */
    private void showRentals(){
        panel.setBottomPanel(rentList.getPanel(), rentData.getPanel());
        refreshAll();
    }

    /** Shows reservation panels and updates their displayed data. */
    private void showReservations(){
        panel.setBottomPanel(reserveList.getPanel(), reserveData.getPanel());
        refreshAll();
    }

    /** Re-reads backend data for every list after a screen change or operation. */
    private void refreshAll(){
        if(inventoryList == null){ return; }
        inventoryList.refreshList();
        rentList.refreshList();
        rentData.refreshList();
        reserveList.refreshList();
        reserveData.refreshList();
        if(bottom != null){ bottom.revalidate(); bottom.repaint(); }
    }

}

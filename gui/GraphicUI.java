package gui;

import gui.panels.subPanels.micropanels.*;
import common.BookingManager;
import gui.panels.Panel;
import javax.swing.*;
import java.awt.*;

/**
 * The entry point for the graphical user interface. From here all UI-based
 * operations are implemented
 */
public class GraphicUI{
    /** CONSTANTS*/
    private final static int HEIGHT = 560;
    private final static int WIDTH = 900;
    private final static int BANNER = 70;

    /** The application backend used by all GUI panels. */
    private final BookingManager manager;
    private Panel panel;
    private JFrame main;
    private JPanel top;
    private JPanel bottom;
    private InventoryList inventoryList;
    private InventoryData inventoryData;
    private RentList rentList;
    private RentData rentData;
    private ReserveList reserveList;
    private ReserveData reserveData;

// CONSTRUCTORS ==========================================================
    /** Initiates the graphical window of the application    */
    public GraphicUI( ){
        this(new BookingManager());
    }

    /**
     * Initiates the graphical window of the application
     *
     * @param manager  the entry point to the backend of the application
     */
    public GraphicUI(BookingManager manager){
        if(manager == null){ throw new IllegalArgumentException("A booking manager is required."); }
        this.manager = manager;
    }

// METHODS ===============================================================

    private void buildFrame(){
        if(main != null){
            main.setVisible(true);
            return;
        }
        main = new JFrame();
        main.setTitle("Vehicle Rental System");
        main.setLayout(new BorderLayout());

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

        panel.getInventoryButton().addActionListener(event -> showInventory());
        panel.getRentalsButton().addActionListener(event -> showRentals());
        panel.getReservationsButton().addActionListener(event -> showReservations());

        main.add(top, BorderLayout.NORTH);
        main.add(bottom, BorderLayout.CENTER);

        main.setSize(WIDTH, HEIGHT);
        main.setLocationRelativeTo(null);
        main.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        refreshAll();
        main.setVisible(true);
    }

    public void run( ){
        if(SwingUtilities.isEventDispatchThread()){
            buildFrame();
        } else {
            SwingUtilities.invokeLater(this::buildFrame);
        }
    }

    private void showInventory(){
        panel.setBottomPanel(inventoryList.getPanel(), inventoryData.getPanel());
        refreshAll();
    }

    private void showRentals(){
        panel.setBottomPanel(rentList.getPanel(), rentData.getPanel());
        refreshAll();
    }

    private void showReservations(){
        panel.setBottomPanel(reserveList.getPanel(), reserveData.getPanel());
        refreshAll();
    }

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

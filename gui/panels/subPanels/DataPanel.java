package gui.panels.subPanels;
import javax.swing.*;
import java.awt.BorderLayout;
// import java.awt.*;

/** Builds a Swing screen from top, center, and bottom sections for one feature. */
public abstract class DataPanel extends JPanel{
    /** The assembled panel returned to the main window. */
    protected JPanel dataPanel;
    /** Area for labels and user input fields. */
    protected JPanel topLevelPanel;
    /** Area for lists and other central screen content. */
    protected JPanel midLevelPanel;
    /** Area for action buttons. */
    protected JPanel bottomLevelPanel;

    // CONSTRUCTORS  ===========================================================================
    /** Creates empty sections that a feature panel can fill. */
    public DataPanel( ){
        topLevelPanel = new JPanel();
        midLevelPanel = new JPanel();
        bottomLevelPanel = new JPanel();
        dataPanel = makePanel();
    }

    /** Creates the screen from three existing sections.
     * @param topLevelPanel the input and label area
     * @param midLevelPanel the main content area
     * @param bottomLevelPanel the action button area
     */
    public DataPanel(JPanel topLevelPanel, JPanel midLevelPanel, JPanel bottomLevelPanel){
        this.topLevelPanel = topLevelPanel;
        this.midLevelPanel = midLevelPanel;
        this.bottomLevelPanel = bottomLevelPanel;
        dataPanel = makePanel();
    }

    // METHODS  ================================================================================
    /** Returns the assembled screen for the main window.
     * @return the feature panel
     */
    public JPanel getPanel(){ return dataPanel; }

    /** Replaces the sections and rebuilds the visible feature panel.
     * @param topLevelPanel the input and label area
     * @param midLevelPanel the main content area
     * @param bottomLevelPanel the action button area
     */
    public void makePanel(JPanel topLevelPanel, JPanel midLevelPanel, JPanel bottomLevelPanel){
        this.topLevelPanel = topLevelPanel;
        this.midLevelPanel = midLevelPanel;
        this.bottomLevelPanel = bottomLevelPanel;
        dataPanel = makePanel();
        dataPanel.setVisible(true);
    }

    /** Adds each section to its position in the screen's BorderLayout.
     * @return the newly assembled panel
     */
    private JPanel makePanel(){
        dataPanel = new JPanel(new BorderLayout(6, 6));
        dataPanel.add(topLevelPanel, BorderLayout.NORTH);
        dataPanel.add(midLevelPanel, BorderLayout.CENTER);
        dataPanel.add(bottomLevelPanel, BorderLayout.SOUTH);
        dataPanel.setVisible(true);
        return dataPanel;
    }
}

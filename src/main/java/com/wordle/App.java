package com.wordle;

import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.wordle.Panels.GamePanel;
import com.wordle.Panels.LoadGamePanel;
import com.wordle.Panels.MenuPanel;
import com.wordle.Panels.NewGamePanel;
import com.wordle.Panels.ProfilePanel;

/**
 * Entry point and main window of the application.
 * Initializes the application frame, registers all UI panels, and displays the main menu.
 */
public class App {

    /**
     * Identifies the available screens in the application.
     */
    public enum PanelType {
        /** The main menu screen. */
        MENU,
        /** The new game configuration screen. */
        NEW_GAME,
        /** The saved games list screen. */
        LOAD_GAME,
        /** The active gameplay screen. */
        GAME,
        /** The player profile and statistics screen. */
        PROFILE
    }

    private final JFrame frame = new JFrame("Wordle");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);
    private final AppContext context = new AppContext(cardLayout, mainContainer);

    /**
     * Constructs the application, configures the main window, registers all
     * panels, and navigates to the main menu.
     */
    public App() {
        configFrame();
        addPanels();
        context.navigateTo(PanelType.MENU);
        frame.setVisible(true);
    }

    /**
     * Switches the visible screen to the specified panel.
     *
     * @param type the PanelType to display
     */
    public void switchPanel(PanelType type) {
        context.navigateTo(type);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::new);
    }

    /**
     * Configures the main JFrame's settings.
     */
    private void configFrame() {
        frame.setContentPane(mainContainer);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(780, 620));
        frame.setSize(960, 760);
        frame.setLocationRelativeTo(null);
    }

    /**
     * Registers every Panel to the AppContext
     */
    private void addPanels() {
        context.registerPanel(PanelType.MENU, new MenuPanel(context));
        context.registerPanel(PanelType.NEW_GAME, new NewGamePanel(context));
        context.registerPanel(PanelType.LOAD_GAME, new LoadGamePanel(context));
        context.registerPanel(PanelType.GAME, new GamePanel(context));
        context.registerPanel(PanelType.PROFILE, new ProfilePanel(context));
    }

}

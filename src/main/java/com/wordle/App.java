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

public class App {

    public enum PanelType {
        MENU,
        NEW_GAME,
        LOAD_GAME,
        GAME,
        PROFILE
    }

    private final JFrame frame = new JFrame("Wordle");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);
    private final AppContext context = new AppContext(cardLayout, mainContainer);

    public App() {
        configFrame();
        addPanels();
        context.navigateTo(AppContext.PANEL_MENU);
        frame.setVisible(true);
    }

    public void switchPanel(PanelType type) {
        context.navigateTo(type.name());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::new);
    }

    private void configFrame() {
        frame.setContentPane(mainContainer);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(780, 620));
        frame.setSize(960, 760);
        frame.setLocationRelativeTo(null);
    }

    private void addPanels() {
        context.registerPanel(AppContext.PANEL_MENU, new MenuPanel(context));
        context.registerPanel(AppContext.PANEL_NEW_GAME, new NewGamePanel(context));
        context.registerPanel(AppContext.PANEL_LOAD_GAME, new LoadGamePanel(context));
        context.registerPanel(AppContext.PANEL_GAME, new GamePanel(context));
        context.registerPanel(AppContext.PANEL_PROFILE, new ProfilePanel(context));
    }
}

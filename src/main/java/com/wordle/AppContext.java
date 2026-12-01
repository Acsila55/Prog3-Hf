package com.wordle;

import java.awt.CardLayout;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JPanel;

import com.wordle.App.PanelType;
import com.wordle.Panels.BasePanel;

/**
 * Shared application context managing panel navigation, user profile
 * persistence, and the currently active saved game.
 */
public class AppContext {
    private final CardLayout cardLayout;
    private final JPanel container;
    private final Map<PanelType, BasePanel> panels = new EnumMap<>(PanelType.class);

    private BasePanel currentPanel;
    private UserProfile profile;
    private SaveGame activeSave;

    private final File profileFile = new File("profile.ser");

    /**
     * Constructs an AppContext using the given CardLayout and container panel,
     * and loads the saved user profile.
     *
     * @param cardLayout the CardLayout used to switch between panels
     * @param container  the parent JPanel holding all registered panels
     */
    public AppContext(CardLayout cardLayout, JPanel container) {
        this.cardLayout = cardLayout;
        this.container = container;
        loadProfile();
    }

    /**
     * Registers a panel by the given PanelType and adds it to the card container.
     *
     * @param type  the PanelType of the panel
     * @param panel the BasePanel instance to register
     */
    public void registerPanel(PanelType type, BasePanel panel) {
        panels.put(type, panel);
        container.add(panel, type.name());
    }

    /**
     * Switches the visible panel to the one registered under the specified PanelType
     *
     * @param type the PanelType of the panel to navigate to
     */
    public void navigateTo(PanelType type) {
        if (currentPanel != null) {
            currentPanel.onHide();
        }
        cardLayout.show(container, type.name());
        currentPanel = panels.get(type);
        if (currentPanel != null) {
            currentPanel.onShow();
        }
    }

    /**
     * Loads the user profile from the profile file if it exists.
     * Creates and saves a new default profile if no file exists or loading fails.
     */
    private void loadProfile() {
        if (profileFile.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(profileFile))) {
                profile = (UserProfile) ois.readObject();

                return;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        profile = new UserProfile();
        saveCurrentProfile();
    }

    /**
     * Writes the current user profile to.
     */
    public void saveCurrentProfile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(profileFile))) {
            oos.writeObject(profile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sets the currently active saved game session.
     *
     * @param save the SaveGame to set as active
     */
    public void setActiveSave(SaveGame save) {
        this.activeSave = save;
    }

    /**
     * Returns the currently loaded user profile.
     *
     * @return the current UserProfile
     */
    public UserProfile getCurrentProfile() {
        return profile;
    }

    /**
     * Returns the currently active saved game session.
     *
     * @return the active SaveGame, or null if no game is active
     */
    public SaveGame getActiveSave() {
        return activeSave;
    }

}

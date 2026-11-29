package com.wordle;

import java.awt.CardLayout;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JPanel;

import com.wordle.Panels.BasePanel;

public class AppContext {
    public static final String PANEL_MENU      = "MENU";
    public static final String PANEL_NEW_GAME  = "NEW_GAME";
    public static final String PANEL_LOAD_GAME = "LOAD_GAME";
    public static final String PANEL_PROFILE   = "PROFILE";
    public static final String PANEL_GAME      = "GAME";

    private final CardLayout cardLayout;
    private final JPanel container;
    private final Map<String, BasePanel> panels = new HashMap<>();
    private final File profileFile = new File("profile.ser");

    private BasePanel currentPanel;
    private UserProfile currentProfile;
    private SaveGame activeSave;

    public AppContext(CardLayout cardLayout, JPanel container) {
        this.cardLayout = cardLayout;
        this.container = container;
        loadProfile();
    }

    public void registerPanel(String name, BasePanel panel) {
        panels.put(name, panel);
        container.add(panel, name);
    }

    public void navigateTo(String name) {
        if (currentPanel != null) {
            currentPanel.onHide();
        }
        cardLayout.show(container, name);
        currentPanel = panels.get(name);
        if (currentPanel != null) {
            currentPanel.onShow();
        }
    }

    private void loadProfile() {
        if (profileFile.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(profileFile))) {
                currentProfile = (UserProfile) ois.readObject();
                return;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        currentProfile = new UserProfile();
        saveCurrentProfile();
    }

    public void saveCurrentProfile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(profileFile))) {
            oos.writeObject(currentProfile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public UserProfile getCurrentProfile() { return currentProfile; }
    public SaveGame getActiveSave() { return activeSave; }
    public void setActiveSave(SaveGame save) { this.activeSave = save; }
}
package com.wordle.Panels;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import com.wordle.App.PanelType;
import com.wordle.AppContext;
import com.wordle.SaveGame;

/**
 * The load game screen of the application.
 * Displays a scrollable list of in progress saved games that the player can resume or permanently delete.
 * If there are no in progress games it offers to start a new game.
 */
public class LoadGamePanel extends BasePanel {

    private static final Dimension EMPTY_STATE_CARD_SIZE = new Dimension(500, 190);
    private static final Dimension MAX_CARD_SIZE = new Dimension(Integer.MAX_VALUE, 90);
    private static final int CARD_GAP = 12;

    private final JPanel listContainer = createListContainer();

    /**
     * Constructs the load game panel with a header bar and a scrollable
     * container for saved game cards.
     *
     * @param context the shared AppContext used for profile access and navigation
     */
    public LoadGamePanel(AppContext context) {
        super(context);
        add(createHeaderBar("Load Game"), BorderLayout.NORTH);
        add(createScrollPane(), BorderLayout.CENTER);
    }

    /**
     * Refreshes the displayed list of in-progress saved games whenever
     * this panel becomes visible. Shows an empty-state card if no saved
     * games are available.
     */
    @Override
    public void onShow() {
        listContainer.removeAll();
        List<SaveGame> inProgress = getInProgressSaves();

        if (inProgress.isEmpty()) {
            listContainer.add(createEmptyState());
        } else {
            for (SaveGame save : inProgress) {
                listContainer.add(createSaveCard(save));
                listContainer.add(Box.createVerticalStrut(CARD_GAP));
            }
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    /**
     * Creates the vertical container panel that holds the saved game cards.
     *
     * @return a configured JPanel for listing saved games
     */
    private JPanel createListContainer() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBorder(new EmptyBorder(16, 28, 28, 28));

        return container;
    }

    /**
     * Wraps the list container in a styled scroll pane.
     *
     * @return a styled JScrollPane containing the save list
     */
    private JScrollPane createScrollPane() {
        JScrollPane scroll = new JScrollPane(listContainer);
        styleScrollPane(scroll);

        return scroll;
    }

    /**
     * Retrieves all unfinished saved games from the current user profile.
     *
     * @return a list of in-progress SaveGame instances
     */
    private List<SaveGame> getInProgressSaves() {
        return context.getCurrentProfile().getSaves().stream()
            .filter(save -> !save.isFinished())
            .toList();
    }

    /**
     * Creates the placeholder card displayed when there are no in-progress
     * saved games, with a button to start a new game.
     *
     * @return a JPanel wrapping the empty-state card
     */
    private JPanel createEmptyState() {
        RoundedCard card = createCard(36);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(EMPTY_STATE_CARD_SIZE);

        JLabel message = createLabel("No saved games yet.", FONT_HEADING, TEXT_MUTED);
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton startButton = createButton("START NEW GAME", ButtonStyle.GREEN);
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> context.navigateTo(PanelType.NEW_GAME));

        card.add(message);
        card.add(Box.createVerticalStrut(20));
        card.add(startButton);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(card);

        return wrapper;
    }

    /**
     * Creates a card representing a single saved game with its details
     * and action buttons.
     *
     * @param save the SaveGame to represent
     * @return a JPanel displaying the saved game card
     */
    private JPanel createSaveCard(SaveGame save) {
        RoundedCard card = createCard(18);
        card.setLayout(new BorderLayout(16, 0));
        card.setMaximumSize(MAX_CARD_SIZE);

        card.add(createSaveInfoPanel(save), BorderLayout.CENTER);
        card.add(createSaveActionsPanel(save), BorderLayout.EAST);

        return card;
    }

    /**
     * Creates the text section of a save card showing the title, game
     * configuration summary, and current status.
     *
     * @param save the SaveGame whose details are displayed
     * @return a JPanel containing the save information labels
     */
    private JPanel createSaveInfoPanel(SaveGame save) {
        JPanel info = new JPanel(new GridLayout(2, 1, 0, 4));
        info.setOpaque(false);

        String status = save.isFinished()
            ? (save.isWon() ? "  •  WON" : "  •  LOST")
            : "  •  IN PROGRESS";

        info.add(createLabel(save.getDisplayTitle(), FONT_SUBHEAD, TEXT_PRIMARY));
        info.add(createLabel(save.getConfigSummary() + status, FONT_SMALL, TEXT_MUTED));

        return info;
    }

    /**
     * Creates the action button section of a save card with load and delete buttons.
     *
     * @param save the SaveGame associated with the actions
     * @return a JPanel containing the load and delete buttons
     */
    private JPanel createSaveActionsPanel(SaveGame save) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actions.setOpaque(false);

        StyledButton loadButton = createButton("LOAD", ButtonStyle.GREEN);
        loadButton.addActionListener(e -> loadSave(save));

        StyledButton deleteButton = createButton("DELETE", ButtonStyle.RED);
        deleteButton.addActionListener(e -> confirmAndDeleteSave(save));

        actions.add(loadButton);
        actions.add(deleteButton);

        return actions;
    }

    /**
     * Sets the specified save as active and navigates to the game panel.
     *
     * @param save the SaveGame to resume
     */
    private void loadSave(SaveGame save) {
        context.setActiveSave(save);
        context.navigateTo(PanelType.GAME);
    }

    /**
     * Prompts the user for confirmation and permanently deletes the specified
     * saved game from the current profile if confirmed, then refreshes the list.
     *
     * @param save the SaveGame to delete
     */
    private void confirmAndDeleteSave(SaveGame save) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Permanently delete this saved game?",
            "Delete Save",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            context.getCurrentProfile().removeSave(save.getId());
            context.saveCurrentProfile();
            onShow();
        }
    }

}

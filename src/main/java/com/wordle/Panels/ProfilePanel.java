package com.wordle.Panels;

import java.awt.BorderLayout;
import java.awt.Color;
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
 * The player profile screen of the Wordle application.
 * Displays summary statistics for finished games (games played, win rate,
 * and average guesses) along with a scrollable history of completed games
 * that can be viewed or deleted.
 */
public class ProfilePanel extends BasePanel {

    private static final Dimension EMPTY_STATE_CARD_SIZE = new Dimension(500, 190);
    private static final Dimension HISTORY_CARD_MAX_SIZE = new Dimension(Integer.MAX_VALUE, 90);
    private static final int CARD_GAP = 12;

    private final JPanel statsBar = createStatsBar();
    private final JPanel historyList = createHistoryList();

    /**
     * Constructs the profile panel with a header bar, statistics bar,
     * and scrollable game history list.
     *
     * @param context the shared AppContext used for profile access and navigation
     */
    public ProfilePanel(AppContext context) {
        super(context);
        add(createHeaderBar("Profile"), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);
    }

    /**
     * Refreshes the statistics bar and finished game history whenever
     * this panel becomes visible.
     */
    @Override
    public void onShow() {
        List<SaveGame> saves = getFinishedSaves();
        refreshStats(saves);
        refreshHistory(saves);
    }

    /**
     * Creates the main content panel combining the statistics bar at the top
     * and the scrollable game history list below it.
     *
     * @return a configured JPanel holding the profile content
     */
    private JPanel createContentPanel() {
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(16, 28, 28, 28));

        JScrollPane scrollPane = new JScrollPane(historyList);
        styleScrollPane(scrollPane);

        content.add(statsBar, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);

        return content;
    }

    /**
     * Creates the horizontal three-column container for summary statistic tiles.
     *
     * @return a JPanel configured with a 1x3 grid layout
     */
    private JPanel createStatsBar() {
        JPanel bar = new JPanel(new GridLayout(1, 3, 16, 0));
        bar.setOpaque(false);

        return bar;
    }

    /**
     * Creates the vertical container panel that holds finished game history cards.
     *
     * @return a configured JPanel for listing completed games
     */
    private JPanel createHistoryList() {
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        return list;
    }

    /**
     * Retrieves all completed saved games from the current user profile.
     *
     * @return a list of finished SaveGame instances
     */
    private List<SaveGame> getFinishedSaves() {
        return context.getCurrentProfile().getSaves().stream()
            .filter(SaveGame::isFinished)
            .toList();
    }

    /**
     * Recalculates and repopulates the summary statistic tiles based on the
     * given list of finished games.
     *
     * @param finished the list of completed SaveGame instances
     */
    private void refreshStats(List<SaveGame> finished) {
        int played = finished.size();
        long won = finished.stream().filter(SaveGame::isWon).count();
        int winRate = calculateWinRate(played, won);
        String avgGuesses = calculateAverageGuesses(finished);

        statsBar.removeAll();
        statsBar.add(createStatTile("GAMES PLAYED", String.valueOf(played), TEXT_PRIMARY));
        statsBar.add(createStatTile("WIN RATE", winRate + "%", GREEN));
        statsBar.add(createStatTile("AVG. GUESSES", avgGuesses, YELLOW));
        statsBar.revalidate();
        statsBar.repaint();
    }

    /**
     * Repopulates the game history list with cards for each finished game,
     * or displays an empty-state card if no finished games exist.
     *
     * @param finished the list of completed SaveGame instances
     */
    private void refreshHistory(List<SaveGame> finished) {
        historyList.removeAll();
        if (finished.isEmpty()) {
            historyList.add(createEmptyState());
        } else {
            for (SaveGame save : finished) {
                historyList.add(createHistoryCard(save));
                historyList.add(Box.createVerticalStrut(CARD_GAP));
            }
        }
        historyList.revalidate();
        historyList.repaint();
    }

    /**
     * Calculates the win percentage rounded to the nearest whole number.
     *
     * @param played the total number of finished games
     * @param won    the number of games won
     * @return the win rate percentage, or 0 if no games have been played
     */
    private int calculateWinRate(int played, long won) {
        return played == 0 ? 0 : (int) Math.round((won * 100.0) / played);
    }

    /**
     * Calculates the average number of guesses across all finished games,
     * formatted to one decimal place.
     *
     * @param finished the list of completed SaveGame instances
     * @return the formatted average guess count, or a dash if the list is empty
     */
    private String calculateAverageGuesses(List<SaveGame> finished) {
        if (finished.isEmpty()) {
            return "—";
        }
        double avg = finished.stream()
            .mapToInt(s -> s.getGuesses().size())
            .average()
            .orElse(0.0);

        return String.format("%.1f", avg);
    }

    /**
     * Creates a single rounded statistic tile displaying a prominent value
     * above a muted label.
     *
     * @param label      the descriptive label for the statistic
     * @param value      the formatted statistic value to display
     * @param valueColor the color applied to the value text
     * @return a JPanel representing the statistic tile
     */
    private JPanel createStatTile(String label, String value, Color valueColor) {
        RoundedCard tile = createCard(16);
        tile.setLayout(new GridBagLayout());

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel valLabel = createLabel(value, FONT_HEADING, valueColor);
        valLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel nameLabel = createLabel(label, FONT_SMALL, TEXT_MUTED);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(valLabel);
        inner.add(Box.createVerticalStrut(4));
        inner.add(nameLabel);
        tile.add(inner);

        return tile;
    }

    /**
     * Creates the placeholder card displayed when no finished games exist,
     * with a button to start a new game.
     *
     * @return a JPanel wrapping the empty-state card
     */
    private JPanel createEmptyState() {
        RoundedCard card = createCard(36);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(EMPTY_STATE_CARD_SIZE);

        JLabel message = createLabel("No finished games yet.", FONT_HEADING, TEXT_MUTED);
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
     * Creates a card representing a single completed game with its summary
     * details and action buttons.
     *
     * @param save the finished SaveGame to represent
     * @return a JPanel displaying the history card
     */
    private JPanel createHistoryCard(SaveGame save) {
        RoundedCard card = createCard(18);
        card.setLayout(new BorderLayout(16, 0));
        card.setMaximumSize(HISTORY_CARD_MAX_SIZE);

        card.add(createHistoryInfoPanel(save), BorderLayout.CENTER);
        card.add(createHistoryActionsPanel(save), BorderLayout.EAST);

        return card;
    }

    /**
     * Creates the text section of a history card showing the title, target word,
     * win/loss result, and game configuration summary.
     *
     * @param save the finished SaveGame whose details are displayed
     * @return a JPanel containing the history information labels
     */
    private JPanel createHistoryInfoPanel(SaveGame save) {
        JPanel info = new JPanel(new GridLayout(2, 1, 0, 4));
        info.setOpaque(false);

        String word = save.getGame().getGoalWord().toUpperCase();
        String resultTag = save.isWon() ? "WON" : "LOST";
        Color titleColor = save.isWon() ? GREEN : RED;

        info.add(createLabel(save.getDisplayTitle() + "  •  " + word + "  •  " + resultTag, FONT_SUBHEAD, titleColor));
        info.add(createLabel(save.getConfigSummary(), FONT_SMALL, TEXT_MUTED));

        return info;
    }

    /**
     * Creates the action button section of a history card with view and delete buttons.
     *
     * @param save the finished SaveGame associated with the actions
     * @return a JPanel containing the view and delete buttons
     */
    private JPanel createHistoryActionsPanel(SaveGame save) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actions.setOpaque(false);

        StyledButton viewButton = createButton("VIEW", ButtonStyle.BLACK);
        viewButton.addActionListener(e -> viewSave(save));

        StyledButton deleteButton = createButton("DELETE", ButtonStyle.RED);
        deleteButton.addActionListener(e -> confirmAndDeleteSave(save));

        actions.add(viewButton);
        actions.add(deleteButton);

        return actions;
    }

    /**
     * Sets the specified finished save as active and navigates to the game
     * panel to view it.
     *
     * @param save the SaveGame to view
     */
    private void viewSave(SaveGame save) {
        context.setActiveSave(save);
        context.navigateTo(PanelType.GAME);
    }

    /**
     * Prompts the user for confirmation and permanently removes the specified
     * game from the profile history if confirmed, then refreshes the panel.
     *
     * @param save the SaveGame to delete
     */
    private void confirmAndDeleteSave(SaveGame save) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this game from history?",
            "Delete Entry",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            context.getCurrentProfile().removeSave(save.getId());
            context.saveCurrentProfile();
            onShow();
        }
    }

}

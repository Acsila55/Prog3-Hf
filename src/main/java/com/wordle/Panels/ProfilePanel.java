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

import com.wordle.AppContext;
import com.wordle.SaveGame;

public class ProfilePanel extends BasePanel {

    private static final Dimension EMPTY_CARD_SIZE = new Dimension(500, 190);
    private static final Dimension HISTORY_CARD_MAX_SIZE = new Dimension(Integer.MAX_VALUE, 90);
    private static final int CARD_GAP = 12;

    private final JPanel statsBar = createStatsBar();
    private final JPanel historyList = createHistoryList();

    public ProfilePanel(AppContext context) {
        super(context);
        add(createHeaderBar("Profile", AppContext.PANEL_MENU), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);
    }

    @Override
    public void onShow() {
        List<SaveGame> finished = getFinishedSaves();
        refreshStats(finished);
        refreshHistory(finished);
    }

    private JPanel createContentPanel() {
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(16, 28, 28, 28));

        JScrollPane scroll = new JScrollPane(historyList);
        styleScrollPane(scroll);

        content.add(statsBar, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        return content;
    }

    private JPanel createStatsBar() {
        JPanel bar = new JPanel(new GridLayout(1, 3, 16, 0));
        bar.setOpaque(false);
        return bar;
    }

    private JPanel createHistoryList() {
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        return list;
    }

    private List<SaveGame> getFinishedSaves() {
        return context.getCurrentProfile().getSaves().stream()
            .filter(SaveGame::isFinished)
            .toList();
    }

    private void refreshStats(List<SaveGame> finished) {
        int played = finished.size();
        long won = finished.stream().filter(SaveGame::isWon).count();
        int winRate = calculateWinRate(played, won);
        String avgGuesses = calculateAverageGuesses(finished);

        statsBar.removeAll();
        statsBar.add(createStatTile("GAMES PLAYED", String.valueOf(played), TEXT_PRIMARY));
        statsBar.add(createStatTile("WIN RATE", winRate + "%", WORDLE_GREEN));
        statsBar.add(createStatTile("AVG. GUESSES", avgGuesses, WORDLE_YELLOW));
        statsBar.revalidate();
        statsBar.repaint();
    }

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

    private int calculateWinRate(int played, long won) {
        return played == 0 ? 0 : (int) Math.round((won * 100.0) / played);
    }

    private String calculateAverageGuesses(List<SaveGame> finished) {
        if (finished.isEmpty()) return "—";
        double avg = finished.stream()
            .mapToInt(s -> s.getGuesses().size())
            .average()
            .orElse(0.0);
        return String.format("%.1f", avg);
    }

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

    private JPanel createEmptyState() {
        RoundedCard card = createCard(36);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(EMPTY_CARD_SIZE);

        JLabel message = createLabel("No finished games yet.", FONT_HEADING, TEXT_MUTED);
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton startButton = createButton("START NEW GAME", ButtonStyle.PRIMARY);
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> context.navigateTo(AppContext.PANEL_NEW_GAME));

        card.add(message);
        card.add(Box.createVerticalStrut(20));
        card.add(startButton);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(card);
        return wrapper;
    }

    private JPanel createHistoryCard(SaveGame save) {
        RoundedCard card = createCard(18);
        card.setLayout(new BorderLayout(16, 0));
        card.setMaximumSize(HISTORY_CARD_MAX_SIZE);

        card.add(createHistoryInfoPanel(save), BorderLayout.CENTER);
        card.add(createHistoryActionsPanel(save), BorderLayout.EAST);
        return card;
    }

    private JPanel createHistoryInfoPanel(SaveGame save) {
        JPanel info = new JPanel(new GridLayout(2, 1, 0, 4));
        info.setOpaque(false);

        String word = save.getGame().getGoalWord().toUpperCase();
        String resultTag = save.isWon() ? "WON" : "LOST";
        Color titleColor = save.isWon() ? WORDLE_GREEN : DANGER;

        info.add(createLabel(save.getDisplayTitle() + "  •  " + word + "  •  " + resultTag, FONT_SUBHEAD, titleColor));
        info.add(createLabel(save.getConfigSummary(), FONT_SMALL, TEXT_MUTED));
        return info;
    }

    private JPanel createHistoryActionsPanel(SaveGame save) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actions.setOpaque(false);

        StyledButton viewButton = createButton("VIEW", ButtonStyle.SECONDARY);
        viewButton.addActionListener(e -> viewSave(save));

        StyledButton deleteButton = createButton("DELETE", ButtonStyle.DANGER);
        deleteButton.addActionListener(e -> confirmAndDeleteSave(save));

        actions.add(viewButton);
        actions.add(deleteButton);
        return actions;
    }

    private void viewSave(SaveGame save) {
        context.setActiveSave(save);
        context.navigateTo(AppContext.PANEL_GAME);
    }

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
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

import com.wordle.AppContext;
import com.wordle.SaveGame;

public class LoadGamePanel extends BasePanel {

    private static final Dimension EMPTY_CARD_SIZE = new Dimension(500, 190);
    private static final Dimension SAVE_CARD_MAX_SIZE = new Dimension(Integer.MAX_VALUE, 90);
    private static final int CARD_GAP = 12;

    private final JPanel listContainer = createListContainer();

    public LoadGamePanel(AppContext context) {
        super(context);
        add(createHeaderBar("Load Game", AppContext.PANEL_MENU), BorderLayout.NORTH);
        add(createScrollPane(), BorderLayout.CENTER);
    }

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

    private JPanel createListContainer() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBorder(new EmptyBorder(16, 28, 28, 28));
        return container;
    }

    private JScrollPane createScrollPane() {
        JScrollPane scroll = new JScrollPane(listContainer);
        styleScrollPane(scroll);
        return scroll;
    }

    private List<SaveGame> getInProgressSaves() {
        return context.getCurrentProfile().getSaves().stream()
            .filter(save -> !save.isFinished())
            .toList();
    }

    private JPanel createEmptyState() {
        RoundedCard card = createCard(36);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(EMPTY_CARD_SIZE);

        JLabel message = createLabel("No saved games yet.", FONT_HEADING, TEXT_MUTED);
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

    private JPanel createSaveCard(SaveGame save) {
        RoundedCard card = createCard(18);
        card.setLayout(new BorderLayout(16, 0));
        card.setMaximumSize(SAVE_CARD_MAX_SIZE);

        card.add(createSaveInfoPanel(save), BorderLayout.CENTER);
        card.add(createSaveActionsPanel(save), BorderLayout.EAST);
        return card;
    }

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

    private JPanel createSaveActionsPanel(SaveGame save) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actions.setOpaque(false);

        StyledButton loadButton = createButton("LOAD", ButtonStyle.PRIMARY);
        loadButton.addActionListener(e -> loadSave(save));

        StyledButton deleteButton = createButton("DELETE", ButtonStyle.DANGER);
        deleteButton.addActionListener(e -> confirmAndDeleteSave(save));

        actions.add(loadButton);
        actions.add(deleteButton);
        return actions;
    }

    private void loadSave(SaveGame save) {
        context.setActiveSave(save);
        context.navigateTo(AppContext.PANEL_GAME);
    }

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
package com.wordle.Panels;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.wordle.AppContext;
import com.wordle.SaveGame;
import com.wordle.UserProfile;

public class NewGamePanel extends BasePanel {

    private static final String[] GAME_MODES = {"Classic", "Hard", "Blind"};
    private static final String[] LANGUAGES  = {"English", "Hungarian"};

    private String selectedMode = "Classic";
    private String selectedLanguage = "English";
    private int wordLength = 5;
    private int guessCount = 6;

    private final StyledButton[] gameModeButtons = createGameModeButtons();
    private final StyledButton[] languageButtons = createLanguageButtons();
    private final JLabel wordLengthValueLabel    = createValueLabel(wordLength);
    private final JLabel guessCountValueLabel    = createValueLabel(guessCount);

    public NewGamePanel(AppContext context) {
        super(context);
        add(createHeaderBar("New Game", AppContext.PANEL_MENU), BorderLayout.NORTH);
        add(createCenterCard(), BorderLayout.CENTER);
    }

    private JPanel createCenterCard() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        RoundedCard card = createCard(32);
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = createGridBagConstraints();

        addSection(card, gbc, "GAMEMODE",    createButtonRow(gameModeButtons));
        addSection(card, gbc, "LANGUAGE",    createButtonRow(languageButtons));
        addSection(card, gbc, "WORD LENGTH", createStepper(wordLengthValueLabel, () -> adjustWordLength(-1), () -> adjustWordLength(1)));
        addSection(card, gbc, "GUESS COUNT", createStepper(guessCountValueLabel, () -> adjustGuessCount(-1), () -> adjustGuessCount(1)));

        gbc.insets = new Insets(6, 0, 0, 0);
        card.add(createStartButton(), gbc);

        center.add(card);
        return center;
    }

    private GridBagConstraints createGridBagConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        return gbc;
    }

    private void addSection(JPanel card, GridBagConstraints gbc, String title, Component content) {
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(createLabel(title, FONT_SUBHEAD, TEXT_MUTED), gbc);
        gbc.gridy++;

        gbc.insets = new Insets(0, 0, 22, 0);
        card.add(content, gbc);
        gbc.gridy++;
    }

    private JPanel createButtonRow(StyledButton[] buttons) {
        JPanel row = new JPanel(new GridLayout(1, buttons.length, 10, 0));
        row.setOpaque(false);
        for (StyledButton button : buttons) {
            row.add(button);
        }

        return row;
    }

    private StyledButton[] createGameModeButtons() {
        StyledButton[] buttons = new StyledButton[GAME_MODES.length];
        for (int i = 0; i < GAME_MODES.length; i++) {
            buttons[i] = createGameModeButton(GAME_MODES[i]);
        }

        return buttons;
    }

    private StyledButton createGameModeButton(String gameMode) {
        StyledButton button = createButton(
            gameMode,
            gameMode.equals(selectedMode) ? ButtonStyle.PRIMARY : ButtonStyle.SECONDARY
        );
        button.addActionListener(e -> selectMode(gameMode));

        return button;
    }

    private StyledButton[] createLanguageButtons() {
        StyledButton[] buttons = new StyledButton[LANGUAGES.length];
        for (int i = 0; i < LANGUAGES.length; i++) {
            buttons[i] = createLanguageButton(LANGUAGES[i]);
        }
        return buttons;
    }

    private StyledButton createLanguageButton(String language) {
        StyledButton button = createButton(
            language,
            language.equals(selectedLanguage) ? ButtonStyle.YELLOW : ButtonStyle.SECONDARY
        );
        button.addActionListener(e -> selectLanguage(language));

        return button;
    }

    private JLabel createValueLabel(int initialValue) {
        JLabel label = createLabel(String.valueOf(initialValue), FONT_HEADING, TEXT_PRIMARY);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        
        return label;
    }

    private JPanel createStepper(JLabel valueLabel, Runnable onDec, Runnable onInc) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);

        StyledButton minusButton = createButton("−", ButtonStyle.SECONDARY);
        minusButton.setPreferredSize(new Dimension(60, 42));
        minusButton.addActionListener(e -> onDec.run());

        StyledButton plusButton = createButton("+", ButtonStyle.SECONDARY);
        plusButton.setPreferredSize(new Dimension(60, 42));
        plusButton.addActionListener(e -> onInc.run());

        RoundedCard valueBox = new RoundedCard(BG_COLOR, BORDER_COLOR, 8);
        valueBox.setLayout(new GridBagLayout());
        valueBox.setPreferredSize(new Dimension(120, 42));
        valueBox.add(valueLabel);

        row.add(minusButton, BorderLayout.WEST);
        row.add(valueBox, BorderLayout.CENTER);
        row.add(plusButton, BorderLayout.EAST);
        return row;
    }

    private StyledButton createStartButton() {
        StyledButton startButton = createButton("START GAME", ButtonStyle.PRIMARY);
        startButton.setPreferredSize(new Dimension(420, 50));
        startButton.addActionListener(e -> startNewGame());
        
        return startButton;
    }

    private void selectMode(String mode) {
        selectedMode = mode;
        for (int i = 0; i < GAME_MODES.length; i++) {
            gameModeButtons[i].setButtonStyle(GAME_MODES[i].equals(mode) ? ButtonStyle.PRIMARY : ButtonStyle.SECONDARY);
        }
    }

    private void selectLanguage(String lang) {
        selectedLanguage = lang;
        for (int i = 0; i < LANGUAGES.length; i++) {
            languageButtons[i].setButtonStyle(LANGUAGES[i].equals(lang) ? ButtonStyle.YELLOW : ButtonStyle.SECONDARY);
        }
    }

    private void adjustWordLength(int delta) {
        wordLength = Math.max(3, Math.min(10, wordLength + delta));
        wordLengthValueLabel.setText(String.valueOf(wordLength));
    }

    private void adjustGuessCount(int delta) {
        guessCount = Math.max(1, Math.min(20, guessCount + delta));
        guessCountValueLabel.setText(String.valueOf(guessCount));
    }

    private void startNewGame() {
        UserProfile profile = context.getCurrentProfile();
        SaveGame newSave = new SaveGame(selectedMode, selectedLanguage, wordLength, guessCount);
        profile.addOrUpdateSave(newSave);
        profile.incrementGamesPlayed();
        profile.unlockAchievement("FIRST_GAME");
        context.saveCurrentProfile();

        context.setActiveSave(newSave);
        context.navigateTo(AppContext.PANEL_GAME);
    }
}
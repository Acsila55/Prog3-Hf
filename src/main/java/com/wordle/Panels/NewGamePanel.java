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

import com.wordle.App.PanelType;
import com.wordle.AppContext;
import com.wordle.SaveGame;
import com.wordle.UserProfile;

/**
 * The new game creation screen of the application.
 * Allows the player to select a game mode, language, word length, and
 * maximum guess count before starting a new game.
 */
public class NewGamePanel extends BasePanel {

    private static final String[] GAME_MODES = {"Classic", "Medium", "Hard"};
    private static final String[] LANGUAGES = {"English", "Hungarian"};

    private String selectedMode = "Classic";
    private String selectedLanguage = "English";
    private int wordLength = 5;
    private int guessCount = 6;

    private final StyledButton[] gameModeButtons = createGameModeButtons();
    private final StyledButton[] languageButtons = createLanguageButtons();
    private final JLabel wordLengthValueLabel = createValueLabel(wordLength);
    private final JLabel guessCountValueLabel = createValueLabel(guessCount);

    /**
     * Constructs the new game panel with a header bar and centered settings.
     *
     * @param context the shared AppContext used for profile access and navigation
     */
    public NewGamePanel(AppContext context) {
        super(context);
        add(createHeaderBar("New Game"), BorderLayout.NORTH);
        add(createCenterCard(), BorderLayout.CENTER);
    }

    /**
     * Creates the centered card containing all game configuration sections
     * and the start button.
     *
     * @return a JPanel wrapping the configuration card
     */
    private JPanel createCenterCard() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        RoundedCard card = createCard(32);
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = createGridBagConstraints();

        addSection(card, gbc, "GAMEMODE", createButtonRow(gameModeButtons));
        addSection(card, gbc, "LANGUAGE", createButtonRow(languageButtons));
        addSection(card, gbc, "WORD LENGTH", createStepper(wordLengthValueLabel, () -> adjustWordLength(-1), () -> adjustWordLength(1)));
        addSection(card, gbc, "GUESS COUNT", createStepper(guessCountValueLabel, () -> adjustGuessCount(-1), () -> adjustGuessCount(1)));

        gbc.insets = new Insets(6, 0, 0, 0);
        card.add(createStartButton(), gbc);

        center.add(card);

        return center;
    }

    /**
     * Creates default GridBagConstraints for stacking sttings sections vertically
     *
     * @return initialized GridBagConstraints
     */
    private GridBagConstraints createGridBagConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        return gbc;
    }

    /**
     * Adds a labeled settings section to the card and adjusts the constraints.
     *
     * @param card    the container panel to add the section to
     * @param gbc     the GridBagConstraints tracking the current row
     * @param title   the section heading text
     * @param content the component displayed under the heading
     */
    private void addSection(JPanel card, GridBagConstraints gbc, String title, Component content) {
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(createLabel(title, FONT_SUBHEAD, TEXT_MUTED), gbc);
        gbc.gridy++;

        gbc.insets = new Insets(0, 0, 22, 0);
        card.add(content, gbc);
        gbc.gridy++;
    }

    /**
     * Creates an array of buttons in an evenly spaced horizontal row.
     *
     * @param buttons the buttons to place in the row
     * @return a JPanel containing the buttons
     */
    private JPanel createButtonRow(StyledButton[] buttons) {
        JPanel row = new JPanel(new GridLayout(1, buttons.length, 10, 0));
        row.setOpaque(false);
        for (StyledButton button : buttons) {
            row.add(button);
        }

        return row;
    }

    /**
     * Creates selection buttons for all available game modes.
     *
     * @return an array of game mode StyledButtons
     */
    private StyledButton[] createGameModeButtons() {
        StyledButton[] buttons = new StyledButton[GAME_MODES.length];
        for (int i = 0; i < GAME_MODES.length; i++) {
            buttons[i] = createGameModeButton(GAME_MODES[i]);
        }

        return buttons;
    }

    /**
     * Creates a single game mode selection button an ActionListener.
     *
     * @param gameMode the name of the game mode
     * @return a configured StyledButton
     */
    private StyledButton createGameModeButton(String gameMode) {
        StyledButton button = createButton(
            gameMode,
            gameMode.equals(selectedMode) ? ButtonStyle.GREEN : ButtonStyle.BLACK
        );
        button.addActionListener(e -> selectMode(gameMode));

        return button;
    }

    /**
     * Creates selection buttons for all available languages.
     *
     * @return an array of language StyledButtons
     */
    private StyledButton[] createLanguageButtons() {
        StyledButton[] buttons = new StyledButton[LANGUAGES.length];
        for (int i = 0; i < LANGUAGES.length; i++) {
            buttons[i] = createLanguageButton(LANGUAGES[i]);
        }

        return buttons;
    }

    /**
     * Creates a single language selection button with an ActionListener.
     *
     * @param language the name of the language
     * @return a configured StyledButton
     */
    private StyledButton createLanguageButton(String language) {
        StyledButton button = createButton(
            language,
            language.equals(selectedLanguage) ? ButtonStyle.YELLOW : ButtonStyle.BLACK
        );
        button.addActionListener(e -> selectLanguage(language));

        return button;
    }

    /**
     * Creates a centered label displaying a numeric setting value.
     *
     * @param initialValue the initial numeric value to display
     * @return a styled JLabel
     */
    private JLabel createValueLabel(int initialValue) {
        JLabel label = createLabel(String.valueOf(initialValue), FONT_HEADING, TEXT_PRIMARY);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        
        return label;
    }

    /**
     * Creates a numeric stepper control with decrement and increment buttons
     * flanking a value display box.
     *
     * @param valueLabel the label displaying the current value
     * @param onDec      action to run when the minus button is clicked
     * @param onInc      action to run when the plus button is clicked
     * @return a JPanel containing the stepper control
     */
    private JPanel createStepper(JLabel valueLabel, Runnable onDec, Runnable onInc) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);

        StyledButton minusButton = createButton("−", ButtonStyle.BLACK);
        minusButton.setPreferredSize(new Dimension(60, 42));
        minusButton.addActionListener(e -> onDec.run());

        StyledButton plusButton = createButton("+", ButtonStyle.BLACK);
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

    /**
     * Creates the button that starts a new game with the selected settings.
     *
     * @return a configured StyledButton
     */
    private StyledButton createStartButton() {
        StyledButton startButton = createButton("START GAME", ButtonStyle.GREEN);
        startButton.setPreferredSize(new Dimension(420, 50));
        startButton.addActionListener(e -> startNewGame());
        
        return startButton;
    }

    /**
     * Updates the selected game mode and refreshes the game mode button styles.
     *
     * @param mode the newly selected game mode
     */
    private void selectMode(String mode) {
        selectedMode = mode;
        for (int i = 0; i < GAME_MODES.length; i++) {
            gameModeButtons[i].setButtonStyle(GAME_MODES[i].equals(mode) ? ButtonStyle.GREEN : ButtonStyle.BLACK);
        }
    }

    /**
     * Updates the selected language and refreshes the language button styles.
     *
     * @param lang the newly selected language
     */
    private void selectLanguage(String lang) {
        selectedLanguage = lang;
        for (int i = 0; i < LANGUAGES.length; i++) {
            languageButtons[i].setButtonStyle(LANGUAGES[i].equals(lang) ? ButtonStyle.YELLOW : ButtonStyle.BLACK);
        }
    }

    /**
     * Adjusts the word length by the given delta and updates its display label. 
     * The word length is limited between 3 and 10.
     * 
     * @param delta the amount to add to the current word length
     */
    private void adjustWordLength(int delta) {
        wordLength = Math.max(3, Math.min(10, wordLength + delta));
        wordLengthValueLabel.setText(String.valueOf(wordLength));
    }

    /**
     * Adjusts the maximum guess count by the given delta and updates its display label. 
     * The guess count is limited between 1 and 20.
     * 
     * @param delta the amount to add to the current guess count
     */
    private void adjustGuessCount(int delta) {
        guessCount = Math.max(1, Math.min(20, guessCount + delta));
        guessCountValueLabel.setText(String.valueOf(guessCount));
    }

    /**
     * Creates a new SaveGame with the configured settings, updates and persists
     * the current user profile, and navigates to the game panel.
     */
    private void startNewGame() {
        UserProfile profile = context.getCurrentProfile();
        SaveGame newSave = new SaveGame(selectedMode, selectedLanguage, wordLength, guessCount);
        profile.addOrUpdateSave(newSave);
        profile.incrementGamesPlayed();
        context.saveCurrentProfile();

        context.setActiveSave(newSave);
        context.navigateTo(PanelType.GAME);
    }

}

package com.wordle.Panels;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.wordle.App.PanelType;
import com.wordle.AppContext;
import com.wordle.Gamemodes.AbstractGame;
import com.wordle.Gamemodes.Game.LetterState;
import com.wordle.SaveGame;
import com.wordle.UserProfile;

/**
 * The active gameplay screen of the application.
 * Renders the letter grid, virtual keyboard, status messages, and end-of-game overlay,
 * and handles both physical and on-screen keyboard input.
 */
public class GamePanel extends BasePanel {

    private static final Dimension OVERLAY_BUTTON_ROW_SIZE = new Dimension(380, 44);
    private static final Color OVERLAY_BACKDROP = new Color(0, 0, 0, 195);

    private static final int TILE_GAP = 6;
    private static final int TILE_SIZE_DEFAULT = 56;
    private static final int TILE_SIZE_COMPACT = 46;
    private static final int COMPACT_WORD_LENGTH_THRESHOLD = 7;

    private static final String KEY_ENTER = "ENTER";
    private static final String KEY_BACKSPACE = "⌫";
    private static final String KEYBOARD_RESOURCE = "/keyboards.json";
    private static final Path KEYBOARD_FALLBACK_PATH = Paths.get("src/main/resources/keyboards.json");

    private static final Pattern LANG_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\[\\s*(\\[.*?\\])\\s*\\]", Pattern.DOTALL);
    private static final Pattern ROW_PATTERN = Pattern.compile("\\[(.*?)\\]", Pattern.DOTALL);
    private static final Pattern KEY_PATTERN = Pattern.compile("\"([^\"]+)\"");

    private JPanel headerBar;
    private final JLabel toastLabel = createCenteredLabel(" ", FONT_SMALL, YELLOW);
    private final JPanel gridWrapper = createGridWrapper();
    private final JPanel keyboardContainer = createKeyboardContainer();
    private final JPanel endOverlay;

    private JLabel endTitleLabel;
    private JLabel endSubtitleLabel;
    private GuessGraphicPanel guessGraphicPanel;

    private LetterCell[][] guessesGrid;
    private final Map<String, List<List<String>>> keyboardLayouts = loadKeyboardLayouts();
    private final Map<Character, KeyButton> keyButtons = new HashMap<>();
    private final Map<Character, Integer> keyPriority = new HashMap<>(); // 0=none, 1=absent, 2=present, 3=correct

    private AbstractGame game;
    private int wordLength = 5;
    private int maxGuesses = 6;
    private int currentRow = 0;
    private final StringBuilder currentInput = new StringBuilder();

    /**
     * Constructs the game panel with a header bar, layered game board,
     * end-of-game overlay, and physical keyboard listener.
     *
     * @param context the shared AppContext used for state access and navigation
     */
    public GamePanel(AppContext context) {
        super(context);
        this.endOverlay = createEndOverlay();
        this.headerBar = createHeaderBar(getTitleText(context.getActiveSave()));

        add(headerBar, BorderLayout.NORTH);
        add(createLayeredCenter(), BorderLayout.CENTER);
        attachKeyListener();
    }

    /**
     * Initializes the header, board, and virtual keyboard from the active save
     * whenever this panel becomes visible. Redirects to the main menu if no save is active.
     */
    @Override
    public void onShow() {
        endOverlay.setVisible(false);
        SaveGame save = context.getActiveSave();
        if (save == null) {
            context.navigateTo(PanelType.MENU);

            return;
        }

        refreshHeader(save);
        initializeGameState(save);
        buildGrid();
        buildVirtualKeyboard(save.getLanguage());
        restoreSavedGuesses(save);

        // Debug print answer
        System.out.println(game.getGoalWord());

        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    /**
     * Saves the active game and hides the end-of-game overlay when leaving this panel.
     */
    @Override
    public void onHide() {
        saveActiveGame();
        endOverlay.setVisible(false);
    }

    // --- UI Construction ---

    /**
     * Replaces the header bar so its title reflects the currently active save.
     *
     * @param save the active SaveGame whose configuration is displayed
     */
    private void refreshHeader(SaveGame save) {
        remove(headerBar);
        headerBar = createHeaderBar(getTitleText(save));
        add(headerBar, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    /**
     * Builds the header title summarizing the active game's language, word length, and tries.
     *
     * @param save the active SaveGame, or null if none is loaded
     * @return the formatted header title
     */
    private String getTitleText(SaveGame save) {
        if (save == null) {
            return "WORDLE";
        }

        return String.format("%s  •  %d Letters  •  %d Tries",
            save.getLanguage(), save.getWordLength(), save.getMaxGuesses());
    }

    /**
     * Creates a layered pane that stacks the end-of-game overlay above the gameplay area.
     *
     * @return a configured JLayeredPane
     */
    private JLayeredPane createLayeredCenter() {
        JLayeredPane layered = new JLayeredPane() {
            @Override
            public void doLayout() {
                for (Component c : getComponents()) {
                    c.setBounds(0, 0, getWidth(), getHeight());
                }
            }
        };

        endOverlay.setVisible(false);
        layered.add(createGameArea(), JLayeredPane.DEFAULT_LAYER);
        layered.add(endOverlay, JLayeredPane.PALETTE_LAYER);

        return layered;
    }

    /**
     * Creates the main gameplay area containing the status bar, scrollable letter grid,
     * and virtual keyboard.
     *
     * @return a configured JPanel holding the gameplay components
     */
    private JPanel createGameArea() {
        JPanel gameArea = new JPanel(new BorderLayout(0, 12));
        gameArea.setBackground(BG_COLOR);
        gameArea.setBorder(new EmptyBorder(10, 16, 16, 16));

        gameArea.add(createStatusBar(), BorderLayout.NORTH);
        gameArea.add(createGridScrollPane(), BorderLayout.CENTER);
        gameArea.add(keyboardContainer, BorderLayout.SOUTH);

        return gameArea;
    }

    /**
     * Creates the top status bar that displays transient toast messages.
     *
     * @return a configured JPanel containing the toast label
     */
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel();
        statusBar.setOpaque(false);
        statusBar.setLayout(new BoxLayout(statusBar, BoxLayout.Y_AXIS));
        statusBar.add(Box.createVerticalStrut(2));
        statusBar.add(toastLabel);

        return statusBar;
    }

    /**
     * Creates the centered wrapper panel that holds the letter grid.
     *
     * @return a configured JPanel using GridBagLayout
     */
    private JPanel createGridWrapper() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_COLOR);

        return wrapper;
    }

    /**
     * Wraps the letter grid in a styled scroll pane to support larger boards.
     *
     * @return a configured JScrollPane
     */
    private JScrollPane createGridScrollPane() {
        JScrollPane scroll = new JScrollPane(gridWrapper);
        styleScrollPane(scroll);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        return scroll;
    }

    /**
     * Creates the vertical container for the virtual keyboard rows.
     *
     * @return a configured JPanel for keyboard rows
     */
    private JPanel createKeyboardContainer() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBorder(new EmptyBorder(6, 0, 4, 0));

        return container;
    }

    /**
     * Creates the semi-transparent end-of-game overlay displaying the outcome,
     * target word, guess summary graphic, and action buttons.
     *
     * @return a configured JPanel representing the overlay
     */
    private JPanel createEndOverlay() {
        JPanel overlay = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(OVERLAY_BACKDROP);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlay.setOpaque(false);

        RoundedCard card = createCard(28);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        endTitleLabel = createCenteredLabel("YOU SOLVED IT!", FONT_HEADING, GREEN);
        endSubtitleLabel = createCenteredLabel(" ", FONT_BODY, TEXT_MUTED);
        guessGraphicPanel = new GuessGraphicPanel();
        guessGraphicPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(endTitleLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(endSubtitleLabel);
        card.add(Box.createVerticalStrut(18));
        card.add(guessGraphicPanel);
        card.add(Box.createVerticalStrut(20));
        card.add(createOverlayButtons());

        overlay.add(card);

        return overlay;
    }

    /**
     * Creates the action button row shown at the bottom of the end-of-game overlay.
     *
     * @return a JPanel containing the New Game and Back to Menu buttons
     */
    private JPanel createOverlayButtons() {
        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonRow.setOpaque(false);
        buttonRow.setMaximumSize(OVERLAY_BUTTON_ROW_SIZE);

        StyledButton newGameButton = createButton("NEW GAME", ButtonStyle.GREEN);
        StyledButton menuButton = createButton("BACK TO MENU", ButtonStyle.BLACK);
        newGameButton.setFocusable(false);
        menuButton.setFocusable(false);

        newGameButton.addActionListener(e -> startNewGameWithSameSettings());
        menuButton.addActionListener(e -> context.navigateTo(PanelType.MENU));

        buttonRow.add(newGameButton);
        buttonRow.add(menuButton);

        return buttonRow;
    }

    /**
     * Creates a horizontally centered label with the specified text, font, and color.
     *
     * @param text  the label text
     * @param font  the font to apply
     * @param color the foreground color
     * @return a configured JLabel
     */
    private JLabel createCenteredLabel(String text, Font font, Color color) {
        JLabel label = createLabel(text, font, color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    /**
     * Attaches a physical keyboard listener to handle letter entry, backspace, and submission.
     */
    private void attachKeyListener() {
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (endOverlay.isVisible()) {
                    return;
                }
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_BACK_SPACE) {
                    handleBackspace();
                } else if (code == KeyEvent.VK_ENTER) {
                    handleEnter();
                } else {
                    char ch = Character.toUpperCase(e.getKeyChar());
                    if (Character.isLetter(ch)) {
                        handleLetter(ch);
                    }
                }
            }
        });
    }

    // --- Board & Keyboard Setup ---

    /**
     * Resets the panel's internal gameplay state from the given saved game.
     *
     * @param save the active SaveGame to load
     */
    private void initializeGameState(SaveGame save) {
        this.game = save.getGame();
        this.wordLength = save.getWordLength();
        this.maxGuesses = save.getMaxGuesses();
        this.currentRow = 0;
        this.currentInput.setLength(0);
        toastLabel.setText(" ");
    }

    /**
     * Rebuilds the letter cell grid to match the current word length and max guess count.
     */
    private void buildGrid() {
        gridWrapper.removeAll();
        JPanel grid = new JPanel(new GridLayout(maxGuesses, wordLength, TILE_GAP, TILE_GAP));
        grid.setOpaque(false);

        guessesGrid = new LetterCell[maxGuesses][wordLength];
        int tileSize = wordLength > COMPACT_WORD_LENGTH_THRESHOLD ? TILE_SIZE_COMPACT : TILE_SIZE_DEFAULT;

        for (int r = 0; r < maxGuesses; r++) {
            for (int c = 0; c < wordLength; c++) {
                LetterCell cell = new LetterCell(tileSize);
                guessesGrid[r][c] = cell;
                grid.add(cell);
            }
        }

        gridWrapper.add(grid);
        gridWrapper.revalidate();
        gridWrapper.repaint();
    }

    /**
     * Rebuilds the on-screen virtual keyboard for the specified language.
     *
     * @param language the language whose keyboard layout should be rendered
     */
    private void buildVirtualKeyboard(String language) {
        keyboardContainer.removeAll();
        keyButtons.clear();
        keyPriority.clear();

        for (List<String> rowKeys : getKeyboardRows(language)) {
            keyboardContainer.add(createKeyboardRow(rowKeys));
        }

        keyboardContainer.revalidate();
        keyboardContainer.repaint();
    }

    /**
     * Creates a single horizontal row of virtual keyboard buttons.
     *
     * @param rowKeys the key labels in this row
     * @return a JPanel containing the row's KeyButtons
     */
    private JPanel createKeyboardRow(List<String> rowKeys) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        rowPanel.setOpaque(false);

        for (String key : rowKeys) {
            rowPanel.add(createKeyButton(key));
        }

        return rowPanel;
    }

    /**
     * Creates a single virtual keyboard button and binds its click handler.
     *
     * @param key the key label (a letter, ENTER, or backspace)
     * @return a configured KeyButton
     */
    private KeyButton createKeyButton(String key) {
        boolean wide = KEY_ENTER.equals(key) || KEY_BACKSPACE.equals(key);
        KeyButton button = new KeyButton(key, wide);
        button.setFocusable(false);

        if (KEY_ENTER.equals(key)) {
            button.addActionListener(e -> handleEnter());
        } else if (KEY_BACKSPACE.equals(key)) {
            button.addActionListener(e -> handleBackspace());
        } else {
            char ch = key.charAt(0);
            keyButtons.put(ch, button);
            keyPriority.put(ch, 0);
            button.addActionListener(e -> handleLetter(ch));
        }

        return button;
    }

    /**
     * Looks up the keyboard row definitions for the given language (case-insensitive).
     *
     * @param language the language name
     * @return a list of key rows for that language
     * @throws IllegalArgumentException if no layout exists for the language
     */
    private List<List<String>> getKeyboardRows(String language) {
        for (Map.Entry<String, List<List<String>>> entry : keyboardLayouts.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(language)) {
                return entry.getValue();
            }
        }
        throw new IllegalArgumentException("Unsupported keyboard language: " + language);
    }

    /**
     * Loads keyboard layouts from the classpath resource, falling back to the
     * local resources directory if needed.
     *
     * @return a map from language name to its keyboard rows
     * @throws IllegalStateException if the layout file cannot be found or read
     */
    private Map<String, List<List<String>>> loadKeyboardLayouts() {
        try (InputStream in = GamePanel.class.getResourceAsStream(KEYBOARD_RESOURCE)) {
            String json;
            if (in != null) {
                json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } else if (Files.exists(KEYBOARD_FALLBACK_PATH)) {
                json = Files.readString(KEYBOARD_FALLBACK_PATH, StandardCharsets.UTF_8);
            } else {
                throw new IllegalStateException("keyboards.json not found");
            }

            return parseKeyboardJson(json);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load keyboard layouts", e);
        }
    }

    /**
     * Parses the keyboard layout JSON into a map of language names to rows of key labels.
     *
     * @param json the raw JSON string defining keyboard layouts
     * @return a map from language name to its list of key rows
     */
    private Map<String, List<List<String>>> parseKeyboardJson(String json) {
        Map<String, List<List<String>>> layouts = new HashMap<>();
        Matcher langMatcher = LANG_PATTERN.matcher(json);

        while (langMatcher.find()) {
            String language = langMatcher.group(1);
            String rowsBlock = langMatcher.group(2);
            List<List<String>> rows = new ArrayList<>();

            Matcher rowMatcher = ROW_PATTERN.matcher(rowsBlock);
            while (rowMatcher.find()) {
                List<String> keys = new ArrayList<>();
                Matcher keyMatcher = KEY_PATTERN.matcher(rowMatcher.group(1));
                while (keyMatcher.find()) {
                    keys.add(keyMatcher.group(1));
                }
                rows.add(keys);
            }
            layouts.put(language, rows);
        }

        return layouts;
    }

    // --- Game Logic ---

    /**
     * Replays and renders all previously saved guesses onto the grid and keyboard.
     *
     * @param save the SaveGame containing previously submitted guesses
     */
    private void restoreSavedGuesses(SaveGame save) {
        for (String guess : save.getGuesses()) {
            if (currentRow >= maxGuesses) {
                break;
            }
            String normalized = guess.toLowerCase();
            LetterState[] states = game.guessWord(normalized);
            paintRow(currentRow, normalized, states);
            currentRow++;
        }
        scrollToRow(Math.min(currentRow, maxGuesses - 1));
    }

    /**
     * Checks whether the player can currently enter or submit letters.
     *
     * @param save the active SaveGame
     * @return true if input should be accepted, false otherwise
     */
    private boolean canAcceptInput(SaveGame save) {
        return !endOverlay.isVisible() && save != null && !save.isFinished() && currentRow < maxGuesses;
    }

    /**
     * Appends a typed letter to the current guess row if space remains.
     *
     * @param ch the uppercase letter entered by the player
     */
    private void handleLetter(char ch) {
        SaveGame save = context.getActiveSave();
        if (!canAcceptInput(save) || currentInput.length() >= wordLength) {
            return;
        }

        toastLabel.setText(" ");
        int col = currentInput.length();
        currentInput.append(ch);
        guessesGrid[currentRow][col].setTypedLetter(ch);
        scrollToRow(currentRow);
    }

    /**
     * Removes the last typed letter from the current guess row.
     */
    private void handleBackspace() {
        SaveGame save = context.getActiveSave();
        if (!canAcceptInput(save) || currentInput.length() == 0) {
            return;
        }

        toastLabel.setText(" ");
        int col = currentInput.length() - 1;
        currentInput.deleteCharAt(col);
        guessesGrid[currentRow][col].clear();
    }

    /**
     * Validates and submits the current guess if the game is accepting input.
     */
    private void handleEnter() {
        SaveGame save = context.getActiveSave();
        if (!canAcceptInput(save)) {
            return;
        }

        String guess = currentInput.toString().toLowerCase();
        if (!validateGuess(guess)) {
            return;
        }

        submitGuess(save, guess);
    }

    /**
     * Validates the current guess length, uniqueness, and dictionary membership,
     * showing a toast message if invalid.
     *
     * @param guess the lowercase guess string
     * @return true if the guess is valid and ready to submit, false otherwise
     */
    private boolean validateGuess(String guess) {
        if (guess.length() < wordLength) {
            showToast("Not enough letters", YELLOW);

            return false;
        }
        if (game.hasAlreadyBeenGuessed(guess)) {
            showToast("Already guessed", YELLOW);

            return false;
        }
        if (!game.isWordValid(guess)) {
            showToast("Word not valid", RED);

            return false;
        }

        return true;
    }

    /**
     * Evaluates a validated guess, updates the grid and save state,
     * and checks for win or loss conditions.
     *
     * @param save  the active SaveGame
     * @param guess the validated lowercase guess
     */
    private void submitGuess(SaveGame save, String guess) {
        toastLabel.setText(" ");
        LetterState[] states = game.guessWord(guess);
        paintRow(currentRow, guess, states);
        save.addGuess(guess);

        currentRow++;
        currentInput.setLength(0);

        if (guess.equals(game.getGoalWord())) {
            finishGame(save, true);
        } else if (currentRow >= maxGuesses) {
            finishGame(save, false);
        } else {
            persistSave(save);
            scrollToRow(currentRow);
        }
    }

    /**
     * Marks the game as finished, updates win statistics, persists the save,
     * and displays the end-of-game overlay.
     *
     * @param save the SaveGame that has concluded
     * @param won  true if the player guessed the target word
     */
    private void finishGame(SaveGame save, boolean won) {
        save.setFinished(true, won);
        if (won) {
            context.getCurrentProfile().incrementGamesWon();
        }
        persistSave(save);
        showEndOverlay(won, currentRow);
    }

    /**
     * Updates the save in the current user profile and writes the profile to disk.
     *
     * @param save the SaveGame to persist
     */
    private void persistSave(SaveGame save) {
        UserProfile profile = context.getCurrentProfile();
        if (profile != null) {
            profile.addOrUpdateSave(save);
            context.saveCurrentProfile();
        }
    }

    /**
     * Updates the last-saved timestamp and persists the currently active game, if present.
     */
    private void saveActiveGame() {
        SaveGame active = context.getActiveSave();
        if (active != null) {
            active.updateLastSaved();
            persistSave(active);
        }
    }

    /**
     * Populates and displays the end-of-game overlay with the final result.
     *
     * @param won         true if the player won
     * @param guessesUsed the number of guesses submitted
     */
    private void showEndOverlay(boolean won, int guessesUsed) {
        endTitleLabel.setText(won ? "YOU WON!" : "YOU LOST!");
        endTitleLabel.setForeground(won ? GREEN : RED);
        endSubtitleLabel.setText((won ? "Word: " : "The word was: ") + game.getGoalWord().toUpperCase());
        guessGraphicPanel.setData(guessesUsed, maxGuesses, won);

        endOverlay.setVisible(true);
        endOverlay.revalidate();
        endOverlay.repaint();
    }

    /**
     * Colors an evaluated grid row and upgrades the corresponding virtual keyboard keys.
     *
     * @param row    the grid row index to paint
     * @param guess  the submitted guess word
     * @param states the evaluated LetterState for each character
     */
    private void paintRow(int row, String guess, LetterState[] states) {
        for (int i = 0; i < wordLength; i++) {
            char displayChar = Character.toUpperCase(guess.charAt(i));
            int priority = getStatePriority(states[i]);
            Color tileColor = getStateColor(states[i]);
            guessesGrid[row][i].setEvaluated(displayChar, tileColor);
            updateKeyColor(displayChar, priority, tileColor);
        }
    }

    /**
     * Maps a LetterState to its numeric priority so stronger matches
     * are never overwritten by weaker ones on the virtual keyboard.
     *
     * @param state the evaluated LetterState
     * @return the priority value (3=CORRECT, 2=PRESENT, 1=ABSENT)
     */
    private int getStatePriority(LetterState state) {
        return switch (state) {
            case CORRECT -> 3;
            case PRESENT -> 2;
            case ABSENT -> 1;
        };
    }

    /**
     * Maps a LetterState to its corresponding tile and key color.
     *
     * @param state the evaluated LetterState
     * @return the Color representing the state
     */
    private Color getStateColor(LetterState state) {
        return switch (state) {
            case CORRECT -> GREEN;
            case PRESENT -> YELLOW;
            case ABSENT -> GRAY;
        };
    }

    /**
     * Updates a virtual keyboard button's color if the new state has a higher priority
     * than its previously recorded state.
     *
     * @param ch       the uppercase letter on the key
     * @param priority the priority of the new LetterState
     * @param color    the color to apply if priority increased
     */
    private void updateKeyColor(char ch, int priority, Color color) {
        KeyButton button = keyButtons.get(ch);
        if (button == null) {
            return;
        }
        if (priority > keyPriority.getOrDefault(ch, 0)) {
            keyPriority.put(ch, priority);
            button.setKeyColor(color);
        }
    }

    /**
     * Scrolls the letter grid so the specified row is visible inside the scroll pane.
     *
     * @param row the target row index
     */
    private void scrollToRow(int row) {
        if (guessesGrid == null || row < 0 || row >= guessesGrid.length) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            LetterCell cell = guessesGrid[row][0];
            Rectangle rect = SwingUtilities.convertRectangle(cell.getParent(), cell.getBounds(), gridWrapper);
            gridWrapper.scrollRectToVisible(rect);
        });
    }

    /**
     * Displays a transient feedback message in the status bar.
     *
     * @param message the text to show
     * @param color   the foreground color of the message
     */
    private void showToast(String message, Color color) {
        toastLabel.setForeground(color);
        toastLabel.setText(message);
    }

    /**
     * Starts a fresh game using the same mode, language, word length, and max guesses
     * as the currently active save.
     */
    private void startNewGameWithSameSettings() {
        SaveGame current = context.getActiveSave();
        if (current == null) {
            context.navigateTo(PanelType.MENU);

            return;
        }

        UserProfile profile = context.getCurrentProfile();
        SaveGame newSave = new SaveGame(
            current.getGameMode(),
            current.getLanguage(),
            current.getWordLength(),
            current.getMaxGuesses()
        );
        profile.addOrUpdateSave(newSave);
        profile.incrementGamesPlayed();
        context.saveCurrentProfile();

        context.setActiveSave(newSave);
        context.navigateTo(PanelType.GAME);
    }

    // --- After Game Summary ---

    /**
     * Visual bar graphic rendered inside the end-of-game overlay to display
     * how many guesses were used out of the maximum allowed.
     */
    private static class GuessGraphicPanel extends JPanel {
        private static final Dimension PANEL_SIZE = new Dimension(380, 118);

        private int guessesUsed = 1;
        private int maxGuesses = 6;
        private boolean won = true;

        /**
         * Constructs the guess summary graphic with a fixed preferred and maximum size.
         */
        public GuessGraphicPanel() {
            setPreferredSize(PANEL_SIZE);
            setMaximumSize(PANEL_SIZE);
            setOpaque(false);
        }

        /**
         * Updates the graphic data and schedules a repaint.
         *
         * @param guessesUsed the number of guesses taken
         * @param maxGuesses  the maximum number of guesses allowed
         * @param won         true if the player won the game
         */
        public void setData(int guessesUsed, int maxGuesses, boolean won) {
            this.guessesUsed = guessesUsed;
            this.maxGuesses = Math.max(1, maxGuesses);
            this.won = won;
            repaint();
        }

        /**
         * Paints the rounded container, headline, and per-guess progress bars.
         *
         * @param g the Graphics context used for painting
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            drawBackground(g2, getWidth(), getHeight());
            drawHeadline(g2, getWidth());
            drawGuessBars(g2, getWidth(), getHeight());

            g2.dispose();
        }

        /**
         * Paints the rounded background and border of the summary panel.
         */
        private void drawBackground(Graphics2D g2, int w, int h) {
            g2.setColor(BG_COLOR);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            g2.setColor(BORDER_COLOR);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
        }

        /**
         * Paints the centered win or loss summary headline.
         */
        private void drawHeadline(Graphics2D g2, int w) {
            String headline = won
                ? String.format("SOLVED IN %d / %d %s", guessesUsed, maxGuesses, guessesUsed == 1 ? "GUESS" : "GUESSES")
                : String.format("USED ALL %d / %d GUESSES", guessesUsed, maxGuesses);
            g2.setFont(FONT_SUBHEAD);
            FontMetrics headerFm = g2.getFontMetrics();
            g2.setColor(won ? GREEN : RED);
            g2.drawString(headline, (w - headerFm.stringWidth(headline)) / 2, 26);
        }

        /**
         * Paints the row of bars representing each allowed guess and their index labels.
         */
        private void drawGuessBars(Graphics2D g2, int w, int h) {
            int padX = 20;
            int gap = maxGuesses > 12 ? 3 : 6;
            int availW = w - (padX * 2) - gap * (maxGuesses - 1);
            int barW = Math.max(8, availW / maxGuesses);
            int totalBarsW = barW * maxGuesses + gap * (maxGuesses - 1);
            int startX = (w - totalBarsW) / 2;

            int baseBottomY = h - 28;
            int normalBarH = 34;
            int winBarH = 44;

            g2.setFont(FONT_SMALL);
            FontMetrics numFm = g2.getFontMetrics();

            for (int i = 0; i < maxGuesses; i++) {
                int x = startX + i * (barW + gap);
                boolean isWinningBar = won && (i == guessesUsed - 1);
                boolean isUsedBar = i < guessesUsed;

                int barH = isWinningBar ? winBarH : normalBarH;
                int y = baseBottomY - barH;

                drawBar(g2, x, y, barW, barH, isWinningBar, isUsedBar);

                boolean showLabel = maxGuesses <= 12 || i == 0 || i == maxGuesses - 1 || i == guessesUsed - 1;
                if (showLabel) {
                    String num = String.valueOf(i + 1);
                    g2.setColor(isWinningBar ? TEXT_PRIMARY : TEXT_MUTED);
                    int tx = x + (barW - numFm.stringWidth(num)) / 2;
                    g2.drawString(num, tx, h - 10);
                }
            }
        }

        /**
         * Paints a single rounded bar styled according to whether it was unused, used, or winning.
         */
        private void drawBar(Graphics2D g2, int x, int y, int barW, int barH, boolean isWinningBar, boolean isUsedBar) {
            if (isWinningBar) {
                g2.setColor(GREEN);
                g2.fillRoundRect(x, y, barW, barH, 6, 6);
            } else if (isUsedBar) {
                g2.setColor(won ? YELLOW : RED);
                g2.fillRoundRect(x, y, barW, barH, 6, 6);
            } else {
                g2.setColor(SURFACE_ALT);
                g2.fillRoundRect(x, y, barW, barH, 6, 6);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(x, y, barW - 1, barH - 1, 6, 6);
            }
        }
    }

    // --- Letter Cell ---

    /**
     * A single letter tile in the Wordle grid.
     * Supports empty, actively typed, and evaluated (colored) visual states.
     */
    private static class LetterCell extends JPanel {
        private char letter = ' ';
        private Color fillColor = null;
        private Color borderColor = BORDER_COLOR;

        /**
         * Constructs a square letter cell of the given pixel size.
         *
         * @param size the width and height of the tile in pixels
         */
        public LetterCell(int size) {
            setFont(new Font(FONT_TYPE, Font.BOLD, Math.max(18, (int) (size * 0.52))));
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setOpaque(false);
        }

        /**
         * Displays an unsubmitted letter with an active border highlight.
         *
         * @param ch the letter to display
         */
        public void setTypedLetter(char ch) {
            this.letter = ch;
            this.fillColor = null;
            this.borderColor = BORDER_ACTIVE;
            repaint();
        }

        /**
         * Resets the cell to its empty state.
         */
        public void clear() {
            this.letter = ' ';
            this.fillColor = null;
            this.borderColor = BORDER_COLOR;
            repaint();
        }

        /**
         * Displays an evaluated letter filled with its result color.
         *
         * @param ch   the letter to display
         * @param fill the background color representing the evaluation state
         */
        public void setEvaluated(char ch, Color fill) {
            this.letter = ch;
            this.fillColor = fill;
            this.borderColor = fill;
            repaint();
        }

        /**
         * Paints the tile background, border (when unevaluated), and centered letter.
         *
         * @param g the Graphics context used for painting
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (fillColor != null) {
                g2.setColor(fillColor);
                g2.fillRect(0, 0, w, h);
            } else {
                g2.setColor(BG_COLOR);
                g2.fillRect(0, 0, w, h);
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(1, 1, w - 3, h - 3);
            }

            if (letter != ' ') {
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String s = String.valueOf(letter);
                int tx = (w - fm.stringWidth(s)) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(s, tx, ty);
            }

            g2.dispose();
        }
    }

    // --- Virtual Keyboard Key ---

    /**
     * A custom rounded button representing a single key on the virtual keyboard.
     */
    private static class KeyButton extends JButton {
        private final String label;
        private Color baseColor = KEY_BG;
        private boolean hovered = false;

        /**
         * Constructs a virtual keyboard button.
         *
         * @param text the key label to render
         * @param wide true for wider action keys (ENTER and backspace), false for letter keys
         */
        public KeyButton(String text, boolean wide) {
            super("");
            this.label = text;
            setFont(new Font(FONT_TYPE, Font.BOLD, wide ? 13 : 16));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(wide ? 78 : 48, 54));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        /**
         * Updates the key's fill color to reflect its evaluated letter state.
         *
         * @param color the new background color
         */
        public void setKeyColor(Color color) {
            this.baseColor = color;
            repaint();
        }

        /**
         * Paints the rounded key background (brightened on hover) and centered label.
         *
         * @param g the Graphics context used for painting
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fill = hovered ? baseColor.brighter() : baseColor;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);

            g2.setColor(TEXT_PRIMARY);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(label)) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(label, tx, ty);

            g2.dispose();
        }
    }

}

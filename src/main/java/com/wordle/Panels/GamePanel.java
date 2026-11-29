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

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import com.wordle.AppContext;
import com.wordle.Gamemodes.AbstractGame;
import com.wordle.Gamemodes.Game.LetterState;
import com.wordle.SaveGame;
import com.wordle.UserProfile;


public class GamePanel extends BasePanel {

    private static final String KEYBOARD_RESOURCE = "/keyboards.json";
    private static final Path KEYBOARD_CONFIG_PATH = Paths.get("src/main/resources/keyboards.json");
    private static final String DEFAULT_LANGUAGE = "English";
    private static final Dimension BACK_BUTTON_SIZE = new Dimension(104, 36);
    private static final Dimension OVERLAY_BTN_ROW_SIZE = new Dimension(380, 44);
    private static final int TOAST_DURATION_MS = 2500;
    private static final int TILE_GAP = 6;

    private final JLabel hudInfoLabel = createCenteredLabel("WORDLE", FONT_SUBHEAD, TEXT_PRIMARY);
    private final JLabel toastLabel   = createCenteredLabel(" ", FONT_SMALL, WORDLE_YELLOW);
    private final JPanel gridWrapper  = createGridWrapper();
    private final JPanel keyboardContainer = createKeyboardContainer();
    private final JPanel endOverlay;

    private JLabel endTitleLabel;
    private JLabel endSubtitleLabel;
    private GuessGraphicPanel guessGraphicPanel;

    private TileCell[][] tiles;
    private final Map<String, List<List<String>>> keyboardLayouts = loadKeyboardLayouts();
    private final Map<Character, KeyButton> keyButtons = new HashMap<>();
    private final Map<Character, Integer> keyPriority = new HashMap<>(); // 0=none, 1=absent, 2=present, 3=correct

    private AbstractGame game;
    private int wordLength = 5;
    private int maxGuesses = 6;
    private int currentRow = 0;
    private final StringBuilder currentInput = new StringBuilder();

    public GamePanel(AppContext context) {
        super(context);
        this.endOverlay = createEndOverlay();

        add(createTopBar(), BorderLayout.NORTH);
        add(createLayeredCenter(), BorderLayout.CENTER);
        attachKeyListener();
    }

    @Override
    public void onShow() {
        endOverlay.setVisible(false);
        SaveGame save = context.getActiveSave();
        if (save == null) {
            context.navigateTo(AppContext.PANEL_MENU);
            return;
        }

        initializeGameState(save);
        buildGrid();
        buildVirtualKeyboard(save.getLanguage());
        restoreSavedGuesses(save);

        // Debug
        System.out.println(game.getGoalWord());
        
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    // --- UI Construction ---

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setBackground(BG_COLOR);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            new EmptyBorder(12, 24, 12, 24)
        ));

        StyledButton backBtn = createButton("← Back", ButtonStyle.SECONDARY);
        backBtn.setPreferredSize(BACK_BUTTON_SIZE);
        backBtn.setFocusable(false);
        backBtn.addActionListener(e -> saveAndReturnToMenu());

        JPanel centerBar = new JPanel();
        centerBar.setOpaque(false);
        centerBar.setLayout(new BoxLayout(centerBar, BoxLayout.Y_AXIS));
        centerBar.add(hudInfoLabel);
        centerBar.add(Box.createVerticalStrut(2));
        centerBar.add(toastLabel);

        JPanel rightSpacer = new JPanel();
        rightSpacer.setOpaque(false);
        rightSpacer.setPreferredSize(BACK_BUTTON_SIZE);

        topBar.add(backBtn, BorderLayout.WEST);
        topBar.add(centerBar, BorderLayout.CENTER);
        topBar.add(rightSpacer, BorderLayout.EAST);
        return topBar;
    }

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

    private JPanel createGameArea() {
        JPanel gameArea = new JPanel(new BorderLayout(0, 12));
        gameArea.setBackground(BG_COLOR);
        gameArea.setBorder(new EmptyBorder(14, 16, 16, 16));

        gameArea.add(createGridScrollPane(), BorderLayout.CENTER);
        gameArea.add(keyboardContainer, BorderLayout.SOUTH);
        return gameArea;
    }

    private JPanel createGridWrapper() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_COLOR);
        return wrapper;
    }

    private JScrollPane createGridScrollPane() {
        JScrollPane scroll = new JScrollPane(gridWrapper);
        styleScrollPane(scroll);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        return scroll;
    }

    private JPanel createKeyboardContainer() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBorder(new EmptyBorder(6, 0, 4, 0));
        return container;
    }

    private JPanel createEndOverlay() {
        JPanel overlay = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 195));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlay.setOpaque(false);

        RoundedCard card = createCard(28);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        endTitleLabel = createCenteredLabel("YOU SOLVED IT!", FONT_HEADING, WORDLE_GREEN);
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

    private JPanel createOverlayButtons() {
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(OVERLAY_BTN_ROW_SIZE);

        StyledButton newGameBtn = createButton("NEW GAME", ButtonStyle.PRIMARY);
        StyledButton menuBtn = createButton("BACK TO MENU", ButtonStyle.SECONDARY);
        newGameBtn.setFocusable(false);
        menuBtn.setFocusable(false);

        newGameBtn.addActionListener(e -> startNewGameWithSameSettings());
        menuBtn.addActionListener(e -> saveAndReturnToMenu());

        btnRow.add(newGameBtn);
        btnRow.add(menuBtn);
        return btnRow;
    }

    private JLabel createCenteredLabel(String text, Font font, Color color) {
        JLabel label = createLabel(text, font, color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private void attachKeyListener() {
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (endOverlay.isVisible()) return;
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

    private void initializeGameState(SaveGame save) {
        this.game = save.getGame();
        this.wordLength = save.getWordLength();
        this.maxGuesses = save.getMaxGuesses();
        this.currentRow = 0;
        this.currentInput.setLength(0);

        hudInfoLabel.setText(String.format("%s  •  %s  •  %d Letters",
            save.getGameMode().toUpperCase(), save.getLanguage(), wordLength));
        toastLabel.setText(" ");
    }

    private void buildGrid() {
        gridWrapper.removeAll();
        JPanel grid = new JPanel(new GridLayout(maxGuesses, wordLength, TILE_GAP, TILE_GAP));
        grid.setOpaque(false);

        tiles = new TileCell[maxGuesses][wordLength];
        int tileSize = wordLength > 7 ? 46 : 56;

        for (int r = 0; r < maxGuesses; r++) {
            for (int c = 0; c < wordLength; c++) {
                TileCell cell = new TileCell(tileSize);
                tiles[r][c] = cell;
                grid.add(cell);
            }
        }

        gridWrapper.add(grid);
        gridWrapper.revalidate();
        gridWrapper.repaint();
    }

    private void buildVirtualKeyboard(String language) {
        keyboardContainer.removeAll();
        keyButtons.clear();
        keyPriority.clear();

        List<List<String>> rows = getKeyboardRows(language);
        for (List<String> rowKeys : rows) {
            keyboardContainer.add(createKeyboardRow(rowKeys));
        }

        keyboardContainer.revalidate();
        keyboardContainer.repaint();
    }

    private JPanel createKeyboardRow(List<String> rowKeys) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        rowPanel.setOpaque(false);

        for (String key : rowKeys) {
            rowPanel.add(createKeyButton(key));
        }
        return rowPanel;
    }

    private KeyButton createKeyButton(String key) {
        boolean wide = key.equals("ENTER") || key.equals("⌫");
        KeyButton btn = new KeyButton(key, wide);
        btn.setFocusable(false);

        if (key.equals("ENTER")) {
            btn.addActionListener(e -> handleEnter());
        } else if (key.equals("⌫")) {
            btn.addActionListener(e -> handleBackspace());
        } else {
            char ch = key.charAt(0);
            keyButtons.put(ch, btn);
            keyPriority.put(ch, 0);
            btn.addActionListener(e -> handleLetter(ch));
        }
        return btn;
    }

    private List<List<String>> getKeyboardRows(String language) {
        for (Map.Entry<String, List<List<String>>> entry : keyboardLayouts.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(language)) {
                return entry.getValue();
            }
        }
        return keyboardLayouts.getOrDefault(DEFAULT_LANGUAGE, List.of());
    }

    private Map<String, List<List<String>>> loadKeyboardLayouts() {
        try (InputStream in = GamePanel.class.getResourceAsStream(KEYBOARD_RESOURCE)) {
            String json;
            if (in != null) {
                json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } else if (Files.exists(KEYBOARD_CONFIG_PATH)) {
                json = Files.readString(KEYBOARD_CONFIG_PATH, StandardCharsets.UTF_8);
            } else {
                throw new IllegalStateException(
                    "keyboard.json not found on classpath (" + KEYBOARD_RESOURCE + ") or at " + KEYBOARD_CONFIG_PATH.toAbsolutePath()
                );
            }
            return parseKeyboardJson(json);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load keyboard layouts", e);
        }
    }

    private Map<String, List<List<String>>> parseKeyboardJson(String json) {
        Map<String, List<List<String>>> layouts = new HashMap<>();
        Pattern langPattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\[\\s*(\\[.*?\\])\\s*\\]", Pattern.DOTALL);
        Pattern rowPattern = Pattern.compile("\\[(.*?)\\]", Pattern.DOTALL);
        Pattern keyPattern = Pattern.compile("\"([^\"]+)\"");

        Matcher langMatcher = langPattern.matcher(json);
        while (langMatcher.find()) {
            String language = langMatcher.group(1);
            String rowsBlock = langMatcher.group(2);
            List<List<String>> rows = new ArrayList<>();

            Matcher rowMatcher = rowPattern.matcher(rowsBlock);
            while (rowMatcher.find()) {
                List<String> keys = new ArrayList<>();
                Matcher keyMatcher = keyPattern.matcher(rowMatcher.group(1));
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

    private void restoreSavedGuesses(SaveGame save) {
        for (String guess : save.getGuesses()) {
            if (currentRow >= maxGuesses) break;
            String normalized = guess.toLowerCase();
            LetterState[] states = game.guessWord(normalized);
            paintRow(currentRow, normalized, states);
            currentRow++;
        }
        scrollToRow(Math.min(currentRow, maxGuesses - 1));
    }

    private boolean canAcceptInput(SaveGame save) {
        return !endOverlay.isVisible() && save != null && !save.isFinished() && currentRow < maxGuesses;
    }

    private void handleLetter(char ch) {
        SaveGame save = context.getActiveSave();
        if (!canAcceptInput(save) || currentInput.length() >= wordLength) return;

        int col = currentInput.length();
        currentInput.append(ch);
        tiles[currentRow][col].setTypedLetter(ch);
        scrollToRow(currentRow);
    }

    private void handleBackspace() {
        SaveGame save = context.getActiveSave();
        if (!canAcceptInput(save) || currentInput.length() == 0) return;

        int col = currentInput.length() - 1;
        currentInput.deleteCharAt(col);
        tiles[currentRow][col].clear();
    }

    private void handleEnter() {
        SaveGame save = context.getActiveSave();
        if (!canAcceptInput(save)) return;

        if (currentInput.length() < wordLength) {
            showToast("Not enough letters", WORDLE_YELLOW);
            return;
        }

        String guess = currentInput.toString().toLowerCase();
        if (game.hasAlreadyBeenGuessed(guess)) {
            showToast("Already guessed", WORDLE_YELLOW);
            return;
        }
        if (!game.isWordValid(guess)) {
            showToast("Not in word list", DANGER);
            return;
        }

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

    private void finishGame(SaveGame save, boolean won) {
        save.setFinished(true, won);
        UserProfile profile = context.getCurrentProfile();
        if (won) {
            profile.incrementGamesWon();
            profile.unlockAchievement("FIRST_WIN");
        }
        persistSave(save);
        showEndOverlay(won, currentRow);
    }

    private void persistSave(SaveGame save) {
        context.getCurrentProfile().addOrUpdateSave(save);
        context.saveCurrentProfile();
    }

    private void showEndOverlay(boolean won, int guessesUsed) {
        endTitleLabel.setText(won ? "YOU WON!" : "YOU LOST!");
        endTitleLabel.setForeground(won ? WORDLE_GREEN : DANGER);
        endSubtitleLabel.setText((won ? "Word: " : "The word was: ") + game.getGoalWord().toUpperCase());
        guessGraphicPanel.setData(guessesUsed, maxGuesses, won);

        endOverlay.setVisible(true);
        endOverlay.revalidate();
        endOverlay.repaint();
    }

    private void paintRow(int row, String guess, LetterState[] states) {
        for (int i = 0; i < wordLength; i++) {
            char displayChar = Character.toUpperCase(guess.charAt(i));
            int priority = switch (states[i]) {
                case CORRECT -> 3;
                case PRESENT -> 2;
                case ABSENT -> 1;
            };
            Color tileColor = switch (states[i]) {
                case CORRECT -> WORDLE_GREEN;
                case PRESENT -> WORDLE_YELLOW;
                case ABSENT -> WORDLE_GRAY;
            };
            tiles[row][i].setEvaluated(displayChar, tileColor);
            updateKeyColor(displayChar, priority, tileColor);
        }
    }

    private void updateKeyColor(char ch, int priority, Color color) {
        KeyButton btn = keyButtons.get(ch);
        if (btn == null) return;
        if (priority > keyPriority.getOrDefault(ch, 0)) {
            keyPriority.put(ch, priority);
            btn.setKeyColor(color);
        }
    }

    private void scrollToRow(int row) {
        if (tiles == null || row < 0 || row >= tiles.length) return;
        SwingUtilities.invokeLater(() -> {
            TileCell cell = tiles[row][0];
            Rectangle rect = SwingUtilities.convertRectangle(cell.getParent(), cell.getBounds(), gridWrapper);
            gridWrapper.scrollRectToVisible(rect);
        });
    }

    private void showToast(String message, Color color) {
        toastLabel.setForeground(color);
        toastLabel.setText(message);
        Timer t = new Timer(TOAST_DURATION_MS, e -> toastLabel.setText(" "));
        t.setRepeats(false);
        t.start();
    }

    private void startNewGameWithSameSettings() {
        SaveGame current = context.getActiveSave();
        if (current == null) {
            context.navigateTo(AppContext.PANEL_MENU);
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
        profile.unlockAchievement("FIRST_GAME");
        context.saveCurrentProfile();

        context.setActiveSave(newSave);
        context.navigateTo(AppContext.PANEL_GAME);
    }

    private void saveAndReturnToMenu() {
        SaveGame active = context.getActiveSave();
        UserProfile profile = context.getCurrentProfile();
        if (active != null && profile != null) {
            active.touchTimestamp();
            profile.addOrUpdateSave(active);
            context.saveCurrentProfile();
        }
        endOverlay.setVisible(false);
        context.navigateTo(AppContext.PANEL_MENU);
    }

    // --- Victory Guess Graphic Component ---

    private static class GuessGraphicPanel extends JPanel {
        private int guessesUsed = 1;
        private int maxGuesses = 6;
        private boolean won = true;

        public GuessGraphicPanel() {
            setPreferredSize(new Dimension(380, 118));
            setMaximumSize(new Dimension(380, 118));
            setOpaque(false);
        }

        public void setData(int guessesUsed, int maxGuesses, boolean won) {
            this.guessesUsed = guessesUsed;
            this.maxGuesses = Math.max(1, maxGuesses);
            this.won = won;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(BG_COLOR);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            g2.setColor(BORDER_COLOR);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

            String headline = won
                ? String.format("SOLVED IN %d / %d %s", guessesUsed, maxGuesses, guessesUsed == 1 ? "GUESS" : "GUESSES")
                : String.format("USED ALL %d / %d GUESSES", guessesUsed, maxGuesses);
            g2.setFont(FONT_SUBHEAD);
            FontMetrics headerFm = g2.getFontMetrics();
            g2.setColor(won ? WORDLE_GREEN : DANGER);
            g2.drawString(headline, (w - headerFm.stringWidth(headline)) / 2, 26);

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

                if (isWinningBar) {
                    g2.setColor(WORDLE_GREEN);
                    g2.fillRoundRect(x, y, barW, barH, 6, 6);
                } else if (isUsedBar) {
                    g2.setColor(won ? WORDLE_YELLOW : DANGER);
                    g2.fillRoundRect(x, y, barW, barH, 6, 6);
                } else {
                    g2.setColor(SURFACE_ALT);
                    g2.fillRoundRect(x, y, barW, barH, 6, 6);
                    g2.setColor(BORDER_COLOR);
                    g2.drawRoundRect(x, y, barW - 1, barH - 1, 6, 6);
                }

                boolean showLabel = maxGuesses <= 12 || i == 0 || i == maxGuesses - 1 || i == guessesUsed - 1;
                if (showLabel) {
                    String num = String.valueOf(i + 1);
                    g2.setColor(isWinningBar ? TEXT_PRIMARY : TEXT_MUTED);
                    int tx = x + (barW - numFm.stringWidth(num)) / 2;
                    g2.drawString(num, tx, h - 10);
                }
            }

            g2.dispose();
        }
    }

    // --- Wordle Tile Component ---

    private static class TileCell extends JPanel {
        private char letter = ' ';
        private Color fillColor = null;
        private Color borderColor = BORDER_COLOR;

        public TileCell(int size) {
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setOpaque(false);
        }

        public void setTypedLetter(char ch) {
            this.letter = ch;
            this.fillColor = null;
            this.borderColor = BORDER_ACTIVE;
            repaint();
        }

        public void clear() {
            this.letter = ' ';
            this.fillColor = null;
            this.borderColor = BORDER_COLOR;
            repaint();
        }

        public void setEvaluated(char ch, Color fill) {
            this.letter = ch;
            this.fillColor = fill;
            this.borderColor = fill;
            repaint();
        }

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
                Font f = new Font("SansSerif", Font.BOLD, Math.max(18, (int) (h * 0.52)));
                g2.setFont(f);
                FontMetrics fm = g2.getFontMetrics();
                String s = String.valueOf(letter);
                int tx = (w - fm.stringWidth(s)) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(s, tx, ty);
            }

            g2.dispose();
        }
    }

    // --- Virtual Keyboard Key Button ---

    private static class KeyButton extends JButton {
        private final String label;
        private Color baseColor = KEY_BG;
        private boolean hovered = false;

        public KeyButton(String text, boolean wide) {
            super("");
            this.label = text;
            setFont(new Font("SansSerif", Font.BOLD, wide ? 13 : 16));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(wide ? 78 : 48, 54));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }

        public void setKeyColor(Color color) {
            this.baseColor = color;
            repaint();
        }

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
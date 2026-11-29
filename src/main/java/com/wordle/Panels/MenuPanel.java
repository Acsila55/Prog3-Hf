package com.wordle.Panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import com.wordle.AppContext;

/**
 * The main menu screen of the application.
 * Displays the title and navigation buttons for starting
 * a new game, loading a saved game, viewing the player profile, or exiting.
 */
public class MenuPanel extends BasePanel {

    private static final int TITLE_TILE_SIZE = 56;
    private static final int TITLE_TILE_CORNER_RADIUS = 6;
    private static final Dimension MENU_BUTTON_SIZE = new Dimension(280, 50);

    private final StyledButton newGameButton  = createMenuButton("NEW GAME", ButtonStyle.PRIMARY);
    private final StyledButton loadGameButton = createMenuButton("LOAD GAME", ButtonStyle.YELLOW);
    private final StyledButton profileButton  = createMenuButton("PROFILE", ButtonStyle.SECONDARY);
    private final StyledButton exitButton     = createMenuButton("EXIT", ButtonStyle.DANGER);

    /**
     * Constructs the main menu panel and initializes the title and navigation buttons.
     *
     * @param context the shared AppContext used for panel navigation
     */
    public MenuPanel(AppContext context) {
        super(context);
        add(createTitle(), BorderLayout.NORTH);
        add(createButtonStack(), BorderLayout.CENTER);
    }

    /**
     * Creates the title from individual letter tiles.
     *
     * @return a JPanel containing the title
     */
    private JPanel createTitle() {
        JPanel title = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        title.setOpaque(false);
        title.setBorder(new EmptyBorder(48, 20, 20, 20));

        String[] letters = {"W", "O", "R", "D", "L", "E"};
        Color[] tileColors = {
            WORDLE_GREEN,
            WORDLE_GRAY,
            WORDLE_YELLOW,
            WORDLE_GREEN,
            WORDLE_GRAY,
            WORDLE_YELLOW
        };

        for (int i = 0; i < letters.length; i++) {
            title.add(createTitleLetter(letters[i], tileColors[i]));
        }

        return title;
    }

    /**
     * Creates a single letter tile with a colored rounded background for the title.
     *
     * @param letter          the character to display on the tile
     * @param backgroundColor the fill color of the tile
     * @return a styled JLabel representing one title tile
     */
    private JLabel createTitleLetter(String letter, Color backgroundColor) {
        JLabel tile = new JLabel(letter, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(backgroundColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), TITLE_TILE_CORNER_RADIUS, TITLE_TILE_CORNER_RADIUS);
                g2.dispose();

                super.paintComponent(g);
            }
        };

        tile.setFont(FONT_LOGO);
        tile.setForeground(TEXT_PRIMARY);
        tile.setPreferredSize(new Dimension(TITLE_TILE_SIZE, TITLE_TILE_SIZE));

        return tile;
    }

    /**
     * Creates a menu navigation button with standard menu sizing and alignment.
     *
     * @param text  the button label text
     * @param style the visual ButtonStyle to apply
     * @return a configured StyledButton
     */
    private StyledButton createMenuButton(String text, ButtonStyle style) {
        StyledButton button = new StyledButton(text, style);
        button.setMaximumSize(MENU_BUTTON_SIZE);
        button.setPreferredSize(MENU_BUTTON_SIZE);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        return button;
    }

    /**
     * Builds the centered vertical stack of menu buttons and attaches their action listeners.
     *
     * @return a JPanel containing the stacked menu buttons
     */
    private JPanel createButtonStack() {
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        StyledButton[] buttons = {newGameButton, loadGameButton, profileButton, exitButton};
        for (int i = 0; i < buttons.length; i++) {
            stack.add(buttons[i]);
            if (i < buttons.length - 1) {
                stack.add(Box.createVerticalStrut(14));
            }
        }

        addActionListenersToMenuButtons();
        centerWrapper.add(stack);

        return centerWrapper;
    }

    /**
     * Attaches action listeners to each menu button for navigation and exiting the application.
     */
    private void addActionListenersToMenuButtons() {
        newGameButton.addActionListener(event -> context.navigateTo(AppContext.PANEL_NEW_GAME));
        loadGameButton.addActionListener(event -> context.navigateTo(AppContext.PANEL_LOAD_GAME));
        profileButton.addActionListener(event -> context.navigateTo(AppContext.PANEL_PROFILE));

        exitButton.addActionListener(event -> {
            int confirmExit = JOptionPane.showConfirmDialog(
                this, "Exit Game?", "Confirm Exit", JOptionPane.YES_NO_OPTION
            );
            if (confirmExit == JOptionPane.YES_OPTION) System.exit(0);
        });
    }
}
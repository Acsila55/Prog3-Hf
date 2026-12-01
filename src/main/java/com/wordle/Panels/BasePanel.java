package com.wordle.Panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import com.wordle.App;
import com.wordle.AppContext;

/**
 * Abstract base class for all application panels.
 * Provides the shared color palette, typography, lifecycle hooks, and
 * factory methods for styled Swing components.
 */
public abstract class BasePanel extends JPanel {

    // Colors
    protected static final Color BG_COLOR        = new Color(18, 18, 19);    // #121213
    protected static final Color SURFACE         = new Color(26, 26, 27);    // #1A1A1B
    protected static final Color SURFACE_ALT     = new Color(39, 39, 41);    // #272729
    protected static final Color BORDER_COLOR    = new Color(58, 58, 60);    // #3A3A3C
    protected static final Color BORDER_ACTIVE   = new Color(86, 87, 88);    // #565758

    protected static final Color GRAY            = new Color(58, 58, 60);    // #3A3A3C
    protected static final Color GREEN           = new Color(83, 141, 78);   // #538D4E
    protected static final Color GREEN_HOVER     = new Color(100, 163, 94);  // #64A35E
    protected static final Color YELLOW          = new Color(181, 159, 59);  // #B59F3B
    protected static final Color YELLOW_HOVER    = new Color(201, 179, 77);  // #C9B34D
    protected static final Color RED             = new Color(185, 62, 62);   // #B93E3E
    protected static final Color RED_HOVER       = new Color(210, 78, 78);   // #D24E4E
    protected static final Color KEY_BG          = new Color(129, 131, 132); // #818384
    protected static final Color KEY_BG_HOVER    = new Color(152, 154, 156); // #989A9C

    protected static final Color TEXT_PRIMARY    = new Color(255, 255, 255); // #FFFFFF
    protected static final Color TEXT_MUTED      = new Color(160, 163, 168); // #A0A3A8

    // Fonts
    protected static final String FONT_TYPE      = "SansSerif";
    protected static final Font FONT_LOGO        = new Font(FONT_TYPE, Font.BOLD, 30);
    protected static final Font FONT_HEADING     = new Font(FONT_TYPE, Font.BOLD, 22);
    protected static final Font FONT_SUBHEAD     = new Font(FONT_TYPE, Font.BOLD, 15);
    protected static final Font FONT_BODY        = new Font(FONT_TYPE, Font.PLAIN, 14);
    protected static final Font FONT_SMALL       = new Font(FONT_TYPE, Font.PLAIN, 12);

    protected final AppContext context;

    /**
     * Constructs a base panel with the context, background and a BorderLayout.
     *
     * @param context the shared AppContext for navigation and state access
     */
    protected BasePanel(AppContext context) {
        this.context = context;
        setOpaque(true);
        setBackground(BG_COLOR);
        setLayout(new BorderLayout());
    }

    /**
     * Called when this panel becomes the active visible screen.
     */
    public void onShow() {
    }

    /**
     * Called right before this panel is replaced by another screen.
     */
    public void onHide() {
    }

    /**
     * Paints the panel background using the standard background color.
     *
     * @param g the Graphics context used for painting
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(BG_COLOR);
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    // --- Swing Component Builders ---

    /**
     * Creates a top header bar containing a back button to the main menu
     * and a centered  title.
     *
     * @param title the title text to display in the center of the header
     * @return a configured JPanel representing the header bar
     */
    protected JPanel createHeaderBar(String title) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            new EmptyBorder(16, 24, 16, 24)
        ));

        StyledButton backButton = createButton("← Back", ButtonStyle.BLACK);
        backButton.setPreferredSize(new Dimension(104, 36));
        backButton.addActionListener(e -> context.navigateTo(App.PanelType.MENU));
        header.add(backButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel(title.toUpperCase(), SwingConstants.CENTER);
        titleLabel.setFont(FONT_HEADING);
        titleLabel.setForeground(TEXT_PRIMARY);
        header.add(titleLabel, BorderLayout.CENTER);

        // Spacer so title is centered
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        spacer.setPreferredSize(new Dimension(104, 36));
        header.add(spacer, BorderLayout.EAST);

        return header;
    }

    /**
     * Creates a rounded surface card with padding.
     *
     * @param padding the padding in pixels on all sides
     * @return a configured RoundedCard container
     */
    protected RoundedCard createCard(int padding) {
        RoundedCard card = new RoundedCard(SURFACE, BORDER_COLOR, 12);
        card.setBorder(new EmptyBorder(padding, padding, padding, padding));

        return card;
    }

    /**
     * Creates a styled button with the given label text and color style.
     *
     * @param text  the text displayed on the button
     * @param style the ButtonStyle controlling the button's appearance
     * @return a new StyledButton instance
     */
    protected StyledButton createButton(String text, ButtonStyle style) {
        return new StyledButton(text, style);
    }

    /**
     * Creates a label with the specified text, font, and foreground color.
     *
     * @param text  the text displayed by the label
     * @param font  the Font applied to the label
     * @param color the foreground Color of the text
     * @return a configured JLabel
     */
    protected JLabel createLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);

        return lbl;
    }

    /**
     * Applies transparent styling, removes borders, and sets smooth scroll
     * increments on the given scroll pane.
     *
     * @param scroll the JScrollPane to style
     */
    protected void styleScrollPane(JScrollPane scroll) {
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
    }

    // --- Custom Components ---

    /**
     * Visual color themes for StyledButton instances.
     */
    public enum ButtonStyle { GREEN, YELLOW, BLACK, RED }

    /**
     * Custom rounded button with hover and disabled state rendering.
     */
    protected static class StyledButton extends JButton {
        private ButtonStyle style;
        private boolean hovered = false;

        /**
         * Constructs a styled button with the specified text and visual style.
         *
         * @param text  the button label text
         * @param style the initial ButtonStyle
         */
        public StyledButton(String text, ButtonStyle style) {
            super(text);
            this.style = style;
            setFont(FONT_SUBHEAD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(TEXT_PRIMARY);
            setBorder(new EmptyBorder(10, 18, 10, 18));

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
         * Updates the visual style of this button and repaints it.
         *
         * @param style the new ButtonStyle to apply
         */
        public void setButtonStyle(ButtonStyle style) {
            this.style = style;
            repaint();
        }

        /**
         * Paints the rounded button background, optional border, and label text.
         *
         * @param g the Graphics context used for painting
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill;
            if (!isEnabled()) {
                fill = SURFACE_ALT;
                setForeground(TEXT_MUTED);
            } else {
                setForeground(TEXT_PRIMARY);
                fill = switch (style) {
                    case GREEN   -> hovered ? GREEN_HOVER : GREEN;
                    case YELLOW  -> hovered ? YELLOW_HOVER : YELLOW_HOVER;
                    case RED     -> hovered ? RED_HOVER : RED;
                    case BLACK   -> hovered ? BORDER_ACTIVE : SURFACE_ALT;
                };
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

            if (style == ButtonStyle.BLACK && isEnabled()) {
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Custom container panel that paints a rounded rectangle background and border.
     */
    protected static class RoundedCard extends JPanel {
        private final Color bg;
        private final Color border;
        private final int radius;

        /**
         * Constructs a rounded card with the specified colors and corner radius.
         *
         * @param bg     the background fill color
         * @param border the border outline color
         * @param radius the corner arc radius in pixels
         */
        public RoundedCard(Color bg, Color border, int radius) {
            this.bg = bg;
            this.border = border;
            this.radius = radius;
            setOpaque(false);
        }

        /**
         * Paints the rounded card background and border.
         *
         * @param g the Graphics context used for painting
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

}

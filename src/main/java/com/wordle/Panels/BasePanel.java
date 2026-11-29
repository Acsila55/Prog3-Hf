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
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import com.wordle.AppContext;

public abstract class BasePanel extends JPanel {

    // Official Wordle Dark-Mode Palette
    protected static final Color BG_COLOR        = new Color(18, 18, 19);    // #121213
    protected static final Color SURFACE         = new Color(26, 26, 27);    // #1A1A1B
    protected static final Color SURFACE_ALT     = new Color(39, 39, 41);    // #272729
    protected static final Color BORDER_COLOR    = new Color(58, 58, 60);    // #3A3A3C
    protected static final Color BORDER_ACTIVE   = new Color(86, 87, 88);    // #565758

    protected static final Color WORDLE_GREEN    = new Color(83, 141, 78);   // #538D4E
    protected static final Color WORDLE_GREEN_H  = new Color(100, 163, 94);
    protected static final Color WORDLE_YELLOW   = new Color(181, 159, 59);  // #B59F3B
    protected static final Color WORDLE_YELLOW_H = new Color(201, 179, 77);
    protected static final Color WORDLE_GRAY     = new Color(58, 58, 60);    // #3A3A3C
    protected static final Color KEY_BG          = new Color(129, 131, 132); // #818384
    protected static final Color KEY_BG_HOVER    = new Color(152, 154, 156);

    protected static final Color DANGER          = new Color(185, 62, 62);
    protected static final Color DANGER_HOVER    = new Color(210, 78, 78);
    protected static final Color TEXT_PRIMARY    = new Color(255, 255, 255);
    protected static final Color TEXT_MUTED      = new Color(160, 163, 168);

    // Typography
    protected static final Font FONT_LOGO        = new Font("SansSerif", Font.BOLD, 30);
    protected static final Font FONT_HEADING     = new Font("SansSerif", Font.BOLD, 22);
    protected static final Font FONT_SUBHEAD     = new Font("SansSerif", Font.BOLD, 15);
    protected static final Font FONT_BODY        = new Font("SansSerif", Font.PLAIN, 14);
    protected static final Font FONT_SMALL       = new Font("SansSerif", Font.PLAIN, 12);

    protected final AppContext context;

    public BasePanel(AppContext context) {
        this.context = context;
        setOpaque(true);
        setBackground(BG_COLOR);
        setLayout(new BorderLayout());
    }

    public void onShow() {}
    public void onHide() {}

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(BG_COLOR);
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    // --- Shared UI Factories ---

    protected JPanel createHeaderBar(String title, String backTarget) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            new EmptyBorder(16, 24, 16, 24)
        ));

        if (backTarget != null) {
            StyledButton backBtn = createButton("← Back", ButtonStyle.SECONDARY);
            backBtn.setPreferredSize(new Dimension(104, 36));
            backBtn.addActionListener(e -> context.navigateTo(backTarget));
            header.add(backBtn, BorderLayout.WEST);
        }

        JLabel titleLbl = new JLabel(title.toUpperCase(), SwingConstants.CENTER);
        titleLbl.setFont(FONT_HEADING);
        titleLbl.setForeground(TEXT_PRIMARY);
        header.add(titleLbl, BorderLayout.CENTER);

        // Invisible spacer on the right to keep title centered
        if (backTarget != null) {
            JPanel spacer = new JPanel();
            spacer.setOpaque(false);
            spacer.setPreferredSize(new Dimension(104, 36));
            header.add(spacer, BorderLayout.EAST);
        }

        return header;
    }

    protected RoundedCard createCard(int padding) {
        RoundedCard card = new RoundedCard(SURFACE, BORDER_COLOR, 12);
        card.setBorder(new EmptyBorder(padding, padding, padding, padding));
        return card;
    }

    protected StyledButton createButton(String text, ButtonStyle style) {
        return new StyledButton(text, style);
    }

    protected JTextField createTextField(String placeholder) {
        JTextField field = new JTextField(18);
        styleTextInput(field);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        return field;
    }

    protected JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField(18);
        styleTextInput(field);
        return field;
    }

    private void styleTextInput(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(WORDLE_GREEN);
        field.setBackground(BG_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
    }

    protected JLabel createLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }

    protected void styleScrollPane(JScrollPane scroll) {
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
    }

    // --- Custom Components ---

    public enum ButtonStyle { PRIMARY, YELLOW, SECONDARY, DANGER }

    protected static class StyledButton extends JButton {
        private ButtonStyle style;
        private boolean hovered = false;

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
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }

        public void setButtonStyle(ButtonStyle style) {
            this.style = style;
            repaint();
        }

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
                    case PRIMARY   -> hovered ? WORDLE_GREEN_H : WORDLE_GREEN;
                    case YELLOW    -> hovered ? WORDLE_YELLOW_H : WORDLE_YELLOW;
                    case DANGER    -> hovered ? DANGER_HOVER : DANGER;
                    case SECONDARY -> hovered ? BORDER_ACTIVE : SURFACE_ALT;
                };
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

            if (style == ButtonStyle.SECONDARY && isEnabled()) {
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    protected static class RoundedCard extends JPanel {
        private final Color bg;
        private final Color border;
        private final int radius;

        public RoundedCard(Color bg, Color border, int radius) {
            this.bg = bg;
            this.border = border;
            this.radius = radius;
            setOpaque(false);
        }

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

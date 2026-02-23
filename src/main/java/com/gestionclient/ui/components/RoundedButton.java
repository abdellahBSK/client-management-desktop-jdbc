package com.gestionclient.ui.components;

import com.gestionclient.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A custom {@link JButton} with rounded corners, smooth hover animation,
 * and consistent styling based on {@link AppTheme}.
 *
 * <p>Usage:
 * <pre>{@code
 *   RoundedButton btn = new RoundedButton("Ajouter", AppTheme.COLOR_SUCCESS, Color.WHITE);
 * }</pre>
 * </p>
 */
public final class RoundedButton extends JButton {

    private static final int ARC_RADIUS = 10;

    private final Color normalColor;
    private final Color hoverColor;
    private final Color textColor;

    private Color currentColor;

    /**
     * Creates a rounded button.
     *
     * @param text        button label
     * @param background  normal background colour
     * @param foreground  text colour (usually white)
     */
    public RoundedButton(final String text, final Color background, final Color foreground) {
        super(text);
        this.normalColor  = background;
        this.hoverColor   = background.darker();
        this.textColor    = foreground;
        this.currentColor = background;

        configure();
    }

    /**
     * Convenience constructor using the primary theme colour.
     *
     * @param text button label
     */
    public RoundedButton(final String text) {
        this(text, AppTheme.COLOR_PRIMARY, Color.WHITE);
    }

    // ── Configuration ────────────────────────────────────────────────────────

    private void configure() {
        setFont(AppTheme.FONT_BUTTON);
        setForeground(textColor);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false); // we paint ourselves
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(getPreferredSize().width + 24, AppTheme.BUTTON_H));
        setOpaque(false);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(final MouseEvent e) {
                currentColor = hoverColor;
                repaint();
            }

            @Override
            public void mouseExited(final MouseEvent e) {
                currentColor = normalColor;
                repaint();
            }
        });
    }

    // ── Custom painting ──────────────────────────────────────────────────────

    @Override
    protected void paintComponent(final Graphics g) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Shadow (subtle depth effect)
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fillRoundRect(2, 3, getWidth() - 4, getHeight() - 2, ARC_RADIUS, ARC_RADIUS);

        // Button background
        g2.setColor(isEnabled() ? currentColor : new Color(0xA0, 0xA0, 0xA0));
        g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, ARC_RADIUS, ARC_RADIUS);

        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(final Graphics g) {
        // No border — shape itself provides visual boundary
    }
}

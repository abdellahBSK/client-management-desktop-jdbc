package com.gestionclient.ui.components;

import com.gestionclient.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;

/**
 * A status bar panel that displays contextual messages at the bottom of a view.
 *
 * <p>Provides three severity levels via distinct colours:</p>
 * <ul>
 *   <li>{@link #showSuccess(String)} — green text</li>
 *   <li>{@link #showError(String)} — red text</li>
 *   <li>{@link #showInfo(String)} — blue text (default)</li>
 * </ul>
 */
public final class StatusBar extends JPanel {

    private final JLabel messageLabel;

    public StatusBar() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.COLOR_STATUS_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xCB, 0xD5, 0xE1)),
            BorderFactory.createEmptyBorder(6, AppTheme.PAD_M, 6, AppTheme.PAD_M)
        ));

        messageLabel = new JLabel("Prêt");
        messageLabel.setFont(AppTheme.FONT_SMALL);
        messageLabel.setForeground(AppTheme.COLOR_TEXT_SECONDARY);
        add(messageLabel, BorderLayout.CENTER);

        // Version / copyright hint on the right
        final JLabel hint = new JLabel("GESTION CLIENT v1.0");
        hint.setFont(AppTheme.FONT_SMALL);
        hint.setForeground(AppTheme.COLOR_TEXT_SECONDARY);
        add(hint, BorderLayout.EAST);
    }

    /** Shows a green ✓ success message. */
    public void showSuccess(final String message) {
        messageLabel.setForeground(AppTheme.COLOR_STATUS_SUCCESS);
        messageLabel.setText("✓  " + message);
    }

    /** Shows a red ✘ error message. */
    public void showError(final String message) {
        messageLabel.setForeground(AppTheme.COLOR_STATUS_ERROR);
        messageLabel.setText("✘  " + message);
    }

    /** Shows a blue ℹ info message. */
    public void showInfo(final String message) {
        messageLabel.setForeground(AppTheme.COLOR_STATUS_INFO);
        messageLabel.setText("ℹ  " + message);
    }

    /** Resets the status bar to its idle state. */
    public void clear() {
        messageLabel.setForeground(AppTheme.COLOR_TEXT_SECONDARY);
        messageLabel.setText("Prêt");
    }
}

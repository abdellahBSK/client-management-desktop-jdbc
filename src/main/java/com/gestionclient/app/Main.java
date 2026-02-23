package com.gestionclient.app;

import com.gestionclient.controller.ClientController;
import com.gestionclient.dao.impl.ClientDAOImpl;
import com.gestionclient.service.impl.ClientServiceImpl;
import com.gestionclient.ui.theme.AppTheme;
import com.gestionclient.ui.views.DashboardFrame;
import com.gestionclient.util.AppLogger;

import javax.swing.*;

/**
 * Application entry point — bootstraps every layer and launches the UI.
 *
 * <p>Wiring order (bottom-up dependency injection, no IoC container):
 * <pre>
 *   ClientDAOImpl (JDBC)
 *       └── ClientServiceImpl (business logic)
 *               └── ClientController (UI bridge)
 *                       └── DashboardFrame (Swing UI)
 * </pre>
 *
 * <p>The UI is always created on the <em>Event Dispatch Thread</em> via
 * {@link SwingUtilities#invokeLater}, as required by Swing's threading model.</p>
 */
public final class Main {

    private Main() {
        throw new UnsupportedOperationException("Entry-point class");
    }

    public static void main(final String[] args) {
        AppLogger.info("=== Gestion Client — démarrage ===");

        // ── 1. Apply Nimbus L&F before any window is created ─────────────────
        AppTheme.apply();

        // ── 2. Wire the layers (plain constructor injection) ──────────────────
        final ClientDAOImpl     dao        = new ClientDAOImpl();
        final ClientServiceImpl service    = new ClientServiceImpl(dao);
        final ClientController  controller = new ClientController(service);

        AppLogger.info("Couches applicatives initialisées.");

        // ── 3. Launch UI on the EDT ───────────────────────────────────────────
        SwingUtilities.invokeLater(() -> {
            try {
                final DashboardFrame frame = new DashboardFrame(controller);
                frame.setVisible(true);
                AppLogger.info("Interface démarrée.");
            } catch (Exception e) {
                AppLogger.error("Erreur fatale au démarrage de l'interface", e);
                JOptionPane.showMessageDialog(
                    null,
                    "Impossible de démarrer l'application :\n" + e.getMessage(),
                    "Erreur fatale",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }
}

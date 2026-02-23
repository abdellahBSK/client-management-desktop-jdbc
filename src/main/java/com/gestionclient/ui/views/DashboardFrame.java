package com.gestionclient.ui.views;

import com.gestionclient.controller.ClientController;
import com.gestionclient.ui.components.RoundedButton;
import com.gestionclient.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * The main application window.
 *
 * <p>Layout:
 * <pre>
 * ┌──────────────┬──────────────────────────────────┐
 * │   SIDEBAR    │        CONTENT AREA              │
 * │  [Logo]      │  ┌ Dashboard card (home) ┐       │
 * │              │  │  Total Clients: 42    │       │
 * │  Dashboard   │  │  [ Open Clients ]     │       │
 * │  Clients ►  │  └───────────────────────┘       │
 * │              │  ─── or ───                      │
 * │  Exit        │  ClientManagementPanel           │
 * └──────────────┴──────────────────────────────────┘
 * </pre>
 * </p>
 *
 * <p>The sidebar items swap the content area panel using a {@link CardLayout}.</p>
 */
public final class DashboardFrame extends JFrame {

    private static final String CARD_HOME    = "HOME";
    private static final String CARD_CLIENTS = "CLIENTS";

    private final ClientController controller;

    // ── Content area ──────────────────────────────────────────────────────────
    private final JPanel     contentArea;
    private final CardLayout cardLayout;

    // ── Sub-panels ────────────────────────────────────────────────────────────
    private ClientManagementPanel clientPanel;

    // ── Dashboard stat label ──────────────────────────────────────────────────
    private JLabel lblClientCount;

    // ── Sidebar items (kept to manage active state) ───────────────────────────
    private JPanel activeSidebarItem;

    // ── Constructor ───────────────────────────────────────────────────────────

    public DashboardFrame(final ClientController controller) {
        super("Gestion Client");
        this.controller  = controller;
        this.cardLayout  = new CardLayout();
        this.contentArea = new JPanel(cardLayout);

        initFrame();
        buildLayout();

        // Start on the home dashboard
        showCard(CARD_HOME);
    }

    // ── Public API (called by ClientManagementPanel) ──────────────────────────

    /** Updates the stat counter displayed on the home dashboard. */
    public void updateClientCount(final int count) {
        if (lblClientCount != null) {
            lblClientCount.setText(String.valueOf(count));
        }
    }

    // ── Frame initialisation ──────────────────────────────────────────────────

    private void initFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);

        // Override the exit operation to close DB connection cleanly
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(final java.awt.event.WindowEvent e) {
                com.gestionclient.util.DatabaseConnection.getInstance().close();
            }
        });
    }

    private void buildLayout() {
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContentArea(), BorderLayout.CENTER);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        final JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppTheme.COLOR_SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 0));

        // ── Logo / brand ─────────────────────────────────────────────────────
        final JPanel brand = new JPanel(new BorderLayout());
        brand.setBackground(new Color(0x12, 0x17, 0x2B)); // slightly darker than sidebar
        brand.setBorder(new EmptyBorder(AppTheme.PAD_L, AppTheme.PAD_L,
                                        AppTheme.PAD_L, AppTheme.PAD_M));
        brand.setMaximumSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 80));

        final JLabel brandIcon = new JLabel("🏢");
        brandIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        brand.add(brandIcon, BorderLayout.WEST);

        final JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);
        brandText.setBorder(new EmptyBorder(0, AppTheme.PAD_S, 0, 0));

        final JLabel lbl1 = new JLabel("GESTION");
        lbl1.setFont(AppTheme.FONT_SIDEBAR_H);
        lbl1.setForeground(Color.WHITE);

        final JLabel lbl2 = new JLabel("CLIENT");
        lbl2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl2.setForeground(AppTheme.COLOR_SIDEBAR_TEXT);

        brandText.add(lbl1);
        brandText.add(lbl2);
        brand.add(brandText, BorderLayout.CENTER);

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(AppTheme.PAD_L));

        // ── Section label ────────────────────────────────────────────────────
        sidebar.add(sectionLabel("NAVIGATION"));

        // ── Nav items ────────────────────────────────────────────────────────
        final JPanel itemHome    = sidebarItem("🏠", "Tableau de bord", CARD_HOME);
        final JPanel itemClients = sidebarItem("👥", "Clients",          CARD_CLIENTS);
        sidebar.add(itemHome);
        sidebar.add(itemClients);

        sidebar.add(Box.createVerticalGlue()); // pushes exit to bottom

        // ── Section label ────────────────────────────────────────────────────
        sidebar.add(sectionLabel("SYSTÈME"));

        // ── Exit button ──────────────────────────────────────────────────────
        final JPanel itemExit = buildExitItem();
        sidebar.add(itemExit);
        sidebar.add(Box.createVerticalStrut(AppTheme.PAD_L));

        // Set initial active item
        setActiveItem(itemHome);

        return sidebar;
    }

    /** Creates a navigation item that switches the content card on click. */
    private JPanel sidebarItem(final String icon, final String label, final String cardName) {
        final JPanel item = new JPanel(new BorderLayout());
        item.setBackground(AppTheme.COLOR_SIDEBAR_BG);
        item.setBorder(new EmptyBorder(12, AppTheme.PAD_L, 12, AppTheme.PAD_M));
        item.setMaximumSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 48));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        final JLabel iconLbl = new JLabel(icon + "  " + label);
        iconLbl.setFont(AppTheme.FONT_SIDEBAR);
        iconLbl.setForeground(AppTheme.COLOR_SIDEBAR_TEXT);
        item.add(iconLbl, BorderLayout.CENTER);

        // Hover effect
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (item != activeSidebarItem) item.setBackground(AppTheme.COLOR_SIDEBAR_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (item != activeSidebarItem) item.setBackground(AppTheme.COLOR_SIDEBAR_BG);
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                setActiveItem(item);
                showCard(cardName);
            }
        });

        return item;
    }

    private JPanel buildExitItem() {
        final JPanel item = new JPanel(new BorderLayout());
        item.setBackground(AppTheme.COLOR_SIDEBAR_BG);
        item.setBorder(new EmptyBorder(12, AppTheme.PAD_L, 12, AppTheme.PAD_M));
        item.setMaximumSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 48));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        final JLabel lbl = new JLabel("❌  Quitter l'application");
        lbl.setFont(AppTheme.FONT_SIDEBAR);
        lbl.setForeground(new Color(0xEF, 0x88, 0x88));
        item.add(lbl, BorderLayout.CENTER);

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { item.setBackground(AppTheme.COLOR_SIDEBAR_HOVER); }
            @Override
            public void mouseExited(MouseEvent e)  { item.setBackground(AppTheme.COLOR_SIDEBAR_BG); }
            @Override
            public void mouseClicked(MouseEvent e) {
                final int res = JOptionPane.showConfirmDialog(
                    DashboardFrame.this,
                    "Voulez-vous vraiment quitter l'application ?",
                    "Quitter", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE
                );
                if (res == JOptionPane.YES_OPTION) {
                    com.gestionclient.util.DatabaseConnection.getInstance().close();
                    System.exit(0);
                }
            }
        });

        return item;
    }

    /** Renders a muted section heading label in the sidebar. */
    private JLabel sectionLabel(final String text) {
        final JLabel lbl = new JLabel("  " + text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(new Color(0x64, 0x74, 0x8B));
        lbl.setMaximumSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 24));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(
            AppTheme.PAD_S, AppTheme.PAD_L, AppTheme.PAD_S / 2, AppTheme.PAD_M));
        return lbl;
    }

    /** Marks one sidebar item as active (highlights it) and resets the previous one. */
    private void setActiveItem(final JPanel item) {
        if (activeSidebarItem != null) {
            activeSidebarItem.setBackground(AppTheme.COLOR_SIDEBAR_BG);
            // Reset foreground of its label
            for (Component c : activeSidebarItem.getComponents()) {
                if (c instanceof JLabel l) l.setForeground(AppTheme.COLOR_SIDEBAR_TEXT);
            }
        }
        item.setBackground(AppTheme.COLOR_PRIMARY);
        for (Component c : item.getComponents()) {
            if (c instanceof JLabel l) l.setForeground(Color.WHITE);
        }
        activeSidebarItem = item;
    }

    // ── Content area ──────────────────────────────────────────────────────────

    private JPanel buildContentArea() {
        contentArea.setBackground(AppTheme.COLOR_CONTENT_BG);

        // Build sub-panels and add to card layout
        contentArea.add(buildHomePanel(),       CARD_HOME);

        clientPanel = new ClientManagementPanel(this, controller);
        contentArea.add(clientPanel, CARD_CLIENTS);

        return contentArea;
    }

    /** The home / dashboard card. */
    private JPanel buildHomePanel() {
        final JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(AppTheme.COLOR_CONTENT_BG);
        panel.setBorder(new EmptyBorder(AppTheme.PAD_XL, AppTheme.PAD_XL,
                                         AppTheme.PAD_XL, AppTheme.PAD_XL));

        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(AppTheme.PAD_M, AppTheme.PAD_M, AppTheme.PAD_M, AppTheme.PAD_M);
        gbc.fill   = GridBagConstraints.BOTH;

        // ── Welcome card ─────────────────────────────────────────────────────
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(buildWelcomeCard(), gbc);

        // ── Stat card: total clients ─────────────────────────────────────────
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.5; gbc.weighty = 0.6;
        panel.add(buildStatCard(), gbc);

        // ── Quick-access card ────────────────────────────────────────────────
        gbc.gridx = 1;
        panel.add(buildQuickAccessCard(), gbc);

        return panel;
    }

    private JPanel buildWelcomeCard() {
        final JPanel card = card();
        card.setLayout(new BorderLayout());
        card.setBackground(AppTheme.COLOR_SIDEBAR_BG);
        card.setPreferredSize(new Dimension(0, 90));

        final JLabel welcome = new JLabel("Bienvenue dans Gestion Client");
        welcome.setFont(AppTheme.FONT_LARGE);
        welcome.setForeground(Color.WHITE);
        welcome.setBorder(new EmptyBorder(AppTheme.PAD_M, AppTheme.PAD_L,
                                          AppTheme.PAD_S, AppTheme.PAD_L));
        card.add(welcome, BorderLayout.NORTH);

        final JLabel sub = new JLabel("Gérez vos clients facilement depuis le tableau de bord.");
        sub.setFont(AppTheme.FONT_MEDIUM);
        sub.setForeground(AppTheme.COLOR_SIDEBAR_TEXT);
        sub.setBorder(new EmptyBorder(0, AppTheme.PAD_L, AppTheme.PAD_M, AppTheme.PAD_L));
        card.add(sub, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildStatCard() {
        final JPanel card = card();
        card.setLayout(new GridBagLayout());

        final JLabel icon = new JLabel("👥");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));

        final int total = controller.countClients();
        lblClientCount = new JLabel(String.valueOf(total));
        lblClientCount.setFont(new Font("Segoe UI", Font.BOLD, 52));
        lblClientCount.setForeground(AppTheme.COLOR_PRIMARY);

        final JLabel label = new JLabel("Total Clients");
        label.setFont(AppTheme.FONT_MEDIUM);
        label.setForeground(AppTheme.COLOR_TEXT_SECONDARY);

        final GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(0, 0, AppTheme.PAD_S, 0);
        card.add(icon, g);
        g.gridy = 1;
        card.add(lblClientCount, g);
        g.gridy = 2;
        card.add(label, g);

        return card;
    }

    private JPanel buildQuickAccessCard() {
        final JPanel card = card();
        card.setLayout(new GridBagLayout());

        final JLabel title = new JLabel("Accès rapide");
        title.setFont(AppTheme.FONT_MEDIUM_B);
        title.setForeground(AppTheme.COLOR_TEXT_PRIMARY);

        final RoundedButton btnGoClients = new RoundedButton(
            "  👥  Gérer les Clients →", AppTheme.COLOR_PRIMARY, Color.WHITE);
        btnGoClients.addActionListener(e -> {
            // Find and activate Clients sidebar item
            showCard(CARD_CLIENTS);
        });
        btnGoClients.setPreferredSize(new Dimension(220, AppTheme.BUTTON_H + 4));

        final GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(0, 0, AppTheme.PAD_L, 0);
        card.add(title, g);
        g.gridy = 1;
        card.add(btnGoClients, g);

        return card;
    }

    /** Helper — creates a white rounded-corner card panel. */
    private JPanel card() {
        final JPanel p = new JPanel() {
            @Override
            protected void paintComponent(final Graphics g) {
                final Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Drop shadow
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fillRoundRect(4, 6, getWidth() - 8, getHeight() - 4, 16, 16);
                // Card background
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBackground(AppTheme.COLOR_CARD_BG);
        p.setBorder(new EmptyBorder(AppTheme.PAD_L, AppTheme.PAD_L,
                                    AppTheme.PAD_L, AppTheme.PAD_L));
        return p;
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    private void showCard(final String cardName) {
        cardLayout.show(contentArea, cardName);
        if (CARD_CLIENTS.equals(cardName) && clientPanel != null) {
            clientPanel.refresh();
        }
    }
}

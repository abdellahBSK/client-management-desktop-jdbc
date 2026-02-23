package com.gestionclient.ui.views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableColumnModel;

import com.gestionclient.controller.ClientController;
import com.gestionclient.model.Client;
import com.gestionclient.ui.components.ClientTableModel;
import com.gestionclient.ui.components.RoundedButton;
import com.gestionclient.ui.components.StatusBar;
import com.gestionclient.ui.theme.AppTheme;

/**
 * Client management panel — the main CRUD screen.
 *
 * <p>Contains:
 * <ul>
 *   <li>A toolbar with search field and action buttons (Add, Edit, Delete, Refresh)</li>
 *   <li>A {@link JTable} backed by {@link ClientTableModel} displaying all clients</li>
 *   <li>A {@link StatusBar} showing operation feedback</li>
 * </ul>
 *
 * <p>Live search is implemented via a {@link DocumentListener} on the search
 * field — no button press required.</p>
 */
public final class ClientManagementPanel extends JPanel {

    private final ClientController controller;
    private final DashboardFrame   owner;

    // ── Table ────────────────────────────────────────────────────────────────────
    private ClientTableModel tableModel;
    private JTable           table;

    // ── Toolbar components ────────────────────────────────────────────────────────
    private JTextField   tfSearch;
    private RoundedButton btnAdd;
    private RoundedButton btnEdit;
    private RoundedButton btnDelete;
    private RoundedButton btnRefresh;

    // ── Status bar ────────────────────────────────────────────────────────────────
    private StatusBar statusBar;

    // ── Constructor ───────────────────────────────────────────────────────────────

    public ClientManagementPanel(final DashboardFrame owner, final ClientController controller) {
        this.owner      = owner;
        this.controller = controller;
        initComponents();
        layoutComponents();
        bindEvents();
        loadData();
    }

    // ── Public refresh method (called by DashboardFrame after navigating back) ────

    /** Reloads all data from the database and updates the table. */
    public void refresh() {
        loadData();
    }

    // ── Initialisation ────────────────────────────────────────────────────────────

    private void initComponents() {
        // Search field
        tfSearch = new JTextField();
        tfSearch.setFont(AppTheme.FONT_MEDIUM);
        tfSearch.setPreferredSize(new Dimension(260, AppTheme.BUTTON_H));
        tfSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCB, 0xD5, 0xE1), 1),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        tfSearch.setToolTipText("Rechercher par nom, prénom ou email…");

        // Action buttons
        btnAdd     = new RoundedButton("  ＋  Ajouter",   AppTheme.COLOR_SUCCESS,  Color.WHITE);
        btnEdit    = new RoundedButton("  ✎  Modifier",   AppTheme.COLOR_WARNING,  Color.WHITE);
        btnDelete  = new RoundedButton("  ✕  Supprimer", AppTheme.COLOR_DANGER,   Color.WHITE);
        btnRefresh = new RoundedButton("  ↺  Actualiser", AppTheme.COLOR_PRIMARY,  Color.WHITE);

        btnEdit  .setEnabled(false); // enabled only when row selected
        btnDelete.setEnabled(false);

        // Table
        tableModel = new ClientTableModel();
        table      = buildTable();

        statusBar  = new StatusBar();
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(0, 0));
        setBackground(AppTheme.COLOR_CONTENT_BG);

        // ── Header bar ──────────────────────────────────────────────────────────
        final JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.COLOR_CARD_BG);
        header.setBorder(new EmptyBorder(AppTheme.PAD_M, AppTheme.PAD_L,
                                          AppTheme.PAD_M, AppTheme.PAD_L));

        final JLabel title = new JLabel("👥  Gestion des Clients");
        title.setFont(AppTheme.FONT_LARGE);
        title.setForeground(AppTheme.COLOR_TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        // Search on the right of the header
        final JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, AppTheme.PAD_S, 0));
        searchRow.setOpaque(false);
        searchRow.add(new JLabel("🔍 "));
        searchRow.add(tfSearch);
        header.add(searchRow, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Centre: table in a styled scroll pane ───────────────────────────────
        final JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(AppTheme.COLOR_CARD_BG);
        scroll.setBackground(AppTheme.COLOR_CARD_BG);

        final JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(AppTheme.COLOR_CONTENT_BG);
        tableCard.setBorder(new EmptyBorder(AppTheme.PAD_M, AppTheme.PAD_L,
                                             AppTheme.PAD_M, AppTheme.PAD_L));
        tableCard.add(scroll, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        // ── Bottom: action toolbar + status bar ─────────────────────────────────
        final JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(AppTheme.COLOR_CARD_BG);
        bottom.setBorder(new EmptyBorder(0, AppTheme.PAD_L, 0, AppTheme.PAD_L));

        final JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, AppTheme.PAD_S, AppTheme.PAD_M));
        btnRow.setOpaque(false);
        btnRow.add(btnAdd);
        btnRow.add(btnEdit);
        btnRow.add(btnDelete);
        btnRow.add(Box.createHorizontalStrut(8));
        btnRow.add(btnRefresh);
        bottom.add(btnRow, BorderLayout.NORTH);
        bottom.add(statusBar, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);
    }

    private void bindEvents() {
        // ── Table selection ─────────────────────────────────────────────────────
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                final boolean selected = table.getSelectedRow() >= 0;
                btnEdit  .setEnabled(selected);
                btnDelete.setEnabled(selected);
            }
        });

        // ── Double-click row → edit ─────────────────────────────────────────────
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(final java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) handleEdit();
            }
        });

        // ── Buttons ─────────────────────────────────────────────────────────────
        btnAdd    .addActionListener(e -> handleAdd());
        btnEdit   .addActionListener(e -> handleEdit());
        btnDelete .addActionListener(e -> handleDelete());
        btnRefresh.addActionListener(e -> loadData());

        // ── Live search ─────────────────────────────────────────────────────────
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { performSearch(); }
            @Override public void removeUpdate(DocumentEvent e)  { performSearch(); }
            @Override public void changedUpdate(DocumentEvent e) { performSearch(); }
        });

        // DEL key → delete selected row
        table.registerKeyboardAction(
            e -> { if (table.getSelectedRow() >= 0) handleDelete(); },
            KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0),
            JComponent.WHEN_FOCUSED
        );
    }

    // ── Data operations ───────────────────────────────────────────────────────────

    private void loadData() {
        final ClientController.Result<List<Client>> result = controller.getAllClients();
        if (result.isSuccess()) {
            tableModel.setData(result.getValue());
            statusBar.showInfo(result.getValue().size() + " client(s) chargé(s).");
            owner.updateClientCount(result.getValue().size());
        } else {
            statusBar.showError(result.getErrorMessage());
        }
    }

    private void performSearch() {
        final String keyword = tfSearch.getText().trim();
        final ClientController.Result<List<Client>> result = controller.searchClients(keyword);
        if (result.isSuccess()) {
            tableModel.setData(result.getValue());
            statusBar.showInfo(
    result.getValue().size() + " résultat(s) pour \"" + keyword + "\""
);
        } else {
            statusBar.showError(result.getErrorMessage());
        }
    }

    private void handleAdd() {
        final ClientFormDialog dialog = new ClientFormDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), controller, null
        );
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadData();
            statusBar.showSuccess("Client ajouté avec succès.");
        }
    }

    private void handleEdit() {
        final int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) return;

        final int modelRow = table.convertRowIndexToModel(selectedRow);
        final Client client = tableModel.getClientAt(modelRow);

        final ClientFormDialog dialog = new ClientFormDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), controller, client
        );
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadData();
            statusBar.showSuccess("Client mis à jour avec succès.");
        }
    }

    private void handleDelete() {
        final int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) return;

        final int modelRow = table.convertRowIndexToModel(selectedRow);
        final Client client = tableModel.getClientAt(modelRow);

        final int confirm = JOptionPane.showConfirmDialog(
            this,
            "<html>Voulez-vous vraiment supprimer :<br><b>"
                + client.getFirstName() + " " + client.getLastName() + "</b> ?</html>",
            "Confirmer la suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            final ClientController.Result<Boolean> result = controller.deleteClient(client.getId());
            if (result.isSuccess() && result.getValue()) {
                loadData();
                statusBar.showSuccess("Client supprimé avec succès.");
            } else {
                statusBar.showError(result.isSuccess()
                    ? "La suppression a échoué." : result.getErrorMessage());
            }
        }
    }

    // ── Table builder ─────────────────────────────────────────────────────────────

    private JTable buildTable() {
        final JTable t = new JTable(tableModel);
        t.setRowHeight(AppTheme.TABLE_ROW_H);
        t.setFont(AppTheme.FONT_TABLE_BODY);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xE2, 0xE8, 0xF0));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);

        // Make auto-sorting available by clicking column headers
        t.setAutoCreateRowSorter(true);

        // ── Column widths ────────────────────────────────────────────────────────
        final TableColumnModel colModel = t.getColumnModel();
        for (int i = 0; i < ClientTableModel.COLUMN_WIDTHS.length; i++) {
            colModel.getColumn(i).setPreferredWidth(ClientTableModel.COLUMN_WIDTHS[i]);
        }
        // Hide the ID column (visible only in Model for lookups)
        colModel.getColumn(0).setMinWidth(0);
        colModel.getColumn(0).setMaxWidth(0);
        colModel.getColumn(0).setWidth(0);

        // ── Header styling ───────────────────────────────────────────────────────
        t.getTableHeader().setFont(AppTheme.FONT_TABLE_HEAD);
        t.getTableHeader().setBackground(AppTheme.COLOR_TABLE_HEADER);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(
            new Dimension(t.getTableHeader().getPreferredSize().width, 42)
        );

        // ── Alternate row renderer ───────────────────────────────────────────────
        t.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean focus, int row, int col) {
                final Component comp = super.getTableCellRendererComponent(
                    tbl, val, sel, focus, row, col);
                if (!sel) {
                    comp.setBackground(row % 2 == 0
                        ? AppTheme.COLOR_CARD_BG
                        : AppTheme.COLOR_TABLE_ALT_ROW);
                    comp.setForeground(AppTheme.COLOR_TEXT_PRIMARY);
                } else {
                    comp.setBackground(AppTheme.COLOR_TABLE_SELECT);
                    comp.setForeground(AppTheme.COLOR_TABLE_SEL_FG);
                }
                ((JLabel) comp).setBorder(
                    BorderFactory.createEmptyBorder(0, AppTheme.PAD_S, 0, AppTheme.PAD_S));
                return comp;
            }
        });

        return t;
    }
}

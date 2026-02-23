package com.gestionclient.ui.components;

import com.gestionclient.model.Client;
import com.gestionclient.ui.theme.AppTheme;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom {@link javax.swing.table.TableModel} for displaying {@link Client} objects
 * in a {@link javax.swing.JTable}.
 *
 * <p>Extends {@link AbstractTableModel} to provide proper change notification
 * and type safety. No casting or raw indexing in the view layer.</p>
 */
public final class ClientTableModel extends AbstractTableModel {

    private static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ── Column definitions ────────────────────────────────────────────────────

    /** Column identifiers (order matches getValueAt index). */
    private static final String[] COLUMNS = {
        "ID", "Prénom", "Nom", "Email", "Téléphone", "Adresse", "Créé le"
    };

    /** Preferred relative column widths (used by the view to setPreferredWidth). */
    public static final int[] COLUMN_WIDTHS = {
        50, 120, 120, 180, 110, 200, 130
    };

    // ── State ─────────────────────────────────────────────────────────────────

    private final List<Client> clients;

    public ClientTableModel() {
        this.clients = new ArrayList<>();
    }

    // ── Data mutation ─────────────────────────────────────────────────────────

    /**
     * Replaces the current data set and fires a table-changed event so the
     * {@link javax.swing.JTable} repaints immediately.
     *
     * @param newData the new list of clients (may be empty, never null)
     */
    public void setData(final List<Client> newData) {
        clients.clear();
        if (newData != null) {
            clients.addAll(newData);
        }
        fireTableDataChanged();
    }

    /**
     * Returns the {@link Client} at the given row index.
     * Use this in the view to retrieve the selected client.
     *
     * @param rowIndex zero-based row index
     * @return the {@code Client} at that row
     */
    public Client getClientAt(final int rowIndex) {
        return clients.get(rowIndex);
    }

    /** Returns all currently displayed clients. */
    public List<Client> getClients() {
        return List.copyOf(clients);
    }

    // ── AbstractTableModel contract ───────────────────────────────────────────

    @Override
    public int getRowCount() {
        return clients.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(final int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(final int columnIndex) {
        // Proper type lets JTable render and sort correctly
        return columnIndex == 0 ? Integer.class : String.class;
    }

    @Override
    public boolean isCellEditable(final int rowIndex, final int columnIndex) {
        // Table is read-only; editing is done through the form dialog
        return false;
    }

    @Override
    public Object getValueAt(final int rowIndex, final int columnIndex) {
        final Client c = clients.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> c.getId();
            case 1 -> c.getFirstName();
            case 2 -> c.getLastName();
            case 3 -> c.getEmail()    != null ? c.getEmail()    : "";
            case 4 -> c.getPhone()    != null ? c.getPhone()    : "";
            case 5 -> c.getAddress()  != null ? c.getAddress()  : "";
            case 6 -> c.getCreatedAt() != null
                      ? c.getCreatedAt().format(DATE_FMT) : "";
            default -> "";
        };
    }
}

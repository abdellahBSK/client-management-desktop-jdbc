package com.gestionclient.dao.impl;

import com.gestionclient.dao.ClientDAO;
import com.gestionclient.model.Client;
import com.gestionclient.util.AppException;
import com.gestionclient.util.AppLogger;
import com.gestionclient.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link ClientDAO}.
 *
 * <p>Design principles followed:
 * <ul>
 *   <li><b>PreparedStatement</b> for every query — prevents SQL injection.</li>
 *   <li><b>try-with-resources</b> for all {@code Statement} and {@code ResultSet}
 *       objects — prevents resource leaks.</li>
 *   <li><b>No business logic</b> — pure data access only.</li>
 *   <li><b>Single responsibility</b> — this class only translates between
 *       Java objects and database rows.</li>
 * </ul>
 */
public final class ClientDAOImpl implements ClientDAO {

    // ── SQL Queries ──────────────────────────────────────────────────────────

    private static final String SQL_INSERT =
        "INSERT INTO client (first_name, last_name, email, phone, address) " +
        "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE client SET first_name=?, last_name=?, email=?, phone=?, address=? " +
        "WHERE id=?";

    private static final String SQL_DELETE =
        "DELETE FROM client WHERE id=?";

    private static final String SQL_FIND_BY_ID =
        "SELECT id, first_name, last_name, email, phone, address, created_at, updated_at " +
        "FROM client WHERE id=?";

    private static final String SQL_FIND_ALL =
        "SELECT id, first_name, last_name, email, phone, address, created_at, updated_at " +
        "FROM client ORDER BY last_name, first_name";

    private static final String SQL_SEARCH =
        "SELECT id, first_name, last_name, email, phone, address, created_at, updated_at " +
        "FROM client " +
        "WHERE LOWER(first_name) LIKE ? OR LOWER(last_name) LIKE ? OR LOWER(email) LIKE ? " +
        "ORDER BY last_name, first_name";

    // ── DAO interface implementation ─────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * <p>Inserts a new client and returns the generated primary key.</p>
     */
    @Override
    public int create(final Client client) {
        final Connection conn = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT,
                                                          Statement.RETURN_GENERATED_KEYS)) {
            bindInsertParams(ps, client);
            final int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new AppException("Échec de la création du client : aucune ligne insérée.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    final int generatedId = keys.getInt(1);
                    AppLogger.info("ClientDAO: créé client id=" + generatedId);
                    return generatedId;
                }
            }
        } catch (SQLException e) {
            // MySQL error 1062 = Duplicate entry (UNIQUE constraint)
            if (e.getErrorCode() == 1062) {
                throw new AppException("Un client avec cet email existe déjà.", e);
            }
            throw new AppException("Erreur lors de la création du client : " + e.getMessage(), e);
        }
        return -1;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Updates all mutable fields for the client identified by {@code client.getId()}.</p>
     */
    @Override
    public boolean update(final Client client) {
        final Connection conn = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            bindUpdateParams(ps, client);
            final int rows = ps.executeUpdate();
            AppLogger.info("ClientDAO: mis à jour client id=" + client.getId() + ", rows=" + rows);
            return rows == 1;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new AppException("Un autre client avec cet email existe déjà.", e);
            }
            throw new AppException("Erreur lors de la mise à jour du client : " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Deletes the client row permanently. Use a soft-delete (archived flag)
     * instead of this method if auditing is required.</p>
     */
    @Override
    public boolean delete(final int id) {
        final Connection conn = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            final int rows = ps.executeUpdate();
            AppLogger.info("ClientDAO: supprimé client id=" + id + ", rows=" + rows);
            return rows == 1;
        } catch (SQLException e) {
            throw new AppException("Erreur lors de la suppression du client id=" + id
                                   + ": " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Client> findById(final int id) {
        final Connection conn = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Erreur lors de la recherche du client id=" + id
                                   + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     *
     * <p>Results are ordered alphabetically by last name, then first name.</p>
     */
    @Override
    public List<Client> findAll() {
        final Connection conn = DatabaseConnection.getInstance().getConnection();
        final List<Client> clients = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clients.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Erreur lors du chargement des clients : " + e.getMessage(), e);
        }
        AppLogger.info("ClientDAO: findAll() → " + clients.size() + " clients");
        return Collections.unmodifiableList(clients);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Search is case-insensitive and matches any part of first name,
     * last name, or email.</p>
     */
    @Override
    public List<Client> search(final String keyword) {
        final Connection conn = DatabaseConnection.getInstance().getConnection();
        final List<Client> clients = new ArrayList<>();
        final String pattern = "%" + keyword.toLowerCase() + "%";

        try (PreparedStatement ps = conn.prepareStatement(SQL_SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clients.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Erreur lors de la recherche : " + e.getMessage(), e);
        }
        AppLogger.info("ClientDAO: search('" + keyword + "') → " + clients.size() + " résultats");
        return Collections.unmodifiableList(clients);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /**
     * Maps a single {@link ResultSet} row to a {@link Client} object.
     * Using the Builder provides a readable, compile-safe mapping.
     */
    private Client mapRow(final ResultSet rs) throws SQLException {
        final Timestamp createdTs = rs.getTimestamp("created_at");
        final Timestamp updatedTs = rs.getTimestamp("updated_at");

        return new Client.Builder(rs.getString("first_name"), rs.getString("last_name"))
            .id(rs.getInt("id"))
            .email(rs.getString("email"))
            .phone(rs.getString("phone"))
            .address(rs.getString("address"))
            .createdAt(createdTs != null ? createdTs.toLocalDateTime() : null)
            .updatedAt(updatedTs != null ? updatedTs.toLocalDateTime() : null)
            .build();
    }

    /** Binds parameters for the INSERT statement. */
    private void bindInsertParams(final PreparedStatement ps, final Client c) throws SQLException {
        ps.setString(1, c.getFirstName());
        ps.setString(2, c.getLastName());
        ps.setString(3, c.getEmail());
        ps.setString(4, c.getPhone());
        ps.setString(5, c.getAddress());
    }

    /** Binds parameters for the UPDATE statement. */
    private void bindUpdateParams(final PreparedStatement ps, final Client c) throws SQLException {
        ps.setString(1, c.getFirstName());
        ps.setString(2, c.getLastName());
        ps.setString(3, c.getEmail());
        ps.setString(4, c.getPhone());
        ps.setString(5, c.getAddress());
        ps.setInt(6, c.getId());
    }
}

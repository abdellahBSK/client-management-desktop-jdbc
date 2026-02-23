package com.gestionclient.service.impl;

import com.gestionclient.dao.ClientDAO;
import com.gestionclient.model.Client;
import com.gestionclient.service.ClientService;
import com.gestionclient.util.AppException;
import com.gestionclient.util.AppLogger;
import com.gestionclient.util.ValidationUtil;

import java.util.List;
import java.util.Optional;

/**
 * Business logic implementation of {@link ClientService}.
 *
 * <p>This class is responsible for:
 * <ul>
 *   <li>Validating all input before touching the DAO</li>
 *   <li>Enforcing business rules (required fields, format checks)</li>
 *   <li>Logging significant operations</li>
 * </ul>
 *
 * <p>The DAO is injected via constructor, which makes this class
 * fully testable (swap in a mock DAO without touching this code).</p>
 */
public final class ClientServiceImpl implements ClientService {

    // ── Field length constraints (mirroring DB column sizes) ─────────────────
    private static final int MAX_FIRST_NAME_LEN = 100;
    private static final int MAX_LAST_NAME_LEN  = 100;
    private static final int MAX_EMAIL_LEN      = 150;
    private static final int MAX_PHONE_LEN      = 30;

    // ── Dependencies ─────────────────────────────────────────────────────────

    private final ClientDAO clientDAO;

    /**
     * Constructor injection — the only DAO reference in the service.
     *
     * @param clientDAO the DAO implementation to delegate to
     */
    public ClientServiceImpl(final ClientDAO clientDAO) {
        this.clientDAO = clientDAO;
    }

    // ── Service interface implementation ─────────────────────────────────────

    @Override
    public int createClient(final Client client) {
        validateClient(client);
        final int id = clientDAO.create(client);
        AppLogger.info("Service: client créé avec id=" + id);
        return id;
    }

    @Override
    public boolean updateClient(final Client client) {
        if (client.getId() <= 0) {
            throw new AppException("ID client invalide pour la mise à jour.");
        }
        validateClient(client);
        final boolean success = clientDAO.update(client);
        AppLogger.info("Service: mise à jour client id=" + client.getId() + " → " + success);
        return success;
    }

    @Override
    public boolean deleteClient(final int id) {
        if (id <= 0) {
            throw new AppException("ID client invalide pour la suppression.");
        }
        // Verify the client exists before attempting deletion
        clientDAO.findById(id).orElseThrow(() ->
            new AppException("Client avec id=" + id + " introuvable.")
        );
        final boolean success = clientDAO.delete(id);
        AppLogger.info("Service: suppression client id=" + id + " → " + success);
        return success;
    }

    @Override
    public Optional<Client> getClientById(final int id) {
        if (id <= 0) {
            throw new AppException("ID client invalide.");
        }
        return clientDAO.findById(id);
    }

    @Override
    public List<Client> getAllClients() {
        return clientDAO.findAll();
    }

    @Override
    public List<Client> searchClients(final String keyword) {
        if (ValidationUtil.isNullOrBlank(keyword)) {
            // Blank search returns everything
            return clientDAO.findAll();
        }
        return clientDAO.search(keyword.trim());
    }

    @Override
    public int countClients() {
        return clientDAO.findAll().size();
    }

    // ── Private validation ────────────────────────────────────────────────────

    /**
     * Centralised validation for both create and update operations.
     *
     * <p>Throws {@link AppException} on the first violation found,
     * giving the user a clear, actionable error message.</p>
     */
    private void validateClient(final Client client) {
        if (client == null) {
            throw new AppException("Les données du client sont nulles.");
        }

        // Required fields
        ValidationUtil.requireNonBlank(client.getFirstName(), "Prénom");
        ValidationUtil.requireNonBlank(client.getLastName(),  "Nom");

        // Length constraints
        ValidationUtil.validateMaxLength(client.getFirstName(), MAX_FIRST_NAME_LEN, "Prénom");
        ValidationUtil.validateMaxLength(client.getLastName(),  MAX_LAST_NAME_LEN,  "Nom");
        ValidationUtil.validateMaxLength(client.getEmail(),     MAX_EMAIL_LEN,      "Email");
        ValidationUtil.validateMaxLength(client.getPhone(),     MAX_PHONE_LEN,      "Téléphone");

        // Format checks (optional fields — skip if blank)
        ValidationUtil.validateEmail(client.getEmail());
        ValidationUtil.validatePhone(client.getPhone());
    }
}

package com.gestionclient.service;

import com.gestionclient.model.Client;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for client management.
 *
 * <p>The service layer owns business rules and validation.
 * It speaks the language of business, not SQL.
 * Callers (controllers) never touch the DAO directly.</p>
 */
public interface ClientService {

    /**
     * Validates and creates a new client.
     *
     * @param client the client to create
     * @return the generated client ID
     */
    int createClient(Client client);

    /**
     * Validates and updates an existing client.
     *
     * @param client the client with updated fields (must have valid ID)
     * @return {@code true} if update succeeded
     */
    boolean updateClient(Client client);

    /**
     * Deletes the client with the given ID.
     *
     * @param id the client's primary key
     * @return {@code true} if deletion succeeded
     */
    boolean deleteClient(int id);

    /**
     * Retrieves a client by ID.
     *
     * @param id the client's primary key
     * @return an {@link Optional} containing the client, or empty if not found
     */
    Optional<Client> getClientById(int id);

    /**
     * Retrieves all clients, ordered alphabetically by name.
     *
     * @return list of all clients
     */
    List<Client> getAllClients();

    /**
     * Searches clients by keyword across name and email fields.
     *
     * @param keyword the search term
     * @return list of matching clients
     */
    List<Client> searchClients(String keyword);

    /**
     * Returns the total number of clients in the system.
     *
     * @return client count
     */
    int countClients();
}

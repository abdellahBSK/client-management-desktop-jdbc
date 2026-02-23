package com.gestionclient.dao;

import com.gestionclient.model.Client;

import java.util.List;

/**
 * Client-specific DAO interface.
 *
 * <p>Extends {@link GenericDAO} with the full CRUD contract and adds
 * a {@link #search(String)} method for keyword-based filtering.
 * The DAO layer is purely about data access — no business logic here.</p>
 */
public interface ClientDAO extends GenericDAO<Client> {

    /**
     * Searches for clients whose first name, last name, or email
     * contains the given keyword (case-insensitive).
     *
     * @param keyword the search term (may be partial)
     * @return list of matching clients, never {@code null}
     */
    List<Client> search(String keyword);
}

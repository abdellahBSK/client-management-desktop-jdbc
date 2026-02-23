package com.gestionclient.dao;

import java.util.List;
import java.util.Optional;

/**
 * Generic DAO interface defining the standard CRUD contract.
 *
 * <p>By parameterising on {@code T}, every future entity (Product, Order, etc.)
 * can have its own DAO that extends this interface and inherits the full CRUD API.
 * This is the Scalability cornerstone of the architecture.</p>
 *
 * @param <T> the entity type managed by this DAO
 */
public interface GenericDAO<T> {

    /**
     * Persists a new entity and returns the generated primary key.
     *
     * @param entity the entity to create
     * @return the auto-generated ID of the inserted row, or {@code -1} on failure
     */
    int create(T entity);

    /**
     * Updates an existing entity identified by its ID.
     *
     * @param entity the entity with updated values (must have a valid ID)
     * @return {@code true} if exactly one row was updated
     */
    boolean update(T entity);

    /**
     * Deletes the entity with the given primary key.
     *
     * @param id the primary key
     * @return {@code true} if exactly one row was deleted
     */
    boolean delete(int id);

    /**
     * Retrieves an entity by its primary key.
     *
     * @param id the primary key
     * @return an {@link Optional} containing the entity, or empty if not found
     */
    Optional<T> findById(int id);

    /**
     * Retrieves all entities from the table.
     *
     * @return unmodifiable list of all entities, never {@code null}
     */
    List<T> findAll();
}

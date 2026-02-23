package com.gestionclient.controller;

import com.gestionclient.model.Client;
import com.gestionclient.service.ClientService;
import com.gestionclient.util.AppException;
import com.gestionclient.util.AppLogger;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Controller for client operations.
 *
 * <p>The Controller bridges the UI (views) and the service layer.
 * Its responsibilities:
 * <ul>
 *   <li>Convert raw UI input (Strings from text fields) into model objects</li>
 *   <li>Invoke the service</li>
 *   <li>Return a {@link Result} wrapper so the UI can decide how to react
 *       without touching exceptions directly</li>
 * </ul>
 *
 * <p>The UI <em>never</em> calls the service or DAO directly.</p>
 */
public final class ClientController {

    private final ClientService clientService;

    public ClientController(final ClientService clientService) {
        this.clientService = clientService;
    }

    // ── CRUD operations ──────────────────────────────────────────────────────

    /** Creates a new client from raw UI field values. */
    public Result<Integer> createClient(final String firstName, final String lastName,
                                        final String email,   final String phone,
                                        final String address) {
        try {
            final Client client = new Client.Builder(firstName.trim(), lastName.trim())
                .email(nullIfBlank(email))
                .phone(nullIfBlank(phone))
                .address(nullIfBlank(address))
                .build();
            final int id = clientService.createClient(client);
            AppLogger.info("Controller: client créé id=" + id);
            return Result.success(id);
        } catch (AppException e) {
            AppLogger.error("Controller.createClient: " + e.getMessage());
            return Result.failure(e.getMessage());
        }
    }

    /** Updates an existing client from raw UI field values. */
    public Result<Boolean> updateClient(final int id,
                                         final String firstName, final String lastName,
                                         final String email,     final String phone,
                                         final String address) {
        try {
            final Client client = new Client.Builder(firstName.trim(), lastName.trim())
                .id(id)
                .email(nullIfBlank(email))
                .phone(nullIfBlank(phone))
                .address(nullIfBlank(address))
                .build();
            final boolean ok = clientService.updateClient(client);
            return Result.success(ok);
        } catch (AppException e) {
            AppLogger.error("Controller.updateClient: " + e.getMessage());
            return Result.failure(e.getMessage());
        }
    }

    /** Deletes the client with the given ID. */
    public Result<Boolean> deleteClient(final int id) {
        try {
            final boolean ok = clientService.deleteClient(id);
            return Result.success(ok);
        } catch (AppException e) {
            AppLogger.error("Controller.deleteClient: " + e.getMessage());
            return Result.failure(e.getMessage());
        }
    }

    /** Returns all clients. */
    public Result<List<Client>> getAllClients() {
        try {
            return Result.success(clientService.getAllClients());
        } catch (AppException e) {
            AppLogger.error("Controller.getAllClients: " + e.getMessage());
            return Result.failure(e.getMessage());
        }
    }

    /** Searches clients by keyword. */
    public Result<List<Client>> searchClients(final String keyword) {
        try {
            return Result.success(clientService.searchClients(keyword));
        } catch (AppException e) {
            AppLogger.error("Controller.searchClients: " + e.getMessage());
            return Result.failure(e.getMessage());
        }
    }

    /** Returns the client by ID (for pre-filling the edit form). */
    public Result<Optional<Client>> getClientById(final int id) {
        try {
            return Result.success(clientService.getClientById(id));
        } catch (AppException e) {
            AppLogger.error("Controller.getClientById: " + e.getMessage());
            return Result.failure(e.getMessage());
        }
    }

    /** Returns the total client count for the dashboard stat card. */
    public int countClients() {
        try {
            return clientService.countClients();
        } catch (AppException e) {
            AppLogger.error("Controller.countClients: " + e.getMessage());
            return 0;
        }
    }

    // ── Internal helpers ─────────────────────────────────────────────────────

    /** Converts blank strings to null so optional DB fields store NULL correctly. */
    private String nullIfBlank(final String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    // ── Result wrapper ────────────────────────────────────────────────────────

    /**
     * A simple discriminated union that wraps either a success value or
     * an error message. The UI checks {@link #isSuccess()} before accessing value.
     *
     * <p>This avoids exposing exceptions to the UI layer while still
     * communicating error details clearly.</p>
     *
     * @param <T> the success value type
     */
    public static final class Result<T> {

        private final T       value;
        private final String  errorMessage;
        private final boolean success;

        private Result(final T value, final String errorMessage, final boolean success) {
            this.value        = value;
            this.errorMessage = errorMessage;
            this.success      = success;
        }

        public static <T> Result<T> success(final T value) {
            return new Result<>(value, null, true);
        }

        public static <T> Result<T> failure(final String errorMessage) {
            return new Result<>(null, errorMessage, false);
        }

        public boolean isSuccess()        { return success;      }
        public T       getValue()         { return value;        }
        public String  getErrorMessage()  { return errorMessage; }
    }
}

package com.gestionclient.model;

import java.time.LocalDateTime;

/**
 * Client entity — pure POJO, no database or UI logic.
 *
 * <p>Uses an inner {@link Builder} for clean, readable construction:
 * <pre>{@code
 *   Client c = new Client.Builder("Jean", "Dupont")
 *                  .email("jean@example.com")
 *                  .phone("0612345678")
 *                  .build();
 * }</pre>
 * </p>
 */
public final class Client {

    // ── Fields ───────────────────────────────────────────────────────────────

    private int           id;
    private String        firstName;
    private String        lastName;
    private String        email;
    private String        phone;
    private String        address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ── Private constructor (use Builder) ────────────────────────────────────

    private Client() {}

    // ── Getters ──────────────────────────────────────────────────────────────

    public int           getId()        { return id;        }
    public String        getFirstName() { return firstName; }
    public String        getLastName()  { return lastName;  }
    public String        getEmail()     { return email;     }
    public String        getPhone()     { return phone;     }
    public String        getAddress()   { return address;   }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ── Setters (required for DAO result-set mapping) ────────────────────────

    public void setId(final int id)                      { this.id        = id;        }
    public void setFirstName(final String firstName)     { this.firstName = firstName; }
    public void setLastName(final String lastName)       { this.lastName  = lastName;  }
    public void setEmail(final String email)             { this.email     = email;     }
    public void setPhone(final String phone)             { this.phone     = phone;     }
    public void setAddress(final String address)         { this.address   = address;   }
    public void setCreatedAt(final LocalDateTime dt)     { this.createdAt = dt;        }
    public void setUpdatedAt(final LocalDateTime dt)     { this.updatedAt = dt;        }

    // ── toString ─────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Client{id=" + id
            + ", firstName='" + firstName + '\''
            + ", lastName='"  + lastName  + '\''
            + ", email='"     + email     + '\''
            + ", phone='"     + phone     + '\''
            + '}';
    }

    // ── Builder ──────────────────────────────────────────────────────────────

    /**
     * Builder for {@link Client}.
     * Required fields: {@code firstName}, {@code lastName}.
     * All other fields are optional.
     */
    public static final class Builder {

        // Required
        private final String firstName;
        private final String lastName;

        // Optional
        private int           id;
        private String        email;
        private String        phone;
        private String        address;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        /**
         * Creates a builder with the two mandatory fields.
         *
         * @param firstName client's first name (non-blank)
         * @param lastName  client's last name  (non-blank)
         */
        public Builder(final String firstName, final String lastName) {
            this.firstName = firstName;
            this.lastName  = lastName;
        }

        public Builder id(final int id)                      { this.id        = id;  return this; }
        public Builder email(final String email)             { this.email     = email; return this; }
        public Builder phone(final String phone)             { this.phone     = phone; return this; }
        public Builder address(final String address)         { this.address   = address; return this; }
        public Builder createdAt(final LocalDateTime dt)     { this.createdAt = dt;   return this; }
        public Builder updatedAt(final LocalDateTime dt)     { this.updatedAt = dt;   return this; }

        /** Constructs and returns the {@link Client} instance. */
        public Client build() {
            final Client c = new Client();
            c.id        = this.id;
            c.firstName = this.firstName;
            c.lastName  = this.lastName;
            c.email     = this.email;
            c.phone     = this.phone;
            c.address   = this.address;
            c.createdAt = this.createdAt;
            c.updatedAt = this.updatedAt;
            return c;
        }
    }
}

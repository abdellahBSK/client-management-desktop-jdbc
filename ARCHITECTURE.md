# 🏢 Gestion Client - Architecture & Design Guide

> **Professional Java Desktop CRM Application**  
> Built with: Java 17 · Swing UI · Pure JDBC · MySQL 8.0+  
> **Pattern**: Layered MVC (Model-View-Controller)

---

## 📋 Table of Contents

1. [Overview](#overview)
2. [Architecture Layers](#architecture-layers)
3. [End-to-End Operation Flow](#end-to-end-operation-flow)
4. [Component Details](#component-details)
5. [Design Patterns & Principles](#design-patterns--principles)
6. [Data Flow Diagrams](#data-flow-diagrams)
7. [Database Schema](#database-schema)
8. [Build & Deployment](#build--deployment)

---

## 📌 Overview

**Gestion Client** is a **Client Relationship Management (CRM)** desktop application designed to manage client information efficiently. The application follows a **layered architecture** with clear separation of concerns:

```
┌─────────────────────────────────┐
│         UI LAYER (Swing)        │  ← User interface & Components
└──────────────┬──────────────────┘
               │
┌──────────────▼──────────────────┐
│    CONTROLLER LAYER             │  ← Request routing & validation
└──────────────┬──────────────────┘
               │
┌──────────────▼──────────────────┐
│    SERVICE LAYER                │  ← Business logic & Rules
└──────────────┬──────────────────┘
               │
┌──────────────▼──────────────────┐
│    DAO LAYER (Data Access)      │  ← JDBC & Database queries
└──────────────┬──────────────────┘
               │
┌──────────────▼──────────────────┐
│    DATABASE LAYER (MySQL)       │  ← Persistent storage
└─────────────────────────────────┘
```

**Key Characteristics:**
- ✅ No external frameworks (Spring, Hibernate) — pure Java & JDBC
- ✅ Minimal dependencies (only MySQL connector)
- ✅ Thread-safe Swing components
- ✅ Validation at every layer
- ✅ Structured exception handling
- ✅ Comprehensive logging

---

## 🏗️ Architecture Layers

### 1️⃣ **Model Layer** (`model/`)

**Responsibility**: Represent domain entities as Plain Old Java Objects (POJOs).

**Key Class: `Client.java`**

```java
public final class Client {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**Features:**
- Immutable builder pattern for safe object construction
- Getters for all fields
- Setters for DAO mapping
- No database or UI logic

**Builder Usage:**
```java
Client client = new Client.Builder("Jean", "Dupont")
    .email("jean@example.com")
    .phone("0612345678")
    .address("123 Rue Paris, Casablanca")
    .build();
```

---

### 2️⃣ **DAO Layer (Data Access Object)** (`dao/`)

**Responsibility**: Handle all database interactions using pure JDBC.

**Architecture:**

```
dao/
├── GenericDAO.java       ← Interface defining CRUD contract
├── ClientDAO.java        ← Client-specific DAO interface
└── impl/
    └── ClientDAOImpl.java ← JDBC implementation
```

**Key Principles:**

✅ **PreparedStatements** for all queries (prevents SQL injection)  
✅ **Try-with-resources** for resource management  
✅ **No business logic** — pure data operations  
✅ **Consistent error handling**

**CRUD Operations:**

| Operation | Method | SQL |
|-----------|--------|-----|
| **Create** | `create(Client)` | INSERT INTO client |
| **Read** | `findById(int)` | SELECT by id |
| **Read All** | `findAll()` | SELECT * ORDER BY |
| **Update** | `update(Client)` | UPDATE WHERE id |
| **Delete** | `delete(int)` | DELETE WHERE id |
| **Search** | `search(keyword)` | LIKE queries |

**Example - Create Operation:**

```java
// From ClientDAOImpl.java
public int create(final Client client) {
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(
             "INSERT INTO client (first_name, last_name, email, phone, address) VALUES (?, ?, ?, ?, ?)",
             Statement.RETURN_GENERATED_KEYS)) {
        
        stmt.setString(1, client.getFirstName());
        stmt.setString(2, client.getLastName());
        stmt.setString(3, client.getEmail());
        stmt.setString(4, client.getPhone());
        stmt.setString(5, client.getAddress());
        
        stmt.executeUpdate();
        
        // Retrieve auto-generated ID
        try (ResultSet rs = stmt.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
    } catch (SQLException e) {
        throw new AppException("Database error: " + e.getMessage(), e);
    }
    return -1;
}
```

---

### 3️⃣ **Service Layer** (`service/`)

**Responsibility**: Implement business logic and validate inputs before data access.

**Architecture:**

```
service/
├── ClientService.java           ← Service interface
└── impl/
    └── ClientServiceImpl.java    ← Implementation with validation
```

**Key Responsibilities:**

1. **Validate client data** (field lengths, required fields)
2. **Enforce business rules** (email format, phone format)
3. **Log significant operations**
4. **Delegate to DAO** for data access
5. **Handle application exceptions**

**Validation Rules:**

```
Field          | Max Length | Required | Format
────────────────────────────────────────────────────
First Name     | 100        | YES      | Not blank
Last Name      | 100        | YES      | Not blank
Email          | 150        | NO       | Valid email format
Phone          | 30         | NO       | Digits + spaces
Address        | TEXT       | NO       | Any text
```

**Example - Create with Validation:**

```java
@Override
public int createClient(final Client client) {
    validateClient(client);  // Validate all fields
    final int id = clientDAO.create(client);
    AppLogger.info("Service: client créé avec id=" + id);
    return id;
}

private void validateClient(final Client client) {
    if (client.getFirstName() == null || client.getFirstName().isEmpty()) {
        throw new AppException("First name cannot be empty");
    }
    if (client.getFirstName().length() > MAX_FIRST_NAME_LEN) {
        throw new AppException("First name exceeds max length");
    }
    // ... more validations
}
```

---

### 4️⃣ **Controller Layer** (`controller/`)

**Responsibility**: Bridge between UI and Service layer; convert UI inputs to model objects.

**Key Class: `ClientController.java`**

**Main Contract: Result Wrapper**

```java
public static class Result<T> {
    private final boolean success;
    private final T data;
    private final String errorMessage;
    
    // UI uses Result to decide how to react (no exception handling needed)
    if (result.isSuccess()) {
        updateTable(result.getData());
    } else {
        showErrorDialog(result.getErrorMessage());
    }
}
```

**Operations:**

| Method | Input | Output | Purpose |
|--------|-------|--------|---------|
| `createClient()` | Strings from UI | `Result<Integer>` | Create & return new client ID |
| `updateClient()` | Strings from UI | `Result<Boolean>` | Update existing client |
| `deleteClient()` | Client ID | `Result<Boolean>` | Delete client |
| `getClient()` | Client ID | `Result<Client>` | Fetch single client |
| `getAllClients()` | None | `Result<List>` | Fetch all clients |
| `searchClients()` | Keyword | `Result<List>` | Search by name/email |

**Example - Create Flow:**

```java
public Result<Integer> createClient(final String firstName, final String lastName,
                                    final String email, final String phone,
                                    final String address) {
    try {
        // 1. Convert raw UI strings to model object
        final Client client = new Client.Builder(firstName.trim(), lastName.trim())
            .email(nullIfBlank(email))
            .phone(nullIfBlank(phone))
            .address(nullIfBlank(address))
            .build();
        
        // 2. Delegate to service (service validates & calls DAO)
        final int id = clientService.createClient(client);
        
        // 3. Return success wrapping the new ID
        return Result.success(id);
        
    } catch (AppException e) {
        // 4. Catch & wrap exceptions (UI never sees raw exceptions)
        return Result.error(e.getMessage());
    }
}
```

---

### 5️⃣ **UI Layer** (`ui/`)

**Responsibility**: Display data and capture user input using Swing components.

**Structure:**

```
ui/
├── theme/               ← Look & Feel (AppTheme.java)
├── components/          ← Reusable UI components
│   ├── ClientTableModel.java    ← Swing table model for client list
│   ├── RoundedButton.java       ← Custom styled button
│   └── StatusBar.java           ← App status bar
└── views/               ← Main application windows
    ├── DashboardFrame.java           ← Main application window
    ├── ClientManagementPanel.java    ← Client list & actions
    └── ClientFormDialog.java         ← Create/Edit client form
```

**Key Components:**

**`DashboardFrame`** - Main application window
- Initializes all UI components
- Contains menu bar and toolbar
- Hosts the client management panel
- Manages window lifecycle

**`ClientManagementPanel`** - Client list management
- Displays client list in JTable
- Provides search functionality
- Triggers Create/Edit/Delete operations
- Updates table on changes

**`ClientFormDialog`** - Create/Edit form
- Text fields for client data
- Validation feedback
- Save & cancel buttons
- Modal dialog pattern

**`AppTheme`** - Visual styling
- Applies Nimbus Look & Feel
- Defines color scheme
- Font configurations
- Consistent styling across UI

---

## 🔄 End-to-End Operation Flow

### **Flow 1: Create a New Client**

```
┌──────────────────────────────────────────────────────────┐
│ 1. USER ACTION: Click "New Client" button                │
└────────────────────┬─────────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────────┐
│ 2. UI: ClientFormDialog dialog opens                     │
│    - User enters: First Name, Last Name, Email, Phone    │
└────────────────────┬─────────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────────┐
│ 3. USER ACTION: Click "Save" button                      │
└────────────────────┬─────────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────────┐
│ 4. CONTROLLER: ClientController.createClient()           │
│    - Extract strings from UI fields                      │
│    - Create Client object using Builder                  │
│    - Call clientService.createClient()                   │
└────────────────────┬─────────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────────┐
│ 5. SERVICE: ClientServiceImpl.createClient()              │
│    - Validate firstName not empty                        │
│    - Validate lastName not empty                         │
│    - Validate email format (if provided)                 │
│    - Validate field lengths                              │
│    - Call clientDAO.create(client)                       │
│    - Log: "Service: client créé avec id=42"              │
└────────────────────┬─────────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────────┐
│ 6. DAO: ClientDAOImpl.create()                            │
│    - Get connection from DatabaseConnection pool         │
│    - Prepare INSERT statement with ? placeholders        │
│    - Bind parameters (prevents SQL injection)            │
│    - Execute INSERT                                      │
│    - Retrieve auto-generated ID from database            │
│    - Close resources (try-with-resources)                │
│    - Return new ID (42)                                  │
└────────────────────┬─────────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────────┐
│ 7. DATABASE: MySQL INSERT                                │
│    INSERT INTO client (first_name, last_name, email,     │
│    phone, address) VALUES (?, ?, ?, ?, ?)                │
│    → Row inserted, ID auto-generated = 42                │
└────────────────────┬─────────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────────┐
│ 8. SERVICE: Return to controller (id = 42)               │
└────────────────────┬─────────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────────┐
│ 9. CONTROLLER: Wrap result in Result.success(42)         │
│    Return to UI without exceptions                       │
└────────────────────┬─────────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────────┐
│ 10. UI: ClientFormDialog checks Result.isSuccess()       │
│     - If success: Close dialog                           │
│     - If error: Show error message to user               │
│     - Refresh client list                                │
│     - New client now visible in table                    │
└──────────────────────────────────────────────────────────┘
```

### **Flow 2: Search Clients**

```
USER TYPES "Dupont"
    ↓
ENTER pressed → ClientController.searchClients("dupont")
    ↓
Service validates keyword not empty
    ↓
DAO executes: SELECT * WHERE LOWER(first_name|last_name|email) LIKE %dupont%
    ↓
Database returns matching rows, DAO maps to List<Client>
    ↓
UI updates JTable with results
```

### **Flow 3: Update Client**

```
USER SELECTS row in table → Calls ClientFormDialog with Client data
    ↓
User edits fields & clicks "Save"
    ↓
Controller calls clientService.updateClient(client)
    ↓
Service validates all fields
    ↓
DAO executes: UPDATE client SET ... WHERE id=?
    ↓
UI refreshes table
```

### **Flow 4: Delete Client**

```
USER RIGHT-CLICKS row → Selects "Delete"
    ↓
Confirmation dialog
    ↓
Controller calls clientService.deleteClient(id)
    ↓
Service checks if id is valid (> 0)
    ↓
DAO executes: DELETE FROM client WHERE id=?
    ↓
UI removes row from table & refreshes
```

---

## 🔧 Component Details

### **Database Connection** (`util/DatabaseConnection.java`)

Manages MySQL JDBC connections using configuration from `db.properties`:

```properties
# db.properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/gestion_client
db.user=root
db.password=yourpassword
```

**Key Features:**
- Singleton-like connection management
- Exception handling for connection failures
- Automatic driver loading

---

### **Validation Utility** (`util/ValidationUtil.java`)

Centralized validation functions:

```java
ValidationUtil.validateEmail(email)      // Email format check
ValidationUtil.validatePhone(phone)      // Phone format check
ValidationUtil.validateFieldLength()     // Length constraints
```

---

### **Logging** (`util/AppLogger.java`)

Simple logging system:

```java
AppLogger.info("Operation completed")    // Info level
AppLogger.error("Error message")         // Error level
AppLogger.warn("Warning message")        // Warning level
```

---

### **Exception Handling** (`util/AppException.java`)

Custom exception for application-specific errors:

```java
throw new AppException("Client not found", cause);
```

---

## 🎨 Design Patterns & Principles

### **Patterns Used:**

1. **MVC (Model-View-Controller)**
   - Clear separation of concerns
   - Model: `Client.java`
   - View: Swing components in `ui/views/`
   - Controller: `ClientController.java`

2. **DAO (Data Access Object)**
   - Abstracts database operations
   - Enables easy testing & swapping implementations
   - Pure JDBC with no frameworks

3. **Builder Pattern**
   - Clean object construction in `Client.Builder`
   - Prevents constructor explosion
   - Immutable objects post-build

4. **Result Wrapper Pattern**
   - `Result<T>` class wraps success/error
   - UI never handles raw exceptions
   - Type-safe return values

5. **Singleton-like (DatabaseConnection)**
   - Single point of connection management
   - Resource pooling potential

### **SOLID Principles:**

✅ **S** - Single Responsibility: Each class has one reason to change  
✅ **O** - Open/Closed: DAO interface allows implementation changes  
✅ **L** - Liskov Substitution: DAOs, Services interchangeable  
✅ **I** - Interface Segregation: Small, focused interfaces  
✅ **D** - Dependency Inversion: Constructor injection used

---

## 📊 Data Flow Diagrams

### **Create Operation Sequence Diagram**

```
User               UI                Controller          Service           DAO           Database
  │               │                    │                   │               │               │
  ├─Click Save──>│                    │                   │               │               │
  │               ├──createClient()──>│                   │               │               │
  │               │                   ├─validate model──>│               │               │
  │               │                   │<─validation OK─┤               │               │
  │               │                   ├─createClient()──>│               │               │
  │               │                   │                   ├─create()──────>│               │
  │               │                   │                   │                ├─INSERT───────>│
  │               │                   │                   │                │<─ID=42────────┤
  │               │                   │                   │<─return ID────|               │
  │               │                   │<─return ID────────┤               │               │
  │               │<─Result(42)───────┤                   │               │               │
  │<─Dialog close─|                    │                   │               │               │
  │               ├──Refresh Table────>│                   │               │               │
```

---

## 🗄️ Database Schema

### **Client Table**

```sql
CREATE TABLE client (
    id         INT           AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100)  NOT NULL,
    last_name  VARCHAR(100)  NOT NULL,
    email      VARCHAR(150)  UNIQUE,
    phone      VARCHAR(30),
    address    TEXT,
    created_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
                             ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
```

### **Indexes**

```sql
CREATE INDEX idx_client_last_name  ON client (last_name);   -- For ORDER BY
CREATE INDEX idx_client_first_name ON client (first_name);  -- For search
CREATE INDEX idx_client_created_at ON client (created_at);  -- For date range
```

### **Sample Data**

|  id  | first_name | last_name | email                       | phone      | address                      |
|------|------------|-----------|-----------------------------|-----------|-----------------------------|
|  1   | Alice      | Martin    | alice.martin@example.com    | 0661112233 | 12 Rue de Paris, Casablanca |
|  2   | Bob        | Dupont    | bob.dupont@example.com      | 0622334455 | 45 Avenue Hassan II, Rabat |
|  3   | Nadia      | El Fassi  | nadia.elfassi@example.com   | 0633445566 | 8 Bd Zerktouni, Marrakech   |
|  4   | Youssef    | Benali    | youssef.benali@example.com  | 0644556677 | 3 Rue Ibn Sina, Fès        |

---

## 🚀 Build & Deployment

### **Prerequisites**

| Tool   | Version | Purpose |
|--------|---------|---------|
| Java   | 17+     | Compilation & runtime |
| Maven  | 3.8+    | Build automation |
| MySQL  | 8.0+    | Database server |

### **Build Process**

```bash
# Compile project
mvn clean compile

# Run tests (if added)
mvn test

# Create executable JAR (with all dependencies)
mvn clean package
  → Creates: target/gestion-client-1.0.0.jar

# Run the application
java -jar target/gestion-client-1.0.0.jar
```

### **Maven Configuration Highlights**

- **Compiler Plugin**: Java 17 source & target
- **Shade Plugin**: Bundles all dependencies into single JAR
- **MySQL Connector**: Only external dependency
- **Main Class**: `com.gestionclient.app.Main`

### **Distribution**

The packaged JAR includes:
- All compiled `.class` files
- MySQL JDBC driver
- Resources (`db.properties`)
- Manifest with main class entry point

**Installation on User Machine:**
1. Have MySQL 8.0+ running
2. Create database: `mvn sql:execute`
3. Edit `db.properties` with DB credentials
4. Run: `java -jar gestion-client-1.0.0.jar`

---

## 📝 Summary

**Gestion Client** demonstrates a **production-quality, layered architecture** with:

- ✅ **Clear separation of concerns** (each layer has one job)
- ✅ **Security focused** (parameterized queries, validation everywhere)
- ✅ **Maintainability** (easy to test, extend, or refactor)
- ✅ **User-friendly** (Swing UI with responsive feedback)
- ✅ **Minimal dependencies** (pure Java 17 + JDBC)

Every operation flows **top-to-bottom** through the layers, ensuring consistency and reliable error handling at every step. The architecture supports **easy testing**, **simple deployment**, and **future enhancement** without major refactoring.

---

## 📞 Quick Reference

| Component | File | Responsibility |
|-----------|------|-----------------|
| Model | `model/Client.java` | Domain entity |
| DAO Interface | `dao/ClientDAO.java` | CRUD contract |
| DAO Implementation | `dao/impl/ClientDAOImpl.java` | JDBC operations |
| Service Interface | `service/ClientService.java` | Business logic contract |
| Service Implementation | `service/impl/ClientServiceImpl.java` | Validation & orchestration |
| Controller | `controller/ClientController.java` | UI ↔ Service bridge |
| Main UI | `ui/views/DashboardFrame.java` | Application window |
| Database Connection | `util/DatabaseConnection.java` | Connection management |
| Logging | `util/AppLogger.java` | Application logging |
| Validation | `util/ValidationUtil.java` | Input validation |
| Exceptions | `util/AppException.java` | Custom exceptions |

---

**Document Version:** 1.0  
**Last Updated:** 2026-02-23  
**Project:** Gestion Client v1.0.0  
**Technology Stack:** Java 17 · Swing · JDBC · MySQL 8.0+

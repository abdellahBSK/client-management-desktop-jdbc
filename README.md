# 🏢 Gestion Client

> Professional Java Desktop CRM — Layered MVC · Pure JDBC · Swing · MySQL

---

## 🗂️ Project Structure

```
src/main/java/com/gestionclient/
├── app/                       ← Entry point (Main.java)
├── model/                     ← POJOs (Client.java)
├── dao/                       ← DAO interfaces (GenericDAO, ClientDAO)
│   └── impl/                  ← JDBC implementations (ClientDAOImpl)
├── service/                   ← Business logic interfaces (ClientService)
│   └── impl/                  ← Service implementations (ClientServiceImpl)
├── controller/                ← UI ↔ Service bridge (ClientController)
└── ui/
    ├── theme/                 ← AppTheme (colours, fonts, L&F)
    ├── components/            ← RoundedButton, ClientTableModel, StatusBar
    └── views/                 ← DashboardFrame, ClientManagementPanel, ClientFormDialog
src/main/resources/
└── db.properties              ← DB credentials (edit before running)
```

---

## ⚙️ Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |

---

## 🚀 Quick Start

### 1. Database Setup

Open MySQL CLI or Workbench and run:

```sql
SOURCE schema.sql;
```

Or paste the contents of `schema.sql` directly.

### 2. Configure Database Credentials

Edit `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/gestion_client?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=YOUR_PASSWORD
```

### 3. Build

```powershell
mvn clean package -q
```

Produces: `target/gestion-client-1.0.0.jar` (fat JAR, includes MySQL driver)

### 4. Run

```powershell
java -jar target/gestion-client-1.0.0.jar
```

---

## 🏗️ Architecture

```
┌─────────┐   calls   ┌────────────┐   calls   ┌─────────┐   SQL   ┌────────┐
│  View   │ ────────► │ Controller │ ────────► │ Service │ ──────► │  DAO  │
│ (Swing) │ ◄──Result─ │            │ ◄──result─ │  (biz)  │ ◄─rows─ │ (JDBC) │
└─────────┘           └────────────┘           └─────────┘         └────────┘
                                                                         │
                                                                    ┌────────┐
                                                                    │ MySQL  │
                                                                    └────────┘
```

### Layer Rules
| Layer | Allowed to call | Never calls |
|-------|----------------|-------------|
| View | Controller only | DAO, Service |
| Controller | Service only | DAO, DB |
| Service | DAO only | UI, SQL |
| DAO | JDBC directly | Service, UI |

---

## 🎨 UI Features

- **Nimbus L&F** with custom colour overrides
- Dark Navy sidebar with hover + active states
- CardLayout content area (no window switching)
- **Live search** — filters table as you type
- **Sortable columns** — click any table header
- Alternating row colours
- **Double-click** a row to open edit dialog
- **DEL key** to delete selected row
- Confirmation dialog before deletion
- Status bar with success/error/info indicators
- Rounded buttons with hover animation
- Shadow cards on dashboard

---

## 🔐 Security

- All SQL via `PreparedStatement` (no injection possible)
- `try-with-resources` on every `Statement` and `ResultSet`
- Credentials externalized to `db.properties` (not in source)
- MySQL duplicate-key error caught and surfaced as user message

---

## 📊 UML — Class Diagram (simplified)

```
GenericDAO<T>
    └── ClientDAO
            └── ClientDAOImpl ─────────── DatabaseConnection
                                               │
ClientService                          (Singleton JDBC)
    └── ClientServiceImpl ── validates ─► ValidationUtil
            │                            AppException
            └── ClientDAOImpl

ClientController ── Result<T> wrapper
    └── ClientServiceImpl

DashboardFrame
    ├── ClientManagementPanel ── ClientTableModel (AbstractTableModel)
    │       └── ClientFormDialog
    └── AppTheme ── RoundedButton, StatusBar
```

---

## 💡 Extending the Application

To add a new entity (e.g. **Product**):

1. Create `model/Product.java` (POJO + Builder)
2. Create `dao/ProductDAO.java` extends `GenericDAO<Product>`
3. Create `dao/impl/ProductDAOImpl.java` (JDBC)
4. Create `service/ProductService.java` + `impl/`
5. Create `controller/ProductController.java`
6. Create `ui/views/ProductManagementPanel.java` + form dialog
7. Add a sidebar item + card in `DashboardFrame`

**No existing class needs to change.** ✅ Open/Closed Principle achieved.

---

## 🛠️ Suggestions for Improvement

- Add pagination for large datasets
- Export clients to CSV/Excel
- Role-based access (admin / viewer)
- Soft delete (archived flag instead of hard delete)
- Connection pooling with HikariCP
- JUnit 5 + Mockito unit tests for service layer
- Internationalisation (i18n) with `ResourceBundle`

:::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
# 1. Run the SQL schema
mysql -u root -p < schema.sql
# 2. Edit credentials
# Open: src/main/resources/db.properties
# Set db.username and db.password
# 3. Build
cd "c:\Users\Qusai\Documents\ILISI_S3\JAKARTA\Gestion Client"
mvn clean package
# 4. Run
java -jar target/gestion-client-1.0.0.jar
IMPORTANT

Maven must be installed and in PATH. Download from https://maven.apache.org/download.cgi and add the 
bin
 directory to your system PATH.


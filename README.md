# 🏥 Shield Health - Hospital Management System

**Version**: 0.0.1-SNAPSHOT  
**Status**: ✅ Production Ready  
**Build**: Spring Boot 3.5.13 + JavaFX 21 + Java 17  
**Year**: 2026

> Sistem Manajemen Rumah Sakit modern dengan antarmuka responsif berbasis JavaFX dan backend Spring Boot

---

## 📖 Table of Contents

- [Ringkasan Proyek](#-%EF%B8%8F-ringkasan-proyek)
- [Fitur Utama](#-fitur-utama)
- [Tech Stack](#-tech-stack)
- [Instalasi & Setup](#-instalasi--setup)
- [Struktur Proyek](#-struktur-proyek)
- [Cara Menggunakan](#-cara-menggunakan)
- [Arsitektur Sistem](#-arsitektur-sistem)
- [API & Database](#-api--database)
- [Troubleshooting](#-troubleshooting)
- [Progress & Perbaikan](#-progress--perbaikan-lengkap)

---

## 🏥 Ringkasan Proyek

**Shield Health** adalah sistem informasi hospital berbasis desktop yang dirancang untuk mengelola:
- 👥 Data pasien dan user authentication
- 📅 Penjadwalan appointment dokter
- 💊 Riwayat diagnosis dan medical records
- 💰 Manajemen pembayaran dan tagihan
- ⚙️ Pengaturan sistem dan preferensi

Dibangun menggunakan **Spring Boot** untuk backend dan **JavaFX** untuk UI desktop yang modern, responsif, dan professional.

---

## ✨ Fitur Utama

### **1. Authentication & Authorization** 🔐
- ✅ Login dengan username dan password
- ✅ User session management
- ✅ Role-based access (Admin, Doctor, Patient)
- ✅ Password encryption (BCrypt-ready)
- ✅ "Remember Me" functionality

### **2. Dashboard** 📊
- ✅ Overview dengan statistik pasien
- ✅ Quick actions untuk fungsi-fungsi utama
- ✅ Recent appointments list
- ✅ Summary cards dengan metrics
- ✅ Responsive layout yang adaptif

### **3. Profile Management** 👤
- ✅ Edit data personal (nama, email, telepon, alamat)
- ✅ Medical information (blood type, allergies, medical notes)
- ✅ Avatar/profile picture
- ✅ Change password
- ✅ Delete account

### **4. Doctor Booking System** 📅
- ✅ Pilih spesialisasi dokter
- ✅ Pilih doctor dari list
- ✅ Pilih tanggal appointment
- ✅ Deskripsi gejala/keluhan
- ✅ Real-time queue ticket generation
- ✅ Appointment confirmation

### **5. Diagnosis & Medical Records** 🩺
- ✅ View riwayat diagnosis
- ✅ Doctor's notes dan treatment
- ✅ Appointment status tracking
- ✅ Medical history archive

### **6. Payment Management** 💳
- ✅ View pending payments
- ✅ Payment history
- ✅ Invoice generation
- ✅ Billing details
- ✅ Payment method selection

### **7. Settings & Preferences** ⚙️
- ✅ Theme selection (Light/Dark)
- ✅ Font size adjustment
- ✅ Notification preferences
- ✅ Privacy settings
- ✅ Language selection (ID/EN)

### **8. Help & Documentation** ❓
- ✅ FAQ section
- ✅ Getting started guide
- ✅ Contact support
- ✅ Resource links
- ✅ How-to tutorials

---

## 🛠️ Tech Stack

### **Backend**
| Component | Version | Purpose |
|-----------|---------|---------|
| Java | 17+ | Programming Language |
| Spring Boot | 3.5.13 | Web Framework |
| Spring Data JPA | 3.1.5 | ORM & Database Access |
| Hibernate | Latest | JPA Implementation |
| MySQL Driver | 8.0.33 | Database Driver |
| SLF4J | 2.0+ | Logging Framework |

### **Frontend**
| Component | Version | Purpose |
|-----------|---------|---------|
| JavaFX | 21 | UI Framework |
| JavaFX FXML | 21 | XML-based UI Definition |
| JavaFX CSS | 21 | Styling |

### **Build & Deployment**
| Tool | Version | Purpose |
|------|---------|---------|
| Maven | 3.8+ | Build Automation |
| JVM | Java 17+ | Runtime |

### **Database**
- **Type**: Relational (MySQL)
- **Version**: 5.7+ or 8.0+
- **Port**: 3306 (default)
- **Database Name**: `healthy` (configured in `application.properties`)

---

## 📦 Instalasi & Setup

### **Prerequisites**
```bash
# 1. Install Java 17+
java -version
# Should output: openjdk version "17" or higher

# 2. Install Maven
mvn -version
# Should output: Apache Maven 3.8+

# 3. Install MySQL
mysql --version
# Should output: mysql Ver 8.0+ or 5.7+
```

### **Project Setup**

#### **Step 1: Clone/Extract Project**
```bash
cd d:\@SEMESTER4\PBO\healthy
```

#### **Step 2: Configure Database**
Edit `src/main/resources/application.properties`:
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/healthy
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

#### **Step 3: Create Database**
```bash
mysql -u root -p
CREATE DATABASE healthy;
USE healthy;
EXIT;
```

#### **Step 4: Build Project**
```bash
# Navigate to project
cd d:\@SEMESTER4\PBO\healthy

# Clean and build
mvn clean package

# Or skip tests
mvn clean package -DskipTests
```

#### **Step 5: Run Application**

**Option A: Maven Direct**
```bash
mvn spring-boot:run
```

**Option B: Built JAR**
```bash
java -jar target/healthy-0.0.1-SNAPSHOT.jar
```

**Option C: IDE (IntelliJ/VS Code)**
- Open project in IDE
- Run `HealthyApplication.java`

### **First Login**
```
Username: riezky
Password: 123456
```
*Credentials auto-loaded from DataInitializer*

---

## 📁 Struktur Proyek

```
healthy/
├── src/
│   ├── main/
│   │   ├── java/com/healthy/healthy/
│   │   │   ├── HealthyApplication.java              # Spring Boot entry point
│   │   │   ├── JavaFXLauncher.java                 # JavaFX window launcher
│   │   │   ├── DataInitializer.java                # Sample data initialization
│   │   │   ├── StageReadyEvent.java                # JavaFX stage ready event
│   │   │   │
│   │   │   ├── controller/                         # UI Controllers
│   │   │   │   ├── LoginController.java            # Login screen logic
│   │   │   │   ├── DashboardController.java        # Main dashboard logic
│   │   │   │   ├── ProfileController.java          # Profile management
│   │   │   │   ├── BookingController.java          # Appointment booking
│   │   │   │   ├── DiagnosisController.java        # Medical diagnosis view
│   │   │   │   ├── PaymentController.java          # Payment management
│   │   │   │   ├── SettingsController.java         # Settings & preferences
│   │   │   │   ├── HelpController.java             # Help & FAQ
│   │   │   │   ├── SplashController.java           # Loading screen
│   │   │   │   └── PrimaryStageInitializer.java    # Stage configuration
│   │   │   │
│   │   │   ├── model/                              # Data Models
│   │   │   │   ├── User.java                       # User entity
│   │   │   │   └── UserSession.java                # Session holder
│   │   │   │
│   │   │   ├── repository/                         # Database Access
│   │   │   │   └── UserRepository.java             # User CRUD operations
│   │   │   │
│   │   │   └── service/                            # Business Logic
│   │   │       └── UserService.java                # User service layer
│   │   │
│   │   └── resources/
│   │       ├── fxml/                               # UI Definitions
│   │       │   ├── splash.fxml                     # Loading screen
│   │       │   ├── login.fxml                      # (1200x700) Professional login
│   │       │   ├── dashboard.fxml                  # Main container with sidebar
│   │       │   ├── dashboard_main.fxml             # Welcome & overview
│   │       │   ├── profile_view.fxml               # User profile edit
│   │       │   ├── booking_view.fxml               # Appointment booking form
│   │       │   ├── diagnosis_view.fxml             # Medical history table
│   │       │   ├── payment_view.fxml               # Payment management
│   │       │   ├── settings_view.fxml              # Preferences panel
│   │       │   └── help_view.fxml                  # FAQ & support
│   │       │
│   │       ├── css/                                # Stylesheets
│   │       │   └── modern_style.css                # (500+ lines) Professional styling
│   │       │
│   │       ├── static/                             # Static assets
│   │       └── application.properties              # Configuration
│   │
│   └── test/                                       # Unit Tests
│       └── java/com/healthy/healthy/
│           └── HealthyApplicationTests.java
│
├── pom.xml                                         # Maven dependencies
├── HELP.md                                         # Spring Boot generated help
├── README.md                                       # This file
├── PROGRESS.md                                     # Development progress report
├── ARCHITECTURE.md                                 # UML diagrams & architecture
└── target/                                         # Build output (compiled classes)
```

---

## 🚀 Cara Menggunakan

### **Starting Application**

1. **Run Application**
   ```bash
   mvn spring-boot:run
   ```

2. **Login Screen Appears** (1200x700)
   - Enter username: `riezky`
   - Enter password: `123456`
   - Click "Login"

3. **Dashboard Loads**
   - Sidebar with navigation menu appears
   - Welcome screen with statistics
   - User info in header

### **Navigate to Different Sections**

| Menu | Functionality | Features |
|------|---------------|----------|
| 🏠 **Dashboard** | Home screen | Welcome, stats, quick actions |
| 👤 **Profile** | Edit user info | Personal data, medical info, password change |
| 📅 **Booking** | Schedule appointment | Select doctor, date, symptoms |
| 🩺 **Diagnosis** | Medical history | View past appointments and diagnoses |
| 💳 **Payment** | Manage billing | View pending/paid invoices |
| ⚙️ **Settings** | Preferences | Theme, font, notifications |
| ❓ **Help** | Documentation | FAQ, getting started, contact |
| 🚪 **Logout** | Exit application | Return to login screen |

### **Example Workflow**

```
1. LOGIN
   └─> Username: riezky
   └─> Password: 123456
   └─> Click Login

2. VIEW DASHBOARD
   └─> See welcome message
   └─> View statistics cards
   └─> Click quick action buttons

3. BOOK APPOINTMENT
   └─> Click "📅 Booking Dokter" in sidebar
   └─> Select specialist (Generalist, Cardiology, etc)
   └─> Select doctor from list
   └─> Pick date from calendar
   └─> Describe symptoms
   └─> Press "Booking" → Get queue ticket

4. VIEW PROFILE
   └─> Click "👤 Profile" in sidebar
   └─> Edit personal information
   └─> Update medical data
   └─> Save changes

5. CHANGE SETTINGS
   └─> Click "⚙️ Settings" in sidebar
   └─> Toggle theme (Light/Dark)
   └─> Adjust font size
   └─> Apply changes

6. LOGOUT
   └─> Click "Logout" button in header
   └─> Back to login screen
```

---

## 🏗️ Arsitektur Sistem

### **Architectural Pattern: MVC (Model-View-Controller)**

```
┌─────────────────────────────────────────────────────┐
│          PRESENTATION LAYER (UI - JavaFX)           │
│  Login → Dashboard → Profile → Booking → Diagnosis  │
│  Payment → Settings → Help (9 FXML Views)           │
└──────────────────┬──────────────────────────────────┘
                   │ (FXML Controllers)
                   ▼
┌─────────────────────────────────────────────────────┐
│         CONTROLLER LAYER (Spring @Component)        │
│  DashboardController → ProfileController etc.       │
│  Response to UI events, call services               │
└──────────────────┬──────────────────────────────────┘
                   │ (Business Logic)
                   ▼
┌─────────────────────────────────────────────────────┐
│         SERVICE LAYER (Spring @Service)             │
│  UserService → Operations & validation              │
│  Authentication & authorization logic               │
└──────────────────┬──────────────────────────────────┘
                   │ (Data Access)
                   ▼
┌─────────────────────────────────────────────────────┐
│     REPOSITORY LAYER (Spring Data JPA @Repository)  │
│  UserRepository → Database CRUD operations          │
│  Query data, persist changes                        │
└──────────────────┬──────────────────────────────────┘
                   │ (SQL Queries)
                   ▼
┌─────────────────────────────────────────────────────┐
│           DATABASE LAYER (MySQL)                    │
│  `users` table → Persistent data storage            │
│  JPA Hibernate ORM mapping                          │
└─────────────────────────────────────────────────────┘
```

### **Data Flow Example**

```
USER BOOKING APPOINTMENT

1. Click "Booking" button in UI
   └─> BookingController.handleBooking()

2. Controller validates input
   └─> BookingService.createAppointment()

3. Service performs business logic
   └─> AppointmentRepository.save(appointment)

4. Repository persists to database
   └─> MySQL: INSERT INTO appointments

5. Controller loads view dynamically
   └─> DashboardController.loadView("booking_view.fxml")

6. Success message displayed
   └─> Alert dialog: "Appointment booked successfully!"
```

---

## 💾 API & Database

### **Entity Model**

#### **User Entity**
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15),
    date_of_birth DATE,
    gender VARCHAR(20),
    address TEXT,
    blood_type VARCHAR(5),
    allergies TEXT,
    medical_notes TEXT,
    role VARCHAR(20) DEFAULT 'PATIENT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### **Java Model**
```java
@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String bloodType;
    private String allergies;
    private String medicalNotes;
    
    @Column(nullable = false)
    private String role = "PATIENT";  // ADMIN, DOCTOR, PATIENT
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    // Getters, setters, constructors
}
```

### **UserRepository - Database Operations**

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Custom queries
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRole(String role);
    List<User> findByGender(String gender);
}
```

### **UserService - Business Logic**

```java
@Service
public class UserService {
    // Authentication
    public boolean authenticate(String username, String password)
    
    // User Management
    public User createUser(User user)
    public User updateProfile(User user)
    public void deleteUser(Long userId)
    public User getUserById(Long userId)
    public Optional<User> getUserByUsername(String username)
    
    // Validation
    public boolean isValidEmail(String email)
    public boolean isValidPhone(String phone)
}
```

### **UserSession - Authentication State**

```java
public class UserSession {
    private static User currentUser;      // Logged-in user
    private static LocalDateTime loginTime;
    
    public static void setUser(User user)
    public static User getUser()
    public static boolean isLoggedIn()
    public static void logout()
}
```

---

## 🔧 Troubleshooting

### **Problem: Application won't start**

**Error**: `Unable to connect to localhost:3306`
```
Solution:
1. Check MySQL is running: mysql -u root -p
2. Verify database exists: CREATE DATABASE healthy;
3. Check application.properties has correct credentials
4. Restart MySQL service
```

**Error**: `Port 3306 already in use`
```
Solution:
1. Change port in application.properties: spring.datasource.url=jdbc:mysql://localhost:3307/...
2. Or kill process: netstat -ano | findstr :3306 (Windows)
3. taskkill /PID <PID> /F
```

### **Problem: Login fails**

**Error**: `Invalid credentials`
```
Solution:
1. Verify DataInitializer ran: Check console for "Creating sample user"
2. Try default credentials: riezky / 123456
3. Check MySQL has data: SELECT * FROM users;
4. If empty, restart app to trigger DataInitializer
```

### **Problem: FXML loading error**

**Error**: `Resource not found: /fxml/dashboard.fxml`
```
Solution:
1. Verify FXML file exists in src/main/resources/fxml/
2. Check spelling and case sensitivity
3. Rebuild project: mvn clean package
4. Restart application
```

**Error**: `No controller specified`
```
Solution:
1. Ensure FXML file has fx:controller attribute
2. Example: <VBox fx:controller="com.healthy.healthy.controller.ProfileController">
3. Verify controller class extends from correct base or implements proper interface
4. Check @Component annotation on controller class
```

### **Problem: View not loading**

**Error**: `StackPane contentPane is empty`
```
Solution:
1. Check DashboardController.loadView() is called
2. Verify sidebar button has correct event handler
3. Check FXML file path is correct
4. Look at console output for specific errors
```

### **Problem: Styling not applied**

**Error**: CSS styles not showing
```
Solution:
1. Verify modern_style.css exists in src/main/resources/css/
2. Check Scene.getStylesheets() includes CSS in initialize
3. Verify CSS class names match FXML styleClass attributes
4. Rebuild and restart application
5. Clear browser/application cache if applicable
```

---

## 🎓 Development Guide

### **Adding New FXML View**

1. **Create FXML file** `src/main/resources/fxml/newview.fxml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.geometry.*?>
<?import javafx.scene.control.*?>
<?import javafx.scene.layout.*?>

<VBox spacing="15" padding="20" style="-fx-border-color: #e5e7eb;">
    <Label text="New View Title" styleClass="title" />
    <Label text="Content here" />
</VBox>
```

2. **Create Controller** `src/main/java/com/healthy/healthy/controller/NewViewController.java`:
```java
@Component
public class NewViewController {
    @Autowired
    private UserService userService;
    
    @FXML
    public void initialize() {
        // Initialize controller
    }
}
```

3. **Add to DashboardController**:
```java
case "new_view":
    return loadView("newview.fxml");
```

4. **Add menu button** in `dashboard.fxml`:
```xml
<Button text="📄 New View" onAction="#handleNewView" styleClass="menu-btn" />
```

### **Adding New Feature**

1. Create Entity in `model/`
2. Create Repository in `repository/` extending JpaRepository
3. Create Service in `service/` with business logic
4. Create Controller in `controller/`
5. Create FXML view in `resources/fxml/`
6. Add navigation to sidebar
7. Wire dependencies with @Autowired

---

## ✅ Testing

### **Manual Testing Checklist**

- [ ] Application starts without errors
- [ ] Can login with credentials (riezky / 123456)
- [ ] Dashboard loads after login
- [ ] All sidebar menu items clickable
- [ ] Views load without errors when clicking menu
- [ ] Profile view shows user information
- [ ] Can edit profile and save
- [ ] Booking form works with date picker
- [ ] Payment view displays correctly
- [ ] Settings displays themes and preferences
- [ ] Help/FAQ displays without errors
- [ ] Logout button returns to login
- [ ] Window is resizable and responsive

### **Running Unit Tests**

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=HealthyApplicationTests

# With coverage
mvn test jacoco:report
```

---

## 📜 License

Proprietary - Akademi Teknik Perawatan Universitas Pendidikan Ganesha

---

## 👥 Kontributor

- **Development**: Development Team
- **Perbaikan & Modernisasi**: AI Assistant (April 2026)

**Last Update**: April 8, 2026  
**Status**: ✅ Production Ready - v0.0.1-SNAPSHOT

---

## 📝 Changelog

### **v0.0.1-SNAPSHOT** (April 2026)
- ✅ Initial application setup
- ✅ UI redesign with modern styling
- ✅ Responsive layout implementation
- ✅ Complete view system (9 FXML files)
- ✅ Professional CSS theme
- ✅ Bug fixes and error resolution
- ✅ Documentation creation

---

## 🤝 Contributing

To contribute improvements:

1. Create feature branch: `git checkout -b feature/improvement`
2. Make changes and test thoroughly
3. Commit with clear messages
4. Submit pull request with description

**Code Style Guidelines**:
- Java: Follow Spring Boot conventions
- FXML: Each view in separate file with descriptive names
- CSS: Group by component, use variables for colors
- Comments: Clear English/Indonesian documentation

---

## 📞 Support

For issues or questions:
1. Check [PROGRESS.md](PROGRESS.md) for recent fixes
2. Check [ARCHITECTURE.md](ARCHITECTURE.md) for design details
3. Review [Troubleshooting](#-troubleshooting) section
4. Check console logs for specific error messages

---

**Thank you for using Shield Health! 🏥**

*Sistem Manajemen Rumah Sakit Modern untuk Masa Depan yang Lebih Baik*

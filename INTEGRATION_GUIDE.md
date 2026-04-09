# 🔗 INTEGRATION GUIDE - Shield Health UI Modernization

## 📋 Daftar Isi
1. [Entry Point Setup](#entry-point-setup)
2. [View Loading Configuration](#view-loading-configuration)
3. [Testing Checklist](#testing-checklist)
4. [Troubleshooting](#troubleshooting)
5. [Best Practices](#best-practices)

---

## 🚀 Entry Point Setup

### Langkah 1: Update JavaFXLauncher.java

Lokasi: `src/main/java/com/healthy/healthy/JavaFXLauncher.java`

**Sebelum (Old Layout):**
```java
public void onApplicationEvent(StageReadyEvent event) {
    try {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/fxml/login.fxml")
        );
        // ... load ke stage
    }
}
```

**Sesudah (New Layout):**
```java
public void onApplicationEvent(StageReadyEvent event) {
    try {
        // Load main_layout.fxml setelah login berhasil
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/fxml/main_layout.fxml")
        );
        
        // Set ControllerFactory untuk Spring integration
        ApplicationContext context = HealthyApplication.getContext();
        if (context != null) {
            loader.setControllerFactory(context::getBean);
        }
        
        Parent root = loader.load();
        Scene scene = new Scene(root, 1400, 800);
        
        // Load modern stylesheet
        String css = getClass().getResource("/css/modern_style.css").toExternalForm();
        scene.getStylesheets().add(css);
        
        Stage stage = event.getStage();
        stage.setScene(scene);
        stage.setTitle("Shield Health - Patient Management System");
        stage.setWidth(1400);
        stage.setHeight(800);
        stage.setMinWidth(1000);
        stage.setMinHeight(600);
        stage.show();
        
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}
```

### Langkah 2: Update LoginController.java

Saat login berhasil, redirect ke main_layout.fxml:

```java
@FXML
private void handleLogin() {
    try {
        // ... validasi username/password
        
        // Jika login sukses:
        if (loginSuccessful) {
            // Set user ke UserSession
            UserSession.setUser(user);
            
            // Load main dashboard layout
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/main_layout.fxml")
            );
            
            ApplicationContext context = HealthyApplication.getContext();
            if (context != null) {
                loader.setControllerFactory(context::getBean);
            }
            
            Parent mainLayout = loader.load();
            Scene scene = new Scene(mainLayout, 1400, 800);
            
            String css = getClass().getResource("/css/modern_style.css").toExternalForm();
            scene.getStylesheets().add(css);
            
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
        }
    } catch (IOException e) {
        showError("Error", "Gagal memuat dashboard: " + e.getMessage());
    }
}
```

### Langkah 3: Memastikan HealthyApplication Context

File: `src/main/java/com/healthy/healthy/HealthyApplication.java`

```java
@SpringBootApplication
public class HealthyApplication {
    private static ApplicationContext context;
    
    public static void main(String[] args) {
        context = SpringApplication.run(HealthyApplication.class, args);
        Application.launch(JavaFXLauncher.class);
    }
    
    public static ApplicationContext getContext() {
        return context;
    }
}
```

---

## 📂 View Loading Configuration

### File Structure Requirement

```
src/main/resources/
├── css/
│   ├── modern_style.css          ✓ Created
│   └── style.css                 ✓ Existing
├── fxml/
│   ├── main_layout.fxml          ✓ Created
│   ├── dashboard_main.fxml       ✓ Created
│   ├── profile_view.fxml         ✓ Updated
│   ├── settings_view.fxml        ✓ Created
│   ├── help_view.fxml            ✓ Created
│   ├── booking_view.fxml         ✓ Existing
│   ├── diagnosis_view.fxml       ✓ Existing
│   ├── payment_view.fxml         ✓ Existing
│   └── login.fxml                ✓ Existing
└── application.properties
```

### Dynamic View Loading Pattern

**Pattern yang digunakan oleh DashboardController:**

```java
public void loadView(String fxmlFile) {
    try {
        contentPane.getChildren().clear();
        
        FXMLLoader loader = new FXMLLoader(
            new ClassPathResource("fxml/" + fxmlFile).getURL()
        );
        
        ApplicationContext context = HealthyApplication.getContext();
        if (context != null) {
            loader.setControllerFactory(context::getBean);
        } else {
            showError("Error", "Spring Context not initialized!");
            return;
        }
        
        Parent view = loader.load();
        contentPane.getChildren().add(view);
        
        System.out.println("✓ View loaded: " + fxmlFile);
        
    } catch (Exception e) {
        showError("Error", "Failed to load view: " + e.getMessage());
    }
}
```

---

## ✅ Testing Checklist

### Phase 1: Component Testing

- [ ] **Sidebar Navigation**
  - [ ] Click "Dashboard" → dashboard_main.fxml loads
  - [ ] Click "Profil Saya" → profile_view.fxml loads
  - [ ] Click "Booking Dokter" → booking_view.fxml loads
  - [ ] Click "Diagnosa" → diagnosis_view.fxml loads
  - [ ] Click "Pembayaran" → payment_view.fxml loads
  - [ ] Click "Pengaturan" → settings_view.fxml loads
  - [ ] Click "Bantuan" → help_view.fxml loads
  - [ ] Active menu indicator highlights correctly

- [ ] **Header Components**
  - [ ] User name displays correctly (from UserSession)
  - [ ] User role shows "Pasien"
  - [ ] Avatar circle displays with correct color
  - [ ] Logout button clickable and shows confirmation

- [ ] **Dashboard View**
  - [ ] Welcome message displays
  - [ ] 3 summary cards render
  - [ ] Quick action buttons visible
  - [ ] Styling matches design spec

### Phase 2: Styling Testing

- [ ] **Button Styling**
  - [ ] Primary buttons (green) display correctly
  - [ ] Secondary buttons (blue) display correctly
  - [ ] Hover effects work on all buttons
  - [ ] Pressed states visible

- [ ] **Form Inputs**
  - [ ] TextField focus shows green border
  - [ ] ComboBox dropdown displays correctly
  - [ ] DatePicker works
  - [ ] TextArea multi-line input works

- [ ] **Cards & Panels**
  - [ ] Shadow effects visible
  - [ ] Border radius correct
  - [ ] Spacing inside cards appropriate
  - [ ] Hover effects on cards

### Phase 3: Responsive Testing

- [ ] **Window Resizing**
  - [ ] Content adjusts when window resized
  - [ ] No overflow/clipping at 1000x600 minimum
  - [ ] Tables scroll horizontally if needed
  - [ ] Forms stack properly on small screens

- [ ] **Scrolling**
  - [ ] ScrollPane works on all content views
  - [ ] Scrollbar styling applied
  - [ ] Content doesn't cut off

### Phase 4: Data Integration

- [ ] **Profile Data**
  - [ ] User name loads from UserSession
  - [ ] Profile fields populate with user data
  - [ ] Editable fields work correctly

- [ ] **Dashboard Statistics**
  - [ ] Booking count shows real numbers
  - [ ] Appointment total calculated correctly
  - [ ] Payment total accurate

- [ ] **Tables**
  - [ ] Diagnosis table shows completed appointments
  - [ ] Payment table shows unpaid amounts
  - [ ] Sorting/filtering works

### Phase 5: Error Handling

- [ ] **Missing Files**
  - [ ] Clear error if FXML file not found
  - [ ] Error dialog shows helpful message

- [ ] **Spring Context**
  - [ ] Controllers properly injected
  - [ ] Services accessible from controllers

- [ ] **User Session**
  - [ ] UserSession.getUser() returns correct user
  - [ ] Logout clears session properly

---

## 🔧 Troubleshooting

### Problem 1: "File FXML tidak ditemukan: dashboard_main.fxml"

**Penyebab:** File tidak ada di resources/fxml/

**Solusi:**
```bash
# Verify file exists
ls src/main/resources/fxml/dashboard_main.fxml

# Check classpath in Maven
mvn compile

# Rebuild project
mvn clean install
```

### Problem 2: "@Autowired fields not injected in ProfileController"

**Penyebab:** ControllerFactory tidak set di FXMLLoader

**Solusi:** Pastikan di DashboardController.loadView():
```java
ApplicationContext context = HealthyApplication.getContext();
if (context != null) {
    loader.setControllerFactory(context::getBean);  // PENTING!
}
```

### Problem 3: "UserSession.getUser() returns null"

**Penyebab:** User belum login atau logout

**Solusi:** Pastikan LoginController set user:
```java
UserSession.setUser(user);  // Lakukan ini sebelum load main_layout
```

### Problem 4: Stylesheet tidak diterapkan (buttons tidak berwarna)

**Penyebab:** CSS path salah atau tidak di-load

**Solusi:**
```java
// Di JavaFXLauncher atau scene setup
String css = getClass().getResource("/css/modern_style.css").toExternalForm();
scene.getStylesheets().add(css);

// Atau langsung di FXML:
<!-- top of FXML file -->
stylesheets="@../css/modern_style.css"
```

### Problem 5: Sidebar buttons tidak highlight saat diklik

**Penyebab:** setActiveMenu() tidak dipanggil atau menu-active class tidak ada

**Solusi:**
```java
// Pastikan dalam setiap show*() method:
setActiveMenu(activeButton);  // Call method ini

// Dan CSS class ada:
/* di modern_style.css */
.menu-active {
    -fx-background-color: #ECFDF5;
    -fx-text-fill: #10B981;
    -fx-font-weight: bold;
}
```

---

## 💡 Best Practices

### 1. **Adding New Views**

```
Langkah:
1. Buat file FXML di src/main/resources/fxml/new_view.fxml
2. Buat Controller di src/main/java/.../controller/NewViewController.java
3. Tambah @FXML method di DashboardController
4. Add menu button ke main_layout.fxml sidebar
5. Update sidebar styling sesuai modern_style.css
```

### 2. **Styling New Components**

```
Selalu gunakan styleClass yang sudah ada:
<Button styleClass="btn-primary" />
<TextField styleClass="text-input" />
<VBox styleClass="card" />
<Label styleClass="label-title" />

Jangan hardcode dalam style attribute kecuali override kecil
```

### 3. **Controller Best Practices**

```java
@Component
public class NewViewController {
    
    @Autowired
    private SomeService someService;  // Auto-inject via Spring
    
    @FXML
    private Label someLabel;
    
    @FXML
    public void initialize() {
        // Load default data
        // Setup event handlers
    }
    
    @FXML
    private void handleSomeAction() {
        try {
            // Perform action
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
```

### 4. **Loading User Data**

```java
@FXML
public void initialize() {
    User currentUser = UserSession.getUser();
    if (currentUser != null) {
        lblUserName.setText(currentUser.getNama());
        tfEmail.setText(currentUser.getEmail());
        // Populate other fields...
    }
}
```

### 5. **CSS Class Hierarchy**

```
Component Type → Specific Styling
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Button → btn-primary / btn-secondary / btn-tertiary / btn-logout / menu-btn
Label → label-title / label-subtitle / form-label
TextField → text-input
VBox/HBox → card / sidebar / form-group
Text → state-success / state-error / state-warning
```

---

## 📝 Testing Template

Salin template ini untuk testing setiap view baru:

```markdown
## View: [View Name]
- [ ] View loads without errors
- [ ] All components visible
- [ ] Styling applied correctly
- [ ] Form inputs work (if applicable)
- [ ] Buttons clickable with correct styling
- [ ] Data loads from database (if applicable)
- [ ] Menu highlight works
- [ ] Window resize handled
- [ ] Error messages display properly
- [ ] Accessibility: Labels on inputs present
```

---

**Last Updated:** 8 April 2025  
**Status:** ✅ Ready for Integration

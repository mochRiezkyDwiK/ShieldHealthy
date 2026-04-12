# 📊 Admin Dashboard - Database Synchronization Guide

## 🎯 Overview

Admin Dashboard telah diintegrasikan dengan **MySQL Database** menggunakan  **Constructor Injection** untuk `UserRepository` dan `AppointmentRepository`. Semua statistik dimuat secara **real-time** dari database.

---

## 🏗️ Arsitektur Komponen

### 1. **AdminDashboardController.java**

#### Constructor Injection
```java
@Component
public class AdminDashboardController {
    
    // ✅ Constructor Injection
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    public AdminDashboardController(UserRepository userRepository, 
                                   AppointmentRepository appointmentRepository) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
    }
}
```

#### Method-method Utama

| Method | Fungsi | Database Query |
|--------|--------|----------------|
| `initialize()` | Inisialisasi UI & load data | Calls: `loadStatistics()`, `startClock()`, `showDashboard()` |
| `loadStatistics()` | Ambil data statistik dari DB | ✅ Real-time queries |
| `startClock()` | Update lblTime setiap 1 detik | Timeline.setCycleCount(INDEFINITE) |
| `loadView(String fxmlPath)` | Dynamic content loading | Load FXML dengan Spring Context |
| `loadAdminData()` | Load data admin dari session | UserSession.getUser() |

---

## 📊 Statistik yang Ditampilkan

### Query 1: Total Users
```java
long totalUsers = userRepository.count();
lblTotalUser.setText(String.valueOf(totalUsers));
```
**Label fx:id:** `lblTotalUser`
**Sumber:** `userRepository.count()`

---

### Query 2: Total Appointments
```java
long totalAppointments = appointmentRepository.count();
lblTotalAppointment.setText(String.valueOf(totalAppointments));
```
**Label fx:id:** `lblTotalAppointment`
**Sumber:** `appointmentRepository.count()`

---

### Query 3: Pending Appointments (Status = PENDING)
```java
long pendingAppointments = appointmentRepository.countByStatus(AppointmentStatus.PENDING);
lblPendingAppt.setText(String.valueOf(pendingAppointments));
```
**Label fx:id:** `lblPendingAppt`
**Sumber:** `appointmentRepository.countByStatus(AppointmentStatus.PENDING)`
**Kondisi:** `status = 'PENDING'`

---

### Query 4: Total Revenue (Payment Status = PAID)
```java
Double totalRevenue = appointmentRepository.getTotalRevenueFromPaidAppointments();
String formattedRevenue = "Rp " + String.format("%,.0f", totalRevenue);
lblRevenue.setText(formattedRevenue);
```
**Label fx:id:** `lblRevenue`
**Sumber:** `appointmentRepository.getTotalRevenueFromPaidAppointments()`
**Kondisi:** `paymentStatus = 'PAID'`
**Format:** `Rp {amount}` (Rupiah dengan format 1000-separator)

---

## 🕐 Clock Timeline

Method `startClock()` mengupdate `lblTime` setiap **1 detik**:

```java
private void startClock() {
    Timeline timeline = new Timeline(
        new KeyFrame(Duration.millis(1000), event -> {
            LocalDateTime now = LocalDateTime.now();
            String timeString = now.format(DateTimeFormatter.ofPattern("HH:mm:ss | dd/MM/yyyy"));
            lblTime.setText(timeString);
        })
    );
    timeline.setCycleCount(Timeline.INDEFINITE);
    timeline.play();
}
```

**Label fx:id:** `lblTime`
**Update Interval:** 1000 ms (1 detik)
**Format:** `HH:mm:ss | dd/MM/yyyy`

---

## 🎨 FXML Files

### admin_dashboard.fxml (Main Layout)
```xml
<VBox spacing="0" style="-fx-background-color: #F8FAFC;" VBox.vgrow="ALWAYS"
      xmlns:fx="http://javafx.com/fxml/1" 
      fx:controller="com.healthy.healthy.controller.AdminDashboardController">
```

**Key fx:id Attributes:**
- `lblAdminName` - Nama admin dari session
- `lblAdminRole` - Role admin dari session
- `lblWelcomeMessage` - Pesan sambutan
- `lblTime` - Waktu real-time (updated setiap detik)
- `contentArea` - VBox untuk dynamic content loading

---

### admin_home_content.fxml (Dashboard Statistik)
```xml
<!-- Statistics Cards dengan Database Binding -->
<Label fx:id="lblTotalUser" text="0" style="-fx-font-size: 32; ..." />
<Label fx:id="lblTotalAppointment" text="0" style="-fx-font-size: 32; ..." />
<Label fx:id="lblPendingAppt" text="0" style="-fx-font-size: 32; ..." />
<Label fx:id="lblRevenue" text="Rp 0" style="-fx-font-size: 24; ..." />
```

**Layout Structure:**
- Header: "Dashboard Statistik"
- 4 Statistics Cards (baris 1): Total Users, Total Appointments, Pending, Revenue
- Info Section (baris 2): Sistem Info + Dokumentasi Teknis

---

## 🔗 Repository Methods

### UserRepository
```java
long count();  // Total users di database
```

### AppointmentRepository
```java
long count();  // Total appointments di database

long countByStatus(AppointmentStatus status);  // Count dengan filter status
// Contoh: appointmentRepository.countByStatus(AppointmentStatus.PENDING)

Double getTotalRevenueFromPaidAppointments();  
// Sum biaya dari appointments dengan paymentStatus = 'PAID'

// Di implementation AppointmentRepository:
@Query("SELECT COUNT(a) FROM Appointment a WHERE a.status = :status")
long countByStatus(@Param("status") AppointmentStatus status);

@Query("SELECT COALESCE(SUM(a.biaya), 0.0) FROM Appointment a " +
       "WHERE a.paymentStatus = com.healthy.healthy.model.PaymentStatus.PAID")
Double getTotalRevenueFromPaidAppointments();
```

---

## 🎯 Navigation Methods

### loadView(String fxmlPath)
Mengganti konten di `contentArea` dengan FXML baru:

```java
private void loadView(String fxmlPath) {
    try {
        contentArea.getChildren().clear();
        ClassPathResource resource = new ClassPathResource("fxml/" + fxmlPath);
        FXMLLoader loader = new FXMLLoader(resource.getURL());
        loader.setControllerFactory(HealthyApplication.getContext()::getBean);
        Parent root = loader.load();
        VBox.setVgrow(root, Priority.ALWAYS);
        contentArea.getChildren().add(root);
    } catch (Exception e) {
        showAlert("Loading Error", e.getMessage());
    }
}
```

### Sidebar Button Handlers
```java
@FXML public void showDashboard() { loadView("admin_home_content.fxml"); }
@FXML public void showUserManagement() { loadView("admin_user_management.fxml"); }
@FXML public void showDoctorManagement() { loadView("admin_doctor_management.fxml"); }
@FXML public void showBookingManagement() { loadView("admin_booking_management.fxml"); }
@FXML public void showPaymentManagement() { loadView("admin_payment_management.fxml"); }
@FXML public void showReports() { loadView("admin_reports.fxml"); }
@FXML public void showSettings() { loadView("admin_settings.fxml"); }
@FXML public void showLogs() { loadView("admin_logs.fxml"); }
```

---

## ✅ Checklist Implementasi

- [x] Constructor Injection untuk UserRepository & AppointmentRepository
- [x] initialize() dengan Platform.runLater() untuk UI thread safety
- [x] loadStatistics() dengan 4 database queries
- [x] startClock() dengan Timeline untuk real-time update
- [x] loadView() untuk dynamic content loading
- [x] admin_dashboard.fxml dengan fx:controller & semua fx:id
- [x] admin_home_content.fxml dengan databinding labels
- [x] AppointmentRepository dengan custom queries

---

## 🐛 Troubleshooting

### Issue: "No controller specified" di FXML
**Solusi:** Pastikan FXML root element memiliki:
```xml
xmlns:fx="http://javafx.com/fxml/1" 
fx:controller="com.healthy.healthy.controller.AdminDashboardController"
```

### Issue: lblTime tidak ter-update
**Solusi:** Pastikan `lblTime` ada di FXML dengan fx:id:
```xml
<Label fx:id="lblTime" text="00:00:00" />
```

### Issue: Statistik null atau 0
**Solusi:** 
1. Pastikan database berjalan dan terhubung
2. Cek data di tabel `users` dan `appointments`
3. Pastikan enum `AppointmentStatus.PENDING` dan `PaymentStatus.PAID` sesuai dengan database

### Issue: AppointmentRepository methods not found
**Solusi:** Pastikan AppointmentRepository memiliki method:
```java
long countByStatus(AppointmentStatus status);
Double getTotalRevenueFromPaidAppointments();
```

---

## 📝 Contoh Testing

### Console Output yang Diharapkan:
```
✅ Admin Dashboard loaded untuk: Dr. Admin
📊 Loading statistics from database...
✅ Total Users: 45
✅ Total Appointments: 156
✅ Pending Appointments: 23
✅ Total Revenue: Rp 23400000.0
✅ Clock started, updating lblTime every second
```

---

## 🚀 Production Checklist

- [ ] Database backup sebelum production
- [ ] Test dengan data 10,000+ records
- [ ] Monitor performance queries (gunakan database profiler)
- [ ] Add caching jika diperlukan (@Cacheable)
- [ ] Setup logging untuk troubleshooting (sudah ada dengan SLF4J)
- [ ] Add refresh button untuk manual statistik update

---

**Created:** April 12, 2026  
**Last Updated:** April 12, 2026  
**Framework:** Spring Boot + JavaFX  
**Database:** MySQL 8.0  
**Java Version:** Java 17+

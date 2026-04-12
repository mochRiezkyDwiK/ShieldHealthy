# 👤 Patient Dashboard - Dokumentasi Lengkap

## 📋 Overview
Implementasi tampilan khusus untuk **PATIENT role** dengan fitur booking dokter, riwayat konsultasi, dan tracking pembayaran.

---

## ✨ Fitur Utama

### 1. **Sidebar Menu** (Navigasi Pasien)
Menu untuk navigasi berbagai fitur pasien:

| Menu | Fungsi | Icon |
|------|--------|------|
| **📅 Pesan Jadwal Dokter** | Form booking appointment dengan dokter | 📅 |
| **📋 Riwayat Konsultasi** | Lihat semua appointment yang sudah dilakukan | 📋 |
| **💳 Pembayaran** | Lihat daftar tagihan & status pembayaran | 💳 |
| **👤 Profil Saya** | Edit data pribadi pasien | 👤 |

```java
@FXML public void showBooking()        // Form booking appointment
@FXML public void showRiwayatKonsultasi() // History appointments
@FXML public void showPembayaran()     // Payment tracking
@FXML public void showProfil()         // Edit profile
```

---

### 2. **Statistik Cards** (3 Kartu Metrik)

#### Card 1: 📅 **Jadwal Mendatang**
- **Definisi**: Jumlah appointment dengan status `PENDING` atau `CONFIRMED` untuk pasien
- **Warna**: Biru (#0EA5E9)
- **Kegunaan**: Reminder appointment yang akan datang

#### Card 2: ✅ **Konsultasi Selesai**
- **Definisi**: Total appointment dengan status `DONE` (sudah diperiksa dokter)
- **Warna**: Hijau (#10B981)
- **Kegunaan**: Tracking riwayat penyembuhan

#### Card 3: 💰 **Tagihan Pending**
- **Definisi**: Total biaya appointment dengan paymentStatus `UNPAID`
- **Warna**: Merah/Orange (#EF4444)
- **Kegunaan**: Reminder pembayaran yang masih belum lunas

```java
// Computation Logic (dalam loadStatistics())
long jadwalMendatang = patientAppointments.stream()
    .filter(apt -> apt.getStatus() == AppointmentStatus.PENDING || 
                   apt.getStatus() == AppointmentStatus.CONFIRMED)
    .count();

long konsultasiSelesai = patientAppointments.stream()
    .filter(apt -> apt.getStatus() == AppointmentStatus.DONE)
    .count();

long tagihanPending = patientAppointments.stream()
    .filter(apt -> apt.getPaymentStatus() == PaymentStatus.UNPAID)
    .map(Appointment::getBiaya)
    .reduce(0L, Long::sum);
```

---

### 3. **Form Booking Dokter** (Main Content)

#### Input Fields:
| Field | Tipe | Validasi | Deskripsi |
|-------|------|----------|-----------|
| **Nama Dokter** | ComboBox | Required | Daftar dokter tersedia |
| **Tanggal Janji** | DatePicker | Required | Pilih tanggal appointment |
| **Jam Janji** | ComboBox | Required | Klinis dari 08:00-17:00 |
| **Keluhan** | TextArea | Required | Deskripsi keluhan pasien |
| **Catatan Tambahan** | TextArea | Optional | Info tambahan untuk dokter |

#### Buttons:
- **📅 Booking** - Submit appointment request (status: PENDING)
- **❌ Reset** - Clear all fields
- **📋 Lihat Riwayat** - Switch to history view

---

### 4. **Riwayat Konsultasi Table** (Appointment History)

#### TableView Columns:
| Kolom | Tipe Data | Sumber | Keterangan |
|-------|-----------|--------|-----------|
| **ID** | Long | Appointment.id | Primary key |
| **Dokter** | String | Appointment.namaDokter | Nama dokter yang menangani |
| **Tanggal** | LocalDateTime | Appointment.tanggalJanji | Format: dd-MMM-yyyy HH:mm |
| **Keluhan** | String | Appointment.keluhan | Keluhan awal / diagnosa |
| **Status** | Enum | Appointment.status | PENDING / CONFIRMED / DONE |
| **Diagnosa** | String | Appointment.keluhan (jika DONE) | Hasil diagnosa dokter |

#### Filter Logic:
```java
// Hanya tampilkan appointment untuk pasien yang login
List<Appointment> patientAppointments = allAppointments.stream()
    .filter(apt -> apt.getPasien().getId().equals(currentPatient.getId()))
    .sorted((a, b) -> b.getTanggalJanji().compareTo(a.getTanggalJanji()))  // Newest first
    .collect(Collectors.toList());
```

---

### 5. **Pembayaran Table** (Payment Tracking)

#### TableView Columns:
| Kolom | Tipe | Sumber | Keterangan |
|-------|------|--------|-----------|
| **ID** | Long | Appointment.id | Primary key |
| **Dokter** | String | Appointment.namaDokter | Dokter yang menangani |
| **Tanggal** | Date | Appointment.tanggalJanji | Tanggal konsultasi |
| **Biaya** | Long | Appointment.biaya | Harga jasa konsultasi |
| **Status** | Enum | Appointment.paymentStatus | PAID / UNPAID |
| **Aksi** | Button | Custom TableCell | Tombol "💳 Bayar" (hanya jika UNPAID) |

#### Ringkasan Pembayaran:
```
┌──────────────────────────────────┐
│ 💰 RINGKASAN PEMBAYARAN:        │
│ Total Tagihan: Rp. 500.000      │
│ Total Lunas:   Rp. 300.000      │
│ Sisa Tagihan:  Rp. 200.000      │
└──────────────────────────────────┘
```

---

### 6. **Profile Edit** (Profil Pasien)

#### Editable Fields:
- **Nama Lengkap** - Text input
- **Email** - Email input dengan validasi
- **No. Telepon** - Phone number input
- **Alamat** - TextArea untuk alamat lengkap
- **Tanggal Lahir** - DatePicker
- **Jenis Kelamin** - RadioButton (Laki-laki / Perempuan)
- **Asuransi** - ComboBox (jika ada)

#### Buttons:
- **💾 Simpan** - Save changes to database
- **❌ Batal** - Discard changes
- **🔄 Reset** - Restore original values

---

## 🏗️ **Struktur Kode**

### **PatientDashboardController.java** (~450 lines)
```java
✅ Constructor Injection untuk AppointmentRepository & UserRepository
✅ Platform.runLater() untuk thread-safety JavaFX
✅ Filter by UserSession.getUser() (current patient)
✅ Comprehensive booking form validation
✅ Multiple table views (history, payments)
✅ Profile edit dengan database update
✅ Payment tracking & summary

Key Methods:
- initialize() → Setup dengan Platform.runLater()
- loadStatistics() → Calculate 3 cards
- showBooking() → Display booking form
- handleBookAppointment() → Submit appointment (save with PENDING status)
- showRiwayatKonsultasi() → Load appointment history table
- showPembayaran() → Load payment table dengan ringkasan
- showProfil() → Load profile form untuk edit
- handleSaveProfile() → @Transactional update profile
- loadPaymentSummary() → Calculate total tagihan & bayar
- handleBayarButtonClick() → Payment dialog (for future integration)
```

### **patient_dashboard.fxml** (~250 lines)
```xml
✅ BorderPane dengan LEFT sidebar & CENTER main content
✅ Sidebar: Menu buttons + Patient name + Profile + Logout
✅ Main content: Stat cards + Dynamic content area
✅ StackPane/BorderPane untuk switch antar views (booking, history, payment, profile)
✅ TableView dengan custom styling
✅ Form input dengan validation visual feedback
```

---

## ✨ **Fitur Unggulan**

| Fitur | Status | Deskripsi |
|-------|--------|-----------|
| **Sidebar Menu 4 items** | ✅ | Booking, Riwayat, Pembayaran, Profil |
| **3 Stat Cards** | ✅ | Jadwal Mendatang, Selesai, Tagihan |
| **Booking Form** | ✅ | ComboBox dokter, DatePicker, TextArea keluhan |
| **Validation Form** | ✅ | Required fields, date range, keluhan length |
| **Riwayat Konsultasi Table** | ✅ | 6 kolom, filter by patient ID |
| **Pembayaran Table** | ✅ | 6 kolom + Payment summary |
| **Payment Summary** | ✅ | Total tagihan, lunas, sisa tagihan |
| **Profile Edit Form** | ✅ | 7 fields dengan validasi email/phone |
| **Constructor Injection** | ✅ | AppointmentRepository + UserRepository |
| **Thread Safety** | ✅ | Platform.runLater() di semua UI ops |
| **Error Handling** | ✅ | Try-catch dengan SLF4J logging |
| **Session Management** | ✅ | Filter by current patient dari UserSession |

---

## 🎯 **Workflow Pasien**

```
1. Login sebagai PATIENT
   ↓
2. Dashboard loaded dengan:
   - Sidebar menu 4 options
   - 3 statistik cards
   - Default: Booking form
   ↓
3. Opsi 1: Booking Dokter
   - Pilih dokter dari ComboBox (dynamic list)
   - Pilih tanggal dari DatePicker
   - Pilih jam dari ComboBox (08:00-17:00)
   - Input keluhan di TextArea
   - Klik "📅 Booking"
   - Status appointment: PENDING (menunggu admin acc)
   ↓
4. Opsi 2: Lihat Riwayat Konsultasi
   - Tampil table dengan semua appointment
   - Sorted: newest first
   - Bisa lihat keluhan & diagnosa (jika DONE)
   ↓
5. Opsi 3: Tracking Pembayaran
   - Table with PAID/UNPAID appointments
   - Summary: Total tagihan, lunas, sisa
   - Tombol "💳 Bayar" (jika UNPAID)
   ↓
6. Opsi 4: Edit Profil
   - Edit nama, email, phone, alamat, dll
   - Klik "💾 Simpan"
   - Update ke database
   ↓
7. Logout atau kembali ke appointment booking
```

---

## 📊 **Data Flow - Patient Booking**

```
Patient Click "📅 Booking"
    ↓
Form shown with:
    - ComboBox: Nama Dokter (dynamic from database)
    - DatePicker: Tanggal
    - ComboBox: Jam (08:00, 08:30, ..., 17:00)
    - TextArea: Keluhan
    - TextArea: Catatan Tambahan
    ↓
Validation:
    - Dokter: Required
    - Tanggal: Required + future date only
    - Jam: Required
    - Keluhan: Required + min 10 characters
    ↓
Patient Click "📅 Booking"
    ↓
Create Appointment:
    - pasien = current user
    - namaDokter = selected from ComboBox
    - tanggalJanji = selected date + time
    - keluhan = form input
    - status = PENDING (waiting for admin approval)
    - paymentStatus = UNPAID
    ↓
appointmentRepository.save(appointment)
    ↓
Show: "✅ Booking berhasil! Menunggu persetujuan admin"
    ↓
Clear form & reload statistics
```

---

## 🎨 **Styling & Colors**

| Element | Color | Hex Code | Fungsi |
|---------|-------|----------|--------|
| Sidebar Background | Dark Blue | #1E293B | Navigation |
| Menu Cards Background | Light Blue | #E0F2FE | Booking section |
| Menu Cards Background | Light Green | #F0FDF4 | History section |
| Menu Cards Background | Light Red | #FEE2E2 | Payment section |
| Menu Cards Background | Light Gray | #F1F5F9 | Profile section |
| Jadwal Card | Cyan | #0EA5E9 | Upcoming appointments |
| Selesai Card | Green | #10B981 | Completed history |
| Tagihan Card | Red | #EF4444 | Pending payments |
| Booking Button | Blue | #3B82F6 | Primary action |
| Bayar Button | Orange | #F97316 | Payment action |
| Save Button | Green | #10B981 | Save action |

---

## 🔐 **Security & Validation**

### Session Management
```java
User currentPatient = UserSession.getUser();
if (currentPatient == null || !currentPatient.getRole().equals("PATIENT")) {
    logger.error("❌ Not a patient!");
    navigateToLogin();
    return;
}
```

### Form Validation
```java
// Booking form validation
if (selectedDoctor == null || selectedDate == null) {
    showAlert("Validasi", "Dokter dan tanggal harus dipilih!");
    return;
}

if (selectedDate.isBefore(LocalDate.now())) {
    showAlert("Validasi", "Tanggal tidak boleh di masa lalu!");
    return;
}

if (keluhan.trim().length() < 10) {
    showAlert("Validasi", "Keluhan minimal 10 karakter!");
    return;
}
```

### Payment Data Security
```java
// Only show appointments belonging to current patient
List<Appointment> patientOnly = allAppointments.stream()
    .filter(apt -> apt.getPasien().getId().equals(currentPatient.getId()))
    .collect(Collectors.toList());
```

---

## 🚀 **Usage Instructions**

### 1. Login sebagai PATIENT
```
Username: [patient_name]
Role: PATIENT
```

### 2. Booking Dokter
1. Klik menu "📅 Pesan Jadwal Dokter"
2. Pilih dokter dari dropdown
3. Pilih tanggal & jam
4. Isi keluhan & catatan (optional)
5. Klik "📅 Booking"
6. Tunggu admin approval → status berubah dari PENDING → CONFIRMED

### 3. Lihat Riwayat Konsultasi
1. Klik menu "📋 Riwayat Konsultasi"
2. Lihat semua appointment (history)
3. Untuk appointment DONE, bisa lihat diagnosa dokter

### 4. Tracking Pembayaran
1. Klik menu "💳 Pembayaran"
2. Lihat daftar tagihan (PAID vs UNPAID)
3. Lihat ringkasan: total tagihan, lunas, sisa
4. Klik "💳 Bayar" untuk appointment UNPAID (via qrcode/bank transfer)

### 5. Edit Profil
1. Klik menu "👤 Profil Saya"
2. Edit data: nama, email, phone, alamat, dll
3. Klik "💾 Simpan"
4. Data terupdate di database

### 6. Logout
- Klik "🚪 Logout" di sidebar
- Confirmation dialog
- Kembali ke login

---

## 📋 **Checklist Implementasi**

- ✅ Sidebar dengan 4 menu buttons
- ✅ 3 Statistik cards (Jadwal, Selesai, Tagihan)
- ✅ Booking form dengan validation
- ✅ ComboBox dokter (dynamic list)
- ✅ DatePicker & time picker
- ✅ TextArea untuk keluhan & catatan
- ✅ Riwayat konsultasi table (6 kolom)
- ✅ Pembayaran table + payment summary
- ✅ Profile edit form (7 fields)
- ✅ Filter by current patient
- ✅ Constructor Injection pattern
- ✅ Thread-safety dengan Platform.runLater()
- ✅ Comprehensive error handling & logging
- ✅ Form validation (required, date range, length)
- ✅ Styled UI dengan custom colors
- ✅ Production-ready code standards

---

## 🐛 **Known Limitations & Future Enhancements**

### Current Limitations:
1. **Payment integration** masih stub - belum connect ke payment gateway
2. **Doctor availability** mengasumsikan semua dokter available setiap hari
3. **SMS/Email notification** belum diimplementasikan

### Future Enhancements:
- [ ] Integration dengan payment gateway (Stripe, Midtrans)
- [ ] SMS/Email notification untuk booking confirmation
- [ ] Appointment reminder (24h before)
- [ ] Prescription management (e-prescription)
- [ ] Medical records upload & download
- [ ] Doctor ratings & reviews
- [ ] Video consultation feature
- [ ] Export history ke PDF

---

## 📞 **Component Info**

**Component**: PatientDashboardController  
**Version**: 1.0.0  
**Status**: ✅ Ready for Implementation  

---

**Happy coding! 🎉**

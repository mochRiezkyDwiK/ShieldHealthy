# 🏥 Shield Health - Role-Based Dashboard Documentation

## 📋 Dokumentasi Lengkap Sistem

Aplikasi **Shield Health** adalah sistem manajemen kesehatan terintegrasi dengan 3 peran utama:

| Role | File Doc | Fokus | User Type |
|------|----------|-------|-----------|
| **👨‍⚕️ DOCTOR** | [DOCTOR_DASHBOARD_FEATURES.md](DOCTOR_DASHBOARD_FEATURES.md) | Managing patient queue & diagnosa | Healthcare Provider |
| **👤 PATIENT** | [PATIENT_DASHBOARD_FEATURES.md](PATIENT_DASHBOARD_FEATURES.md) | Booking & tracking appointments | End User / Customer |
| **⚙️ ADMIN** | [ADMIN_DASHBOARD_FEATURES.md](ADMIN_DASHBOARD_FEATURES.md) | System management & reporting | System Administrator |

---

## 🎯 **Quick Reference - 3 Dashboard Overview**

### 👨‍⚕️ **DOCTOR DASHBOARD**
```
PURPOSE: Manage patient queue and input diagnosa

KEY FEATURES:
├─ Sidebar: 3 Menu Options
│  ├─ 📅 Antrean Hari Ini (Today's appointments)
│  ├─ 📊 Statistik Pasien (Patient stats)
│  └─ 📁 Riwayat Medis (Medical history)
│
├─ Statistics Cards: 3 Metrics
│  ├─ 📋 Antrean Pasien (CONFIRMED count)
│  ├─ ✅ Pasien Selesai (DONE count)
│  └─ 📞 Total Konsultasi (all appointments)
│
├─ Main Content: Patient Queue Table
│  ├─ Columns: ID, Nama Pasien, Jam, Keluhan, Status, Aksi
│  └─ Action: "🩺 Periksa" → Input diagnosa dialog
│
└─ Diagnosa Dialog:
   ├─ TextArea 10×60 untuk input diagnosa
   ├─ Save → Update keluhan + status CONFIRMED→DONE
   └─ Auto-refresh antrean & statistics

TYPICAL WORKFLOW:
1. Login sebagai DOCTOR
2. See patient queue (CONFIRMED status)
3. Click "🩺 Periksa" pada pasien
4. Input diagnosa di TextArea
5. Click "💾 Simpan"
6. Status auto-update: CONFIRMED → DONE
7. Table refresh otomatis
```

#### **Architecture**: Constructor Injection + Platform.runLater()
#### **Status**: ✅ COMPLETE (540 lines, BUILD SUCCESS)

---

### 👤 **PATIENT DASHBOARD**
```
PURPOSE: Book appointments and track medical history

KEY FEATURES:
├─ Sidebar: 4 Menu Options
│  ├─ 📅 Pesan Jadwal Dokter (Booking form)
│  ├─ 📋 Riwayat Konsultasi (Appointment history)
│  ├─ 💳 Pembayaran (Payment tracking)
│  └─ 👤 Profil Saya (Edit profile)
│
├─ Statistics Cards: 3 Metrics
│  ├─ 📅 Jadwal Mendatang (PENDING/CONFIRMED count)
│  ├─ ✅ Konsultasi Selesai (DONE count)
│  └─ 💰 Tagihan Pending (UNPAID total)
│
├─ Booking Form (Main View):
│  ├─ ComboBox: Nama Dokter (dynamic)
│  ├─ DatePicker: Tanggal Janji
│  ├─ ComboBox: Jam Janji (08:00-17:00)
│  ├─ TextArea: Keluhan Pasien
│  ├─ TextArea: Catatan Tambahan (optional)
│  └─ Buttons: "📅 Booking" / "❌ Reset"
│
├─ Riwayat Konsultasi Table:
│  ├─ Columns: ID, Dokter, Tanggal, Keluhan, Status, Diagnosa
│  ├─ Filter: All appointments for current patient
│  └─ Sort: Newest first
│
├─ Pembayaran Table:
│  ├─ Columns: ID, Dokter, Tanggal, Biaya, Status, Aksi
│  ├─ Payment Summary: Total tagihan, lunas, sisa
│  └─ Action: "💳 Bayar" button untuk UNPAID items
│
└─ Profile Form:
   ├─ Edit Fields: Nama, Email, Phone, Alamat, Tgl Lahir, Jenis Kelamin
   ├─ Validations: Email format, phone format, required fields
   └─ Save: Update ke database dengan validation

TYPICAL WORKFLOW:
1. Login sebagai PATIENT
2. See statistics: upcoming, completed, pending payment
3. Book appointment:
   - Select doctor → date → time → keluhan
   - Click "📅 Booking"
   - Status: PENDING (wait for admin approval)
4. Check history: View all past appointments & diagnosa
5. Track payment: See unpaid bills & payment status
6. Edit profile: Update personal data
```

#### **Architecture**: Constructor Injection + Form Validation
#### **Status**: 📋 READY FOR IMPLEMENTATION (~450 lines planned)

---

### ⚙️ **ADMIN DASHBOARD**
```
PURPOSE: Manage entire system - users, appointments, payments, reports

KEY FEATURES:
├─ Sidebar: 7 Menu Options (Full System Control)
│  ├─ 📊 Dashboard (Analytics overview)
│  ├─ 📅 Manajemen Booking (Approve/reject appointments)
│  ├─ 👥 Manajemen Pasien (CRUD patients)
│  ├─ 👨‍⚕️ Manajemen Dokter (CRUD doctors)
│  ├─ 💰 Manajemen Pembayaran (Payment tracking)
│  ├─ 📈 Laporan & Analytics (Reports & insights)
│  └─ ⚙️ Pengaturan Sistem (System config - Super Admin only)
│
├─ Main Dashboard (Analytics):
│  ├─ 6 Stat Cards: Total Appt, Pending, Patients, Doctors, Revenue, Outstanding
│  ├─ Charts: Bar Chart (status), Pie Chart (payment), Line Chart (revenue trend)
│  └─ Recent Activity: Last 10 appointments
│
├─ Booking Management:
│  ├─ Table: ID, Pasien, Dokter, Tanggal, Keluhan, Status, Action
│  ├─ Status Workflow: PENDING → CONFIRMED / CANCELLED / → DONE
│  ├─ Filters: By status, doctor, date range
│  ├─ Summary: Total, Pending, Approved, Rejected
│  └─ Actions: Approve / Reject / Edit / Delete
│
├─ Patient Management (CRUD):
│  ├─ Table: ID, Nama, Email, Phone, Alamat, Join Date, Status, Action
│  ├─ Create: "➕ Tambah Pasien" dialog form
│  ├─ Read: Search & filter by name/email
│  ├─ Update: Click "✏️ Edit" untuk modify data
│  ├─ Delete: Click "🗑️ Hapus" dengan confirmation
│  └─ Validation: Email unique, phone format, etc
│
├─ Doctor Management (CRUD):
│  ├─ Table: ID, Nama, Email, Spesialisasi, Lisensi, Jadwal, Status, Action
│  ├─ Create: "➕ Tambah Dokter" with specialization ComboBox
│  ├─ Read: Filter by specialization, search by name
│  ├─ Update: Click "✏️ Edit" untuk modify data
│  ├─ Delete: Click "🗑️ Hapus" dengan confirmation
│  └─ Jadwal Format: Senin-Jumat 08:00-17:00, Sabtu 08:00-12:00
│
├─ Payment Management:
│  ├─ Table: ID, Pasien, Dokter, Tanggal, Biaya, Status, Tgl Bayar, Action
│  ├─ Payment Summary: Total Revenue, Outstanding, Paid Rate %
│  ├─ Filter: PAID vs UNPAID
│  ├─ Action: "💳 Mark as Paid" → Update paymentStatus + payment date
│  └─ Analytics: Revenue trend, daily/monthly breakdown
│
└─ Reports & Analytics:
   ├─ Report Types Available:
   │  ├─ Appointment Report (by status, doctor, time slots)
   │  ├─ Financial Report (revenue, outstanding, trends)
   │  ├─ Patient Report (registration trend, retention)
   │  ├─ Doctor Performance (patients, revenue, availability)
   │  └─ Custom Report (date range filters, export)
   │
   └─ Export Options:
      ├─ PDF (printable format)
      └─ Excel/CSV (analysis ready)

TYPICAL ADMIN WORKFLOWS:
1. LOGIN sebagai ADMIN
2. DASHBOARD:
   - View key metrics: total revenue, pending appointments, etc
   - See charts & trends
   - Monitor system health

3. BOOKING MANAGEMENT:
   - Patient request appointment (status: PENDING)
   - Admin review & APPROVE (→ CONFIRMED) or REJECT (→ CANCELLED)
   - Doctor complete check (→ DONE)

4. MANAGE USERS:
   - Register new patients (can bulk upload)
   - Register new doctors with specialization
   - Edit/deactivate users as needed

5. MANAGE PAYMENTS:
   - Track received payments
   - Mark payment as received when patient pays
   - Generate revenue reports
   - Follow up on outstanding invoices

6. GENERATE REPORTS:
   - Monthly revenue report (email to management)
   - Doctor performance metrics
   - Patient satisfaction trends
   - System audit trail
```

#### **Architecture**: Constructor Injection + Multi-Table Management
#### **Status**: 📋 READY FOR IMPLEMENTATION (~600 lines planned)

---

## 🔄 **Data Flow Between Roles**

```
PATIENT Role:
  1. Book Appointment
     → CREATE Appointment (status: PENDING, pasien: current user)
     ↓

ADMIN Role:
  2. Review & Approve in Booking Management
     → UPDATE Appointment (status: PENDING → CONFIRMED)
     → SELECT doctor untuk handle appointment
     ↓

DOCTOR Role:
  3. See Appointment in Antrean
     → TABLE shows CONFIRMED appointments (filter by doctor name)
     → Click "🩺 Periksa"
     → INPUT diagnosa
     ↓
     
  4. Save Diagnosa
     → UPDATE appointment (keluhan: diagnosa text, status: CONFIRMED → DONE)
     ↓

ADMIN Role:
  5. Track Payment in Pembayaran Management
     → See unpaid appointments after consultation
     → Patient pays → Mark as Paid
     → UPDATE appointment (paymentStatus: UNPAID → PAID)
     ↓

PATIENT Role:
  6. See Result in Riwayat Konsultasi
     → View appointment with DONE status
     → Read diagnosa from doctor
     → Confirm payment status PAID

---

Full Appointment Lifecycle:
┌─────┐       ┌────────┐       ┌────────┐       ┌─────┐
│     │ BOOKS │        │APPROVES│        │CHECKS │     │
│ 👤  │──────→│ ⚙️     │───────→│ 👨‍⚕️   │──────→│ ⚙️  │
│ PT  │ PENDING│ ADMIN  │CONFIRMED│ DOCTOR│  DONE  │ ADMIN
└─────┘       └────────┘       └────────┘       └─────┘
                                                    ↓
                                                PAYMENT
                                                    ↓
                                                  PAID ✅
```

---

## 📂 **File Structure Overview**

```
src/main/java/com/healthy/healthy/
├── controller/
│   ├── DoctorDashboardController.java ✅ (540 lines, COMPLETE)
│   ├── PatientDashboardController.java 📋 (WIP)
│   ├── AdminDashboardController.java 📋 (WIP)
│   ├── LoginController.java
│   ├── PrimaryStageInitializer.java
│   └── [other controllers...]
│
├── model/
│   ├── User.java (role: DOCTOR/PATIENT/ADMIN)
│   ├── Appointment.java (status: PENDING/CONFIRMED/DONE)
│   ├── AppointmentStatus.java
│   ├── PaymentStatus.java
│   └── UserSession.java
│
├── repository/
│   ├── AppointmentRepository.java (with 8 optimized queries)
│   └── UserRepository.java
│
└── service/
    ├── AppointmentService.java
    └── UserService.java

src/main/resources/fxml/
├── doctor_dashboard.fxml ✅ (COMPLETE)
├── patient_dashboard.fxml 📋 (TODO)
├── admin_dashboard.fxml 📋 (TODO)
├── login.fxml
├── splash.fxml
└── [other views...]

Documentation:
├── DOCTOR_DASHBOARD_FEATURES.md ✅ (Complete)
├── PATIENT_DASHBOARD_FEATURES.md ✅ (Complete)
├── ADMIN_DASHBOARD_FEATURES.md ✅ (Complete)
└── ROLE_BASED_OVERVIEW.md (This file)
```

---

## 🔐 **Role Permissions Matrix**

| Feature | PATIENT | DOCTOR | ADMIN |
|---------|---------|--------|-------|
| **Book Appointment** | ✅ Create | ❌ No | ❌ No |
| **VIEW Own Appointments** | ✅ Yes | ✅ Yes | ✅ Yes |
| **Edit Own Appointments** | ⚠️ Limited | ❌ No | ✅ Full |
| **Approve Appointments** | ❌ No | ❌ No | ✅ Yes |
| **Input Diagnosa** | ❌ No | ✅ Yes | ❌ No |
| **Manage Appointments** | ❌ No | ❌ No | ✅ Yes |
| **Manage Patients** | ❌ No | ❌ No | ✅ Yes |
| **Manage Doctors** | ❌ No | ❌ No | ✅ Yes |
| **Track Payments** | ✅ Own | ❌ No | ✅ All |
| **Generate Reports** | ❌ No | ❌ No | ✅ Yes |
| **System Settings** | ❌ No | ❌ No | ✅ Super Admin only |
| **View Dashboard** | ✅ Personal | ✅ Personal | ✅ System |

---

## 🚀 **Implementation Roadmap**

### **Phase 1: DOCTOR DASHBOARD** ✅
- ✅ Sidebar dengan 3 menu
- ✅ 3 Statistik cards
- ✅ Antrean table dengan CONFIRMED filter
- ✅ Diagnosa dialog dengan TextArea
- ✅ Database update (keluhan + status)
- ✅ Auto-refresh
- ✅ Constructor Injection + Platform.runLater()
- **Status**: COMPLETE (BUILD SUCCESS)

### **Phase 2: PATIENT DASHBOARD** 📋
- 📋 Sidebar dengan 4 menu (Booking, History, Payment, Profile)
- 📋 3 Statistik cards (Jadwal, Selesai, Tagihan)
- 📋 Booking form dengan validation & dynamic doctor list
- 📋 Riwayat konsultasi table
- 📋 Pembayaran table + payment summary
- 📋 Profile edit form
- 📋 Constructor Injection + form validation
- **Timeline**: ~2-3 days (after Doctor complete)

### **Phase 3: ADMIN DASHBOARD** 📋
- 📋 Sidebar dengan 7 menu (Dashboard, Booking, Pasien, Dokter, Pembayaran, Laporan, Settings)
- 📋 Analytics dashboard dengan 6 stat cards + charts
- 📋 Booking management dengan approve/reject workflow
- 📋 Patient CRUD operations
- 📋 Doctor CRUD operations
- 📋 Payment tracking & summary
- 📋 Report generation (PDF/Excel export)
- 📋 Constructor Injection + multi-table management
- **Timeline**: ~4-5 days (most complex)

### **Phase 4: Integration & Testing** 🔄
- 🔄 Role-based login routing (DOCTOR → doctor_dashboard, PATIENT → patient_dashboard, ADMIN → admin_dashboard)
- 🔄 Cross-role data consistency
- 🔄 Integration tests
- 🔄 Performance optimization
- 🔄 Security audit
- **Timeline**: ~2 days

---

## 💾 **Database Schema Reference**

### Key Tables:
```sql
-- Users Table (untuk semua role)
CREATE TABLE users (
    id BIGINT PRIMARY KEY,
    full_name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    role ENUM('DOCTOR', 'PATIENT', 'ADMIN'),
    status ENUM('ACTIVE', 'INACTIVE'),
    created_at DATETIME
);

-- Appointments Table (main transaction)
CREATE TABLE appointments (
    id BIGINT PRIMARY KEY,
    pasien_id BIGINT FOREIGN KEY,
    nama_dokter VARCHAR(100),
    tanggal_janji DATETIME,
    keluhan TEXT,  -- Store initial complaint OR final diagnosa
    status ENUM('PENDING', 'CONFIRMED', 'DONE'),
    payment_status ENUM('PAID', 'UNPAID'),
    biaya BIGINT,
    created_at DATETIME
);
```

---

## 📞 **How to Use This Documentation**

### **For Understanding System**:
1. **Start here**: [ROLE_BASED_OVERVIEW.md](.) - Current file
2. **Choose role**:
   - Doctor: [DOCTOR_DASHBOARD_FEATURES.md](DOCTOR_DASHBOARD_FEATURES.md)
   - Patient: [PATIENT_DASHBOARD_FEATURES.md](PATIENT_DASHBOARD_FEATURES.md)
   - Admin: [ADMIN_DASHBOARD_FEATURES.md](ADMIN_DASHBOARD_FEATURES.md)

### **For Development**:
1. Read architecture section in role document
2. Check key methods & structure
3. Follow implementation roadmap
4. Use code examples as reference

### **For Testing**:
1. Follow typical workflow section
2. Test each user action
3. Verify database updates
4. Check error handling

---

## ✅ **Quick Checklist - All 3 Dashboards**

```
DOCTOR DASHBOARD:
  ✅ Sidebar Menu (3 items)
  ✅ Stat Cards (3 cards)
  ✅ Patient Queue Table
  ✅ Diagnosa Dialog Input
  ✅ Database Update + Auto-refresh
  ✅ Logout functionality
  ✅ BUILD SUCCESS

PATIENT DASHBOARD (TO-DO):
  ⭕ Sidebar Menu (4 items)
  ⭕ Stat Cards (3 cards)
  ⭕ Booking Form (with validation)
  ⭕ Appointment History Table
  ⭕ Payment Tracking Table
  ⭕ Profile Edit Form
  
ADMIN DASHBOARD (TO-DO):
  ⭕ Sidebar Menu (7 items)
  ⭕ Analytics Dashboard (6 cards + charts)
  ⭕ Booking Management (approve/reject)
  ⭕ Patient CRUD
  ⭕ Doctor CRUD
  ⭕ Payment Management
  ⭕ Reports & Analytics
```

---

## 🎯 **Next Steps**

1. **Review Documentation**: Baca masing-masing dashboard doc sesuai interest
2. **Understand Architecture**: Perhatikan Constructor Injection + Platform.runLater() pattern
3. **Implementation Planning**: Mulai dengan Patient Dashboard (simpler) sebelum Admin
4. **Testing Strategy**: Test setiap workflow sesuai user story
5. **Integration**: Setup login routing based on user role

---

## 📚 **Additional Resources**

- **API Documentation**: See individual feature.md files
- **Code Examples**: Check each controller's key methods
- **Workflow Diagrams**: See data flow sections
- **Database Queries**: Check AppointmentRepository for examples

---

**Version**: 2.0.0  
**Last Updated**: 2026-04-10  
**Status**: ✅ Documentation Complete  
**Implementation**: Doctor ✅ | Patient 📋 | Admin 📋  

---

**HappyCoding! 🎉**

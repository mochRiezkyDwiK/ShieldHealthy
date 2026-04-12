package com.healthy.healthy.model;

public enum AppointmentStatus {
    PENDING,    // ⏳ Menunggu konfirmasi dari admin
    CONFIRMED,  // ✅ Sudah dikonfirmasi, siap untuk jadwal janji
    DONE,       // ✔️ Janji temu sudah selesai
    CANCELLED   // ❌ Janji temu dibatalkan oleh admin
}

# 🛒 KASIR PRO
### Aplikasi Kasir Berbasis Java GUI

<p align="center">
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white" />
  <img src="https://img.shields.io/badge/NetBeans-1B6AC6?style=for-the-badge&logo=apache-netbeans-ide&logoColor=white" />
  <img src="https://img.shields.io/badge/JDBC-Database-orange?style=for-the-badge" />
</p>

---

## 📌 Tentang Project

**Kasir Pro** merupakan aplikasi kasir berbasis desktop yang dikembangkan menggunakan bahasa pemrograman Java dengan antarmuka grafis (GUI).

Aplikasi ini dirancang untuk membantu proses pengelolaan transaksi penjualan, manajemen data barang, pengelolaan karyawan, serta pembuatan laporan penjualan secara lebih terstruktur dan efisien.

Project ini dibuat sebagai salah satu implementasi pembelajaran pemrograman berorientasi objek, pengembangan aplikasi desktop, dan integrasi database menggunakan Java.

## ✨ Fitur Aplikasi

- 🔐 **Login:** Autentikasi pengguna sebelum mengakses aplikasi.
- 📊 **Dashboard:** Menampilkan halaman utama aplikasi.
- 🛍️ **Transaksi:** Mengelola transaksi penjualan.
- 📦 **Data Barang:** Mengelola informasi dan stok barang.
- 💰 **Pembayaran:** Menghitung total belanja, pembayaran, dan kembalian.
- 🧾 **Struk:** Menampilkan atau mencetak bukti transaksi.
- 📈 **Laporan:** Menampilkan laporan penjualan.
- 👥 **Data Karyawan:** Mengelola informasi karyawan.

## 🛠️ Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java | Bahasa pemrograman utama |
| Java Swing | Membangun antarmuka GUI |
| Apache NetBeans IDE | Lingkungan pengembangan |
| MySQL | Sistem manajemen database |
| JDBC | Menghubungkan aplikasi dengan database |

## 🖥️ Struktur Project

```text
KasirPro/
│
├── src/
│   ├── view/
│   │   ├── LoginKasirModern.java
│   │   ├── DashboardKasir.java
│   │   └── TransaksiForm.java
│   │
│   ├── config/
│   │   └── Koneksi.java
│   │
│   └── MainApp.java
│
├── database/
│   └── kasir.sql
│
├── README.md
└── ...
```

## ⚙️ Persyaratan Sistem

Sebelum menjalankan aplikasi, pastikan perangkat sudah memiliki:

- Java Development Kit (JDK).
- Apache NetBeans IDE.
- MySQL Server.
- MySQL JDBC Driver.

## 🚀 Cara Menjalankan Project

1. Clone repository ini:

   ```bash
   git clone https://github.com/USERNAME/KasirPro.git
   ```

2. Buka project menggunakan Apache NetBeans IDE.
3. Pastikan MySQL Server sudah berjalan.
4. Buat database sesuai konfigurasi aplikasi.
5. Sesuaikan konfigurasi koneksi database pada file `Koneksi.java`.
6. Jalankan aplikasi melalui file `MainApp.java`.

## 📸 Screenshot Aplikasi

Tambahkan screenshot aplikasi pada bagian ini.

| Login | Dashboard |
|---|---|
| Screenshot Login | Screenshot Dashboard |

| Transaksi | Laporan |
|---|---|
| Screenshot Transaksi | Screenshot Laporan |

## 🎯 Tujuan Pengembangan

Project ini dikembangkan untuk:

- Menerapkan konsep Object-Oriented Programming (OOP) menggunakan Java.
- Memahami pengembangan aplikasi desktop berbasis GUI.
- Mengimplementasikan koneksi database menggunakan JDBC.
- Membangun sistem transaksi penjualan sederhana.
- Mengembangkan kemampuan dalam perancangan dan pengembangan perangkat lunak.

## 👨‍💻 Developer

**Mufti Abu Naseh**

Mahasiswa Teknik Informatika yang memiliki ketertarikan pada pengembangan aplikasi, pemrograman, dan teknologi informasi.

---

<p align="center">
  <b>Kasir Pro — Simple, Efficient, and Organized.</b>
  <br>
  Developed with ❤️ using Java.
</p>

# 🛒 Aplikasi Jual Beli Komik Digital (Desktop)

Aplikasi desktop untuk menjual dan membeli komik digital, dibangun dengan **Java Swing** sebagai antarmuka grafis dan **Spring Boot** sebagai backend, dengan penyimpanan data menggunakan **PostgreSQL**. Seluruh interaksi dilakukan melalui jendela aplikasi, tanpa antarmuka berbasis peramban.

---

## 🛠️ Teknologi yang Digunakan

| Komponen | Teknologi |
| --- | --- |
| Bahasa Pemrograman | Java 17 |
| Framework Backend | Spring Boot 3.3.4 |
| ORM / Database Access | Spring Data JPA (Hibernate) |
| Pola DAO | DAO interface + implementasi di atas repository JPA |
| AOP | Spring AOP + AspectJ |
| Database | PostgreSQL |
| GUI Desktop | Java Swing (JFrame, JDialog) |
| Laporan PDF | JasperReports 7.0.8 |
| Build Tool | Apache Maven |
| Utilitas | Lombok |

---

## 📁 Struktur Proyek

```
comicapp/
├── src/
│   └── main/
│       ├── java/com/comicapp/comicapp/
│       │   ├── ComicappApplication.java       # Entry point aplikasi
│       │   ├── model/
│       │   │   ├── User.java                  # Entity pengguna (admin/pembeli)
│       │   │   ├── Comic.java                 # Entity komik (harga, stok, cover base64)
│       │   │   ├── Favorite.java              # Entity wishlist pembeli
│       │   │   └── Purchase.java              # Entity transaksi pembelian
│       │   ├── repository/
│       │   │   ├── UserRepository.java
│       │   │   ├── ComicRepository.java
│       │   │   ├── FavoriteRepository.java
│       │   │   └── PurchaseRepository.java
│       │   ├── service/
│       │   │   ├── UserService.java
│       │   │   ├── ComicService.java
│       │   │   ├── FavoriteService.java
│       │   │   └── PurchaseService.java
│       │   ├── dao/
│       │   │   ├── UserDao.java               # Kontrak akses data User
│       │   │   ├── ComicDao.java              # Kontrak akses data Comic
│       │   │   ├── FavoriteDao.java           # Kontrak akses data Favorite
│       │   │   ├── PurchaseDao.java           # Kontrak akses data Purchase
│       │   │   └── impl/                      # Implementasi DAO di atas JPA repository
│       │   ├── aspect/
│       │   │   ├── LoggingAspect.java         # AOP logging lapisan service
│       │   │   └── PerformanceAspect.java     # AOP pengukur durasi method service
│       │   ├── reports/
│       │   │   ├── PurchaseReportPdf.java     # Pembuat laporan PDF
│       │   │   └── template_purchase.jrxml    # Template laporan JasperReports
│       │   ├── web/
│       │   │   ├── auth/
│       │   │   │   ├── LoginForm.java         # Form login (JFrame)
│       │   │   │   └── RegisterForm.java      # Form registrasi (JFrame)
│       │   │   ├── admin/
│       │   │   │   └── AdminDashboardFrame.java  # Dashboard penjual (JFrame)
│       │   │   └── user/
│       │   │       └── MainDashboardFrame.java   # Dashboard pembeli (JFrame)
│       │   └── util/
│       │       ├── SessionManager.java        # Manajemen sesi login
│       │       └── ImageUtil.java             # Encode/decode gambar cover base64
│       └── resources/
│           └── application.properties         # Konfigurasi database & upload
├── MANUAL BOOK RPL2_COMICAPP.docx             # Manual book penggunaan aplikasi
└── pom.xml
```

> Nama paket `web.auth`, `web.admin`, dan `web.user` adalah penamaan paket untuk kelas tampilan desktop (Swing).

---

## ⚙️ Prasyarat

Pastikan perangkat kamu sudah terinstal:

- **Java Development Kit (JDK) 17** atau lebih baru
- **Apache Maven 3.6+** (atau gunakan `./mvnw` yang sudah disertakan)
- **PostgreSQL 14+**
- **IDE** yang direkomendasikan: IntelliJ IDEA / NetBeans / Eclipse

---

## 🚀 Cara Menjalankan Aplikasi

### 1. Clone / Download Proyek

```bash
git clone https://github.com/username/comicapp.git
cd comicapp
```

### 2. Buat Database PostgreSQL

Buka PostgreSQL client (pgAdmin atau terminal) dan jalankan:

```sql
CREATE DATABASE db_comicapp;
```

> Tabel akan dibuat otomatis oleh Hibernate saat aplikasi pertama kali dijalankan (`ddl-auto=update`).

### 3. Konfigurasi Koneksi Database

Edit file `src/main/resources/application.properties` sesuaikan dengan konfigurasi PostgreSQL kamu:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/db_comicapp
spring.datasource.username=postgres
spring.datasource.password=PASSWORD_KAMU
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### 4. Build dan Jalankan

**Menggunakan Maven Wrapper (direkomendasikan):**

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

**Atau menggunakan Maven yang sudah terinstal:**

```bash
mvn spring-boot:run
```

**Atau build dulu lalu jalankan JAR-nya:**

```bash
mvn clean package
java -jar target/comicapp-0.0.1-SNAPSHOT.jar
```

> Setelah dijalankan, jendela **Form Login** akan otomatis muncul. Aplikasi dijalankan dengan `headless(false)` agar jendela Swing dapat tampil.

---

## 👤 Role Pengguna

Aplikasi ini memiliki dua role pengguna:

### 🔑 ADMIN (Penjual / Pengelola Toko)

- Menambah, mengubah, dan menghapus produk komik
- Mengunggah gambar cover komik dari dialog aplikasi (disimpan sebagai base64 di database)
- Menentukan harga jual dan stok setiap komik
- Melihat data penjualan beserta total pendapatan
- Mencetak laporan penjualan ke berkas PDF

### 🛍️ USER (Pembeli)

- Melihat dan mencari katalog komik berdasarkan judul atau genre
- Melihat detail komik beserta cover, harga, stok, dan sinopsis
- Membeli komik sejumlah eksemplar dengan validasi stok
- Menambah dan menghapus komik dari daftar favorit (wishlist)
- Melihat riwayat pembelian beserta total harga

---

## 🖥️ Alur Penggunaan Aplikasi

```
[Aplikasi Berjalan]
       ↓
  [Form Login]
  ├── Belum punya akun? → [Form Registrasi] → kembali ke Login
  └── Login berhasil
       ├── Role ADMIN → [Dashboard Admin]
       │     ├── Tambah / Ubah / Hapus Komik (termasuk cover, harga, stok)
       │     ├── Data Penjualan (daftar transaksi & total pendapatan)
       │     └── Print (PDF) → laporan penjualan
       └── Role USER → [Dashboard Pembeli]
             ├── Tab Katalog        : Cari & filter komik, lihat detail, tambah favorit, beli komik
             ├── Tab Favorit        : Lihat, beli, & hapus komik dari wishlist
             └── Tab Riwayat        : Lihat riwayat pembelian komik
```

---

## 🗄️ Skema Database

Hibernate akan otomatis membuat tabel berikut:

| Tabel | Deskripsi |
| --- | --- |
| `users` | Data akun pengguna (username, password, role) |
| `comics` | Data komik (judul, genre, penulis, sinopsis, gambar cover base64, harga, stok) |
| `favorites` | Relasi many-to-many antara user dan komik pada wishlist |
| `purchases` | Transaksi pembelian: user (pembeli), komik, harga saat dibeli, jumlah, waktu pembelian |

---

## 🖼️ Penyimpanan Gambar Cover

- Setiap komik memiliki gambar cover yang disimpan **langsung di kolom `cover_image` (tipe `TEXT`) pada tabel `comics`** dalam bentuk **base64 data URI**, misalnya `data:image/png;base64,iVBORw0KGgo...`.
- Admin mengunggah gambar melalui tombol **Pilih Gambar...** pada dialog **Tambah Komik** atau **Ubah Komik** di aplikasi desktop.
- Format yang didukung: **JPG, JPEG, PNG, dan GIF**, dengan ukuran maksimal **5 MB** (diatur di `application.properties`).
- Gambar ditampilkan sebagai thumbnail pada tabel katalog, tabel favorit, panel admin, dialog detail komik, serta pratinjau pada form komik.
- Tidak ada model/tabel `Chapter` maupun fitur baca chapter; aplikasi fokus pada jual beli komik.
- Jika database lama masih menyimpan tabel `chapters` dari versi sebelumnya, Hibernate tidak menghapusnya otomatis. Jalankan sekali `DROP TABLE IF EXISTS chapters;` pada PostgreSQL.
- Komik lama yang belum memiliki gambar perlu diubah lewat menu admin untuk mengunggah cover baru.

## 🧱 Implementasi DAO (Data Access Object)

Akses data dipisahkan dari logika bisnis melalui lapisan DAO:

- Setiap entity memiliki kontrak DAO (`UserDao`, `ComicDao`, `FavoriteDao`, `PurchaseDao`) di paket `dao/`.
- Implementasi (`dao/impl/*DaoImpl`) mendelegasikan operasi ke Spring Data JPA repository.
- `Service` hanya bergantung pada DAO, bukan langsung ke repository, sehingga detail persistensi mudah diganti tanpa mengubah tampilan desktop.
- Signature method service dan perilaku aplikasi tetap sama seperti sebelumnya.

## 🧩 Implementasi ORM (Object-Relational Mapping)

ORM diterapkan dengan **Spring Data JPA + Hibernate**, sehingga kode Java tidak perlu menulis SQL manual:

- **Entity** (`User`, `Comic`, `Favorite`, `Purchase`) dipetakan ke tabel lewat `@Entity`, `@Table`, `@Column`, dan `@Id`.
- **Relasi antar tabel** memakai `@ManyToOne` / `@JoinColumn`, ditambah relasi balik `@OneToMany` dengan `cascade` dan `orphanRemoval` pada `User` dan `Comic`.
- **Repository** turunan `JpaRepository` menyediakan operasi CRUD (`save`, `findById`, `findAll`, `deleteById`) dan *derived query* (`findByUsername`, `existsByUserIdAndComicId`, dan sebagainya).
- **EntityGraph** pada `FavoriteRepository` dan `PurchaseRepository` mengambil relasi `comic`/`user` dalam satu query (fetch join) untuk menghindari masalah N+1.
- **Lifecycle callback** `@PrePersist` / `@PreUpdate` pada `Purchase` mengisi `purchasedAt` secara otomatis bila kosong.

## 🎯 Implementasi AOP (Aspect-Oriented Programming)

AOP dipakai untuk kebutuhan lintas-potong (*cross-cutting concern*) tanpa menyentuh kode bisnis:

- `LoggingAspect` mencatat setiap pemanggilan method pada bean `@Service` (masuk, berhasil, dan gagal).
- `PerformanceAspect` mengukur durasi eksekusi method service dan memberi peringatan bila melebihi 1 detik.
- Aspect diaktifkan otomatis oleh Spring Boot melalui dependency `spring-boot-starter-aop`; method pada `service/` tidak diubah sama sekali.

## 📄 Laporan Penjualan (PDF)

- Tombol **Print (PDF)** pada dialog **Data Penjualan** membuat laporan dari seluruh transaksi.
- Template laporan `reports/template_purchase.jrxml` diisi data pembelian melalui `PurchaseReportPdf`, lalu diekspor dengan JasperReports.
- Laporan memuat kop, tanggal, status, data pengirim/penerima, rincian transaksi, Subtotal, PPN 11%, Total, dan nomor halaman.
- Nama berkas default: `laporan_pembelian_YYYYMMDD_HHMMSS.pdf`.

## 📘 Manual Book

Panduan penggunaan lengkap (instalasi, alur pembeli, alur admin, implementasi teknis, dan pengujian) tersedia pada berkas **`MANUAL BOOK RPL2_COMICAPP.docx`** di direktori proyek. Seluruh gambar di dalamnya merupakan tangkapan layar aplikasi desktop.

## 📌 Catatan Pengembangan

- Password pengguna saat ini disimpan dalam bentuk **plain text**. Untuk lingkungan produksi, gunakan enkripsi seperti **BCrypt**.
- Harga disimpan pada harga saat transaksi terjadi, sehingga perubahan harga komik tidak mengubah riwayat pembelian.
- Pembelian memvalidasi stok: jumlah tidak boleh melebihi stok tersedia, dan stok berkurang sesuai jumlah yang dibeli.
- Aplikasi desktop belum membatasi pembelian komik yang sama lebih dari sekali oleh pengguna yang sama; setiap pembelian tercatat sebagai transaksi baru.
- `SessionManager` menggunakan variabel statis — cocok untuk aplikasi desktop single-user.
- Semua komponen GUI (`JFrame`/`JDialog`) didaftarkan sebagai Spring `@Component` dengan `@Lazy` agar tidak diinisialisasi sebelum waktunya.

---

## 📄 Lisensi

Proyek ini dibuat untuk keperluan tugas akademik di **Universitas Gunadarma**.

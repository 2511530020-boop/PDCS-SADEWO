<?php
require_once __DIR__ . "/helpers/response.php";

mysqli_report(MYSQLI_REPORT_OFF);

$host = "localhost";
$user = "root";
$pass = "";
$db   = "db_akademik20";

// Koneksi ke server MySQL
$koneksi = @mysqli_connect($host, $user, $pass);

if (!$koneksi) {
    sendResponse(
        false,
        "Koneksi ke MySQL Server gagal. Pastikan modul MySQL di XAMPP sudah di-START.",
        null,
        500
    );
}

// Buat database db_akademik20 otomatis jika belum ada
@mysqli_query($koneksi, "CREATE DATABASE IF NOT EXISTS `$db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");

if (!@mysqli_select_db($koneksi, $db)) {
    sendResponse(
        false,
        "Gagal memilih database $db: " . mysqli_error($koneksi),
        null,
        500
    );
}

// Buat tabel 'jurusan' otomatis jika belum ada
$createJurusan = "CREATE TABLE IF NOT EXISTS jurusan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_jurusan VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
@mysqli_query($koneksi, $createJurusan);

// Isi data jurusan default jika kosong
$rJurusan = @mysqli_query($koneksi, "SELECT COUNT(*) as count FROM jurusan");
if ($rJurusan) {
    $rowJ = mysqli_fetch_assoc($rJurusan);
    if ($rowJ['count'] == 0) {
        @mysqli_query($koneksi, "INSERT INTO jurusan (id, nama_jurusan) VALUES (1, 'Teknik Informatika'), (2, 'Sistem Informasi')");
    }
}

// Buat tabel 'mahasiswa' otomatis jika belum ada
$createMahasiswa = "CREATE TABLE IF NOT EXISTS mahasiswa (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    nim VARCHAR(50) NOT NULL UNIQUE,
    jurusan_id INT NOT NULL,
    created_at DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
@mysqli_query($koneksi, $createMahasiswa);

// Isi data mahasiswa contoh jika kosong
$rMhs = @mysqli_query($koneksi, "SELECT COUNT(*) as count FROM mahasiswa");
if ($rMhs) {
    $rowM = mysqli_fetch_assoc($rMhs);
    if ($rowM['count'] == 0) {
        @mysqli_query($koneksi, "INSERT INTO mahasiswa (nama, nim, jurusan_id, created_at) VALUES ('Budi Santoso', '2511530001', 1, CURDATE()), ('Siti Rahma', '2511530002', 2, CURDATE())");
    }
}
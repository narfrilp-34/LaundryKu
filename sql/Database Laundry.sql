DROP DATABASE IF EXISTS laundryku;
CREATE DATABASE laundryku;
USE laundryku;

CREATE TABLE users (
  id_user INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(64) NOT NULL,
  role ENUM('admin','petugas') NOT NULL
);

CREATE TABLE pelanggan (
  id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
  nama_pelanggan VARCHAR(100) NOT NULL,
  no_hp VARCHAR(20) UNIQUE,
  alamat TEXT,
  jenis ENUM('umum','member','vip') NOT NULL DEFAULT 'umum'
);

CREATE TABLE layanan (
  id_layanan INT AUTO_INCREMENT PRIMARY KEY,
  nama_layanan VARCHAR(100) NOT NULL,
  harga_per_kg DECIMAL(10,2) NOT NULL
);

CREATE TABLE transaksi (
  id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
  kode_transaksi VARCHAR(20) UNIQUE,
  id_user INT NOT NULL,
  id_pelanggan INT NOT NULL,
  tgl_masuk DATE NOT NULL,
  tgl_selesai DATE NULL,
  total DECIMAL(12,2) NOT NULL,
  diskon INT NOT NULL DEFAULT 0,
  status ENUM('proses','selesai') DEFAULT 'proses',
  catatan TEXT,
  FOREIGN KEY (id_user) REFERENCES users(id_user),
  FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
);

CREATE TABLE detail_transaksi (
  id_detail INT AUTO_INCREMENT PRIMARY KEY,
  id_transaksi INT NOT NULL,
  id_layanan INT NOT NULL,
  berat DECIMAL(6,2) NOT NULL,
  harga_satuan DECIMAL(10,2) NOT NULL,
  subtotal DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi),
  FOREIGN KEY (id_layanan) REFERENCES layanan(id_layanan)
);

CREATE TABLE pembayaran (
  id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
  id_transaksi INT NOT NULL,
  id_user INT NOT NULL,
  tgl_bayar DATE NOT NULL,
  metode ENUM('tunai','transfer','qris') DEFAULT 'tunai',
  jumlah_bayar DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi),
  FOREIGN KEY (id_user) REFERENCES users(id_user)
);

-- Tidak ada akun bawaan: akun dibuat lewat halaman Registrasi.
-- Hanya data layanan yang diisi, karena dibutuhkan untuk pilihan di form Transaksi.
INSERT INTO layanan (nama_layanan, harga_per_kg) VALUES
('Cuci Kering',   7000),
('Cuci Setrika',  10000),
('Express',       15000),
('Cuci Bedcover', 25000),
('Cuci Selimut',  20000);
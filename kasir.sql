-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Apr 20, 2026 at 06:39 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `kasir`
--

-- --------------------------------------------------------

--
-- Table structure for table `barang`
--

CREATE TABLE `barang` (
  `id_barang` int(11) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `nama_barang` varchar(100) NOT NULL,
  `harga` decimal(10,2) NOT NULL,
  `stok` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `barang`
--

INSERT INTO `barang` (`id_barang`, `kode_barang`, `nama_barang`, `harga`, `stok`) VALUES
(1, 'B001', 'Pensil', 2000.00, 62),
(2, 'B002', 'Buku', 5000.00, 15),
(3, 'B003', 'Penghapus', 1000.00, 26);

-- --------------------------------------------------------

--
-- Table structure for table `detail_transaksi`
--

CREATE TABLE `detail_transaksi` (
  `id_detail` int(11) NOT NULL,
  `id_transaksi` int(11) DEFAULT NULL,
  `kode_barang` varchar(10) DEFAULT NULL,
  `jumlah` int(11) DEFAULT NULL,
  `subtotal` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `detail_transaksi`
--

INSERT INTO `detail_transaksi` (`id_detail`, `id_transaksi`, `kode_barang`, `jumlah`, `subtotal`) VALUES
(1, 4, 'B002', 6, 30000),
(2, 5, 'B001', 20, 40000),
(3, 6, 'B001', 10, 20000),
(4, 7, 'B002', 20, 100000),
(5, 7, 'B002', 20, 100000),
(6, 8, 'B001', 5, 10000),
(7, 9, 'B003', 50, 50000),
(8, 10, 'B002', 10, 50000),
(9, 11, 'B002', 4, 20000),
(10, 12, 'B002', 20, 100000),
(11, 13, 'B001', 1, 2000),
(12, 14, 'B003', 2, 2000),
(13, 15, 'B003', 2, 2000),
(14, 16, 'B002', 2, 10000),
(15, 17, 'B002', 2, 10000),
(16, 18, 'B002', 1, 5000),
(17, 19, 'B001', 2, 4000);

-- --------------------------------------------------------

--
-- Table structure for table `log_activity`
--

CREATE TABLE `log_activity` (
  `id_log` int(11) NOT NULL,
  `id_user` int(11) DEFAULT NULL,
  `waktu_login` datetime DEFAULT NULL,
  `waktu_logout` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `log_activity_barang`
--

CREATE TABLE `log_activity_barang` (
  `id` int(11) NOT NULL,
  `tanggal` datetime DEFAULT current_timestamp(),
  `user` varchar(50) DEFAULT NULL,
  `aktivitas` varchar(50) DEFAULT NULL,
  `kode_barang` varchar(20) DEFAULT NULL,
  `nama_barang` varchar(100) DEFAULT NULL,
  `jumlah` int(11) DEFAULT NULL,
  `detail` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `log_activity_barang`
--

INSERT INTO `log_activity_barang` (`id`, `tanggal`, `user`, `aktivitas`, `kode_barang`, `nama_barang`, `jumlah`, `detail`) VALUES
(1, '2026-04-20 21:42:53', 'kasir1', 'tambah', 'B002', 'Buku', 2, 'Tambah barang ke keranjang'),
(2, '2026-04-20 21:42:57', 'kasir1', 'hapus', 'B002', 'Buku', 2, 'Hapus barang dari keranjang'),
(3, '2026-04-20 22:05:14', 'kasir1', 'tambah', 'B003', 'Penghapus', 2, 'Tambah barang ke keranjang'),
(4, '2026-04-20 22:06:28', 'kasir1', 'tambah', 'B002', 'Buku', 2, 'Tambah barang ke keranjang'),
(5, '2026-04-20 22:09:44', 'kasir1', 'tambah', 'B002', 'Buku', 2, 'Tambah barang ke keranjang'),
(6, '2026-04-20 22:09:49', 'kasir1', 'transaksi', 'B002', 'Buku', 2, 'Transaksi ID: 17'),
(7, '2026-04-20 22:15:25', 'kasir1', 'tambah', 'B002', 'Buku', 1, 'Tambah barang ke keranjang'),
(8, '2026-04-20 22:15:31', 'kasir1', 'transaksi', 'B002', 'Buku', 1, 'Transaksi ID: 18'),
(9, '2026-04-20 22:48:29', 'kasir1', 'tambah', 'B001', 'Pensil', 2, 'Tambah barang ke keranjang'),
(10, '2026-04-20 22:48:35', 'kasir1', 'hapus', 'B001', 'Pensil', 2, 'Hapus barang dari keranjang'),
(11, '2026-04-20 22:48:36', 'kasir1', 'tambah', 'B001', 'Pensil', 2, 'Tambah barang ke keranjang'),
(12, '2026-04-20 22:48:41', 'kasir1', 'transaksi', 'B001', 'Pensil', 2, 'Transaksi ID: 19');

-- --------------------------------------------------------

--
-- Table structure for table `log_activity_login`
--

CREATE TABLE `log_activity_login` (
  `id` int(11) NOT NULL,
  `tanggal` datetime DEFAULT current_timestamp(),
  `user` varchar(50) DEFAULT NULL,
  `aktivitas` varchar(50) DEFAULT NULL,
  `status` enum('berhasil','gagal') DEFAULT NULL,
  `keterangan` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `log_activity_login`
--

INSERT INTO `log_activity_login` (`id`, `tanggal`, `user`, `aktivitas`, `status`, `keterangan`) VALUES
(1, '2026-04-20 22:04:36', 'admin', 'login', 'berhasil', 'Login berhasil sebagai admin'),
(2, '2026-04-20 22:09:35', 'admin', 'login', 'berhasil', 'Login berhasil sebagai admin'),
(3, '2026-04-20 22:15:11', 'admin', 'login', 'berhasil', 'Login berhasil sebagai admin'),
(4, '2026-04-20 22:35:03', 'admin', 'login', 'berhasil', 'Login berhasil sebagai admin'),
(5, '2026-04-20 22:47:38', 'admin', 'login', 'berhasil', 'Login berhasil sebagai admin'),
(6, '2026-04-20 22:52:14', 'admin', 'login', 'berhasil', 'Login berhasil sebagai admin'),
(7, '2026-04-20 22:56:14', 'admin', 'login', 'berhasil', 'Login berhasil sebagai admin');

-- --------------------------------------------------------

--
-- Table structure for table `transaksi`
--

CREATE TABLE `transaksi` (
  `id_transaksi` int(11) NOT NULL,
  `tanggal` datetime DEFAULT current_timestamp(),
  `total_harga` decimal(10,2) DEFAULT NULL,
  `uang_bayar` decimal(10,2) DEFAULT NULL,
  `kembalian` decimal(10,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaksi`
--

INSERT INTO `transaksi` (`id_transaksi`, `tanggal`, `total_harga`, `uang_bayar`, `kembalian`) VALUES
(4, '2026-04-20 13:54:39', 30000.00, 50000.00, 20000.00),
(5, '2026-04-20 13:56:43', 40000.00, 40000.00, 0.00),
(6, '2026-04-20 14:03:38', 20000.00, 50000.00, 30000.00),
(7, '2026-04-20 14:59:48', 200000.00, 200000.00, 0.00),
(8, '2026-04-20 16:55:02', 10000.00, 20000.00, 10000.00),
(9, '2026-04-20 17:52:23', 50000.00, 100000.00, 50000.00),
(10, '2026-04-20 18:02:36', 50000.00, 100000.00, 50000.00),
(11, '2026-04-20 18:19:50', 20000.00, 50000.00, 30000.00),
(12, '2026-04-20 18:47:01', 100000.00, 200000.00, 100000.00),
(13, '2026-04-20 21:23:52', 2000.00, 5000.00, 3000.00),
(14, '2026-04-20 22:05:24', 2000.00, 5000.00, 3000.00),
(15, '2026-04-20 22:05:28', 2000.00, 5000.00, 3000.00),
(16, '2026-04-20 22:06:37', 10000.00, 20000.00, 10000.00),
(17, '2026-04-20 22:09:49', 10000.00, 20000.00, 10000.00),
(18, '2026-04-20 22:15:31', 5000.00, 10000.00, 5000.00),
(19, '2026-04-20 22:48:41', 4000.00, 5000.00, 1000.00);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id_user` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `role` enum('admin','kasir') DEFAULT 'kasir'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id_user`, `username`, `password`, `role`) VALUES
(1, 'admin', 'admin123', 'admin');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `barang`
--
ALTER TABLE `barang`
  ADD PRIMARY KEY (`id_barang`),
  ADD UNIQUE KEY `kode_barang` (`kode_barang`);

--
-- Indexes for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD PRIMARY KEY (`id_detail`),
  ADD KEY `id_transaksi` (`id_transaksi`),
  ADD KEY `kode_barang` (`kode_barang`);

--
-- Indexes for table `log_activity`
--
ALTER TABLE `log_activity`
  ADD PRIMARY KEY (`id_log`),
  ADD KEY `id_user` (`id_user`);

--
-- Indexes for table `log_activity_barang`
--
ALTER TABLE `log_activity_barang`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `log_activity_login`
--
ALTER TABLE `log_activity_login`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`id_transaksi`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id_user`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `barang`
--
ALTER TABLE `barang`
  MODIFY `id_barang` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  MODIFY `id_detail` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- AUTO_INCREMENT for table `log_activity`
--
ALTER TABLE `log_activity`
  MODIFY `id_log` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `log_activity_barang`
--
ALTER TABLE `log_activity_barang`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `log_activity_login`
--
ALTER TABLE `log_activity_login`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `transaksi`
--
ALTER TABLE `transaksi`
  MODIFY `id_transaksi` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD CONSTRAINT `detail_transaksi_ibfk_1` FOREIGN KEY (`id_transaksi`) REFERENCES `transaksi` (`id_transaksi`),
  ADD CONSTRAINT `detail_transaksi_ibfk_2` FOREIGN KEY (`kode_barang`) REFERENCES `barang` (`kode_barang`);

--
-- Constraints for table `log_activity`
--
ALTER TABLE `log_activity`
  ADD CONSTRAINT `log_activity_ibfk_1` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

CREATE TABLE `admin` (
  `id_admin` int NOT NULL,
  `username` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `password_hash` char(64) COLLATE utf8mb4_general_ci NOT NULL,
  `nama` varchar(100) COLLATE utf8mb4_general_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `admin` (`id_admin`, `username`, `password_hash`, `nama`) VALUES
(1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Admin Dekanat');

CREATE TABLE `detail_peminjaman` (
  `id_detail` int NOT NULL,
  `id_peminjaman` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `kode_ruangan` varchar(10) COLLATE utf8mb4_general_ci NOT NULL,
  `tanggal` date NOT NULL,
  `slot_mulai` tinyint NOT NULL,
  `durasi_sks` tinyint NOT NULL,
  `jumlah_peserta` int NOT NULL
) ;

CREATE TABLE `jenis_kebutuhan` (
  `id_jenis_kebutuhan` int NOT NULL,
  `nama` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `nama_singkat` varchar(30) COLLATE utf8mb4_general_ci NOT NULL,
  `label_kegiatan` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `ikon` varchar(20) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'flag',
  `wajib_surat` tinyint(1) NOT NULL DEFAULT '0',
  `perlu_verifikasi` tinyint(1) NOT NULL DEFAULT '0'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `jenis_kebutuhan` (`id_jenis_kebutuhan`, `nama`, `nama_singkat`, `label_kegiatan`, `ikon`, `wajib_surat`, `perlu_verifikasi`) VALUES
(1, 'PERKULIAHAN', 'Kuliah', 'Nama mata kuliah', 'book', 0, 0),
(2, 'PRAKTIKUM', 'Praktikum', 'Nama praktikum', 'flask', 0, 0),
(3, 'RAPAT', 'Rapat', 'Agenda rapat', 'people', 1, 1),
(4, 'ORGANISASI', 'Organisasi', 'Nama kegiatan', 'flag', 1, 1);

CREATE TABLE `jenis_ruangan` (
  `id_jenis_ruangan` int NOT NULL,
  `nama` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `min_peserta` int NOT NULL,
  `maks_peserta` int NOT NULL,
  `khusus_dosen_staf` tinyint(1) NOT NULL DEFAULT '0',
  `keterangan` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL
) ;

INSERT INTO `jenis_ruangan` (`id_jenis_ruangan`, `nama`, `min_peserta`, `maks_peserta`, `khusus_dosen_staf`, `keterangan`) VALUES
(1, 'Ruang Kelas', 1, 32, 0, 'Ruang 1.1-1.4, 2.1-2.5, 3.1-3.3'),
(2, 'Ruang Rapat', 1, 40, 1, 'Ruang Senat, khusus dosen dan staf'),
(3, 'Laboratorium', 33, 60, 0, 'Labkom 1 dan Labkom 2');

CREATE TABLE `jenis_ruangan_kebutuhan` (
  `id_jenis_ruangan` int NOT NULL,
  `id_jenis_kebutuhan` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `jenis_ruangan_kebutuhan` (`id_jenis_ruangan`, `id_jenis_kebutuhan`) VALUES
(1, 1),
(1, 2),
(3, 2),
(1, 3),
(2, 3),
(3, 3),
(1, 4),
(3, 4);

CREATE TABLE `peminjaman` (
  `id_peminjaman` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `nim_nip` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `id_jenis_kebutuhan` int NOT NULL,
  `nama_kegiatan` varchar(150) COLLATE utf8mb4_general_ci NOT NULL,
  `file_surat` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `status` enum('MENUNGGU','DISETUJUI','DITOLAK','DIBATALKAN') COLLATE utf8mb4_general_ci NOT NULL,
  `catatan_admin` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `diajukan_pada` datetime NOT NULL,
  `id_admin` int DEFAULT NULL,
  `diputuskan_pada` datetime DEFAULT NULL,
  `dibatalkan_pada` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `pengguna` (
  `nim_nip` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `nama` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `peran` enum('MAHASISWA','DOSEN','STAFF') COLLATE utf8mb4_general_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `password_hash` char(64) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT '1',
  `dibuat_pada` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `ruangan` (
  `kode_ruangan` varchar(10) COLLATE utf8mb4_general_ci NOT NULL,
  `nama` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `lantai` tinyint NOT NULL,
  `id_jenis_ruangan` int NOT NULL,
  `fasilitas` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `urutan` tinyint NOT NULL DEFAULT '0'
) ;

INSERT INTO `ruangan` (`kode_ruangan`, `nama`, `lantai`, `id_jenis_ruangan`, `fasilitas`, `urutan`) VALUES
('1.1', 'Ruang 1.1', 1, 1, 'Proyektor, AC, papan tulis', 1),
('1.2', 'Ruang 1.2', 1, 1, 'Proyektor, AC, papan tulis', 2),
('1.3', 'Ruang 1.3', 1, 1, 'Proyektor, AC, papan tulis', 3),
('1.4', 'Ruang 1.4', 1, 1, 'Proyektor, AC, papan tulis', 4),
('2.1', 'Ruang 2.1', 2, 1, 'Proyektor, AC, papan tulis', 1),
('2.2', 'Ruang 2.2', 2, 1, 'Proyektor, AC, papan tulis', 2),
('2.3', 'Ruang 2.3', 2, 1, 'Proyektor, AC, papan tulis', 3),
('2.4', 'Ruang 2.4', 2, 1, 'Proyektor, AC, papan tulis', 4),
('2.5', 'Ruang 2.5', 2, 1, 'Proyektor, AC, papan tulis', 5),
('3.1', 'Ruang 3.1', 3, 1, 'Proyektor, AC, papan tulis', 1),
('3.2', 'Ruang 3.2', 3, 1, 'Proyektor, AC, papan tulis', 2),
('3.3', 'Ruang 3.3', 3, 1, 'Proyektor, AC, papan tulis', 3),
('LAB1', 'Labkom 1', 3, 3, '60 PC, proyektor, AC', 4),
('LAB2', 'Labkom 2', 3, 3, '60 PC, proyektor, AC', 5),
('SENAT', 'Ruang Senat', 1, 2, 'Meja rapat, proyektor, sound system, AC', 5);

ALTER TABLE `admin`
  ADD PRIMARY KEY (`id_admin`),
  ADD UNIQUE KEY `username` (`username`);

ALTER TABLE `detail_peminjaman`
  ADD PRIMARY KEY (`id_detail`),
  ADD KEY `id_peminjaman` (`id_peminjaman`),
  ADD KEY `idx_jadwal` (`kode_ruangan`,`tanggal`);

ALTER TABLE `jenis_kebutuhan`
  ADD PRIMARY KEY (`id_jenis_kebutuhan`),
  ADD UNIQUE KEY `nama` (`nama`);

ALTER TABLE `jenis_ruangan`
  ADD PRIMARY KEY (`id_jenis_ruangan`),
  ADD UNIQUE KEY `nama` (`nama`);

ALTER TABLE `jenis_ruangan_kebutuhan`
  ADD PRIMARY KEY (`id_jenis_ruangan`,`id_jenis_kebutuhan`),
  ADD KEY `id_jenis_kebutuhan` (`id_jenis_kebutuhan`);

ALTER TABLE `peminjaman`
  ADD PRIMARY KEY (`id_peminjaman`),
  ADD KEY `nim_nip` (`nim_nip`),
  ADD KEY `id_jenis_kebutuhan` (`id_jenis_kebutuhan`),
  ADD KEY `id_admin` (`id_admin`);

ALTER TABLE `pengguna`
  ADD PRIMARY KEY (`nim_nip`),
  ADD UNIQUE KEY `email` (`email`);

ALTER TABLE `ruangan`
  ADD PRIMARY KEY (`kode_ruangan`),
  ADD UNIQUE KEY `nama` (`nama`),
  ADD KEY `id_jenis_ruangan` (`id_jenis_ruangan`);

ALTER TABLE `admin`
  MODIFY `id_admin` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

ALTER TABLE `detail_peminjaman`
  MODIFY `id_detail` int NOT NULL AUTO_INCREMENT;

ALTER TABLE `jenis_kebutuhan`
  MODIFY `id_jenis_kebutuhan` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

ALTER TABLE `jenis_ruangan`
  MODIFY `id_jenis_ruangan` int NOT NULL AUTO_INCREMENT;

ALTER TABLE `detail_peminjaman`
  ADD CONSTRAINT `detail_peminjaman_ibfk_1` FOREIGN KEY (`id_peminjaman`) REFERENCES `peminjaman` (`id_peminjaman`) ON DELETE CASCADE,
  ADD CONSTRAINT `detail_peminjaman_ibfk_2` FOREIGN KEY (`kode_ruangan`) REFERENCES `ruangan` (`kode_ruangan`);

ALTER TABLE `jenis_ruangan_kebutuhan`
  ADD CONSTRAINT `jenis_ruangan_kebutuhan_ibfk_1` FOREIGN KEY (`id_jenis_ruangan`) REFERENCES `jenis_ruangan` (`id_jenis_ruangan`) ON DELETE CASCADE,
  ADD CONSTRAINT `jenis_ruangan_kebutuhan_ibfk_2` FOREIGN KEY (`id_jenis_kebutuhan`) REFERENCES `jenis_kebutuhan` (`id_jenis_kebutuhan`) ON DELETE CASCADE;

ALTER TABLE `peminjaman`
  ADD CONSTRAINT `peminjaman_ibfk_1` FOREIGN KEY (`nim_nip`) REFERENCES `pengguna` (`nim_nip`),
  ADD CONSTRAINT `peminjaman_ibfk_2` FOREIGN KEY (`id_jenis_kebutuhan`) REFERENCES `jenis_kebutuhan` (`id_jenis_kebutuhan`),
  ADD CONSTRAINT `peminjaman_ibfk_3` FOREIGN KEY (`id_admin`) REFERENCES `admin` (`id_admin`);

ALTER TABLE `ruangan`
  ADD CONSTRAINT `ruangan_ibfk_1` FOREIGN KEY (`id_jenis_ruangan`) REFERENCES `jenis_ruangan` (`id_jenis_ruangan`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

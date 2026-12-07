package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.DetailPeminjaman;
import model.Peminjaman;

public class PeminjamanDAO {
    public record BarisRiwayat(String idPeminjaman, String namaRuangan, String keperluan,
                               LocalDate tanggal, int slotMulai, int durasiSks, String status) {}

    public List<BarisRiwayat> riwayatPeminjam(String nimNip, int batas) throws SQLException {
        String sql = "SELECT p.id_peminjaman, r.nama AS ruang, k.nama_singkat, d.tanggal, "
                   + "d.slot_mulai, d.durasi_sks, p.status "
                   + "FROM peminjaman p "
                   + "JOIN jenis_kebutuhan k   ON k.id_jenis_kebutuhan = p.id_jenis_kebutuhan "
                   + "JOIN detail_peminjaman d ON d.id_peminjaman = p.id_peminjaman "
                   + "JOIN ruangan r           ON r.kode_ruangan = d.kode_ruangan "
                   + "WHERE p.nim_nip = ? "
                   + "ORDER BY p.diajukan_pada DESC, d.tanggal, d.slot_mulai"
                   + (batas > 0 ? " LIMIT ?" : "");

        List<BarisRiwayat> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nimNip);
            if (batas > 0) ps.setInt(2, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new BarisRiwayat(
                            rs.getString("id_peminjaman"),
                            rs.getString("ruang"),
                            rs.getString("nama_singkat"),
                            rs.getObject("tanggal", LocalDate.class),
                            rs.getInt("slot_mulai"),
                            rs.getInt("durasi_sks"),
                            rs.getString("status")));
                }
            }
        }
        return hasil;
    }

    public String idTerakhir(Connection conn, String awalan) throws SQLException {
        String sql = "SELECT id_peminjaman FROM peminjaman WHERE id_peminjaman LIKE ? "
                   + "ORDER BY id_peminjaman DESC LIMIT 1 FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public void simpan(Connection conn, String idPeminjaman, String nimNip, int idJenisKebutuhan,
                       String namaKegiatan, String fileSurat, String status,
                       LocalDateTime diajukanPada, LocalDateTime diputuskanPada) throws SQLException {
        String sql = "INSERT INTO peminjaman (id_peminjaman, nim_nip, id_jenis_kebutuhan, "
                   + "nama_kegiatan, file_surat, status, diajukan_pada, diputuskan_pada) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPeminjaman);
            ps.setString(2, nimNip);
            ps.setInt(3, idJenisKebutuhan);
            ps.setString(4, namaKegiatan);
            ps.setString(5, fileSurat);
            ps.setString(6, status);
            ps.setTimestamp(7, Timestamp.valueOf(diajukanPada));
            if (diputuskanPada != null) {
                ps.setTimestamp(8, Timestamp.valueOf(diputuskanPada));
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }
            ps.executeUpdate();
        }
    }

    public record Statistik(int ruangan, int menunggu, int disetujui, int pengguna) {}

    public Statistik statistik() throws SQLException {
        String sql = "SELECT "
                   + "(SELECT COUNT(*) FROM ruangan) AS ruangan, "
                   + "(SELECT COUNT(*) FROM peminjaman WHERE status = 'MENUNGGU') AS menunggu, "
                   + "(SELECT COUNT(*) FROM peminjaman WHERE status = 'DISETUJUI') AS disetujui, "
                   + "(SELECT COUNT(*) FROM pengguna WHERE aktif = 1) AS pengguna";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new Statistik(rs.getInt("ruangan"), rs.getInt("menunggu"),
                                 rs.getInt("disetujui"), rs.getInt("pengguna"));
        }
    }

    public record JumlahStatus(int menunggu, int disetujui, int ditolak) {}

    public JumlahStatus hitungStatusPeminjam(String nimNip) throws SQLException {
        String sql = "SELECT "
                   + "SUM(status = 'MENUNGGU') AS menunggu, "
                   + "SUM(status = 'DISETUJUI') AS disetujui, "
                   + "SUM(status = 'DITOLAK') AS ditolak "
                   + "FROM peminjaman WHERE nim_nip = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nimNip);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new JumlahStatus(rs.getInt("menunggu"), rs.getInt("disetujui"),
                                        rs.getInt("ditolak"));
            }
        }
    }

    public List<Peminjaman> daftarPengajuan(String status, int batas) throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.nim_nip, u.nama AS nama_peminjam, u.peran, "
                   + "k.nama_singkat, p.nama_kegiatan, p.file_surat, p.status, p.catatan_admin, p.diajukan_pada "
                   + "FROM peminjaman p "
                   + "JOIN pengguna u        ON u.nim_nip = p.nim_nip "
                   + "JOIN jenis_kebutuhan k ON k.id_jenis_kebutuhan = p.id_jenis_kebutuhan "
                   + (status != null ? "WHERE p.status = ? " : "")
                   + "ORDER BY COALESCE(p.diputuskan_pada, p.diajukan_pada) DESC, p.diajukan_pada DESC"
                   + (batas > 0 ? " LIMIT ?" : "");

        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            if (status != null) ps.setString(i++, status);
            if (batas > 0) ps.setInt(i, batas);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp diajukan = rs.getTimestamp("diajukan_pada");
                    hasil.add(new Peminjaman(
                            rs.getString("id_peminjaman"),
                            rs.getString("nim_nip"),
                            rs.getString("nama_peminjam"),
                            rs.getString("peran"),
                            rs.getString("nama_singkat"),
                            rs.getString("nama_kegiatan"),
                            rs.getString("file_surat"),
                            rs.getString("status"),
                            rs.getString("catatan_admin"),
                            diajukan == null ? null : diajukan.toLocalDateTime()));
                }
            }

            DetailPeminjamanDAO detailDAO = new DetailPeminjamanDAO();
            for (Peminjaman p : hasil) {
                List<DetailPeminjaman> detail = detailDAO.byPeminjaman(conn, p.getIdPeminjaman());
                p.setDetailList(detail);
            }
        }
        return hasil;
    }

    public int simpanKeputusan(String idPeminjaman, String statusBaru, String catatanAdmin, int idAdmin)
            throws SQLException {
        String sql = "UPDATE peminjaman SET status = ?, catatan_admin = ?, id_admin = ?, diputuskan_pada = NOW() "
                   + "WHERE id_peminjaman = ? AND status = 'MENUNGGU'";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setString(2, catatanAdmin);
            ps.setInt(3, idAdmin);
            ps.setString(4, idPeminjaman);
            return ps.executeUpdate();
        }
    }

    public int batalkan(String idPeminjaman, String nimNip) throws SQLException {
        String sql = "UPDATE peminjaman p SET p.status = 'DIBATALKAN' "
                   + "WHERE p.id_peminjaman = ? AND p.nim_nip = ? "
                   + "AND p.status IN ('MENUNGGU', 'DISETUJUI') "
                   + "AND NOT EXISTS (SELECT 1 FROM detail_peminjaman d "
                   + "WHERE d.id_peminjaman = p.id_peminjaman AND d.tanggal < CURDATE())";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPeminjaman);
            ps.setString(2, nimNip);
            return ps.executeUpdate();
        }
    }

    public record BarisLaporan(String idPeminjaman, String namaPeminjam, String jenisRuangan,
                               String namaRuangan, String namaKegiatan, LocalDate tanggal,
                               int slotMulai, int durasiSks, String status) {}

    public List<BarisLaporan> laporan() throws SQLException {
        String sql = "SELECT p.id_peminjaman, u.nama AS nama_peminjam, jr.nama AS jenis_ruangan, "
                   + "r.nama AS nama_ruangan, p.nama_kegiatan, d.tanggal, d.slot_mulai, d.durasi_sks, p.status "
                   + "FROM peminjaman p "
                   + "JOIN pengguna u          ON u.nim_nip = p.nim_nip "
                   + "JOIN detail_peminjaman d ON d.id_peminjaman = p.id_peminjaman "
                   + "LEFT JOIN ruangan r      ON r.kode_ruangan = d.kode_ruangan "
                   + "LEFT JOIN jenis_ruangan jr ON jr.id_jenis_ruangan = r.id_jenis_ruangan "
                   + "ORDER BY d.tanggal DESC, d.slot_mulai DESC";
        List<BarisLaporan> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new BarisLaporan(
                        rs.getString("id_peminjaman"),
                        rs.getString("nama_peminjam"),
                        rs.getString("jenis_ruangan"),
                        rs.getString("nama_ruangan"),
                        rs.getString("nama_kegiatan"),
                        rs.getObject("tanggal", LocalDate.class),
                        rs.getInt("slot_mulai"),
                        rs.getInt("durasi_sks"),
                        rs.getString("status")));
            }
        }
        return hasil;
    }
}

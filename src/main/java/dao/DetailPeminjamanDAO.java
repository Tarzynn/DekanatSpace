package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.DetailPeminjaman;
import model.JadwalPinjam;

public class DetailPeminjamanDAO {
    public record SlotTerpakai(String kodeRuangan, int slotMulai, int durasiSks, String status) {}

    private static final String STATUS_AKTIF = "p.status IN ('MENUNGGU', 'DISETUJUI')";

    public List<SlotTerpakai> slotTerpakai(LocalDate tanggal) throws SQLException {
        String sql = "SELECT d.kode_ruangan, d.slot_mulai, d.durasi_sks, p.status "
                   + "FROM detail_peminjaman d "
                   + "JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                   + "WHERE d.tanggal = ? AND " + STATUS_AKTIF;
        List<SlotTerpakai> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new SlotTerpakai(
                            rs.getString("kode_ruangan"),
                            rs.getInt("slot_mulai"),
                            rs.getInt("durasi_sks"),
                            rs.getString("status")));
                }
            }
        }
        return hasil;
    }

    public boolean adaBentrok(JadwalPinjam j) throws SQLException {
        try (Connection conn = KoneksiDB.getKoneksi()) {
            return adaBentrok(conn, j);
        }
    }

    public boolean adaBentrok(Connection conn, JadwalPinjam j) throws SQLException {
        String sql = "SELECT COUNT(*) FROM detail_peminjaman d "
                   + "JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                   + "WHERE d.kode_ruangan = ? AND d.tanggal = ? AND " + STATUS_AKTIF + " "
                   + "AND d.slot_mulai <= ? AND d.slot_mulai + d.durasi_sks - 1 >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, j.ruangan().getKodeRuangan());
            ps.setObject(2, j.tanggal());
            ps.setInt(3, j.slotAkhir());
            ps.setInt(4, j.slotMulai());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void simpan(Connection conn, String idPeminjaman, List<JadwalPinjam> daftar) throws SQLException {
        String sql = "INSERT INTO detail_peminjaman (id_peminjaman, kode_ruangan, tanggal, "
                   + "slot_mulai, durasi_sks, jumlah_peserta) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (JadwalPinjam j : daftar) {
                ps.setString(1, idPeminjaman);
                ps.setString(2, j.ruangan().getKodeRuangan());
                ps.setObject(3, j.tanggal());
                ps.setInt(4, j.slotMulai());
                ps.setInt(5, j.sks());
                ps.setInt(6, j.peserta());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<DetailPeminjaman> byPeminjaman(Connection conn, String idPeminjaman) throws SQLException {
        String sql = "SELECT d.id_detail, d.id_peminjaman, d.kode_ruangan, r.nama AS nama_ruangan, "
                   + "d.tanggal, d.slot_mulai, d.durasi_sks, d.jumlah_peserta "
                   + "FROM detail_peminjaman d "
                   + "JOIN ruangan r ON r.kode_ruangan = d.kode_ruangan "
                   + "WHERE d.id_peminjaman = ? ORDER BY d.tanggal, d.slot_mulai";
        List<DetailPeminjaman> hasil = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new DetailPeminjaman(
                            rs.getInt("id_detail"),
                            rs.getString("id_peminjaman"),
                            rs.getString("kode_ruangan"),
                            rs.getString("nama_ruangan"),
                            rs.getObject("tanggal", LocalDate.class),
                            rs.getInt("slot_mulai"),
                            rs.getInt("durasi_sks"),
                            rs.getInt("jumlah_peserta")));
                }
            }
        }
        return hasil;
    }
}

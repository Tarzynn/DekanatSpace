package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import model.JenisRuangan;

public class JenisRuanganDAO {
    public Map<Integer, JenisRuangan> semua() throws SQLException {
        try (Connection conn = KoneksiDB.getKoneksi()) {
            Map<Integer, Set<Integer>> izin = kegiatanDiizinkan(conn);

            String sql = "SELECT id_jenis_ruangan, nama, min_peserta, maks_peserta, "
                       + "khusus_dosen_staf, keterangan FROM jenis_ruangan";
            Map<Integer, JenisRuangan> hasil = new HashMap<>();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_jenis_ruangan");
                    hasil.put(id, new JenisRuangan(
                            id,
                            rs.getString("nama"),
                            rs.getInt("min_peserta"),
                            rs.getInt("maks_peserta"),
                            rs.getBoolean("khusus_dosen_staf"),
                            rs.getString("keterangan"),
                            izin.getOrDefault(id, Set.of())));
                }
            }
            return hasil;
        }
    }

    private Map<Integer, Set<Integer>> kegiatanDiizinkan(Connection conn) throws SQLException {
        String sql = "SELECT id_jenis_ruangan, id_jenis_kebutuhan FROM jenis_ruangan_kebutuhan";
        Map<Integer, Set<Integer>> izin = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                izin.computeIfAbsent(rs.getInt("id_jenis_ruangan"), k -> new HashSet<>())
                    .add(rs.getInt("id_jenis_kebutuhan"));
            }
        }
        return izin;
    }

    public void tambah(JenisRuangan j) throws SQLException {
        String sql = "INSERT INTO jenis_ruangan (nama, min_peserta, maks_peserta, khusus_dosen_staf, keterangan) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getKoneksi()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, j.getNama());
                ps.setInt(2, j.getMinPeserta());
                ps.setInt(3, j.getMaksPeserta());
                ps.setBoolean(4, j.isKhususDosenStaf());
                ps.setString(5, j.getKeterangan());
                ps.executeUpdate();

                int idBaru;
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    idBaru = rs.getInt(1);
                }
                simpanIzin(conn, idBaru, j.getIdKebutuhanDiizinkan());
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void ubah(JenisRuangan j) throws SQLException {
        String sql = "UPDATE jenis_ruangan SET nama = ?, min_peserta = ?, maks_peserta = ?, "
                   + "khusus_dosen_staf = ?, keterangan = ? WHERE id_jenis_ruangan = ?";
        try (Connection conn = KoneksiDB.getKoneksi()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 PreparedStatement psHapusIzin = conn.prepareStatement(
                         "DELETE FROM jenis_ruangan_kebutuhan WHERE id_jenis_ruangan = ?")) {
                ps.setString(1, j.getNama());
                ps.setInt(2, j.getMinPeserta());
                ps.setInt(3, j.getMaksPeserta());
                ps.setBoolean(4, j.isKhususDosenStaf());
                ps.setString(5, j.getKeterangan());
                ps.setInt(6, j.getId());
                ps.executeUpdate();

                psHapusIzin.setInt(1, j.getId());
                psHapusIzin.executeUpdate();
                simpanIzin(conn, j.getId(), j.getIdKebutuhanDiizinkan());
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void hapus(int idJenisRuangan) throws SQLException {
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM jenis_ruangan WHERE id_jenis_ruangan = ?")) {
            ps.setInt(1, idJenisRuangan);
            ps.executeUpdate();
        }
    }

    private void simpanIzin(Connection conn, int idJenisRuangan, Set<Integer> idKebutuhan) throws SQLException {
        String sql = "INSERT INTO jenis_ruangan_kebutuhan (id_jenis_ruangan, id_jenis_kebutuhan) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int idK : idKebutuhan) {
                ps.setInt(1, idJenisRuangan);
                ps.setInt(2, idK);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}

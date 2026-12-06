package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
}

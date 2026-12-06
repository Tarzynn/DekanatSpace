package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.JenisKebutuhan;

public class JenisKebutuhanDAO {
    public List<JenisKebutuhan> semua() throws SQLException {
        String sql = "SELECT id_jenis_kebutuhan, nama, nama_singkat, label_kegiatan, ikon, "
                   + "wajib_surat, perlu_verifikasi FROM jenis_kebutuhan ORDER BY id_jenis_kebutuhan";
        List<JenisKebutuhan> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new JenisKebutuhan(
                        rs.getInt("id_jenis_kebutuhan"),
                        rs.getString("nama"),
                        rs.getString("nama_singkat"),
                        rs.getString("label_kegiatan"),
                        rs.getString("ikon"),
                        rs.getBoolean("wajib_surat"),
                        rs.getBoolean("perlu_verifikasi")));
            }
        }
        return hasil;
    }
}

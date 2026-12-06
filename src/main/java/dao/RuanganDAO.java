package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import model.JenisRuangan;
import model.Ruangan;

public class RuanganDAO {
    private final JenisRuanganDAO jenisRuanganDAO = new JenisRuanganDAO();

    public List<Ruangan> semua() throws SQLException {
        Map<Integer, JenisRuangan> jenis = jenisRuanganDAO.semua();

        String sql = "SELECT kode_ruangan, nama, lantai, id_jenis_ruangan, fasilitas, urutan "
                   + "FROM ruangan ORDER BY lantai, urutan, nama";
        List<Ruangan> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Ruangan(
                        rs.getString("kode_ruangan"),
                        rs.getString("nama"),
                        rs.getInt("lantai"),
                        jenis.get(rs.getInt("id_jenis_ruangan")),
                        rs.getString("fasilitas"),
                        rs.getInt("urutan")));
            }
        }
        return hasil;
    }

    public void tambah(Ruangan r) throws SQLException {
        String sql = "INSERT INTO ruangan (kode_ruangan, nama, lantai, id_jenis_ruangan, fasilitas, urutan) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getKodeRuangan());
            ps.setString(2, r.getNamaRuangan());
            ps.setInt(3, r.getLantai());
            ps.setInt(4, r.getIdJenisRuangan());
            ps.setString(5, r.getFasilitas());
            ps.setInt(6, r.getUrutan());
            ps.executeUpdate();
        }
    }

    public void ubah(Ruangan r) throws SQLException {
        String sql = "UPDATE ruangan SET nama = ?, lantai = ?, id_jenis_ruangan = ?, fasilitas = ?, urutan = ? "
                   + "WHERE kode_ruangan = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getNamaRuangan());
            ps.setInt(2, r.getLantai());
            ps.setInt(3, r.getIdJenisRuangan());
            ps.setString(4, r.getFasilitas());
            ps.setInt(5, r.getUrutan());
            ps.setString(6, r.getKodeRuangan());
            ps.executeUpdate();
        }
    }

    public void hapus(String kodeRuangan) throws SQLException {
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM ruangan WHERE kode_ruangan = ?")) {
            ps.setString(1, kodeRuangan);
            ps.executeUpdate();
        }
    }

    public int urutanBerikutnya(int lantai) throws SQLException {
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COALESCE(MAX(urutan), 0) + 1 FROM ruangan WHERE lantai = ?")) {
            ps.setInt(1, lantai);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}

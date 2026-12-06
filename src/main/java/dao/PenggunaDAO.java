package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Pengguna;

public class PenggunaDAO {
    public record DataPengguna(String nimNip, String nama, String peran, String email,
                               String passwordHash, boolean aktif) {}

    public DataPengguna cariByNimNip(String nimNip) throws SQLException {
        String sql = "SELECT nim_nip, nama, peran, email, password_hash, aktif "
                   + "FROM pengguna WHERE nim_nip = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nimNip);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new DataPengguna(
                        rs.getString("nim_nip"),
                        rs.getString("nama"),
                        rs.getString("peran"),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        rs.getBoolean("aktif"));
            }
        }
    }

    public List<Pengguna> semua() throws SQLException {
        String sql = "SELECT nim_nip, nama, email, peran, aktif FROM pengguna ORDER BY dibuat_pada DESC, nama";
        List<Pengguna> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Pengguna(
                        rs.getString("nim_nip"),
                        rs.getString("nama"),
                        rs.getString("email"),
                        rs.getString("peran"),
                        rs.getBoolean("aktif")));
            }
        }
        return hasil;
    }

    public void tambah(Pengguna p, String passwordHash) throws SQLException {
        String sql = "INSERT INTO pengguna (nim_nip, nama, email, peran, password_hash, aktif) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNimNip());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getPeran());
            ps.setString(5, passwordHash);
            ps.setBoolean(6, p.isAktif());
            ps.executeUpdate();
        }
    }

    public void ubah(Pengguna p, String passwordHashBaru) throws SQLException {
        String sql = "UPDATE pengguna SET nama = ?, email = ?, peran = ?, aktif = ?"
                   + (passwordHashBaru != null ? ", password_hash = ?" : "")
                   + " WHERE nim_nip = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, p.getNama());
            ps.setString(i++, p.getEmail());
            ps.setString(i++, p.getPeran());
            ps.setBoolean(i++, p.isAktif());
            if (passwordHashBaru != null) ps.setString(i++, passwordHashBaru);
            ps.setString(i, p.getNimNip());
            ps.executeUpdate();
        }
    }

    public void hapus(String nimNip) throws SQLException {
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM pengguna WHERE nim_nip = ?")) {
            ps.setString(1, nimNip);
            ps.executeUpdate();
        }
    }
}

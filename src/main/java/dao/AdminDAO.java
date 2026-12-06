package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDAO {
    public record DataAdmin(int idAdmin, String username, String nama, String passwordHash) {}

    public DataAdmin cariByUsername(String username) throws SQLException {
        String sql = "SELECT id_admin, username, nama, password_hash FROM admin WHERE username = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new DataAdmin(
                        rs.getInt("id_admin"),
                        rs.getString("username"),
                        rs.getString("nama"),
                        rs.getString("password_hash"));
            }
        }
    }
}

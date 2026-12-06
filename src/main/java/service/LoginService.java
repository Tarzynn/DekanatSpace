package service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.HexFormat;

import dao.AdminDAO;
import dao.AdminDAO.DataAdmin;
import dao.PenggunaDAO;
import dao.PenggunaDAO.DataPengguna;
import exception.AkunNonaktifException;
import exception.AkunTidakTerdaftarException;
import exception.DatabaseException;
import exception.IsianKosongException;
import exception.LoginException;
import exception.PasswordBelumDiaturException;
import exception.PasswordSalahException;
import model.Admin;
import model.Peminjam;

public class LoginService {
    public enum HasilLogin { ADMIN, PEMINJAM }

    private final AdminDAO adminDAO = new AdminDAO();
    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    public HasilLogin masuk(String id, String password)
            throws IsianKosongException, LoginException, DatabaseException {
        id = id == null ? "" : id.trim();
        password = password == null ? "" : password;

        if (id.isEmpty())       throw new IsianKosongException("NIM / NIP");
        if (password.isEmpty()) throw new IsianKosongException("Password");

        String hash = sha256(password);

        try {
            DataAdmin admin = adminDAO.cariByUsername(id);
            if (admin != null) {
                if (!cocok(hash, admin.passwordHash())) throw new PasswordSalahException();
                Sesi.masuk(new Admin(admin.idAdmin(), admin.username(), admin.nama()));
                return HasilLogin.ADMIN;
            }

            DataPengguna p = penggunaDAO.cariByNimNip(id);
            if (p == null)                throw new AkunTidakTerdaftarException(id);
            if (!p.aktif())               throw new AkunNonaktifException();
            if (p.passwordHash() == null) throw new PasswordBelumDiaturException();
            if (!cocok(hash, p.passwordHash())) throw new PasswordSalahException();

            Sesi.masuk(Peminjam.buat(p.peran(), p.nimNip(), p.nama(), p.email()));
            return HasilLogin.PEMINJAM;
        } catch (SQLException e) {
            throw new DatabaseException("Tidak dapat terhubung ke database. Pastikan MySQL sudah berjalan.", e);
        }
    }

    private boolean cocok(String hash, String hashDb) {
        return hashDb != null && MessageDigest.isEqual(
                hash.getBytes(StandardCharsets.US_ASCII),
                hashDb.trim().toLowerCase().getBytes(StandardCharsets.US_ASCII));
    }

    public static String sha256(String teks) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(teks.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

package service;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import dao.PenggunaDAO;
import exception.DataDuplikatException;
import exception.DataTerpakaiException;
import exception.DatabaseException;
import exception.IsianKosongException;
import exception.IsianTidakValidException;
import exception.ValidasiException;
import model.Pengguna;

public class PenggunaService {
    public static final Set<String> PERAN = Set.of("MAHASISWA", "DOSEN", "STAFF");
    private static final int MIN_PASSWORD = 6;

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    public List<Pengguna> semuaPengguna() throws DatabaseException {
        try {
            return penggunaDAO.semua();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil data pengguna dari database.", e);
        }
    }

    public void tambahPengguna(String nimNip, String nama, String email, String peran,
                               boolean aktif, String password)
            throws ValidasiException, DatabaseException {
        validasi(nimNip, nama, email, peran);
        if (password == null || password.isEmpty()) {
            throw new IsianKosongException("Password");
        }
        validasiPassword(password);

        Pengguna p = new Pengguna(nimNip.trim(), nama.trim(), emailAtauNull(email), peran.toUpperCase(), aktif);
        try {
            penggunaDAO.tambah(p, LoginService.sha256(password));
        } catch (SQLException e) {
            if (ErrorMySQL.duplikat(e)) {
                throw new DataDuplikatException("NIM/NIP atau email sudah terdaftar.");
            }
            throw new DatabaseException("Gagal menyimpan data pengguna.", e);
        }
    }

    public void ubahPengguna(Pengguna lama, String nama, String email, String peran,
                             boolean aktif, String passwordBaru)
            throws ValidasiException, DatabaseException {
        validasi(lama.getNimNip(), nama, email, peran);
        String hashBaru = null;
        if (passwordBaru != null && !passwordBaru.isEmpty()) {
            validasiPassword(passwordBaru);
            hashBaru = LoginService.sha256(passwordBaru);
        }

        Pengguna p = new Pengguna(lama.getNimNip(), nama.trim(), emailAtauNull(email), peran.toUpperCase(), aktif);
        try {
            penggunaDAO.ubah(p, hashBaru);
        } catch (SQLException e) {
            if (ErrorMySQL.duplikat(e)) {
                throw new DataDuplikatException("Email sudah digunakan oleh pengguna lain.");
            }
            throw new DatabaseException("Gagal memperbarui data pengguna.", e);
        }
    }

    public void hapusPengguna(Pengguna p) throws DataTerpakaiException, DatabaseException {
        try {
            penggunaDAO.hapus(p.getNimNip());
        } catch (SQLException e) {
            if (ErrorMySQL.dipakaiTabelLain(e)) {
                throw new DataTerpakaiException(p.getNama()
                        + " sudah memiliki riwayat peminjaman, jadi tidak bisa dihapus. Nonaktifkan saja akunnya.");
            }
            throw new DatabaseException("Gagal menghapus pengguna dari database.", e);
        }
    }

    private void validasi(String nimNip, String nama, String email, String peran) throws ValidasiException {
        if (nimNip == null || nimNip.isBlank()) throw new IsianKosongException("NIM/NIP");
        if (nama == null || nama.isBlank())     throw new IsianKosongException("Nama");
        if (peran == null || peran.isBlank())   throw new IsianKosongException("Peran", "Pilih peran pengguna.");

        if (!nimNip.trim().matches("\\d+"))     throw new IsianTidakValidException("NIM/NIP hanya boleh berisi angka.");
        if (nimNip.trim().length() > 20)        throw new IsianTidakValidException("NIM/NIP maksimal 20 karakter.");
        if (nama.trim().length() > 100)         throw new IsianTidakValidException("Nama maksimal 100 karakter.");
        if (!PERAN.contains(peran.toUpperCase())) throw new IsianTidakValidException("Peran tidak dikenal: " + peran);

        String e = email == null ? "" : email.trim();
        if (e.length() > 100) throw new IsianTidakValidException("Email maksimal 100 karakter.");
        if (!e.isEmpty() && !e.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IsianTidakValidException("Format email tidak valid.");
        }
    }

    private void validasiPassword(String password) throws IsianTidakValidException {
        if (password.length() < MIN_PASSWORD) {
            throw new IsianTidakValidException("Password minimal " + MIN_PASSWORD + " karakter.");
        }
    }

    private String emailAtauNull(String email) {
        return email == null || email.isBlank() ? null : email.trim();
    }
}

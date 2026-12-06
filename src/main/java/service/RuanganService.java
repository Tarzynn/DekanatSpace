package service;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

import dao.JenisKebutuhanDAO;
import dao.JenisRuanganDAO;
import dao.RuanganDAO;
import exception.DataDuplikatException;
import exception.DataTerpakaiException;
import exception.DatabaseException;
import exception.IsianKosongException;
import exception.IsianTidakValidException;
import exception.ValidasiException;
import model.JenisKebutuhan;
import model.JenisRuangan;
import model.Ruangan;

public class RuanganService {
    private final JenisKebutuhanDAO jenisKebutuhanDAO = new JenisKebutuhanDAO();
    private final JenisRuanganDAO jenisRuanganDAO = new JenisRuanganDAO();
    private final RuanganDAO ruanganDAO = new RuanganDAO();

    public List<JenisKebutuhan> semuaJenisKebutuhan() throws DatabaseException {
        try {
            return jenisKebutuhanDAO.semua();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat jenis kegiatan dari database.", e);
        }
    }

    public List<JenisRuangan> semuaJenisRuangan() throws DatabaseException {
        try {
            return jenisRuanganDAO.semua().values().stream()
                    .sorted(Comparator.comparingInt(JenisRuangan::getId))
                    .toList();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat jenis ruangan dari database.", e);
        }
    }

    public List<Ruangan> semuaRuangan() throws DatabaseException {
        try {
            return ruanganDAO.semua();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data ruangan dari database.", e);
        }
    }

    public void tambahRuangan(String kode, String nama, Integer lantai, JenisRuangan jenis, String fasilitas)
            throws ValidasiException, DatabaseException {
        validasi(kode, nama, lantai, jenis, fasilitas);
        try {
            int urutan = ruanganDAO.urutanBerikutnya(lantai);
            ruanganDAO.tambah(new Ruangan(kode.trim(), nama.trim(), lantai, jenis, fasilitas.trim(), urutan));
        } catch (SQLException e) {
            if (ErrorMySQL.duplikat(e)) {
                throw new DataDuplikatException("Kode atau nama ruangan sudah digunakan.");
            }
            throw new DatabaseException("Gagal menyimpan data ruangan.", e);
        }
    }

    public void ubahRuangan(Ruangan lama, String nama, Integer lantai, JenisRuangan jenis, String fasilitas)
            throws ValidasiException, DatabaseException {
        validasi(lama.getKodeRuangan(), nama, lantai, jenis, fasilitas);
        try {
            int urutan = lantai == lama.getLantai() ? lama.getUrutan() : ruanganDAO.urutanBerikutnya(lantai);
            ruanganDAO.ubah(new Ruangan(lama.getKodeRuangan(), nama.trim(), lantai, jenis, fasilitas.trim(), urutan));
        } catch (SQLException e) {
            if (ErrorMySQL.duplikat(e)) {
                throw new DataDuplikatException("Nama ruangan sudah digunakan ruangan lain.");
            }
            throw new DatabaseException("Gagal memperbarui data ruangan.", e);
        }
    }

    public void hapusRuangan(Ruangan r) throws DataTerpakaiException, DatabaseException {
        try {
            ruanganDAO.hapus(r.getKodeRuangan());
        } catch (SQLException e) {
            if (ErrorMySQL.dipakaiTabelLain(e)) {
                throw new DataTerpakaiException(r.getNamaRuangan()
                        + " tidak bisa dihapus karena sudah memiliki riwayat peminjaman.");
            }
            throw new DatabaseException("Gagal menghapus data ruangan.", e);
        }
    }

    private void validasi(String kode, String nama, Integer lantai, JenisRuangan jenis, String fasilitas)
            throws ValidasiException {
        if (kode == null || kode.isBlank())           throw new IsianKosongException("Kode ruangan");
        if (nama == null || nama.isBlank())           throw new IsianKosongException("Nama ruangan");
        if (lantai == null)                           throw new IsianKosongException("Lantai", "Pilih lantai.");
        if (jenis == null)                            throw new IsianKosongException("Jenis ruangan", "Pilih jenis ruangan.");
        if (fasilitas == null || fasilitas.isBlank()) throw new IsianKosongException("Fasilitas");

        if (kode.trim().length() > 10)       throw new IsianTidakValidException("Kode ruangan maksimal 10 karakter.");
        if (nama.trim().length() > 50)       throw new IsianTidakValidException("Nama ruangan maksimal 50 karakter.");
        if (fasilitas.trim().length() > 255) throw new IsianTidakValidException("Fasilitas maksimal 255 karakter.");
        if (lantai < 1 || lantai > 3)        throw new IsianTidakValidException("Gedung Dekanat hanya 3 lantai.");
    }
}

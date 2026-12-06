package service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;

import dao.PeminjamanDAO;
import dao.PeminjamanDAO.Statistik;
import exception.DatabaseException;
import exception.FileSuratException;
import exception.IsianKosongException;
import exception.IsianTidakValidException;
import exception.PengajuanSudahDiputuskanException;
import exception.SesiBerakhirException;
import exception.ValidasiException;
import model.Admin;
import model.Peminjaman;

public class PengajuanService {
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();

    public Statistik statistik() throws DatabaseException {
        try {
            return peminjamanDAO.statistik();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil statistik dari database.", e);
        }
    }

    public List<Peminjaman> aktivitasTerbaru(int batas) throws DatabaseException {
        return daftar(null, batas);
    }

    public List<Peminjaman> pengajuanByStatus(String status) throws DatabaseException {
        return daftar(status.toUpperCase(), 0);
    }

    private List<Peminjaman> daftar(String status, int batas) throws DatabaseException {
        try {
            return peminjamanDAO.daftarPengajuan(status, batas);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data pengajuan dari database.", e);
        }
    }

    public void setujui(Peminjaman p, String catatan)
            throws SesiBerakhirException, ValidasiException, DatabaseException {
        putuskan(p, "DISETUJUI", catatan);
    }

    public void tolak(Peminjaman p, String catatan)
            throws SesiBerakhirException, ValidasiException, DatabaseException {
        if (catatan == null || catatan.isBlank()) {
            throw new IsianKosongException("Catatan", "Catatan wajib diisi jika menolak pengajuan.");
        }
        putuskan(p, "DITOLAK", catatan);
    }

    private void putuskan(Peminjaman p, String statusBaru, String catatan)
            throws SesiBerakhirException, ValidasiException, DatabaseException {
        Admin admin = Sesi.getAdmin();
        if (admin == null) throw new SesiBerakhirException();

        String catatanBersih = catatan == null || catatan.isBlank() ? null : catatan.trim();
        if (catatanBersih != null && catatanBersih.length() > 255) {
            throw new IsianTidakValidException("Catatan maksimal 255 karakter.");
        }
        try {
            int berubah = peminjamanDAO.simpanKeputusan(p.getIdPeminjaman(), statusBaru, catatanBersih, admin.getIdAdmin());
            if (berubah == 0) throw new PengajuanSudahDiputuskanException(p.getIdPeminjaman());
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan keputusan ke database.", e);
        }
        p.setStatus(statusBaru);
        p.setCatatanAdmin(catatanBersih);
    }

    public Path lokasiSurat(Peminjaman p) throws FileSuratException {
        if (!p.adaSurat()) {
            throw new FileSuratException("Pengajuan ini tidak melampirkan surat.");
        }
        Path file = Paths.get(p.getFileSurat()).toAbsolutePath();
        if (!Files.isRegularFile(file)) {
            throw new FileSuratException("File surat tidak ditemukan: " + p.getFileSurat());
        }
        return file;
    }
}

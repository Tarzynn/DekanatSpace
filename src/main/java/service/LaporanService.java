package service;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import dao.PeminjamanDAO;
import dao.PeminjamanDAO.BarisLaporan;
import exception.DatabaseException;
import model.LaporanPeminjaman;
import model.Slot;

public class LaporanService {
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm");

    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();

    public List<LaporanPeminjaman> semuaLaporan() throws DatabaseException {
        List<BarisLaporan> baris;
        try {
            baris = peminjamanDAO.laporan();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data laporan dari database.", e);
        }

        List<LaporanPeminjaman> hasil = new ArrayList<>();
        for (BarisLaporan b : baris) {
            String waktu = Slot.mulai(b.slotMulai()).format(FORMAT_JAM) + " - "
                         + Slot.selesai(b.slotMulai(), b.durasiSks()).format(FORMAT_JAM);
            hasil.add(new LaporanPeminjaman(
                    b.idPeminjaman(),
                    b.namaPeminjam(),
                    b.jenisRuangan() == null ? "Tidak diketahui" : b.jenisRuangan(),
                    b.namaRuangan() == null ? "-" : b.namaRuangan(),
                    b.namaKegiatan(),
                    b.tanggal(),
                    waktu,
                    PeminjamanService.labelStatus(b.status())));
        }
        return hasil;
    }
}

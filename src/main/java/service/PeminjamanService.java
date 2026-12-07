package service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dao.DetailPeminjamanDAO;
import dao.KoneksiDB;
import dao.PeminjamanDAO;
import dao.PeminjamanDAO.BarisRiwayat;
import exception.DatabaseException;
import exception.FileSuratException;
import exception.IsianKosongException;
import exception.IsianTidakValidException;
import exception.JadwalBentrokException;
import exception.JamOperasionalException;
import exception.JumlahPesertaException;
import exception.KegiatanTidakSesuaiException;
import exception.RuanganKhususException;
import exception.SesiBerakhirException;
import exception.SuratWajibException;
import exception.TidakBisaDibatalkanException;
import exception.ValidasiException;
import exception.WaktuLewatException;
import model.JadwalPinjam;
import model.JenisKebutuhan;
import model.JenisRuangan;
import model.Peminjam;
import model.RingkasanPeminjaman;
import model.Slot;

public class PeminjamanService {
    private static final Path FOLDER_SURAT = Paths.get("surat");

    private static final DateTimeFormatter FORMAT_ID      = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.of("id", "ID"));
    private static final DateTimeFormatter FORMAT_JAM     = DateTimeFormatter.ofPattern("HH:mm");

    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();
    private final DetailPeminjamanDAO detailDAO = new DetailPeminjamanDAO();

    public PeminjamanDAO.JumlahStatus jumlahStatus(String nimNip) throws DatabaseException {
        try {
            return peminjamanDAO.hitungStatusPeminjam(nimNip);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat jumlah status peminjaman dari database.", e);
        }
    }

    public List<RingkasanPeminjaman> riwayat(String nimNip, int batas) throws DatabaseException {
        List<BarisRiwayat> baris;
        try {
            baris = peminjamanDAO.riwayatPeminjam(nimNip, batas);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data peminjaman dari database.", e);
        }

        List<RingkasanPeminjaman> hasil = new ArrayList<>();
        for (BarisRiwayat b : baris) {
            String jam = Slot.mulai(b.slotMulai()).format(FORMAT_JAM) + "–"
                       + Slot.selesai(b.slotMulai(), b.durasiSks()).format(FORMAT_JAM);
            boolean aktif = b.status().equals("MENUNGGU") || b.status().equals("DISETUJUI");
            boolean belumLewat = !LocalDateTime.of(b.tanggal(), Slot.mulai(b.slotMulai()))
                    .isBefore(LocalDateTime.now());
            hasil.add(new RingkasanPeminjaman(b.idPeminjaman(), b.namaRuangan(), b.keperluan(),
                    b.tanggal().format(FORMAT_TANGGAL), jam, labelStatus(b.status()),
                    aktif && belumLewat));
        }
        return hasil;
    }

    public void batalkan(String idPeminjaman, String nimNip)
            throws TidakBisaDibatalkanException, DatabaseException {
        int berubah;
        try {
            berubah = peminjamanDAO.batalkan(idPeminjaman, nimNip);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membatalkan peminjaman.", e);
        }
        if (berubah == 0) {
            throw new TidakBisaDibatalkanException(idPeminjaman);
        }
    }

    public static String labelStatus(String status) {
        String s = status.toLowerCase();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public void validasiJadwal(Peminjam peminjam, JenisKebutuhan kebutuhan, JadwalPinjam j)
            throws ValidasiException {
        if (j.ruangan() == null || j.ruangan().getJenis() == null) {
            throw new IsianKosongException("Ruangan", "Pilih ruangan terlebih dahulu.");
        }
        JenisRuangan jenis = j.ruangan().getJenis();
        String namaRuang = j.ruangan().getNamaRuangan();

        if (!peminjam.bolehMemakai(jenis)) {
            throw new RuanganKhususException(namaRuang);
        }
        if (!jenis.mendukung(kebutuhan)) {
            throw new KegiatanTidakSesuaiException(namaRuang, kebutuhan.getNamaSingkat());
        }
        if (!jenis.pesertaValid(j.peserta())) {
            throw new JumlahPesertaException(namaRuang, jenis.getMinPeserta(), jenis.getMaksPeserta());
        }
        if (!Slot.valid(j.slotMulai(), j.sks())) {
            throw new JamOperasionalException();
        }
        if (j.tanggal() == null) {
            throw new IsianKosongException("Tanggal pakai", "Pilih tanggal pakai.");
        }
        LocalDate hariIni = LocalDate.now();
        if (j.tanggal().isBefore(hariIni)) {
            throw new WaktuLewatException("Tanggal pakai sudah lewat.");
        }
        if (j.tanggal().equals(hariIni) && !j.jamMulai().isAfter(LocalTime.now())) {
            throw new WaktuLewatException("Jam mulai hari ini sudah lewat.");
        }
    }

    public boolean cekBentrok(JadwalPinjam j) throws DatabaseException {
        try {
            return detailDAO.adaBentrok(j);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memeriksa jadwal ke database.", e);
        }
    }

    public String ajukan(Peminjam peminjam, JenisKebutuhan kebutuhan, String namaKegiatan,
                         File surat, List<JadwalPinjam> daftar)
            throws SesiBerakhirException, ValidasiException, DatabaseException, FileSuratException {
        validasiPengajuan(peminjam, kebutuhan, namaKegiatan, surat, daftar);

        LocalDateTime sekarang = LocalDateTime.now();
        String status = kebutuhan.statusAwal();
        Path fileTersimpan = null;

        try (Connection conn = KoneksiDB.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                String id = buatIdBaru(conn, sekarang.toLocalDate());

                for (JadwalPinjam j : daftar) {
                    if (detailDAO.adaBentrok(conn, j)) {
                        throw new JadwalBentrokException(j.ruangan().getNamaRuangan() + " pada "
                                + j.tanggal().format(FORMAT_TANGGAL) + " jam " + j.jamMulai().format(FORMAT_JAM)
                                + " sudah dipakai peminjaman lain.");
                    }
                }

                String pathSurat = null;
                if (kebutuhan.isWajibSurat()) {
                    fileTersimpan = simpanSurat(surat, id);
                    pathSurat = fileTersimpan.toString().replace('\\', '/');
                }

                LocalDateTime diputuskan = status.equals("DISETUJUI") ? sekarang : null;

                peminjamanDAO.simpan(conn, id, peminjam.getNimNip(), kebutuhan.getId(),
                        namaKegiatan.trim(), pathSurat, status, sekarang, diputuskan);
                detailDAO.simpan(conn, id, daftar);

                conn.commit();
                return id;
            } catch (ValidasiException | RuntimeException e) {
                batalkan(conn, fileTersimpan);
                throw e;
            } catch (SQLException e) {
                batalkan(conn, fileTersimpan);
                throw new DatabaseException("Gagal menyimpan peminjaman ke database.", e);
            } catch (IOException e) {
                batalkan(conn, fileTersimpan);
                throw new FileSuratException("Gagal menyimpan file surat permohonan.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Tidak dapat terhubung ke database. Pastikan MySQL sudah berjalan.", e);
        }
    }

    private void validasiPengajuan(Peminjam peminjam, JenisKebutuhan kebutuhan, String namaKegiatan,
                                   File surat, List<JadwalPinjam> daftar)
            throws SesiBerakhirException, ValidasiException {
        if (peminjam == null) throw new SesiBerakhirException();
        if (kebutuhan == null) throw new IsianKosongException("Jenis keperluan", "Pilih jenis keperluan.");
        if (daftar == null || daftar.isEmpty()) {
            throw new IsianKosongException("Daftar jadwal", "Tambahkan minimal satu jadwal ke daftar.");
        }
        if (namaKegiatan == null || namaKegiatan.isBlank()) {
            throw new IsianKosongException(kebutuhan.getLabelKegiatan());
        }
        if (namaKegiatan.trim().length() > 150) {
            throw new IsianTidakValidException(kebutuhan.getLabelKegiatan() + " maksimal 150 karakter.");
        }
        if (kebutuhan.isWajibSurat() && (surat == null || !surat.isFile())) {
            throw new SuratWajibException(kebutuhan.getNamaSingkat());
        }
        for (int i = 0; i < daftar.size(); i++) {
            validasiJadwal(peminjam, kebutuhan, daftar.get(i));
            for (int k = i + 1; k < daftar.size(); k++) {
                if (daftar.get(i).bentrokDengan(daftar.get(k))) {
                    throw new JadwalBentrokException("Ada jadwal yang bentrok di dalam daftar ("
                            + daftar.get(i).ruangan().getNamaRuangan() + ").");
                }
            }
        }
    }

    private String buatIdBaru(Connection conn, LocalDate tanggal) throws SQLException {
        String awalan = "PJM-" + tanggal.format(FORMAT_ID) + "-";
        String terakhir = peminjamanDAO.idTerakhir(conn, awalan);
        int nomor = terakhir == null ? 1 : Integer.parseInt(terakhir.substring(awalan.length())) + 1;
        return awalan + String.format("%03d", nomor);
    }

    private Path simpanSurat(File surat, String idPeminjaman) throws IOException {
        String namaAsli = surat.getName();
        int titik = namaAsli.lastIndexOf('.');
        String ekstensi = titik >= 0 ? namaAsli.substring(titik).toLowerCase() : "";

        Files.createDirectories(FOLDER_SURAT);
        Path tujuan = FOLDER_SURAT.resolve(idPeminjaman + ekstensi);
        Files.copy(surat.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
        return tujuan;
    }

    private void batalkan(Connection conn, Path fileTersimpan) {
        try {
            conn.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (fileTersimpan != null) {
            try {
                Files.deleteIfExists(fileTersimpan);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}

package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class LaporanPeminjaman {
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.of("id", "ID"));

    private final String id;
    private final String nama;
    private final String jenisRuangan;
    private final String nomorRuangan;
    private final String kegiatan;
    private final LocalDate tanggalAsli;
    private final String waktu;
    private final String status;

    public LaporanPeminjaman(String id, String nama, String jenisRuangan, String nomorRuangan,
                             String kegiatan, LocalDate tanggal, String waktu, String status) {
        this.id = id;
        this.nama = nama;
        this.jenisRuangan = jenisRuangan;
        this.nomorRuangan = nomorRuangan;
        this.kegiatan = kegiatan;
        this.tanggalAsli = tanggal;
        this.waktu = waktu;
        this.status = status;
    }

    public String getId()           { return id; }
    public String getNama()         { return nama; }
    public String getJenisRuangan() { return jenisRuangan; }
    public String getNomorRuangan() { return nomorRuangan; }
    public String getKegiatan()     { return kegiatan; }
    public String getWaktu()        { return waktu; }
    public String getStatus()       { return status; }

    public String getTanggal() {
        return tanggalAsli.format(FORMAT_TANGGAL);
    }

    public LocalDate getTanggalAsli() {
        return tanggalAsli;
    }
}

package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DetailPeminjaman {
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm");

    private final int idDetail;
    private final String idPeminjaman;
    private final String kodeRuangan;
    private final String namaRuangan;
    private final LocalDate tanggal;
    private final int slotMulai;
    private final int durasiSks;
    private final int jumlahPeserta;

    public DetailPeminjaman(int idDetail, String idPeminjaman, String kodeRuangan, String namaRuangan,
                            LocalDate tanggal, int slotMulai, int durasiSks, int jumlahPeserta) {
        this.idDetail = idDetail;
        this.idPeminjaman = idPeminjaman;
        this.kodeRuangan = kodeRuangan;
        this.namaRuangan = namaRuangan;
        this.tanggal = tanggal;
        this.slotMulai = slotMulai;
        this.durasiSks = durasiSks;
        this.jumlahPeserta = jumlahPeserta;
    }

    public String getJamFormatted() {
        return Slot.mulai(slotMulai).format(FORMAT_JAM) + "–" + Slot.selesai(slotMulai, durasiSks).format(FORMAT_JAM);
    }

    public int getIdDetail()        { return idDetail; }
    public String getIdPeminjaman() { return idPeminjaman; }
    public String getKodeRuangan()  { return kodeRuangan; }
    public String getNamaRuangan()  { return namaRuangan; }
    public LocalDate getTanggal()   { return tanggal; }
    public int getSlotMulai()       { return slotMulai; }
    public int getDurasiSks()       { return durasiSks; }
    public int getJumlahPeserta()   { return jumlahPeserta; }
}

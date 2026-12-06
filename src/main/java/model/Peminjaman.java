package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Peminjaman {
    private final String idPeminjaman;
    private final String nimNip;
    private final String namaPeminjam;
    private final String peranPeminjam;
    private final String jenisKebutuhan;
    private final String namaKegiatan;
    private final String fileSurat;
    private String status;
    private String catatanAdmin;
    private final LocalDateTime diajukanPada;
    private List<DetailPeminjaman> detailList = new ArrayList<>();

    public Peminjaman(String idPeminjaman, String nimNip, String namaPeminjam, String peranPeminjam,
                      String jenisKebutuhan, String namaKegiatan, String fileSurat,
                      String status, String catatanAdmin, LocalDateTime diajukanPada) {
        this.idPeminjaman = idPeminjaman;
        this.nimNip = nimNip;
        this.namaPeminjam = namaPeminjam;
        this.peranPeminjam = peranPeminjam;
        this.jenisKebutuhan = jenisKebutuhan;
        this.namaKegiatan = namaKegiatan;
        this.fileSurat = fileSurat;
        this.status = status;
        this.catatanAdmin = catatanAdmin;
        this.diajukanPada = diajukanPada;
    }

    public String getLabelStatus() {
        return kapital(status);
    }

    public String getLabelPeran() {
        return kapital(peranPeminjam);
    }

    public boolean adaSurat() {
        return fileSurat != null && !fileSurat.isBlank();
    }

    private static String kapital(String teks) {
        if (teks == null || teks.isEmpty()) return "";
        return teks.substring(0, 1).toUpperCase() + teks.substring(1).toLowerCase();
    }

    public String getIdPeminjaman()   { return idPeminjaman; }
    public String getNimNip()         { return nimNip; }
    public String getNamaPeminjam()   { return namaPeminjam; }
    public String getPeranPeminjam()  { return peranPeminjam; }
    public String getJenisKebutuhan() { return jenisKebutuhan; }
    public String getNamaKegiatan()   { return namaKegiatan; }
    public String getFileSurat()      { return fileSurat; }
    public String getStatus()         { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCatatanAdmin()   { return catatanAdmin; }
    public void setCatatanAdmin(String catatanAdmin) { this.catatanAdmin = catatanAdmin; }
    public LocalDateTime getDiajukanPada() { return diajukanPada; }
    public List<DetailPeminjaman> getDetailList() { return detailList; }
    public void setDetailList(List<DetailPeminjaman> detailList) { this.detailList = detailList; }
}

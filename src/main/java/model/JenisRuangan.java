package model;

import java.util.Set;

public class JenisRuangan {
    private final int id;
    private final String nama;
    private final int minPeserta;
    private final int maksPeserta;
    private final boolean khususDosenStaf;
    private final String keterangan;
    private final Set<Integer> idKebutuhanDiizinkan;

    public JenisRuangan(int id, String nama, int minPeserta, int maksPeserta,
                        boolean khususDosenStaf, String keterangan,
                        Set<Integer> idKebutuhanDiizinkan) {
        this.id = id;
        this.nama = nama;
        this.minPeserta = minPeserta;
        this.maksPeserta = maksPeserta;
        this.khususDosenStaf = khususDosenStaf;
        this.keterangan = keterangan;
        this.idKebutuhanDiizinkan = Set.copyOf(idKebutuhanDiizinkan);
    }

    public boolean mendukung(JenisKebutuhan kebutuhan) {
        return idKebutuhanDiizinkan.contains(kebutuhan.getId());
    }

    public boolean pesertaValid(int jumlah) {
        return jumlah >= minPeserta && jumlah <= maksPeserta;
    }

    public String teksBatasPeserta() {
        return minPeserta > 1 ? minPeserta + "–" + maksPeserta : "maks " + maksPeserta;
    }

    public int getId() { 
        return id; 
    }
    public String getNama() { 
        return nama; 
    }
    public int getMinPeserta() { 
        return minPeserta; 
    }
    public int getMaksPeserta() { 
        return maksPeserta; 
    }
    public boolean isKhususDosenStaf() { 
        return khususDosenStaf; 
    }
    public String getKeterangan() { 
        return keterangan; 
    }
    public Set<Integer> getIdKebutuhanDiizinkan() {
        return idKebutuhanDiizinkan;
    }
}

package model;

public class JenisKebutuhan {
    private final int id;
    private final String nama;           
    private final String namaSingkat;    
    private final String labelKegiatan;  
    private final String ikon;
    private final boolean wajibSurat;
    private final boolean perluVerifikasi;

    public JenisKebutuhan(int id, String nama, String namaSingkat, String labelKegiatan,
                          String ikon, boolean wajibSurat, boolean perluVerifikasi) {
        this.id = id;
        this.nama = nama;
        this.namaSingkat = namaSingkat;
        this.labelKegiatan = labelKegiatan;
        this.ikon = ikon;
        this.wajibSurat = wajibSurat;
        this.perluVerifikasi = perluVerifikasi;
    }

    
    public String statusAwal() {
        return perluVerifikasi ? "MENUNGGU" : "DISETUJUI";
    }

    public int getId() { 
        return id; 
    }
    public String getNama() { 
        return nama; 
    }
    public String getNamaSingkat() {
        return namaSingkat; 
    }
    public String getLabelKegiatan() { 
        return labelKegiatan; 
    }
    public String getIkon() {
         return ikon; 
    }
    public boolean isWajibSurat() { 
        return wajibSurat; 
    }
    public boolean isPerluVerifikasi(){ 
        return perluVerifikasi; 
    }

    @Override
    public String toString() {
        return namaSingkat;
    }
}

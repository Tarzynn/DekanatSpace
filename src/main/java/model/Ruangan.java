package model;

public class Ruangan {
    private final String kodeRuangan;
    private final String namaRuangan;
    private final int lantai;
    private final JenisRuangan jenis;
    private final String fasilitas;
    private final int urutan;

    public Ruangan(String kodeRuangan, String namaRuangan, int lantai,
                   JenisRuangan jenis, String fasilitas, int urutan) {
        this.kodeRuangan = kodeRuangan;
        this.namaRuangan = namaRuangan;
        this.lantai = lantai;
        this.jenis = jenis;
        this.fasilitas = fasilitas;
        this.urutan = urutan;
    }

    public String getKodeRuangan() { 
        return kodeRuangan; 
    }
    public String getNamaRuangan() { 
        return namaRuangan; 
    }
    public int getLantai() { 
        return lantai; 
    }
    public JenisRuangan getJenis() { 
        return jenis; 
    }
    public String getFasilitas() { 
        return fasilitas; 
    }
    public int getUrutan() { 
        return urutan; 
    }

    public int getKapasitas() {
        return jenis == null ? 0 : jenis.getMaksPeserta();
    }

    public String getJenisRuangan() {
        return jenis == null ? "-" : jenis.getNama();
    }

    public int getIdJenisRuangan() {
        return jenis == null ? 0 : jenis.getId();
    }

    @Override
    public String toString() {
        return namaRuangan;
    }
}

package model;

public abstract class Peminjam {
    private final String nimNip;
    private final String nama;
    private final String email;

    protected Peminjam(String nimNip, String nama, String email) {
        this.nimNip = nimNip;
        this.nama = nama;
        this.email = email;
    }

    public static Peminjam buat(String peran, String nimNip, String nama, String email) {
        return switch (peran.toUpperCase()) {
            case "MAHASISWA" -> new Mahasiswa(nimNip, nama, email);
            case "DOSEN"     -> new Dosen(nimNip, nama, email);
            case "STAFF"     -> new Staff(nimNip, nama, email);
            default -> throw new IllegalArgumentException("Peran tidak dikenal: " + peran);
        };
    }

    public abstract String getPeran();

    public abstract String getLabelPeran();

    public boolean bolehMemakai(JenisRuangan jenis){
        return !jenis.isKhususDosenStaf();
    }

    public String getNimNip(){ 
        return nimNip; 
    }
    public String getNama(){ 
        return nama; 
    }
    public String getEmail(){ 
        return email; 
    }

    public String getNamaPanggilan(){
        return nama.trim().split("\\s+")[0];
    }
}

package model;

public class Dosen extends Peminjam {
    public Dosen(String nip, String nama, String email) {
        super(nip, nama, email);
    }

    @Override 
    public String getPeran() {
        return "DOSEN"; 
    }
    @Override 
    public String getLabelPeran() { 
        return "Dosen"; 
    }

    @Override
    public boolean bolehMemakai(JenisRuangan jenis) {
        return true;
    }
}

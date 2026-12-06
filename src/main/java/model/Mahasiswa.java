package model;

public class Mahasiswa extends Peminjam {
    public Mahasiswa(String nim, String nama, String email) {
        super(nim, nama, email);
    }

    @Override 
    public String getPeran() { 
        return "MAHASISWA"; 
    }
    @Override 
    public String getLabelPeran() {
        return "Mahasiswa"; 
    }
}

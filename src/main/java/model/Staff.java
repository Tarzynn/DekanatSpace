package model;

public class Staff extends Peminjam {
    public Staff(String nip, String nama, String email) {
        super(nip, nama, email);
    }

    @Override public String getPeran() {
         return "STAFF"; 
    }
    @Override public String getLabelPeran() { 
        return "Staff"; 
    }

    @Override
    public boolean bolehMemakai(JenisRuangan jenis) {
        return true;
    }
}

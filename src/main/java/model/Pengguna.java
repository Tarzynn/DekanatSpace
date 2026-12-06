package model;

public class Pengguna {
    private String nimNip;
    private String nama;
    private String email;     
    private String peran;     
    private boolean aktif;

    public Pengguna(String nimNip, String nama, String email, String peran, boolean aktif) {
        this.nimNip = nimNip;
        this.nama = nama;
        this.email = email;
        this.peran = peran;
        this.aktif = aktif;
    }

    public String getLabelPeran() {
        if (peran == null || peran.isEmpty()) return "";
        return peran.substring(0, 1).toUpperCase() + peran.substring(1).toLowerCase();
    }

    public String getLabelStatus() {
        return aktif ? "Aktif" : "Nonaktif";
    }

    public String getNimNip() { 
        return nimNip; 
    }
    public String getNama() {
        return nama; 
    }
    public String getEmail() {
        return email; 
    }
    public String getPeran() {
        return peran; 
    }
    public boolean isAktif() {
        return aktif; 
    }

    public void setNimNip(String nimNip) { 
        this.nimNip = nimNip; 
    }
    public void setNama(String nama) { 
        this.nama = nama; 
    }
    public void setEmail(String email) { 
        this.email = email; 
    }
    public void setPeran(String peran) { 
        this.peran = peran; 
    }
    public void setAktif(boolean aktif) { 
        this.aktif = aktif; 
    }
}

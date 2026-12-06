package model;

public class Admin {
    private final int idAdmin;
    private final String username;
    private final String nama;

    public Admin(int idAdmin, String username, String nama) {
        this.idAdmin = idAdmin;
        this.username = username;
        this.nama = nama;
    }

    public int getIdAdmin(){ 
        return idAdmin; 
    }
    public String getUsername(){ 
        return username; 
    }
    public String getNama(){ 
        return nama; 
    }
}

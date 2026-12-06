package exception;

public class IsianKosongException extends ValidasiException {
    private static final long serialVersionUID = 1L;

    private final String namaIsian;

    public IsianKosongException(String namaIsian) {
        super(namaIsian + " wajib diisi.");
        this.namaIsian = namaIsian;
    }

    public IsianKosongException(String namaIsian, String pesan) {
        super(pesan);
        this.namaIsian = namaIsian;
    }

    public String getNamaIsian() {
        return namaIsian;
    }
}

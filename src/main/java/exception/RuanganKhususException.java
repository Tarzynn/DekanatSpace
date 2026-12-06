package exception;

public class RuanganKhususException extends PeminjamanException {
    private static final long serialVersionUID = 1L;

    public RuanganKhususException(String namaRuangan) {
        super(namaRuangan + " khusus untuk dosen dan staf.");
    }
}

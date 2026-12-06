package exception;

public class AplikasiException extends Exception {
    private static final long serialVersionUID = 1L;

    public AplikasiException(String pesan) {
        super(pesan);
    }

    public AplikasiException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}

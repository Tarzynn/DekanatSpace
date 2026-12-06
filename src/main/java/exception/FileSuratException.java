package exception;

public class FileSuratException extends AplikasiException {
    private static final long serialVersionUID = 1L;

    public FileSuratException(String pesan) {
        super(pesan);
    }

    public FileSuratException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}

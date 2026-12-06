package exception;

public class DatabaseException extends AplikasiException {
    private static final long serialVersionUID = 1L;

    public DatabaseException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}

package exception;

public class SesiBerakhirException extends AplikasiException {
    private static final long serialVersionUID = 1L;

    public SesiBerakhirException() {
        super("Sesi login berakhir. Silakan masuk lagi.");
    }
}

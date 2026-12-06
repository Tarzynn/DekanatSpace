package exception;

public class JamOperasionalException extends PeminjamanException {
    private static final long serialVersionUID = 1L;

    public JamOperasionalException() {
        super("Jadwal melewati jam operasional (08:00–15:30).");
    }
}

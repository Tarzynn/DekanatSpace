package exception;

public class AkunNonaktifException extends LoginException {
    private static final long serialVersionUID = 1L;

    public AkunNonaktifException() {
        super("Akun ini sudah dinonaktifkan. Hubungi admin dekanat.");
    }
}

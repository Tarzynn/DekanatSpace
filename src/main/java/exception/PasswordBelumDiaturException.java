package exception;

public class PasswordBelumDiaturException extends LoginException {
    private static final long serialVersionUID = 1L;

    public PasswordBelumDiaturException() {
        super("Akun belum memiliki password. Hubungi admin dekanat.");
    }
}

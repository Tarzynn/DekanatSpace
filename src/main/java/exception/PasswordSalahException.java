package exception;

public class PasswordSalahException extends LoginException {
    private static final long serialVersionUID = 1L;

    public PasswordSalahException() {
        super("Password salah.");
    }
}

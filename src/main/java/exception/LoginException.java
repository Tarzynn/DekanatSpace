package exception;

public class LoginException extends ValidasiException {
    private static final long serialVersionUID = 1L;

    public LoginException(String pesan) {
        super(pesan);
    }
}

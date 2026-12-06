package exception;

public class DataDuplikatException extends ValidasiException {
    private static final long serialVersionUID = 1L;

    public DataDuplikatException(String pesan) {
        super(pesan);
    }
}

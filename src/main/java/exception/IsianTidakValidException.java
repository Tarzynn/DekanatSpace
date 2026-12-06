package exception;

public class IsianTidakValidException extends ValidasiException {
    private static final long serialVersionUID = 1L;

    public IsianTidakValidException(String pesan) {
        super(pesan);
    }
}

package exception;

public class AkunTidakTerdaftarException extends LoginException {
    private static final long serialVersionUID = 1L;

    private final String id;

    public AkunTidakTerdaftarException(String id) {
        super("NIM / NIP " + id + " tidak terdaftar. Hubungi admin dekanat.");
        this.id = id;
    }

    public String getId() {
        return id;
    }
}

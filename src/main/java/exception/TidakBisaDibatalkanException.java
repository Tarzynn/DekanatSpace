package exception;

public class TidakBisaDibatalkanException extends PeminjamanException {
    private static final long serialVersionUID = 1L;

    public TidakBisaDibatalkanException(String idPeminjaman) {
        super("Peminjaman " + idPeminjaman + " tidak bisa dibatalkan lagi "
            + "(sudah ditolak, sudah dibatalkan, atau jadwalnya sudah lewat).");
    }
}

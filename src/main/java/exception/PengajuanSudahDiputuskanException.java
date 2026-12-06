package exception;

public class PengajuanSudahDiputuskanException extends PeminjamanException {
    private static final long serialVersionUID = 1L;

    public PengajuanSudahDiputuskanException(String idPeminjaman) {
        super("Pengajuan " + idPeminjaman + " sudah diputuskan atau dibatalkan. Muat ulang halaman.");
    }
}

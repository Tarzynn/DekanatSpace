package exception;

public class SuratWajibException extends PeminjamanException {
    private static final long serialVersionUID = 1L;

    public SuratWajibException(String kegiatan) {
        super("Peminjaman " + kegiatan.toLowerCase() + " wajib mengunggah surat permohonan.");
    }
}

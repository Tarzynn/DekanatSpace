package exception;

public class KegiatanTidakSesuaiException extends PeminjamanException {
    private static final long serialVersionUID = 1L;

    public KegiatanTidakSesuaiException(String namaRuangan, String kegiatan) {
        super(namaRuangan + " tidak bisa dipakai untuk kegiatan " + kegiatan.toLowerCase() + ".");
    }
}

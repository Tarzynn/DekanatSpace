package exception;

public class JumlahPesertaException extends PeminjamanException {
    private static final long serialVersionUID = 1L;

    private final int min;
    private final int maks;

    public JumlahPesertaException(String namaRuangan, int min, int maks) {
        super("Jumlah peserta untuk " + namaRuangan + " harus " + min + "–" + maks + " orang.");
        this.min = min;
        this.maks = maks;
    }

    public int getMin()  { return min; }
    public int getMaks() { return maks; }
}

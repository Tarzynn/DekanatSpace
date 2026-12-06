package service;

import java.time.LocalDate;
import model.Admin;
import model.Peminjam;

public final class Sesi {
    public record PilihanSlot(String kodeRuangan, int lantai, LocalDate tanggal, int slot) {}

    private static Peminjam peminjam;
    private static Admin admin;
    private static PilihanSlot pilihanSlot;

    private Sesi() {}

    public static void masuk(Peminjam p) {
        keluar();
        peminjam = p;
    }

    public static void masuk(Admin a) {
        keluar();
        admin = a;
    }

    public static void keluar() {
        peminjam = null;
        admin = null;
        pilihanSlot = null;
    }

    public static Peminjam getPeminjam() { return peminjam; }
    public static Admin getAdmin()       { return admin; }

    public static void setPilihanSlot(PilihanSlot p) {
        pilihanSlot = p;
    }

    public static PilihanSlot ambilPilihanSlot() {
        PilihanSlot p = pilihanSlot;
        pilihanSlot = null;
        return p;
    }
}

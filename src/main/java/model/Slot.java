package model;

import java.time.LocalTime;

public final class Slot {
    public static final int JUMLAH = 9;
    public static final int MENIT_PER_SKS = 50;
    public static final int MAKS_SKS = 3;
    public static final LocalTime JAM_BUKA = LocalTime.of(8, 0);

    private Slot() {}

    public static LocalTime mulai(int slot) {
        return JAM_BUKA.plusMinutes((long) (slot - 1) * MENIT_PER_SKS);
    }

    public static LocalTime selesai(int slotMulai, int sks) {
        return mulai(slotMulai).plusMinutes((long) sks * MENIT_PER_SKS);
    }

    public static boolean valid(int slotMulai, int sks) {
        return slotMulai >= 1 && sks >= 1 && sks <= MAKS_SKS && slotMulai + sks - 1 <= JUMLAH;
    }
}

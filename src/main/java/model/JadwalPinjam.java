package model;

import java.time.LocalDate;
import java.time.LocalTime;

public record JadwalPinjam(Ruangan ruangan, LocalDate tanggal, int slotMulai,
                           int sks, int peserta) {
    public int slotAkhir() {
        return slotMulai + sks - 1;
    }

    public LocalTime jamMulai() {
        return Slot.mulai(slotMulai);
    }

    public LocalTime jamSelesai() {
        return Slot.selesai(slotMulai, sks);
    }

    public boolean bentrokDengan(JadwalPinjam lain) {
        return ruangan.getKodeRuangan().equals(lain.ruangan.getKodeRuangan())
                && tanggal.equals(lain.tanggal)
                && slotMulai <= lain.slotAkhir()
                && lain.slotMulai <= slotAkhir();
    }
}

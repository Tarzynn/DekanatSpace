package service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import dao.DetailPeminjamanDAO;
import dao.DetailPeminjamanDAO.SlotTerpakai;
import exception.DatabaseException;
import model.Slot;

public class JadwalService {
    public static final String KOSONG   = "KOSONG";
    public static final String TERISI   = "TERISI";
    public static final String MENUNGGU = "MENUNGGU";

    private final DetailPeminjamanDAO detailDAO = new DetailPeminjamanDAO();

    public Map<String, String[]> statusSlot(LocalDate tanggal) throws DatabaseException {
        Map<String, String[]> hasil = new HashMap<>();
        try {
            for (SlotTerpakai s : detailDAO.slotTerpakai(tanggal)) {
                String[] slot = hasil.computeIfAbsent(s.kodeRuangan(), k -> kosongSemua());
                String status = s.status().equals("DISETUJUI") ? TERISI : MENUNGGU;
                int akhir = Math.min(Slot.JUMLAH, s.slotMulai() + s.durasiSks() - 1);
                for (int i = s.slotMulai(); i <= akhir; i++) {
                    if (!slot[i].equals(TERISI)) {   
                        slot[i] = status;
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat jadwal ruangan dari database.", e);
        }
        return hasil;
    }

    public String[] statusRuangan(String kodeRuangan, LocalDate tanggal) throws DatabaseException {
        return statusSlot(tanggal).getOrDefault(kodeRuangan, kosongSemua());
    }

    public static String[] kosongSemua() {
        String[] slot = new String[Slot.JUMLAH + 1];
        Arrays.fill(slot, KOSONG);
        return slot;
    }
}

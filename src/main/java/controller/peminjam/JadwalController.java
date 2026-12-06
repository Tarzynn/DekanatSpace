package controller.peminjam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import exception.DatabaseException;
import model.Ruangan;
import model.Slot;
import service.JadwalService;
import service.RuanganService;
import service.Sesi;

public class JadwalController {
    @FXML private DatePicker dpTanggal;
    @FXML private ToggleGroup grupLantai;
    @FXML private GridPane gridJadwal;

    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RuanganService ruanganService = new RuanganService();
    private final JadwalService jadwalService = new JadwalService();

    private List<Ruangan> semuaRuangan = new ArrayList<>();
    private Region slotDipilih;

    @FXML
    private void initialize() {
        dpTanggal.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate tgl) {
                return tgl == null ? "" : tgl.format(FORMAT_TANGGAL);
            }
            @Override public LocalDate fromString(String teks) {
                return (teks == null || teks.isBlank()) ? null : LocalDate.parse(teks, FORMAT_TANGGAL);
            }
        });
        dpTanggal.setValue(LocalDate.now());

        dpTanggal.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            if (!dpTanggal.isShowing()) {
                dpTanggal.show();
            }
        });

        dpTanggal.valueProperty().addListener((obs, lama, baru) -> tampilkanJadwal());
        grupLantai.selectedToggleProperty().addListener((obs, lama, baru) -> {
            if (baru == null) {
                lama.setSelected(true);
                return;
            }
            tampilkanJadwal();
        });

        try {
            semuaRuangan = ruanganService.semuaRuangan();
        } catch (DatabaseException e) {
            e.printStackTrace();
            tampilkanGagal(e.getMessage());
            return;
        }
        tampilkanJadwal();
    }

    private void tampilkanJadwal() {
        gridJadwal.getChildren().clear();
        slotDipilih = null;

        int lantai = lantaiDipilih();
        LocalDate tanggal = dpTanggal.getValue();
        List<Ruangan> daftarRuang = semuaRuangan.stream().filter(r -> r.getLantai() == lantai).toList();

        Map<String, String[]> status;
        try {
            status = jadwalService.statusSlot(tanggal);
        } catch (DatabaseException e) {
            e.printStackTrace();
            tampilkanGagal(e.getMessage());
            return;
        }

        for (int slot = 1; slot <= Slot.JUMLAH; slot++) {
            Label nomor = new Label("Slot " + slot);
            nomor.getStyleClass().add("Slot_nomor");
            Label jam = new Label(Slot.mulai(slot).format(FORMAT_JAM));
            jam.getStyleClass().add("Slot_jam");
            gridJadwal.add(new VBox(nomor, jam), slot, 0);
        }

        for (int baris = 0; baris < daftarRuang.size(); baris++) {
            Ruangan ruang = daftarRuang.get(baris);
            String[] statusRuang = status.getOrDefault(ruang.getKodeRuangan(), JadwalService.kosongSemua());

            Label nama = new Label(ruang.getNamaRuangan());
            nama.getStyleClass().add("Nama_ruang");
            gridJadwal.add(nama, 0, baris + 1);

            for (int slot = 1; slot <= Slot.JUMLAH; slot++) {
                gridJadwal.add(buatKotak(ruang, tanggal, slot, statusRuang[slot]), slot, baris + 1);
            }
        }
    }

    private Region buatKotak(Ruangan ruang, LocalDate tanggal, int slot, String status) {
        Region kotak = new Region();
        kotak.getStyleClass().addAll("Slot", "Warna_" + status.toLowerCase());

        String jam = Slot.mulai(slot).format(FORMAT_JAM) + "–" + Slot.selesai(slot, 1).format(FORMAT_JAM);
        boolean sudahLewat = LocalDateTime.of(tanggal, Slot.mulai(slot)).isBefore(LocalDateTime.now());

        String keterangan = ruang.getNamaRuangan() + " • " + jam + " • " + status;
        if (status.equals(JadwalService.KOSONG) && !sudahLewat) {
            kotak.getStyleClass().add("Slot_bisa_dipilih");
            kotak.setOnMouseClicked(e -> pilihSlot(kotak, ruang, tanggal, slot));
            keterangan += "\nKlik untuk dipakai di Ajukan Peminjaman";
        } else if (status.equals(JadwalService.KOSONG)) {
            keterangan += " (sudah lewat)";
        }
        Tooltip.install(kotak, new Tooltip(keterangan));
        return kotak;
    }

    private void pilihSlot(Region kotak, Ruangan ruang, LocalDate tanggal, int slot) {
        if (slotDipilih != null) {
            slotDipilih.getStyleClass().remove("Slot_dipilih");
        }
        slotDipilih = kotak;
        kotak.getStyleClass().add("Slot_dipilih");

        Sesi.setPilihanSlot(new Sesi.PilihanSlot(ruang.getKodeRuangan(), ruang.getLantai(), tanggal, slot));
    }

    private void tampilkanGagal(String pesan) {
        gridJadwal.getChildren().clear();
        Label gagal = new Label(pesan);
        gagal.getStyleClass().add("Teks_kosong");
        gridJadwal.add(gagal, 0, 0);
    }

    private int lantaiDipilih() {
        return Integer.parseInt(((ToggleButton) grupLantai.getSelectedToggle()).getText());
    }
}

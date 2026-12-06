package controller.admin;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.util.StringConverter;

import exception.DatabaseException;
import model.LaporanPeminjaman;
import service.LaporanService;

public class LaporanController {
    @FXML private DatePicker tanggalMulai;
    @FXML private DatePicker tanggalAkhir;
    @FXML private ComboBox<String> filterStatus;

    @FXML private TableView<LaporanPeminjaman> tabelLaporan;
    @FXML private TableColumn<LaporanPeminjaman, String> kolomId;
    @FXML private TableColumn<LaporanPeminjaman, String> kolomNama;
    @FXML private TableColumn<LaporanPeminjaman, String> kolomRuangan;
    @FXML private TableColumn<LaporanPeminjaman, String> kolomTanggal;
    @FXML private TableColumn<LaporanPeminjaman, String> kolomWaktu;
    @FXML private TableColumn<LaporanPeminjaman, String> kolomStatus;

    @FXML private Label totalPeminjamanLabel;
    @FXML private Label jumlahDisetujuiLabel;
    @FXML private Label jumlahDitolakLabel;
    @FXML private Label jumlahLaporanLabel;

    private static final String SEMUA_STATUS = "Semua Status";
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final LaporanService laporanService = new LaporanService();

    private final ObservableList<LaporanPeminjaman> daftarPeminjaman = FXCollections.observableArrayList();
    private FilteredList<LaporanPeminjaman> dataTerfilter;

    @FXML
    public void initialize() {
        kolomId.setCellValueFactory(new PropertyValueFactory<>("id"));
        kolomNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        kolomRuangan.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getJenisRuangan() + " - " + cell.getValue().getNomorRuangan()));
        kolomTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggal"));
        kolomWaktu.setCellValueFactory(new PropertyValueFactory<>("waktu"));
        kolomStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        kolomStatus.setCellFactory(column -> new TableCell<LaporanPeminjaman, String>() {
            @Override
            protected void updateItem(String status, boolean kosong) {
                super.updateItem(status, kosong);
                if (kosong || status == null) {
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(status);
                badge.setMinWidth(Region.USE_PREF_SIZE);
                badge.setAlignment(Pos.CENTER);
                badge.getStyleClass().addAll("Badge", "Badge_" + status.toLowerCase());
                setAlignment(Pos.CENTER);
                setGraphic(badge);
            }
        });

        filterStatus.getItems().addAll(SEMUA_STATUS, "Menunggu", "Disetujui", "Ditolak", "Dibatalkan");
        filterStatus.setValue(SEMUA_STATUS);

        aturTanggal(tanggalMulai);
        aturTanggal(tanggalAkhir);

        dataTerfilter = new FilteredList<>(daftarPeminjaman, p -> true);
        tabelLaporan.setItems(dataTerfilter);
        dataTerfilter.addListener((ListChangeListener<LaporanPeminjaman>) change -> perbaruiJumlahLaporan());

        filterStatus.setOnAction(event -> terapkanFilter());
        tanggalMulai.setOnAction(event -> terapkanFilter());
        tanggalAkhir.setOnAction(event -> terapkanFilter());

        muatDataLaporan();

        Platform.runLater(() -> tabelLaporan.requestFocus());
    }

    private void muatDataLaporan() {
        try {
            daftarPeminjaman.setAll(laporanService.semuaLaporan());
        } catch (DatabaseException e) {
            e.printStackTrace();
            daftarPeminjaman.clear();
            Popup.error(e.getMessage());
        }
        perbaruiStatistik();
        perbaruiJumlahLaporan();
    }

    private void perbaruiStatistik() {
        long disetujui = daftarPeminjaman.stream().filter(p -> p.getStatus().equals("Disetujui")).count();
        long ditolak = daftarPeminjaman.stream().filter(p -> p.getStatus().equals("Ditolak")).count();

        totalPeminjamanLabel.setText(String.valueOf(daftarPeminjaman.size()));
        jumlahDisetujuiLabel.setText(String.valueOf(disetujui));
        jumlahDitolakLabel.setText(String.valueOf(ditolak));
    }

    private void terapkanFilter() {
        String status = filterStatus.getValue();
        LocalDate mulai = tanggalMulai.getValue();
        LocalDate akhir = tanggalAkhir.getValue();

        dataTerfilter.setPredicate(p -> {
            if (status != null && !status.equals(SEMUA_STATUS) && !p.getStatus().equals(status)) return false;
            if (mulai != null && p.getTanggalAsli().isBefore(mulai)) return false;
            if (akhir != null && p.getTanggalAsli().isAfter(akhir)) return false;
            return true;
        });
        perbaruiJumlahLaporan();
    }

    private void perbaruiJumlahLaporan() {
        jumlahLaporanLabel.setText(dataTerfilter.size() + " laporan");
    }

    private void aturTanggal(DatePicker dp) {
        dp.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate tgl) {
                return tgl == null ? "" : tgl.format(FORMAT_TANGGAL);
            }
            @Override public LocalDate fromString(String teks) {
                return (teks == null || teks.isBlank()) ? null : LocalDate.parse(teks, FORMAT_TANGGAL);
            }
        });
        dp.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            if (!dp.isShowing()) dp.show();
        });
    }
}

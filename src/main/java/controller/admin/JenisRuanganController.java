package controller.admin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import exception.DataTerpakaiException;
import exception.DatabaseException;
import exception.IsianTidakValidException;
import exception.ValidasiException;
import model.JenisKebutuhan;
import model.JenisRuangan;
import service.RuanganService;

public class JenisRuanganController {
    @FXML private TableView<JenisRuangan> jenisTable;
    @FXML private TableColumn<JenisRuangan, String> namaColumn;
    @FXML private TableColumn<JenisRuangan, String> pesertaColumn;
    @FXML private TableColumn<JenisRuangan, String> khususColumn;
    @FXML private TableColumn<JenisRuangan, String> kegiatanColumn;
    @FXML private TableColumn<JenisRuangan, String> keteranganColumn;
    @FXML private TableColumn<JenisRuangan, Void> aksiColumn;

    @FXML private TextField cariField;

    @FXML private Label totalLabel;
    @FXML private Label umumLabel;
    @FXML private Label khususLabel;
    @FXML private Label jumlahLabel;

    private final RuanganService ruanganService = new RuanganService();

    private final ObservableList<JenisRuangan> dataJenis = FXCollections.observableArrayList();
    private FilteredList<JenisRuangan> filteredData;
    private List<JenisKebutuhan> daftarKebutuhan = List.of();

    @FXML
    public void initialize() {
        namaColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));
        pesertaColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().teksBatasPeserta() + " orang"));
        khususColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isKhususDosenStaf() ? "Dosen & staf" : "Semua peminjam"));
        kegiatanColumn.setCellValueFactory(c -> new SimpleStringProperty(teksKegiatan(c.getValue())));
        keteranganColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getKeterangan() == null ? "-" : c.getValue().getKeterangan()));

        jenisTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        pesertaColumn.setStyle("-fx-alignment: CENTER;");
        khususColumn.setStyle("-fx-alignment: CENTER;");

        buatKolomAksi();

        filteredData = new FilteredList<>(dataJenis, j -> true);
        jenisTable.setItems(filteredData);
        cariField.textProperty().addListener((obs, lama, baru) -> terapkanFilter());

        try {
            daftarKebutuhan = ruanganService.semuaJenisKebutuhan();
        } catch (DatabaseException e) {
            e.printStackTrace();
            Popup.error(e.getMessage());
        }
        muatDataJenis();
    }

    private void muatDataJenis() {
        try {
            dataJenis.setAll(ruanganService.semuaJenisRuangan());
        } catch (DatabaseException e) {
            e.printStackTrace();
            dataJenis.clear();
            Popup.error(e.getMessage());
        }
        perbaruiStatistik();
        terapkanFilter();
    }

    private void terapkanFilter() {
        String keyword = cariField.getText() == null ? "" : cariField.getText().toLowerCase().trim();
        filteredData.setPredicate(j -> j.getNama().toLowerCase().contains(keyword)
                || teksKegiatan(j).toLowerCase().contains(keyword));
    }

    private void perbaruiStatistik() {
        int total = dataJenis.size();
        long khusus = dataJenis.stream().filter(JenisRuangan::isKhususDosenStaf).count();

        totalLabel.setText(String.valueOf(total));
        umumLabel.setText(String.valueOf(total - khusus));
        khususLabel.setText(String.valueOf(khusus));
        jumlahLabel.setText(total + " jenis ruangan terdaftar");
    }

    private String teksKegiatan(JenisRuangan j) {
        List<String> nama = new ArrayList<>();
        for (JenisKebutuhan k : daftarKebutuhan) {
            if (j.mendukung(k)) nama.add(k.getNamaSingkat());
        }
        return nama.isEmpty() ? "-" : String.join(", ", nama);
    }

    @FXML
    private void tambahJenisRuangan() {
        if (tampilkanForm(null)) {
            muatDataJenis();
            Popup.info("Jenis ruangan berhasil ditambahkan.");
        }
    }

    private void editJenisRuangan(JenisRuangan jenis) {
        if (tampilkanForm(jenis)) {
            muatDataJenis();
            Popup.info("Jenis ruangan berhasil diperbarui.");
        }
    }

    private boolean tampilkanForm(JenisRuangan jenis) {
        boolean tambah = jenis == null;

        Dialog<ButtonType> dialog = new Dialog<>();
        Popup.siapkan(dialog);
        dialog.setTitle(tambah ? "Tambah Jenis Ruangan" : "Edit Jenis Ruangan");
        dialog.setHeaderText(tambah ? "Masukkan data jenis ruangan baru" : "Ubah informasi jenis ruangan");

        ButtonType simpanButton = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(simpanButton, ButtonType.CANCEL);

        TextField namaField = new TextField();
        TextField minField = new TextField();
        TextField maksField = new TextField();
        CheckBox khususCheckBox = new CheckBox("Khusus dosen dan staf");
        TextField keteranganField = new TextField();

        namaField.setPromptText("Contoh: Ruang Seminar");
        minField.setPromptText("Contoh: 1");
        maksField.setPromptText("Contoh: 40");
        keteranganField.setPromptText("Opsional");

        Map<JenisKebutuhan, CheckBox> pilihanKegiatan = new LinkedHashMap<>();
        VBox kotakKegiatan = new VBox(6);
        for (JenisKebutuhan k : daftarKebutuhan) {
            CheckBox cb = new CheckBox(k.getNamaSingkat());
            pilihanKegiatan.put(k, cb);
            kotakKegiatan.getChildren().add(cb);
        }

        if (!tambah) {
            namaField.setText(jenis.getNama());
            minField.setText(String.valueOf(jenis.getMinPeserta()));
            maksField.setText(String.valueOf(jenis.getMaksPeserta()));
            khususCheckBox.setSelected(jenis.isKhususDosenStaf());
            keteranganField.setText(jenis.getKeterangan());
            pilihanKegiatan.forEach((k, cb) -> cb.setSelected(jenis.mendukung(k)));
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));
        grid.add(new Label("Nama Jenis"), 0, 0);        grid.add(namaField, 1, 0);
        grid.add(new Label("Minimal Peserta"), 0, 1);   grid.add(minField, 1, 1);
        grid.add(new Label("Maksimal Peserta"), 0, 2);  grid.add(maksField, 1, 2);
        grid.add(new Label("Hak Pakai"), 0, 3);         grid.add(khususCheckBox, 1, 3);
        grid.add(new Label("Kegiatan Diizinkan"), 0, 4); grid.add(kotakKegiatan, 1, 4);
        grid.add(new Label("Keterangan"), 0, 5);        grid.add(keteranganField, 1, 5);
        dialog.getDialogPane().setContent(grid);

        Button tombolSimpan = (Button) dialog.getDialogPane().lookupButton(simpanButton);
        tombolSimpan.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                Integer min = bacaAngka(minField.getText(), "Minimal peserta");
                Integer maks = bacaAngka(maksField.getText(), "Maksimal peserta");
                Set<Integer> idKegiatan = new HashSet<>();
                pilihanKegiatan.forEach((k, cb) -> {
                    if (cb.isSelected()) idKegiatan.add(k.getId());
                });

                if (tambah) {
                    ruanganService.tambahJenisRuangan(namaField.getText(), min, maks,
                            khususCheckBox.isSelected(), keteranganField.getText(), idKegiatan);
                } else {
                    ruanganService.ubahJenisRuangan(jenis, namaField.getText(), min, maks,
                            khususCheckBox.isSelected(), keteranganField.getText(), idKegiatan);
                }
            } catch (ValidasiException e) {
                Popup.peringatan(e.getMessage());
                event.consume();
            } catch (DatabaseException e) {
                e.printStackTrace();
                Popup.error(e.getMessage());
                event.consume();
            }
        });

        Optional<ButtonType> hasil = dialog.showAndWait();
        return hasil.isPresent() && hasil.get() == simpanButton;
    }

    private Integer bacaAngka(String teks, String namaIsian) throws IsianTidakValidException {
        if (teks == null || teks.isBlank()) return null;
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IsianTidakValidException(namaIsian + " harus berupa angka.");
        }
    }

    private void hapusJenisRuangan(JenisRuangan jenis) {
        boolean yakin = Popup.konfirmasi("Hapus Jenis Ruangan", "Hapus jenis ruangan?",
                "Apakah kamu yakin ingin menghapus " + jenis.getNama() + "?");
        if (!yakin) return;

        try {
            ruanganService.hapusJenisRuangan(jenis);
            muatDataJenis();
            Popup.info("Jenis ruangan berhasil dihapus.");
        } catch (DataTerpakaiException e) {
            Popup.peringatan(e.getMessage());
        } catch (DatabaseException e) {
            e.printStackTrace();
            Popup.error(e.getMessage());
        }
    }

    private void buatKolomAksi() {
        aksiColumn.setCellFactory(column -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button hapusButton = new Button("Hapus");
            private final HBox tombol = new HBox(8, editButton, hapusButton);

            {
                tombol.setAlignment(Pos.CENTER);

                editButton.getStyleClass().addAll("Btn_aksi", "Aksi_ubah");
                hapusButton.getStyleClass().addAll("Btn_aksi", "Aksi_hapus");
                editButton.setMinWidth(Region.USE_PREF_SIZE);
                hapusButton.setMinWidth(Region.USE_PREF_SIZE);

                editButton.setOnAction(event -> editJenisRuangan(getTableView().getItems().get(getIndex())));
                hapusButton.setOnAction(event -> hapusJenisRuangan(getTableView().getItems().get(getIndex())));

                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : tombol);
            }
        });
    }
}

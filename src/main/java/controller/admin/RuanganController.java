package controller.admin;

import java.util.List;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.util.StringConverter;

import exception.DataTerpakaiException;
import exception.DatabaseException;
import exception.ValidasiException;
import model.JenisRuangan;
import model.Ruangan;
import service.RuanganService;

public class RuanganController {
        @FXML private TableView<Ruangan> ruanganTable;
        @FXML private TableColumn<Ruangan, String> kodeColumn;
        @FXML private TableColumn<Ruangan, String> namaColumn;
        @FXML private TableColumn<Ruangan, Integer> lantaiColumn;
        @FXML private TableColumn<Ruangan, String> jenisColumn;
        @FXML private TableColumn<Ruangan, Integer> kapasitasColumn;
        @FXML private TableColumn<Ruangan, String> fasilitasColumn;
        @FXML private TableColumn<Ruangan, Void> aksiColumn;

        @FXML private TextField cariField;
        @FXML private ComboBox<String> lantaiFilter;
        @FXML private ComboBox<String> jenisFilter;

        @FXML private Label totalLabel;
        @FXML private Label kelasLabel;
        @FXML private Label labLabel;
        @FXML private Label jumlahLabel;

        private static final String SEMUA_LANTAI = "Semua Lantai";
        private static final String SEMUA_JENIS = "Semua Jenis";

        private final RuanganService ruanganService = new RuanganService();

        private final ObservableList<Ruangan> dataRuangan = FXCollections.observableArrayList();
        private FilteredList<Ruangan> filteredData;
        private List<JenisRuangan> daftarJenis = List.of();

        @FXML
        public void initialize() {
                kodeColumn.setCellValueFactory(new PropertyValueFactory<>("kodeRuangan"));
                namaColumn.setCellValueFactory(new PropertyValueFactory<>("namaRuangan"));
                lantaiColumn.setCellValueFactory(new PropertyValueFactory<>("lantai"));
                jenisColumn.setCellValueFactory(new PropertyValueFactory<>("jenisRuangan"));
                kapasitasColumn.setCellValueFactory(new PropertyValueFactory<>("kapasitas"));
                fasilitasColumn.setCellValueFactory(new PropertyValueFactory<>("fasilitas"));

                ruanganTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

                kodeColumn.setStyle("-fx-alignment: CENTER;");
                lantaiColumn.setStyle("-fx-alignment: CENTER;");
                jenisColumn.setStyle("-fx-alignment: CENTER;");
                kapasitasColumn.setStyle("-fx-alignment: CENTER;");
                fasilitasColumn.setStyle("-fx-alignment: CENTER;");

                buatKolomAksi();

                lantaiFilter.getItems().addAll(SEMUA_LANTAI, "Lantai 1", "Lantai 2", "Lantai 3");
                lantaiFilter.setValue(SEMUA_LANTAI);

                jenisFilter.getItems().add(SEMUA_JENIS);
                jenisFilter.setValue(SEMUA_JENIS);

                filteredData = new FilteredList<>(dataRuangan, p -> true);
                ruanganTable.setItems(filteredData);

                cariField.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
                lantaiFilter.valueProperty().addListener((obs, lama, baru) -> terapkanFilter());
                jenisFilter.valueProperty().addListener((obs, lama, baru) -> terapkanFilter());

                try {
                        daftarJenis = ruanganService.semuaJenisRuangan();
                        daftarJenis.forEach(j -> jenisFilter.getItems().add(j.getNama()));
                } catch (DatabaseException e) {
                        e.printStackTrace();
                        Popup.error(e.getMessage());
                }
                muatDataRuangan();
        }

        private void muatDataRuangan() {
                try {
                        dataRuangan.setAll(ruanganService.semuaRuangan());
                } catch (DatabaseException e) {
                        e.printStackTrace();
                        dataRuangan.clear();
                        Popup.error(e.getMessage());
                }
                perbaruiStatistik();
                terapkanFilter();
        }

        private void terapkanFilter() {
                String keyword = cariField.getText() == null ? "" : cariField.getText().toLowerCase().trim();
                String lantaiTerpilih = lantaiFilter.getValue();
                String jenisTerpilih = jenisFilter.getValue();

                filteredData.setPredicate(ruangan -> {
                        boolean cocokPencarian = ruangan.getKodeRuangan().toLowerCase().contains(keyword)
                                        || ruangan.getNamaRuangan().toLowerCase().contains(keyword);

                        boolean cocokLantai = lantaiTerpilih == null
                                        || lantaiTerpilih.equals(SEMUA_LANTAI)
                                        || lantaiTerpilih.equals("Lantai " + ruangan.getLantai());

                        boolean cocokJenis = jenisTerpilih == null
                                        || jenisTerpilih.equals(SEMUA_JENIS)
                                        || jenisTerpilih.equals(ruangan.getJenisRuangan());

                        return cocokPencarian && cocokLantai && cocokJenis;
                });
        }

        private void perbaruiStatistik() {
                int total = dataRuangan.size();
                long kelas = dataRuangan.stream().filter(r -> r.getJenisRuangan().equals("Ruang Kelas")).count();
                long lab = dataRuangan.stream().filter(r -> r.getJenisRuangan().equals("Laboratorium")).count();

                totalLabel.setText(String.valueOf(total));
                kelasLabel.setText(String.valueOf(kelas));
                labLabel.setText(String.valueOf(lab));
                jumlahLabel.setText(total + " ruangan terdaftar");
        }

        @FXML
        private void tambahRuangan() {
                if (tampilkanForm(null)) {
                        muatDataRuangan();
                        Popup.info("Data ruangan berhasil ditambahkan.");
                }
        }

        private void editRuangan(Ruangan ruangan) {
                if (tampilkanForm(ruangan)) {
                        muatDataRuangan();
                        Popup.info("Data ruangan berhasil diperbarui.");
                }
        }

        private boolean tampilkanForm(Ruangan ruangan) {
                boolean tambah = ruangan == null;

                Dialog<ButtonType> dialog = new Dialog<>();
                Popup.siapkan(dialog);
                dialog.setTitle(tambah ? "Tambah Ruangan" : "Edit Ruangan");
                dialog.setHeaderText(tambah ? "Masukkan data ruangan baru" : "Ubah informasi ruangan");

                ButtonType simpanButton = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
                dialog.getDialogPane().getButtonTypes().addAll(simpanButton, ButtonType.CANCEL);

                TextField kodeField = new TextField();
                TextField namaField = new TextField();
                ComboBox<Integer> lantaiCombo = new ComboBox<>();
                ComboBox<JenisRuangan> jenisCombo = new ComboBox<>();
                TextField kapasitasField = new TextField();
                TextField fasilitasField = new TextField();

                kodeField.setPromptText("Contoh: 1.1 atau LAB1");
                namaField.setPromptText("Contoh: Ruang 1.1");
                fasilitasField.setPromptText("Contoh: Proyektor, AC, papan tulis");

                lantaiCombo.getItems().addAll(1, 2, 3);
                lantaiCombo.setPromptText("Pilih lantai");
                lantaiCombo.setMaxWidth(Double.MAX_VALUE);

                jenisCombo.getItems().setAll(daftarJenis);
                jenisCombo.setPromptText("Pilih jenis ruangan");
                jenisCombo.setMaxWidth(Double.MAX_VALUE);
                jenisCombo.setConverter(new StringConverter<>() {
                        @Override public String toString(JenisRuangan j) {
                                return j == null ? "" : j.getNama() + " (" + j.teksBatasPeserta() + " orang)";
                        }
                        @Override public JenisRuangan fromString(String s) {
                                return null;
                        }
                });

                kapasitasField.setEditable(false);
                kapasitasField.setPromptText("Otomatis dari jenis ruangan");
                jenisCombo.valueProperty().addListener((obs, lama, baru) ->
                                kapasitasField.setText(baru == null ? "" : String.valueOf(baru.getMaksPeserta())));

                if (!tambah) {
                        kodeField.setText(ruangan.getKodeRuangan());
                        kodeField.setEditable(false);
                        namaField.setText(ruangan.getNamaRuangan());
                        lantaiCombo.setValue(ruangan.getLantai());
                        fasilitasField.setText(ruangan.getFasilitas());
                        for (JenisRuangan j : daftarJenis) {
                                if (j.getId() == ruangan.getIdJenisRuangan()) jenisCombo.setValue(j);
                        }
                }

                GridPane grid = new GridPane();
                grid.setHgap(12);
                grid.setVgap(12);
                grid.setPadding(new Insets(20));
                grid.add(new Label("Kode Ruangan"), 0, 0);  grid.add(kodeField, 1, 0);
                grid.add(new Label("Nama Ruangan"), 0, 1);  grid.add(namaField, 1, 1);
                grid.add(new Label("Lantai"), 0, 2);        grid.add(lantaiCombo, 1, 2);
                grid.add(new Label("Jenis Ruangan"), 0, 3); grid.add(jenisCombo, 1, 3);
                grid.add(new Label("Kapasitas"), 0, 4);     grid.add(kapasitasField, 1, 4);
                grid.add(new Label("Fasilitas"), 0, 5);     grid.add(fasilitasField, 1, 5);
                dialog.getDialogPane().setContent(grid);

                Button tombolSimpan = (Button) dialog.getDialogPane().lookupButton(simpanButton);
                tombolSimpan.addEventFilter(ActionEvent.ACTION, event -> {
                        try {
                                if (tambah) {
                                        ruanganService.tambahRuangan(kodeField.getText(), namaField.getText(),
                                                        lantaiCombo.getValue(), jenisCombo.getValue(), fasilitasField.getText());
                                } else {
                                        ruanganService.ubahRuangan(ruangan, namaField.getText(),
                                                        lantaiCombo.getValue(), jenisCombo.getValue(), fasilitasField.getText());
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

        private void hapusRuangan(Ruangan ruangan) {
                boolean yakin = Popup.konfirmasi("Hapus Ruangan", "Hapus data ruangan?",
                                "Apakah kamu yakin ingin menghapus " + ruangan.getNamaRuangan() + "?");
                if (!yakin) return;

                try {
                        ruanganService.hapusRuangan(ruangan);
                        muatDataRuangan();
                        Popup.info("Data ruangan berhasil dihapus.");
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

                                editButton.setOnAction(event -> editRuangan(getTableView().getItems().get(getIndex())));
                                hapusButton.setOnAction(event -> hapusRuangan(getTableView().getItems().get(getIndex())));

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

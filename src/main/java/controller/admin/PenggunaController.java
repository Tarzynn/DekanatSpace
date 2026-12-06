package controller.admin;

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

import exception.DataTerpakaiException;
import exception.DatabaseException;
import exception.ValidasiException;
import model.Pengguna;
import service.PenggunaService;

public class PenggunaController {
    @FXML private TextField cariPenggunaField;
    @FXML private ComboBox<String> filterRole;

    @FXML private TableView<Pengguna> tabelPengguna;
    @FXML private TableColumn<Pengguna, String> kolomNim;
    @FXML private TableColumn<Pengguna, String> kolomNama;
    @FXML private TableColumn<Pengguna, String> kolomEmail;
    @FXML private TableColumn<Pengguna, String> kolomRole;
    @FXML private TableColumn<Pengguna, String> kolomStatus;
    @FXML private TableColumn<Pengguna, Void> kolomAksi;

    @FXML private Label totalPenggunaLabel;
    @FXML private Label jumlahMahasiswaLabel;
    @FXML private Label jumlahDosenLabel;
    @FXML private Label jumlahStaffLabel;
    @FXML private Label jumlahPenggunaLabel;

    private static final String SEMUA_PERAN = "Semua Peran";

    private final PenggunaService penggunaService = new PenggunaService();

    private final ObservableList<Pengguna> daftarPengguna = FXCollections.observableArrayList();
    private FilteredList<Pengguna> dataTerfilter;

    @FXML
    public void initialize() {
        filterRole.getItems().addAll(SEMUA_PERAN, "Mahasiswa", "Dosen", "Staff");
        filterRole.setValue(SEMUA_PERAN);

        kolomNim.setCellValueFactory(new PropertyValueFactory<>("nimNip"));
        kolomNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        kolomEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        kolomRole.setCellValueFactory(new PropertyValueFactory<>("labelPeran"));
        kolomStatus.setCellValueFactory(new PropertyValueFactory<>("labelStatus"));

        kolomEmail.setCellFactory(kolom -> new TableCell<>() {
            @Override
            protected void updateItem(String email, boolean kosong) {
                super.updateItem(email, kosong);
                setText(kosong ? null : (email == null || email.isBlank() ? "-" : email));
            }
        });

        dataTerfilter = new FilteredList<>(daftarPengguna, p -> true);
        tabelPengguna.setItems(dataTerfilter);

        cariPenggunaField.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        filterRole.valueProperty().addListener((obs, lama, baru) -> terapkanFilter());

        aturKolomAksi();
        muatDataPengguna();
    }

    private void muatDataPengguna() {
        try {
            daftarPengguna.setAll(penggunaService.semuaPengguna());
        } catch (DatabaseException e) {
            e.printStackTrace();
            daftarPengguna.clear();
            Popup.error(e.getMessage());
        }
        perbaruiStatistik();
        terapkanFilter();
    }

    private void perbaruiStatistik() {
        int mahasiswa = 0, dosen = 0, staff = 0;
        for (Pengguna p : daftarPengguna) {
            switch (p.getPeran()) {
                case "MAHASISWA" -> mahasiswa++;
                case "DOSEN"     -> dosen++;
                case "STAFF"     -> staff++;
                default          -> { }
            }
        }
        totalPenggunaLabel.setText(String.valueOf(daftarPengguna.size()));
        jumlahMahasiswaLabel.setText(String.valueOf(mahasiswa));
        jumlahDosenLabel.setText(String.valueOf(dosen));
        jumlahStaffLabel.setText(String.valueOf(staff));
        jumlahPenggunaLabel.setText(daftarPengguna.size() + " pengguna terdaftar");
    }

    private void terapkanFilter() {
        String kataKunci = cariPenggunaField.getText() == null ? "" : cariPenggunaField.getText().toLowerCase().trim();
        String peranDipilih = filterRole.getValue();

        dataTerfilter.setPredicate(p -> {
            boolean cocokPencarian = p.getNimNip().toLowerCase().contains(kataKunci)
                    || p.getNama().toLowerCase().contains(kataKunci)
                    || (p.getEmail() != null && p.getEmail().toLowerCase().contains(kataKunci));

            boolean cocokPeran = peranDipilih == null
                    || peranDipilih.equals(SEMUA_PERAN)
                    || p.getPeran().equalsIgnoreCase(peranDipilih);

            return cocokPencarian && cocokPeran;
        });
    }

    private void aturKolomAksi() {
        kolomAksi.setCellFactory(kolom -> new TableCell<>() {
            private final Button tombolDetail = new Button("Detail");
            private final Button tombolUbah = new Button("Ubah");
            private final Button tombolHapus = new Button("Hapus");
            private final HBox tombol = new HBox(5, tombolDetail, tombolUbah, tombolHapus);

            {
                tombolDetail.getStyleClass().addAll("Btn_aksi", "Aksi_detail");
                tombolUbah.getStyleClass().addAll("Btn_aksi", "Aksi_ubah");
                tombolHapus.getStyleClass().addAll("Btn_aksi", "Aksi_hapus");
                tombolDetail.setMinWidth(Region.USE_PREF_SIZE);
                tombolUbah.setMinWidth(Region.USE_PREF_SIZE);
                tombolHapus.setMinWidth(Region.USE_PREF_SIZE);
                tombol.setAlignment(Pos.CENTER);

                tombolDetail.setOnAction(e -> tampilkanDetail(getTableView().getItems().get(getIndex())));
                tombolUbah.setOnAction(e -> tampilkanForm(getTableView().getItems().get(getIndex())));
                tombolHapus.setOnAction(e -> hapusPengguna(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean kosong) {
                super.updateItem(item, kosong);
                setGraphic(kosong ? null : tombol);
            }
        });
    }

    private void hapusPengguna(Pengguna pengguna) {
        boolean yakin = Popup.konfirmasi("Hapus Pengguna", "Hapus " + pengguna.getNama() + "?",
                "Apakah kamu yakin ingin menghapus data pengguna ini?");
        if (!yakin) return;

        try {
            penggunaService.hapusPengguna(pengguna);
            muatDataPengguna();
            Popup.info("Data pengguna berhasil dihapus.");
        } catch (DataTerpakaiException e) {
            Popup.peringatan(e.getMessage());
        } catch (DatabaseException e) {
            e.printStackTrace();
            Popup.error(e.getMessage());
        }
    }

    @FXML
    private void tambahPengguna() {
        tampilkanForm(null);
    }

    private void tampilkanForm(Pengguna pengguna) {
        boolean tambah = pengguna == null;

        Dialog<ButtonType> dialog = new Dialog<>();
        Popup.siapkan(dialog);
        dialog.getDialogPane().setPrefWidth(470);
        dialog.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        dialog.setTitle(tambah ? "Tambah Pengguna" : "Ubah Pengguna");
        dialog.setHeaderText(tambah ? "Masukkan data pengguna baru" : "Ubah informasi pengguna");

        ButtonType tombolSimpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(tombolSimpan, ButtonType.CANCEL);

        TextField nimField = new TextField();
        TextField namaField = new TextField();
        TextField emailField = new TextField();
        ComboBox<String> peranBox = new ComboBox<>();
        PasswordField passwordField = new PasswordField();
        CheckBox aktifCheckBox = new CheckBox("Pengguna aktif (boleh login)");

        nimField.setPromptText("Masukkan NIM/NIP");
        namaField.setPromptText("Masukkan nama");
        emailField.setPromptText("Masukkan email (opsional)");
        peranBox.getItems().addAll("Mahasiswa", "Dosen", "Staff");
        peranBox.setPromptText("Pilih peran");
        passwordField.setPromptText(tambah ? "Minimal 6 karakter" : "Kosongkan jika tidak diubah");

        for (Control c : new Control[]{nimField, namaField, emailField, peranBox, passwordField}) {
            c.setPrefWidth(260);
            c.setPrefHeight(38);
        }

        if (!tambah) {
            nimField.setText(pengguna.getNimNip());
            nimField.setDisable(true);
            namaField.setText(pengguna.getNama());
            emailField.setText(pengguna.getEmail() == null ? "" : pengguna.getEmail());
            peranBox.setValue(pengguna.getLabelPeran());
            aktifCheckBox.setSelected(pengguna.isAktif());
        } else {
            aktifCheckBox.setSelected(true);
        }

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(15));
        form.add(new Label("NIM/NIP"), 0, 0);  form.add(nimField, 1, 0);
        form.add(new Label("Nama"), 0, 1);     form.add(namaField, 1, 1);
        form.add(new Label("Email"), 0, 2);    form.add(emailField, 1, 2);
        form.add(new Label("Peran"), 0, 3);    form.add(peranBox, 1, 3);
        form.add(new Label("Password"), 0, 4); form.add(passwordField, 1, 4);
        form.add(new Label("Status"), 0, 5);   form.add(aktifCheckBox, 1, 5);
        dialog.getDialogPane().setContent(form);

        Button tombol = (Button) dialog.getDialogPane().lookupButton(tombolSimpan);
        tombol.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                if (tambah) {
                    penggunaService.tambahPengguna(nimField.getText(), namaField.getText(), emailField.getText(),
                            peranBox.getValue(), aktifCheckBox.isSelected(), passwordField.getText());
                } else {
                    penggunaService.ubahPengguna(pengguna, namaField.getText(), emailField.getText(),
                            peranBox.getValue(), aktifCheckBox.isSelected(), passwordField.getText());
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

        dialog.showAndWait().ifPresent(hasil -> {
            if (hasil == tombolSimpan) {
                muatDataPengguna();
                Popup.info(tambah ? "Pengguna berhasil ditambahkan." : "Data pengguna berhasil diperbarui.");
            }
        });
    }

    private void tampilkanDetail(Pengguna p) {
        Alert detail = new Alert(Alert.AlertType.INFORMATION);
        Popup.siapkan(detail);
        detail.setTitle("Detail Pengguna");
        detail.setHeaderText(p.getNama());
        detail.setContentText(
                "NIM/NIP: " + p.getNimNip()
                + "\nNama: " + p.getNama()
                + "\nEmail: " + (p.getEmail() == null ? "-" : p.getEmail())
                + "\nPeran: " + p.getLabelPeran()
                + "\nStatus: " + p.getLabelStatus());
        detail.showAndWait();
    }
}

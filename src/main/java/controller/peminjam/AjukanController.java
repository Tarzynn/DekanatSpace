package controller.peminjam;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import javafx.util.StringConverter;

import app.App;
import exception.AplikasiException;
import exception.DatabaseException;
import exception.IsianKosongException;
import exception.IsianTidakValidException;
import exception.JadwalBentrokException;
import exception.SesiBerakhirException;
import exception.ValidasiException;
import model.JadwalPinjam;
import model.JenisKebutuhan;
import model.JenisRuangan;
import model.Peminjam;
import model.Ruangan;
import model.Slot;
import service.JadwalService;
import service.PeminjamanService;
import service.RuanganService;
import service.Sesi;

public class AjukanController {
    private Consumer<String> onPindah = menu -> {};

    public void setOnPindah(Consumer<String> aksi) {
        onPindah = aksi;
    }

    @FXML private ToggleGroup grupKeperluan;
    @FXML private Label lblInfo;

    @FXML private ComboBox<String> cbLantai;
    @FXML private ComboBox<Ruangan> cbRuang;
    @FXML private DatePicker dpTanggal;
    @FXML private Label lblPeserta;
    @FXML private TextField txtPeserta;
    @FXML private ToggleGroup grupDurasi, grupJam;
    @FXML private Label lblJamSelesai;

    @FXML private Label lblDaftarKosong;
    @FXML private VBox daftarJadwal;
    @FXML private Label lblNamaKegiatan;
    @FXML private TextField txtNamaKegiatan;
    @FXML private VBox boxSurat;
    @FXML private Label lblNamaFile;
    @FXML private Label lblCatatan;

    @FXML private Label lblPesan;
    private final PauseTransition timerPesan = new PauseTransition(Duration.seconds(3));

    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH.mm");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RuanganService ruanganService = new RuanganService();
    private final JadwalService jadwalService = new JadwalService();
    private final PeminjamanService peminjamanService = new PeminjamanService();

    private Peminjam peminjam;
    private List<JenisKebutuhan> semuaKebutuhan = new ArrayList<>();
    private List<Ruangan> semuaRuangan = new ArrayList<>();

    private final List<JadwalPinjam> daftar = new ArrayList<>();
    private File fileSurat;
    private boolean sedangMengirim;

    @FXML
    private void initialize() {
        peminjam = Sesi.getPeminjam();
        if (peminjam == null) {
            Platform.runLater(() -> pindahHalaman("LoginView"));
            return;
        }

        kunciPilihan(grupKeperluan);
        kunciPilihan(grupDurasi);
        kunciPilihan(grupJam);

        try {
            semuaKebutuhan = ruanganService.semuaJenisKebutuhan();
            semuaRuangan = ruanganService.semuaRuangan();
        } catch (DatabaseException e) {
            e.printStackTrace();
            pesanPeringatan(e.getMessage());
        }

        dpTanggal.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate tgl) {
                return tgl == null ? "" : tgl.format(FORMAT_TANGGAL);
            }
            @Override public LocalDate fromString(String teks) {
                return (teks == null || teks.isBlank()) ? null : LocalDate.parse(teks, FORMAT_TANGGAL);
            }
        });
        dpTanggal.setDayCellFactory(dp -> new DateCell() {
            @Override public void updateItem(LocalDate tgl, boolean kosong) {
                super.updateItem(tgl, kosong);
                setDisable(kosong || tgl.isBefore(LocalDate.now()));
            }
        });
        dpTanggal.setValue(LocalDate.now());
        dpTanggal.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            if (!dpTanggal.isShowing()) dpTanggal.show();
        });

        aturTampilanRuang();

        cbLantai.getItems().addAll("Lantai 1", "Lantai 2", "Lantai 3");
        cbLantai.valueProperty().addListener((obs, lama, baru) -> isiRuangan());
        cbRuang.valueProperty().addListener((obs, lama, baru) -> {
            perbaruiBatasPeserta();
            perbaruiJam();
        });
        dpTanggal.valueProperty().addListener((obs, lama, baru) -> perbaruiJam());
        grupDurasi.selectedToggleProperty().addListener((obs, lama, baru) -> perbaruiJam());
        grupJam.selectedToggleProperty().addListener((obs, lama, baru) -> perbaruiJamSelesai());
        grupKeperluan.selectedToggleProperty().addListener((obs, lama, baru) -> perbaruiKeperluan());

        cbLantai.getSelectionModel().selectFirst();
        perbaruiKeperluan();
        tampilkanDaftar();

        terapkanPilihanDariJadwal();
    }

    private JenisKebutuhan kebutuhanTerpilih() {
        String teks = teksTerpilih(grupKeperluan);
        for (JenisKebutuhan k : semuaKebutuhan) {
            if (k.getNamaSingkat().equalsIgnoreCase(teks)) return k;
        }
        return null;
    }

    private void perbaruiKeperluan() {
        JenisKebutuhan k = kebutuhanTerpilih();
        if (k == null) return;

        String nama = k.getNamaSingkat().toLowerCase();
        lblInfo.getStyleClass().removeAll("Info_hijau", "Info_kuning");
        if (k.isPerluVerifikasi()) {
            lblInfo.setText("Peminjaman untuk " + nama
                    + (k.isWajibSurat() ? " wajib mengunggah surat dan" : "")
                    + " menunggu verifikasi admin.");
            lblInfo.getStyleClass().add("Info_kuning");
            lblCatatan.setText("Status awal MENUNGGU sampai diverifikasi admin.");
        } else {
            lblInfo.setText("Peminjaman untuk " + nama
                    + (k.isWajibSurat() ? " wajib mengunggah surat dan" : "")
                    + " langsung disetujui setelah dikirim.");
            lblInfo.getStyleClass().add("Info_hijau");
            lblCatatan.setText("Langsung disetujui, tanpa menunggu admin.");
        }

        lblNamaKegiatan.setText(k.getLabelKegiatan());
        txtNamaKegiatan.setPromptText(switch (k.getNama()) {
            case "PERKULIAHAN" -> "Cth: Pemrograman berorientasi obyek";
            case "PRAKTIKUM"   -> "Cth: Praktikum Basis Data";
            case "RAPAT"       -> "Cth: Rapat koordinasi kurikulum";
            default            -> "Cth: Rapat kerja HIMA";
        });

        boxSurat.setVisible(k.isWajibSurat());
        boxSurat.setManaged(k.isWajibSurat());

        isiRuangan();

        int sebelum = daftar.size();
        daftar.removeIf(j -> !jadwalSesuai(k, j));
        if (daftar.size() < sebelum) {
            pesanPeringatan((sebelum - daftar.size())
                    + " jadwal dihapus dari daftar karena ruangannya tidak sesuai untuk " + nama + ".");
        }
        tampilkanDaftar();
    }

    private boolean jadwalSesuai(JenisKebutuhan k, JadwalPinjam j) {
        try {
            peminjamanService.validasiJadwal(peminjam, k, j);
            return true;
        } catch (ValidasiException e) {
            return false;
        }
    }

    private int lantaiDipilih() {
        return cbLantai.getSelectionModel().getSelectedIndex() + 1;
    }

    private void isiRuangan() {
        JenisKebutuhan k = kebutuhanTerpilih();
        int lantai = lantaiDipilih();

        List<Ruangan> boleh = semuaRuangan.stream()
                .filter(r -> r.getLantai() == lantai)
                .filter(r -> k != null && r.getJenis().mendukung(k))
                .filter(r -> peminjam.bolehMemakai(r.getJenis()))
                .toList();

        Ruangan lama = cbRuang.getValue();
        cbRuang.getItems().setAll(boleh);
        cbRuang.setPromptText(boleh.isEmpty() ? "Tidak ada ruangan yang sesuai" : "Pilih ruangan");

        Ruangan pilih = lama == null ? null : cariRuangan(boleh, lama.getKodeRuangan());
        if (pilih != null) {
            cbRuang.setValue(pilih);
        } else if (!boleh.isEmpty()) {
            cbRuang.getSelectionModel().selectFirst();
        }
        perbaruiBatasPeserta();
        perbaruiJam();
    }

    private Ruangan cariRuangan(List<Ruangan> daftarRuang, String kode) {
        for (Ruangan r : daftarRuang) {
            if (r.getKodeRuangan().equals(kode)) return r;
        }
        return null;
    }

    private void aturTampilanRuang() {
        cbRuang.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Ruangan r, boolean empty) {
                super.updateItem(r, empty);
                setText(null);
                if (empty || r == null) {
                    setGraphic(null);
                    return;
                }
                Label nama = new Label(r.getNamaRuangan());
                nama.getStyleClass().add("Dropdown_nama");
                VBox isi = new VBox(2, nama);
                String fasilitas = r.getFasilitas();
                if (fasilitas != null && !fasilitas.isBlank()) {
                    Label lblFasilitas = new Label(fasilitas);
                    lblFasilitas.getStyleClass().add("Dropdown_fasilitas");
                    isi.getChildren().add(lblFasilitas);
                }
                setGraphic(isi);
            }
        });
        cbRuang.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Ruangan r, boolean empty) {
                super.updateItem(r, empty);
                setText(empty || r == null ? cbRuang.getPromptText() : r.getNamaRuangan());
            }
        });
    }

    private void perbaruiBatasPeserta() {
        Ruangan r = cbRuang.getValue();
        if (r == null) {
            lblPeserta.setText("Jumlah Peserta");
            return;
        }
        JenisRuangan jenis = r.getJenis();
        lblPeserta.setText("Jumlah Peserta (" + jenis.teksBatasPeserta() + ")");
    }

    private int sksDipilih() {
        return Integer.parseInt(teksTerpilih(grupDurasi).substring(0, 1));
    }

    private int slotDipilih() {
        Toggle t = grupJam.getSelectedToggle();
        return t == null ? 0 : grupJam.getToggles().indexOf(t) + 1;
    }

    private void perbaruiJam() {
        Ruangan r = cbRuang.getValue();
        LocalDate tanggal = dpTanggal.getValue();
        int sks = sksDipilih();

        String[] status = JadwalService.kosongSemua();
        if (r != null && tanggal != null) {
            try {
                status = jadwalService.statusRuangan(r.getKodeRuangan(), tanggal);
            } catch (DatabaseException e) {
                e.printStackTrace();
                pesanPeringatan(e.getMessage());
            }
        }

        List<Toggle> semuaJam = grupJam.getToggles();
        for (int i = 0; i < semuaJam.size(); i++) {
            int slot = i + 1;
            boolean bisa = r != null && tanggal != null && Slot.valid(slot, sks)
                    && !LocalDateTime.of(tanggal, Slot.mulai(slot)).isBefore(LocalDateTime.now());

            if (bisa) {
                for (int s = slot; s < slot + sks; s++) {
                    if (!status[s].equals(JadwalService.KOSONG)) bisa = false;
                }
                JadwalPinjam calon = new JadwalPinjam(r, tanggal, slot, sks, 0);
                for (JadwalPinjam j : daftar) {
                    if (calon.bentrokDengan(j)) bisa = false;
                }
            }
            ((ToggleButton) semuaJam.get(i)).setDisable(!bisa);
        }

        Toggle terpilih = grupJam.getSelectedToggle();
        if (terpilih == null || ((ToggleButton) terpilih).isDisable()) {
            Toggle pengganti = null;
            for (Toggle t : semuaJam) {
                if (!((ToggleButton) t).isDisable()) {
                    pengganti = t;
                    break;
                }
            }
            grupJam.selectToggle(pengganti);
        }
        perbaruiJamSelesai();
    }

    private void perbaruiJamSelesai() {
        int slot = slotDipilih();
        lblJamSelesai.setText(slot == 0 ? "–" : Slot.selesai(slot, sksDipilih()).format(FORMAT_JAM));
    }

    @FXML
    private void tambahKeDaftar() {
        JadwalPinjam baru;
        try {
            baru = buatJadwalDariForm();
            peminjamanService.validasiJadwal(peminjam, kebutuhanTerpilih(), baru);
            for (JadwalPinjam j : daftar) {
                if (baru.bentrokDengan(j)) {
                    throw new JadwalBentrokException("Jadwal bentrok dengan jadwal lain di daftar.");
                }
            }
            if (peminjamanService.cekBentrok(baru)) {
                throw new JadwalBentrokException("Slot tersebut sudah dipakai peminjaman lain.");
            }
        } catch (ValidasiException e) {
            pesanPeringatan(e.getMessage());
            return;
        } catch (DatabaseException e) {
            e.printStackTrace();
            pesanPeringatan(e.getMessage());
            return;
        }

        daftar.add(baru);
        txtPeserta.clear();
        tampilkanDaftar();
        perbaruiJam();
    }

    private JadwalPinjam buatJadwalDariForm() throws IsianKosongException, IsianTidakValidException {
        if (kebutuhanTerpilih() == null || cbRuang.getValue() == null) {
            throw new IsianKosongException("Ruangan", "Pilih ruangan terlebih dahulu.");
        }
        int slot = slotDipilih();
        if (slot == 0) {
            throw new IsianKosongException("Jam mulai", "Tidak ada jam mulai yang masih kosong untuk durasi ini.");
        }
        String teksPeserta = txtPeserta.getText().trim();
        if (teksPeserta.isEmpty()) {
            throw new IsianKosongException("Jumlah peserta");
        }
        int peserta;
        try {
            peserta = Integer.parseInt(teksPeserta);
        } catch (NumberFormatException e) {
            throw new IsianTidakValidException("Jumlah peserta harus berupa angka.");
        }
        return new JadwalPinjam(cbRuang.getValue(), dpTanggal.getValue(), slot, sksDipilih(), peserta);
    }

    private void tampilkanDaftar() {
        daftarJadwal.getChildren().clear();
        lblDaftarKosong.setVisible(daftar.isEmpty());

        for (JadwalPinjam j : daftar) {
            Label info = new Label(j.ruangan().getNamaRuangan() + " • " + j.tanggal().format(FORMAT_TANGGAL) + "\n"
                    + j.jamMulai().format(FORMAT_JAM) + "–" + j.jamSelesai().format(FORMAT_JAM)
                    + " (" + j.sks() + " SKS) • " + j.peserta() + " peserta");
            info.getStyleClass().add("Item_jadwal");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Hyperlink hapus = new Hyperlink("Hapus");
            hapus.getStyleClass().add("Link_hapus");
            hapus.setOnAction(e -> {
                daftar.remove(j);
                tampilkanDaftar();
                perbaruiJam();
            });

            HBox baris = new HBox(info, spacer, hapus);
            baris.getStyleClass().add("Baris_jadwal");
            daftarJadwal.getChildren().add(baris);
        }
    }

    @FXML
    private void pilihSurat() {
        FileChooser pemilih = new FileChooser();
        pemilih.setTitle("Pilih file surat");
        pemilih.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF / Gambar", "*.pdf", "*.png", "*.jpg"));
        File file = pemilih.showOpenDialog(txtNamaKegiatan.getScene().getWindow());
        if (file != null) {
            fileSurat = file;
            lblNamaFile.setText(file.getName());
        }
    }

    @FXML
    private void pinjamSekarang() {
        if (sedangMengirim) return;
        JenisKebutuhan k = kebutuhanTerpilih();

        try {
            String id = peminjamanService.ajukan(peminjam, k, txtNamaKegiatan.getText(),
                    k != null && k.isWajibSurat() ? fileSurat : null, daftar);
            sedangMengirim = true;

            pesanSukses(k.statusAwal().equals("DISETUJUI")
                    ? "Peminjaman " + id + " berhasil dan langsung disetujui."
                    : "Peminjaman " + id + " terkirim dan menunggu verifikasi admin.");

            PauseTransition jeda = new PauseTransition(Duration.seconds(1.5));
            jeda.setOnFinished(e -> onPindah.accept("beranda"));
            jeda.play();
        } catch (SesiBerakhirException e) {
            pesanPeringatan(e.getMessage());
            PauseTransition jeda = new PauseTransition(Duration.seconds(1.5));
            jeda.setOnFinished(ev -> pindahHalaman("LoginView"));
            jeda.play();
        } catch (ValidasiException e) {
            pesanPeringatan(e.getMessage());
            perbaruiJam();
        } catch (AplikasiException e) {
            e.printStackTrace();
            pesanPeringatan(e.getMessage());
        }
    }

    private void terapkanPilihanDariJadwal() {
        Sesi.PilihanSlot p = Sesi.ambilPilihanSlot();
        if (p == null || p.tanggal().isBefore(LocalDate.now())) return;

        Ruangan ruang = cariRuangan(semuaRuangan, p.kodeRuangan());
        if (ruang == null) return;
        if (!peminjam.bolehMemakai(ruang.getJenis())) {
            pesanPeringatan(ruang.getNamaRuangan() + " khusus untuk dosen dan staf.");
            return;
        }

        JenisKebutuhan k = kebutuhanTerpilih();
        if (k == null || !ruang.getJenis().mendukung(k)) {
            for (Toggle t : grupKeperluan.getToggles()) {
                String teks = ((ToggleButton) t).getText();
                JenisKebutuhan cek = semuaKebutuhan.stream()
                        .filter(x -> x.getNamaSingkat().equalsIgnoreCase(teks)).findFirst().orElse(null);
                if (cek != null && ruang.getJenis().mendukung(cek)) {
                    t.setSelected(true);
                    break;
                }
            }
        }

        cbLantai.getSelectionModel().select(p.lantai() - 1);
        Ruangan diCombo = cariRuangan(cbRuang.getItems(), p.kodeRuangan());
        if (diCombo != null) cbRuang.setValue(diCombo);
        dpTanggal.setValue(p.tanggal());

        ToggleButton jam = (ToggleButton) grupJam.getToggles().get(p.slot() - 1);
        if (!jam.isDisable()) {
            jam.setSelected(true);
        } else {
            grupDurasi.getToggles().get(0).setSelected(true);
            if (!jam.isDisable()) jam.setSelected(true);
        }
    }

    private void kunciPilihan(ToggleGroup grup) {
        grup.selectedToggleProperty().addListener((obs, lama, baru) -> {
            if (baru == null && lama != null && !((ToggleButton) lama).isDisable()) {
                lama.setSelected(true);
            }
        });
    }

    private String teksTerpilih(ToggleGroup grup) {
        Toggle t = grup.getSelectedToggle();
        return t == null ? "" : ((ToggleButton) t).getText();
    }

    private void pindahHalaman(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void pesanPeringatan(String isi) {
        tampilkanPesan(isi, "Pesan_peringatan");
    }

    private void pesanSukses(String isi) {
        tampilkanPesan(isi, "Pesan_sukses");
    }

    private void tampilkanPesan(String isi, String gaya) {
        lblPesan.setText(isi);
        lblPesan.getStyleClass().removeAll("Pesan_peringatan", "Pesan_sukses");
        lblPesan.getStyleClass().add(gaya);
        lblPesan.setVisible(true);

        timerPesan.setOnFinished(e -> lblPesan.setVisible(false));
        timerPesan.playFromStart();
    }
}

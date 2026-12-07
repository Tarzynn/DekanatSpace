package controller.peminjam;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import app.App;
import exception.DatabaseException;
import model.Peminjam;
import model.RingkasanPeminjaman;
import service.PeminjamanService;
import service.Sesi;

public class BerandaController {
    @FXML
    private Label lblSapaan, labelTanggal;

    @FXML
    private Label lblMenunggu, lblDisetujui, lblDitolak;

    @FXML
    private VBox daftarTerbaru;

    private static final int JUMLAH_TERBARU = 3;

    private final PeminjamanService peminjamanService = new PeminjamanService();

    private Consumer<String> onPindah = menu -> {};

    public void setOnPindah(Consumer<String> aksi) {
        onPindah = aksi;
    }

    @FXML
    private void initialize() {
        Locale lokalIndonesia = Locale.of("id", "ID");
        DateTimeFormatter formatTanggal = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", lokalIndonesia);
        labelTanggal.setText(LocalDate.now().format(formatTanggal));

        Peminjam peminjam = Sesi.getPeminjam();
        if (peminjam == null) {
            Platform.runLater(this::keLogin);
            return;
        }
        lblSapaan.setText("Halo, " + peminjam.getNamaPanggilan() + "!");

        try {
            tampilkanTerbaru(peminjamanService.riwayat(peminjam.getNimNip(), JUMLAH_TERBARU));
            tampilkanJumlahStatus(peminjam.getNimNip());
        } catch (DatabaseException e) {
            e.printStackTrace();
            tampilkanTeks(e.getMessage());
        }
    }

    private void tampilkanJumlahStatus(String nimNip) throws DatabaseException {
        var jumlah = peminjamanService.jumlahStatus(nimNip);
        lblMenunggu.setText(String.valueOf(jumlah.menunggu()));
        lblDisetujui.setText(String.valueOf(jumlah.disetujui()));
        lblDitolak.setText(String.valueOf(jumlah.ditolak()));
    }

    private void tampilkanTerbaru(List<RingkasanPeminjaman> semua) {
        daftarTerbaru.getChildren().clear();

        if (semua.isEmpty()) {
            tampilkanTeks("Belum ada peminjaman.");
            return;
        }
        for (RingkasanPeminjaman p : semua) {
            daftarTerbaru.getChildren().add(buatKartu(p));
        }
    }

    private void tampilkanTeks(String isi) {
        daftarTerbaru.getChildren().clear();
        Label teks = new Label(isi);
        teks.getStyleClass().add("Teks_kosong");
        daftarTerbaru.getChildren().add(teks);
    }

    private HBox buatKartu(RingkasanPeminjaman p) {
        Label ruangan = new Label(p.ruangan());
        ruangan.getStyleClass().add("Kartu_judul");

        Label detail = new Label(p.keperluan() + " • " + p.tanggal() + " • " + p.jam());
        detail.getStyleClass().add("Kartu_detail");

        VBox info = new VBox(4, ruangan, detail);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label status = new Label(p.status());
        status.getStyleClass().addAll("Badge", "Badge_" + p.status().toLowerCase());

        HBox kartu = new HBox(info, spacer, status);
        kartu.getStyleClass().add("Kartu_peminjaman");
        return kartu;
    }

    @FXML
    private void keRiwayat() {
        onPindah.accept("riwayat");
    }

    @FXML
    private void keAjukan() {
        onPindah.accept("ajukan");
    }

    @FXML
    private void keJadwal() {
        onPindah.accept("jadwal");
    }

    @FXML
    private void keluar() throws IOException {
        Sesi.keluar();
        App.setRoot("LoginView");
    }

    private void keLogin() {
        try {
            App.setRoot("LoginView");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

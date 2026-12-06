package controller.peminjam;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import app.App;
import exception.DatabaseException;
import exception.TidakBisaDibatalkanException;
import model.Peminjam;
import model.RingkasanPeminjaman;
import service.PeminjamanService;
import service.Sesi;

public class RiwayatController {
    @FXML private Button btnSemua, btnMenunggu, btnDisetujui, btnDitolak, btnDibatalkan;
    @FXML private Label lblJudulDaftar;
    @FXML private VBox daftarRiwayat;

    private final PeminjamanService peminjamanService = new PeminjamanService();

    private List<RingkasanPeminjaman> semua = new ArrayList<>();
    private String pesanGagal;
    private String filterAktif = "Semua";
    private Button tombolAktif;

    @FXML
    private void initialize() {
        Peminjam peminjam = Sesi.getPeminjam();
        if (peminjam == null) {
            Platform.runLater(() -> {
                try {
                    App.setRoot("LoginView");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            return;
        }
        muatData();

        btnSemua.setOnAction(e -> tampilkan("Semua", btnSemua));
        btnMenunggu.setOnAction(e -> tampilkan("Menunggu", btnMenunggu));
        btnDisetujui.setOnAction(e -> tampilkan("Disetujui", btnDisetujui));
        btnDitolak.setOnAction(e -> tampilkan("Ditolak", btnDitolak));
        btnDibatalkan.setOnAction(e -> tampilkan("Dibatalkan", btnDibatalkan));

        tampilkan("Semua", btnSemua);
    }

    private void muatData() {
        pesanGagal = null;
        try {
            semua = peminjamanService.riwayat(Sesi.getPeminjam().getNimNip(), 0);
        } catch (DatabaseException e) {
            e.printStackTrace();
            semua = new ArrayList<>();
            pesanGagal = e.getMessage();
        }
    }

    private void tampilkan(String status, Button tombol) {
        filterAktif = status;
        tombolAktif = tombol;
        for (Button b : List.of(btnSemua, btnMenunggu, btnDisetujui, btnDitolak, btnDibatalkan)) {
            b.getStyleClass().remove("Btn_filter_aktif");
        }
        tombol.getStyleClass().add("Btn_filter_aktif");
        lblJudulDaftar.setText(status.equals("Semua") ? "Semua peminjaman" : "Peminjaman " + status.toLowerCase());

        daftarRiwayat.getChildren().clear();
        List<RingkasanPeminjaman> hasil = semua.stream()
                .filter(p -> status.equals("Semua") || p.status().equalsIgnoreCase(status))
                .toList();

        if (hasil.isEmpty()) {
            Label kosong = new Label(pesanGagal != null ? pesanGagal : "Belum ada peminjaman dengan status ini.");
            kosong.getStyleClass().add("Teks_kosong");
            HBox baris = new HBox(kosong);
            baris.getStyleClass().addAll("Kartu_peminjaman", "Kartu_terakhir");
            daftarRiwayat.getChildren().add(baris);
            return;
        }
        for (RingkasanPeminjaman p : hasil) {
            daftarRiwayat.getChildren().add(buatKartu(p));
        }
        daftarRiwayat.getChildren().get(daftarRiwayat.getChildren().size() - 1)
                .getStyleClass().add("Kartu_terakhir");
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

        HBox kartu = new HBox(12, info, spacer, status);
        kartu.setAlignment(Pos.CENTER_LEFT);
        kartu.getStyleClass().add("Kartu_peminjaman");

        if (p.bisaDibatalkan()) {
            Button batalkan = new Button("Batalkan");
            batalkan.getStyleClass().addAll("Btn_aksi", "Aksi_hapus");
            batalkan.setOnAction(e -> batalkan(p));
            kartu.getChildren().add(batalkan);
        }
        return kartu;
    }

    private void batalkan(RingkasanPeminjaman p) {
        long jumlahJadwal = semua.stream().filter(x -> x.idPeminjaman().equals(p.idPeminjaman())).count();
        String isi = "Peminjaman " + p.ruangan() + " (" + p.tanggal() + ", " + p.jam() + ") akan dibatalkan.";
        if (jumlahJadwal > 1) {
            isi += "\n" + jumlahJadwal + " jadwal dalam pengajuan yang sama ikut dibatalkan.";
        }
        isi += "\nTindakan ini tidak bisa dikembalikan.";

        Alert konfirmasi = buatAlert(Alert.AlertType.CONFIRMATION, "Batalkan peminjaman", isi);
        konfirmasi.setHeaderText("Batalkan peminjaman ini?");
        Optional<ButtonType> jawab = konfirmasi.showAndWait();
        if (jawab.isEmpty() || jawab.get() != ButtonType.OK) {
            return;
        }

        try {
            peminjamanService.batalkan(p.idPeminjaman(), Sesi.getPeminjam().getNimNip());
        } catch (TidakBisaDibatalkanException e) {
            buatAlert(Alert.AlertType.WARNING, "Peringatan", e.getMessage()).showAndWait();
        } catch (DatabaseException e) {
            e.printStackTrace();
            buatAlert(Alert.AlertType.ERROR, "Kesalahan", e.getMessage()).showAndWait();
        }
        muatData();
        tampilkan(filterAktif, tombolAktif);
    }

    private Alert buatAlert(Alert.AlertType tipe, String judul, String isi) {
        Alert alert = new Alert(tipe);
        Window.getWindows().stream().filter(Window::isShowing).findFirst().ifPresent(alert::initOwner);
        alert.getDialogPane().getStylesheets()
                .add(App.class.getResource("/css/dekanatspace.css").toExternalForm());
        alert.getDialogPane().getStyleClass().add("Dialog_admin");
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(isi);
        return alert;
    }
}

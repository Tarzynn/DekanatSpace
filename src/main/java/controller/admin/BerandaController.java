package controller.admin;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import dao.PeminjamanDAO.Statistik;
import exception.DatabaseException;
import model.Peminjaman;
import service.PengajuanService;

public class BerandaController {
    private static final int JUMLAH_AKTIVITAS = 3;

    @FXML private Label lblTanggal;
    @FXML private Label lblBannerTitle;
    @FXML private Label lblCountRuangan;
    @FXML private Label lblCountMenunggu;
    @FXML private Label lblCountDisetujui;
    @FXML private Label lblCountPengguna;
    @FXML private VBox listAktivitasContainer;

    @FXML private Button btnBukaVerifikasi;
    @FXML private Button btnLihatSelengkapnya;

    private final PengajuanService pengajuanService = new PengajuanService();

    @FXML
    public void initialize() {
        DateTimeFormatter formatTanggal = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.of("id", "ID"));
        lblTanggal.setText(LocalDate.now().format(formatTanggal));

        try {
            Statistik s = pengajuanService.statistik();
            lblBannerTitle.setText(s.menunggu() + " pengajuan menunggu keputusan");
            lblCountRuangan.setText(String.valueOf(s.ruangan()));
            lblCountMenunggu.setText(String.valueOf(s.menunggu()));
            lblCountDisetujui.setText(String.valueOf(s.disetujui()));
            lblCountPengguna.setText(String.valueOf(s.pengguna()));

            tampilkanAktivitas(pengajuanService.aktivitasTerbaru(JUMLAH_AKTIVITAS), listAktivitasContainer);
        } catch (DatabaseException e) {
            e.printStackTrace();
            lblBannerTitle.setText("Gagal memuat data dari database");
            tampilkanTeks(listAktivitasContainer, e.getMessage());
        }
    }

    private static void tampilkanAktivitas(List<Peminjaman> daftar, VBox wadah) {
        wadah.getChildren().clear();
        if (daftar.isEmpty()) {
            tampilkanTeks(wadah, "Belum ada pengajuan.");
            return;
        }
        for (Peminjaman p : daftar) {
            HBox baris = new HBox();
            baris.setAlignment(Pos.CENTER_LEFT);
            baris.getStyleClass().add("Kartu_peminjaman");

            Label teks = new Label(teksAktivitas(p));
            teks.getStyleClass().add("Kartu_judul");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label badge = new Label(p.getLabelStatus());
            badge.getStyleClass().addAll("Badge", "Badge_" + p.getStatus().toLowerCase());

            baris.getChildren().addAll(teks, spacer, badge);
            wadah.getChildren().add(baris);
        }
    }

    private static String teksAktivitas(Peminjaman p) {
        String aksi = switch (p.getStatus()) {
            case "MENUNGGU"  -> "masuk";
            case "DISETUJUI" -> "disetujui";
            case "DITOLAK"   -> "ditolak";
            default          -> "dibatalkan";
        };
        return "Pengajuan " + p.getIdPeminjaman() + " " + aksi + " · " + p.getNamaPeminjam();
    }

    private static void tampilkanTeks(VBox wadah, String isi) {
        wadah.getChildren().clear();
        Label teks = new Label(isi);
        teks.getStyleClass().add("Teks_kosong");
        wadah.getChildren().add(teks);
    }

    public void setOnBukaVerifikasi(Runnable action) {
        btnBukaVerifikasi.setOnAction(e -> action.run());
    }

    public void setOnLihatSelengkapnya(Runnable action) {
        btnLihatSelengkapnya.setOnAction(e -> action.run());
    }
}

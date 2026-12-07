package controller.admin;

import app.App;
import service.Sesi;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.List;

public class DashboardController {
    @FXML private HBox menuBeranda, menuVerifikasi, menuDataRuangan, menuJenisRuangan, menuDataPengguna, menuLaporan;
    @FXML private StackPane contentArea;

    @FXML
    public void initialize() {
        if (Sesi.getAdmin() == null) {
            Platform.runLater(() -> {
                try {
                    App.setRoot("LoginView");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            return;
        }
        keBeranda();
    }

    private void setActive(HBox aktif) {
        for (HBox m : List.of(menuBeranda, menuVerifikasi, menuDataRuangan, menuJenisRuangan, menuDataPengguna, menuLaporan)) {
            m.getStyleClass().remove("Navbtn_click");
            if (!m.getStyleClass().contains("Navbtn_base")) m.getStyleClass().add("Navbtn_base");
        }
        aktif.getStyleClass().remove("Navbtn_base");
        aktif.getStyleClass().add("Navbtn_click");
    }

    private Object loadPage(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/admin/" + fxmlFile));
            Parent view = loader.load();

            if (loader.getController() instanceof BerandaController beranda) {
                beranda.setOnBukaVerifikasi(this::keVerifikasi);
                beranda.setOnLihatSelengkapnya(this::keVerifikasiSemua);
            }

            contentArea.getChildren().setAll(view);
            return loader.getController();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void keVerifikasiSemua() {
        setActive(menuVerifikasi);
        if (loadPage("VerifikasiView.fxml") instanceof VerifikasiController verifikasi) {
            verifikasi.tampilkanSemua();
        }
    }

    @FXML private void keBeranda() {
        setActive(menuBeranda);
        loadPage("BerandaView.fxml");
    }

    @FXML private void keVerifikasi() {
        setActive(menuVerifikasi);
        loadPage("VerifikasiView.fxml");
    }

    @FXML private void keDataRuangan() {
        setActive(menuDataRuangan);
        loadPage("RuanganView.fxml");
    }

    @FXML private void keJenisRuangan() {
        setActive(menuJenisRuangan);
        loadPage("JenisRuanganView.fxml");
    }

    @FXML private void keDataPengguna() {
        setActive(menuDataPengguna);
        loadPage("PenggunaView.fxml");
    }

    @FXML private void keLaporan() {
        setActive(menuLaporan);
        loadPage("LaporanView.fxml");
    }

    @FXML private void keluar() throws IOException {
        Sesi.keluar();
        App.setRoot("LoginView");
    }
}

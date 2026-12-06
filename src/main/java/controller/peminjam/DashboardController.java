package controller.peminjam;

import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import app.App;
import service.Sesi;

public class DashboardController {
    @FXML private SideBarController sideBarController;
    @FXML private StackPane contentArea;

    @FXML
    private void initialize() {
        if (Sesi.getPeminjam() == null) {
            Platform.runLater(() -> {
                try {
                    App.setRoot("LoginView");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            return;
        }
        sideBarController.setOnPilihMenu(this::buka);
        buka("beranda");
    }

    public void buka(String menu) {
        String fxml = switch (menu) {
            case "jadwal"  -> "JadwalView.fxml";
            case "ajukan"  -> "AjukanView.fxml";
            case "riwayat" -> "RiwayatView.fxml";
            default        -> "BerandaView.fxml";
        };
        sideBarController.setActive(menu);
        loadPage(fxml);
    }

    private Object loadPage(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/peminjam/" + fxmlFile));
            Parent view = loader.load();

            if (loader.getController() instanceof BerandaController beranda) {
                beranda.setOnPindah(this::buka);
            } else if (loader.getController() instanceof AjukanController ajukan) {
                ajukan.setOnPindah(this::buka);
            }

            contentArea.getChildren().setAll(view);
            return loader.getController();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}

package controller.peminjam;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.layout.HBox;
import app.App;
import service.Sesi;

public class SideBarController {
    @FXML private HBox menuBeranda, menuLihatJadwal, menuAjukanPeminjaman, menuRiwayat;

    private Consumer<String> onPilihMenu = menu -> {};

    public void setOnPilihMenu(Consumer<String> aksi) {
        onPilihMenu = aksi;
    }

    public void setActive(String menu) {
        for (HBox m : List.of(menuBeranda, menuLihatJadwal, menuAjukanPeminjaman, menuRiwayat)) {
            m.getStyleClass().remove("Navbtn_click");
            if (!m.getStyleClass().contains("Navbtn_base")) m.getStyleClass().add("Navbtn_base");
        }
        HBox aktif = switch (menu) {
            case "beranda" -> menuBeranda;
            case "jadwal"  -> menuLihatJadwal;
            case "ajukan"  -> menuAjukanPeminjaman;
            case "riwayat" -> menuRiwayat;
            default        -> null;
        };
        if (aktif != null) {
            aktif.getStyleClass().remove("Navbtn_base");
            aktif.getStyleClass().add("Navbtn_click");
        }
    }
    @FXML private void keBeranda() { onPilihMenu.accept("beranda"); }
    @FXML private void keJadwal()  { onPilihMenu.accept("jadwal"); }
    @FXML private void keAjukan()  { onPilihMenu.accept("ajukan"); }
    @FXML private void keRiwayat() { onPilihMenu.accept("riwayat"); }
    @FXML private void keluar() throws IOException {
        Sesi.keluar();
        App.setRoot("LoginView");
    }
}

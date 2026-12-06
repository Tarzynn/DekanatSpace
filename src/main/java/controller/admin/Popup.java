package controller.admin;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.stage.Window;

import app.App;

final class Popup {
    private Popup() {}

    static void siapkan(Dialog<?> popup) {
        Window.getWindows().stream()
                .filter(Window::isShowing)
                .findFirst()
                .ifPresent(popup::initOwner);
        DialogPane pane = popup.getDialogPane();
        pane.getStylesheets().add(App.class.getResource("/css/dekanatspace.css").toExternalForm());
        pane.getStyleClass().add("Dialog_admin");
    }

    static void info(String pesan) {
        tampilkan(Alert.AlertType.INFORMATION, "Informasi", pesan);
    }

    static void peringatan(String pesan) {
        tampilkan(Alert.AlertType.WARNING, "Peringatan", pesan);
    }

    static void error(String pesan) {
        tampilkan(Alert.AlertType.ERROR, "Kesalahan", pesan);
    }

    static boolean konfirmasi(String judul, String header, String isi) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        siapkan(alert);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(isi);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    private static void tampilkan(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        siapkan(alert);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}

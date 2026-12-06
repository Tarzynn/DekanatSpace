package controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import app.App;
import service.LoginService;
import service.LoginService.HasilLogin;
import exception.AkunTidakTerdaftarException;
import exception.DatabaseException;
import exception.IsianKosongException;
import exception.LoginException;

public class LoginController {
    @FXML private TextField txtNimNip;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblPesan;

    private final LoginService loginService = new LoginService();

    @FXML
    private void initialize() {
        txtNimNip.setOnAction(e -> masuk());
        txtPassword.setOnAction(e -> masuk());
        sembunyikanPesan();
    }

    @FXML
    private void masuk() {
        sembunyikanPesan();
        try {
            HasilLogin hasil = loginService.masuk(txtNimNip.getText(), txtPassword.getText());
            App.setRoot(hasil == HasilLogin.ADMIN ? "admin/DashboardView" : "peminjam/DashboardView");
        } catch (IsianKosongException e) {
            tampilkanPesan(e.getMessage());
            (e.getNamaIsian().equals("Password") ? txtPassword : txtNimNip).requestFocus();
        } catch (AkunTidakTerdaftarException e) {
            tampilkanPesan(e.getMessage());
            txtPassword.clear();
            txtNimNip.requestFocus();
            txtNimNip.selectAll();
        } catch (LoginException e) {
            tampilkanPesan(e.getMessage());
            txtPassword.clear();
            txtPassword.requestFocus();
        } catch (DatabaseException e) {
            tampilkanPesan(e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            tampilkanPesan("Gagal membuka halaman berikutnya.");
            e.printStackTrace();
        }
    }

    private void tampilkanPesan(String isi) {
        lblPesan.setText(isi);
        lblPesan.setVisible(true);
        lblPesan.setManaged(true);
    }

    private void sembunyikanPesan() {
        lblPesan.setVisible(false);
        lblPesan.setManaged(false);
    }
}

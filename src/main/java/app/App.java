package app;

import javafx.application.Application;
import javafx.application.HostServices;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class App extends Application {
    private static Scene scene;
    private static String currentFxml;
    private static HostServices hostServices;

    private static final boolean DEV_MODE = true;
    private static final Path SRC_VIEW = Paths.get("src/main/resources/view");

    @Override
    public void start(Stage stage) throws IOException {
        hostServices = getHostServices();
        Font.loadFont(App.class.getResourceAsStream("/fonts/PrincessSofia-Regular.ttf"), 12);
        Font.loadFont(App.class.getResourceAsStream("/fonts/Poppins-Regular.ttf"), 12);
        Font.loadFont(App.class.getResourceAsStream("/fonts/Poppins-Bold.ttf"), 12);

        scene = new Scene(loadFXML("LoginView"), 1280, 832);
        scene.getStylesheets().add(App.class.getResource("/css/dekanatspace.css").toExternalForm());

        if (DEV_MODE) {
            KeyCombination cmdR = new KeyCodeCombination(KeyCode.R, KeyCombination.SHORTCUT_DOWN);
            scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                if (e.getCode() == KeyCode.F5 || cmdR.match(e)) {
                    reload();
                    e.consume();
                }
            });
        }

        stage.setTitle("DekanatSpace - Sistem Peminjaman Ruang FMIPA");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    public static void bukaFile(Path file) {
        hostServices.showDocument(file.toUri().toString());
    }

    private static Parent loadFXML(String fxml) throws IOException {
        URL url = App.class.getResource("/view/" + fxml + ".fxml");

        if (DEV_MODE) {
            Path srcFile = SRC_VIEW.resolve(fxml + ".fxml");
            if (Files.exists(srcFile)) {
                url = srcFile.toUri().toURL();
            }
        }

        FXMLLoader fxmlLoader = new FXMLLoader(url);
        Parent root = fxmlLoader.load();
        currentFxml = fxml;
        return root;
    }

    private static void reload() {
        try {
            setRoot(currentFxml);
            System.out.println("[DEV] " + currentFxml + ".fxml dimuat ulang");
        } catch (Exception ex) {
            System.err.println("[DEV] Gagal memuat ulang " + currentFxml + ".fxml");
            Throwable cause = ex;
            while (cause.getCause() != null) {
                cause = cause.getCause();
            }
            System.err.println("      Penyebab: " + cause);
        }
    }

    public static void main(String[] args) {
        launch();
    }
}

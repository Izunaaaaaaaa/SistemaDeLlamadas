package com.example.sistemadellamadas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {

        // 1. RUTA ABSOLUTA AL FXML (La forma más segura)
        // Buscamos desde la raíz (/) de la carpeta resources
        String fxmlPath = "/com/example/sistemadellamadas/login-view.fxml";
        URL fxmlUrl = getClass().getResource(fxmlPath);

        // Verificación de seguridad por si la ruta falla
        if (fxmlUrl == null) {
            System.err.println("ERROR FATAL: No se encuentra el archivo FXML en: " + fxmlPath);
            System.err.println("Asegúrate de que la carpeta 'resources' esté marcada como 'Resources Root'.");
            return; // Detenemos para que veas el error en consola
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(fxmlLoader.load());

        // 2. CARGAR ESTILOS (CSS)
        // Asumimos que styles.css está en la raíz de resources (según tu imagen anterior)
        URL cssUrl = getClass().getResource("/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            System.out.println("Advertencia: No se encontró styles.css, cargando sin estilos.");
        }

        // 3. ICONO
        try {
            Image applicationIcon = new Image(getClass().getResourceAsStream("/assets/logo.png"));
            if (applicationIcon != null) stage.getIcons().add(applicationIcon);
        } catch (Exception e) {
            System.out.println("Aviso: No se cargó el icono.");
        }

        stage.setTitle("Sistema de Llamadas");
        stage.setScene(scene);
        stage.setFullScreen(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
package lanzador;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ApalabradosApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ApalabradosApp.class.getResource("/vistas/V-Principal.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        // Carga de estilos css por código
        String css = this.getClass().getResource("/estilos/V-Principal.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setScene(scene);
        stage.setTitle("APALABRADOS");
        stage.show();

        stage.setResizable(false);
        stage.centerOnScreen();
    }
}

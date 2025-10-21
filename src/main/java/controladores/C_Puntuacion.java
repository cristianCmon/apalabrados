package controladores;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.Optional;

public class C_Puntuacion {

    @FXML
    Button btnSalir, btnReiniciar, btnContinuar;

    @FXML
    private void initialize() {
        System.out.println("HOLA, ENTRAS EN CONTROLADOR PUNTUACIÓN");
    }


    public void clicSalir(ActionEvent actionEvent) {
        mostrarAlerta();
    }

    public void clicContinuar(ActionEvent actionEvent) {
        Stage stage = (Stage) btnContinuar.getScene().getWindow();
        stage.close();
    }

    public void clicReiniciar(ActionEvent actionEvent) {
    }

    public void mostrarAlerta() {
        try {
            ButtonType continuar = new ButtonType("Continuar", ButtonBar.ButtonData.OK_DONE);
            ButtonType salir = new ButtonType("Salir", ButtonBar.ButtonData.CANCEL_CLOSE);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "", continuar, salir);
            alert.setTitle("Salir de Apalabrados");
            alert.setHeaderText(null);
            alert.setContentText("\n¿Está seguro de que quiere salir del programa?" + "\n ");

            Optional<ButtonType> botonPulsado = alert.showAndWait();

            if (botonPulsado.orElse(continuar) == salir) {
                // CANCEL_CLOSE bugeado, cerrar el Alert también cerrará la aplicación
                Platform.exit();
            }

        } catch (Exception e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("ERROR");
            error.setHeaderText(null);
            error.setContentText("Se ha producido el siguente error:" + "\n\n" + e + "\n ");
            //e.printStackTrace();
        }
    }


}

package controladores;

import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import jdk.swing.interop.SwingInterOpUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/*
* TODO IMPLEMENTAR EVENTOS
*  LIMITAR CARACTERES A 1
*  AÑADIR FUNCIONALIDAD*/

public class C_Principal {
    @FXML private GridPane gpRejillaPrincipal, gpRejillaPalabraPadre, gpRejillaPalabra, gpRejillaAbecedario;

    @FXML Label lbEnter, lbBorrar, lbOpciones;

    private List<String> listaTotalPalabras = new ArrayList<>();
    private HashSet<String> listaPalabrasPartida = new HashSet<>();

    private final int TOTAL_PALABRAS_ADIVINAR = 5;
    private final int PALABRAS_MAX = 5;
    private int[][] posiciones;
    private TextField[][] letras;

    private int letrasPalabraObjetivo;
    private String[] copiaPalabrasPartida;
    private String palabraObjetivo = "";
    private String construccionPalabra = "";

    private int filaGlobal = 0;
    private int columnaGlobal = 0;
    private int contadorBucleJuego = 0;

    private boolean partidaGanada = false;


    @FXML
    private void initialize() {
        Image icono1 = new Image(getClass().getResourceAsStream("/iconos/check-w.png"));
        Image icono2 = new Image(getClass().getResourceAsStream("/iconos/delete-w.png"));
        Image icono3 = new Image(getClass().getResourceAsStream("/iconos/grip-w.png"));
        lbEnter.setGraphic(new ImageView(icono1));
        lbBorrar.setGraphic(new ImageView(icono2));
        lbOpciones.setGraphic(new ImageView(icono3));

        cargarArchivoPalabras();

        // TODO HACER BUCLE JUEGO, PRUEBA
        iniciarBucleJuego();
    }

    private void iniciarBucleJuego() {
        partidaGanada = false;

        palabraObjetivo = copiaPalabrasPartida[contadorBucleJuego].toUpperCase();

        //TODO ADAPTAR PARA CADA NUEVA PALABRA
        cargarRejillaPalabra();
    }

    // Esta función construirá el grid pane de textfield en base al tamaño de la palabra (columnas) y nº de intentos (filas)
    private void cargarRejillaPalabra() {
        letrasPalabraObjetivo = palabraObjetivo.length();
        System.out.println(palabraObjetivo);
        posiciones = new int[PALABRAS_MAX][letrasPalabraObjetivo];
        letras = new TextField[PALABRAS_MAX][letrasPalabraObjetivo];

        for (int fila = 0; fila < PALABRAS_MAX; fila++) {
            for (int columna = 0; columna < letrasPalabraObjetivo; columna++) {
                TextField tf = new TextField();
                tf.setPrefWidth(100);
                tf.setPrefHeight(100);
                tf.setAlignment(Pos.CENTER);
                tf.setFont(Font.font("Verdana", FontWeight.BOLD, 28));
                tf.setMouseTransparent(true); // evita que se pueda clickar con el ratón
                tf.setEditable(false); // importante, evita cualquier pulsación no deseada de teclado

                tf.setOnKeyPressed(this::pulsacionTeclado); // crea escuchador teclado

                gpRejillaPalabra.add(tf, columna, fila);
                posiciones[fila][columna] = columna;
                letras[fila][columna] = tf;
            }
        }
    }

    //TODO cambiar nombre metodo, REFACTORIZAR
    public void onMouseClick(MouseEvent mouseEvent) {
        Label etiquetaPulsada = (Label)mouseEvent.getSource();
        String etiquetaId = ((Label) mouseEvent.getSource()).getId();

        if (etiquetaId == null) {

            if (columnaGlobal <= (letrasPalabraObjetivo - 1)) { // intento actual
                letras[filaGlobal][columnaGlobal].setText(etiquetaPulsada.getText());
                construccionPalabra += etiquetaPulsada.getText();
                columnaGlobal++;

                if (columnaGlobal != letrasPalabraObjetivo) {
                    letras[filaGlobal][columnaGlobal].requestFocus();
                }
            }

        } else if (etiquetaId.equals("lbBorrar")) {
            if (columnaGlobal != 0) { // retrocede a letra anterior y la borra
                columnaGlobal--;
                letras[filaGlobal][columnaGlobal].setText("");
                letras[filaGlobal][columnaGlobal].requestFocus();

                construccionPalabra = borrarUltimoCaracter(construccionPalabra);
            }

        } else if (etiquetaId.equals("lbEnter")) { // TODO REVISAR IMPLEMENTACIÓN LÓGICA JUEGO
            if (filaGlobal != (PALABRAS_MAX - 1)) {
                if (construccionPalabra.length() == letrasPalabraObjetivo) {
                    partidaGanada = comprobarPalabras(palabraObjetivo, construccionPalabra);
                    filaGlobal++;
                    columnaGlobal = 0;
                    letras[filaGlobal][columnaGlobal].requestFocus();
                    construccionPalabra = "";

                    if (partidaGanada) {
                        mostrarAlerta("¡GANASTE!");
                    }
                }
            // TODO SI ACIERTAS EN ÚLTIMO INTENTO DA LA PARTIDA PERDIDA ¿?
            } else {
                partidaGanada = comprobarPalabras(palabraObjetivo, construccionPalabra);
                mostrarAlerta("PERDISTE...");
            }
            
        } else if (etiquetaId.equals(("lbOpciones"))) {
            mostrarModal();
            //mostrarAlerta();
        }

        //System.out.println(construccionPalabra);
    }

    // TODO REFACTORIZAR
    private void pulsacionTeclado(KeyEvent e) {
        //System.out.print(e.getCode());

        switch (e.getText().toUpperCase()) { // comprobador abecedario, necesario para la Ñ
            case "A": case "B": case "C": case "D":
            case "E": case "F": case "G": case "H":
            case "I": case "J": case "K": case "L":
            case "M": case "N": case "Ñ": case "O":
            case "P": case "Q": case "R": case "S":
            case "T": case "U": case "V": case "W":
            case "X": case "Y": case "Z":

                if (columnaGlobal <= (letrasPalabraObjetivo - 1)) { // intento actual
                    letras[filaGlobal][columnaGlobal].setText(e.getText().toUpperCase());
                    construccionPalabra += e.getText().toUpperCase();
                    columnaGlobal++;

                    if (columnaGlobal != letrasPalabraObjetivo) {
                        letras[filaGlobal][columnaGlobal].requestFocus();
                    }
                }

                break;
        }

        switch (e.getCode()) { // comprobador teclas especiales
            case BACK_SPACE:
                if (columnaGlobal != 0) { // retrocede a letra anterior y la borra
                    columnaGlobal--;
                    letras[filaGlobal][columnaGlobal].setText("");
                    letras[filaGlobal][columnaGlobal].requestFocus();

                    construccionPalabra = borrarUltimoCaracter(construccionPalabra);
                }
                break;

            case ENTER:
                if (filaGlobal != (PALABRAS_MAX - 1)) {
                    // TODO si no es palabra válida mostrar advertencia por pantalla
                    if (construccionPalabra.length() == letrasPalabraObjetivo) {
                        partidaGanada = comprobarPalabras(palabraObjetivo, construccionPalabra);
                        filaGlobal++;
                        columnaGlobal = 0;
                        letras[filaGlobal][columnaGlobal].requestFocus();
                        construccionPalabra = "";

                        if (partidaGanada) {
                            mostrarAlerta("¡GANASTE!");
                        }
                    }
                // TODO SI ACIERTAS EN ÚLTIMO INTENTO DA LA PARTIDA PERDIDA ¿?
                } else {
                    partidaGanada = comprobarPalabras(palabraObjetivo, construccionPalabra);
                    mostrarAlerta("PERDISTE...");
                }

                break;

            case TAB: // TODO REVISAR ESTO
                e.consume();
                break;
        }

        //System.out.println(construccionPalabra);
    }

    public void cargarArchivoPalabras() {
        File objeto = new File("src/main/resources/archivos/palabras.txt");

        try (Scanner myReader = new Scanner(objeto)) {
            while (myReader.hasNextLine()) {
                String data = myReader.nextLine();
                listaTotalPalabras.add(data);
            }

        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }

        cargarPalabrasJuego();
    }

    public void cargarPalabrasJuego() {
        int cantidadPosibilidades = listaTotalPalabras.size();
        int contador = 0;

        Random r = new Random();

        do {
            if (listaPalabrasPartida.add(listaTotalPalabras.get(r.nextInt(cantidadPosibilidades)))) {
                contador++;
            }
        } while (contador < TOTAL_PALABRAS_ADIVINAR);

        copiaPalabrasPartida = new String[listaPalabrasPartida.size()];
        contador = 0;

        for (String palabra : listaPalabrasPartida) {
            copiaPalabrasPartida[contador++] = palabra;
        }

        for (String palabra : listaPalabrasPartida) {
            System.out.print(palabra + " ");
        }
        System.out.println();
        for (String palabra : copiaPalabrasPartida) {
            System.out.print(palabra + " ");
        }
        System.out.println();
    }

    public void mostrarModal() {
        try {
            String rutaVista = "/vistas/V-Puntuacion.fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaVista));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            Stage stage = new Stage();

            stage.setTitle("PUNTUACIÓN");
            C_Puntuacion modalPuntuacion = loader.getController();
            //modalPuntuacion.initialize(jugadores, indice, tipoArchivo); //objetos y arrays se pasan siempre por referencia

            stage.setScene(scene);
            stage.setResizable(false);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (IOException e) {
            System.out.println("ERROR - " + e);
            //e.printStackTrace();
        }
    }

    public String borrarUltimoCaracter(String s) {
        return (s == null || s.isEmpty()) ? null : (s.substring(0, s.length() - 1));
    }

    public boolean comprobarPalabras(String pObjetivo, String pEscrita) {
        String letraEscrita = "";
        String letraObjetivo = "";

            for (int i = 0; i < pObjetivo.length(); i++) {
                letraEscrita = String.valueOf(pEscrita.charAt(i));
                letraObjetivo = String.valueOf(pObjetivo.charAt(i));

                if (pObjetivo.contains(letraEscrita)) {
                    if (letraEscrita.equals(letraObjetivo)) {
                        pintarLetrasContenidas(i, letraEscrita, "verde");
                    } else {
                        pintarLetrasContenidas(i, letraEscrita, "amarillo");
                    }

                } else {
                    pintarLetrasContenidas(i, letraEscrita, "negro");
                }
            }

            return pObjetivo.equals(pEscrita);
    }

    public void pintarLetrasContenidas(int indice, String letra, String color) {
        TextField letraTablero = letras[filaGlobal][indice];

        switch (color) {
            case "verde":
                letraTablero.setStyle("-fx-background-color:#43A047; -fx-text-fill: #FFFFFF; -fx-border-color: black; -fx-border-width: 1px ;");
                break;
            case "amarillo":
                letraTablero.setStyle("-fx-background-color:#E4A81D; -fx-text-fill: #FFFFFF; -fx-border-color: black; -fx-border-width: 1px ;");
                break;
            case "negro":
                letraTablero.setStyle("-fx-background-color:#5E6A7B; -fx-text-fill: #FFFFFF; -fx-border-color: black; -fx-border-width: 1px ;");
                break;
        }

        // Recorrer el panel rejilla con las letras (teclado virtual)
        for (Node node : gpRejillaAbecedario.getChildren()) {
            if (node instanceof Label) {
                Label etiquetaActual = (Label) node;

                if (Objects.equals(etiquetaActual.getText(), letra)) {
                    switch (color) {
                        case "verde":
                            etiquetaActual.setStyle("-fx-background-color:#43A047");
                            break;
                        case "amarillo":
                            etiquetaActual.setStyle("-fx-background-color:#E4A81D");
                            break;
                        case "negro":
                            etiquetaActual.setStyle("-fx-background-color:#222222");
                            break;
                    }
                }
            }
        }
        /*
        // Recorrer tablero de juego por fila
        for (Node node : letras[filaGlobal]) {
            if (node instanceof TextField) {
                TextField columna = (TextField) node;

                if (Objects.equals(columna.getText(), letra)) {
                    switch (color) {
                        case "verde":
                            columna.setStyle("-fx-background-color:#43A047; -fx-text-fill: #FFFFFF; -fx-border-color: black; -fx-border-width: 1px ;");
                            break;
                        case "amarillo":
                            columna.setStyle("-fx-background-color:#E4A81D; -fx-text-fill: #FFFFFF; -fx-border-color: black; -fx-border-width: 1px ;");
                            break;
                        case "negro":
                            columna.setStyle("-fx-background-color:#5E6A7B; -fx-text-fill: #FFFFFF; -fx-border-color: black; -fx-border-width: 1px ;");
                            break;
                    }
                }
            }
        }
        */
    }

    public void mostrarAlerta(String mensaje) {
        procesarIndices();
        //limpiarTecladoVirtual();

        mensaje += "  La palabra a adivinar era " + palabraObjetivo;

        try {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Estado de la partida");
            alert.setHeaderText(null);
            alert.setContentText(mensaje + "\n\n " + "GRACIAS POR JUGAR\n\n");

            Optional<ButtonType> buttonType = alert.showAndWait();
            if(buttonType.isPresent() && buttonType.get().equals(ButtonType.OK)) {
                Platform.exit();
            }

        } catch (Exception e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("ERROR");
            error.setHeaderText(null);
            error.setContentText("Se ha producido el siguente error:" + "\n\n" + e + "\n ");
        }
    }

    public void limpiarTecladoVirtual() {
        for (Node node : gpRejillaAbecedario.getChildren()) {
            if (node instanceof Label) {
                Label etiquetaActual = (Label) node;
                etiquetaActual.setStyle("-fx-background-color: #5E6A7B;");
            }
        }
    }

    public void procesarIndices() {
        columnaGlobal = 0;
        filaGlobal = 0;
        contadorBucleJuego++;
    }

}
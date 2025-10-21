module com.apalabrados {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires jdk.unsupported.desktop;


    exports controladores;
    opens controladores to javafx.fxml;
    exports lanzador;
    opens lanzador to javafx.fxml;
}
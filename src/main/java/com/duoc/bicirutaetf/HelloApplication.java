package com.duoc.bicirutaetf;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Carga la vista principal de gestión de arriendos
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("arriendo-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        // Carga los estilos CSS para los colores de las filas y botones
        if (HelloApplication.class.getResource("estilos.css") != null) {
            scene.getStylesheets().add(HelloApplication.class.getResource("estilos.css").toExternalForm());
        }

        stage.setTitle("BiciRuta - Sistema de Gestión de Arriendos");
        stage.setScene(scene);
        stage.setMinWidth(950);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
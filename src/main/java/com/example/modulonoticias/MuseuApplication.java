package com.example.modulonoticias;

import com.example.modulonoticias.controller.Navegador;
import javafx.application.Application;
import javafx.stage.Stage;

public class MuseuApplication extends Application {
    @Override
    public void start(Stage stage) {
        stage.setTitle("Museu Treze de Maio - Notícias");
        stage.setMinWidth(480);
        stage.setMinHeight(460);
        Navegador.iniciar(stage);
        Navegador.mostrarLogin();
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}

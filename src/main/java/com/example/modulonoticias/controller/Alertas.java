package com.example.modulonoticias.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class Alertas {
    public static void erro(String titulo, String mensagem) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        a.setContentText(mensagem);
        a.initOwner(Navegador.getStage());
        a.showAndWait();
    }

    public static void info(String titulo, String mensagem) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        a.setContentText(mensagem);
        a.initOwner(Navegador.getStage());
        a.showAndWait();
    }

    public static boolean confirmar(String mensagem) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmação");
        confirm.setHeaderText("Confirmação");
        confirm.initOwner(Navegador.getStage());
        confirm.showAndWait();
        return confirm.getResult() == ButtonType.YES;
    }
}

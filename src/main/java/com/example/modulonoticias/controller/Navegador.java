package com.example.modulonoticias.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Navegador {
    private static Stage stage;

    public static void iniciar(Stage palco) {
        stage = palco;
    }

    public static Stage getStage() {
        return stage;
    }

    public static FXMLLoader carregar(String arquivoFxml) {
        FXMLLoader loader = new FXMLLoader(Navegador.class.getResource("/com/example/modulonoticias/view/" + arquivoFxml));
        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao abrir a tela " + arquivoFxml + ": " + e.getMessage());
        }
        return loader;
    }

    public static void mostrarLogin() {
        trocarCena(carregar("LoginView.fxml").getRoot(), 520, 560);
    }

    public static void mostrarCadastro() {
        trocarCena(carregar("CadastroView.fxml").getRoot(), 520, 600);
    }

    public static void mostrarPrincipal() {
        trocarCena(carregar("PrincipalView.fxml").getRoot(), 1150, 740);
    }

    private static void trocarCena(Parent raiz, double largura, double altura) {
        Scene cena = new Scene(raiz, largura, altura);
        cena.getStylesheets().add(Navegador.class.getResource("/com/example/modulonoticias/css/estilo.css").toExternalForm());
        stage.setScene(cena);
        stage.centerOnScreen();
    }
}

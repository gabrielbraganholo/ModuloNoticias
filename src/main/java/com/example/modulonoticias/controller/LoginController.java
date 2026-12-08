package com.example.modulonoticias.controller;

import com.example.modulonoticias.service.AutenticacaoService;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class LoginController {
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;

    private final AutenticacaoService autenticacao = new AutenticacaoService();

    @FXML
    private void onEntrar() {
        try {
            autenticacao.login(txtEmail.getText(), txtSenha.getText());
            Navegador.mostrarPrincipal();
        } catch (IllegalArgumentException e) {
            txtSenha.clear();
            Alertas.erro("Login", e.getMessage());
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", "Sem conexão com o banco de dados: " + e.getMessage());
        }
    }

    @FXML
    private void onCriarConta() {
        Navegador.mostrarCadastro();
    }
}

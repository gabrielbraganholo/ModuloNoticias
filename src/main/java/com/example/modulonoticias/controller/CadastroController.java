package com.example.modulonoticias.controller;

import com.example.modulonoticias.service.UsuarioService;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class CadastroController {
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private PasswordField txtConfirmacao;

    private final UsuarioService usuarioService = new UsuarioService();

    @FXML
    private void onCadastrar() {
        try {
            usuarioService.cadastrarLeitor(txtNome.getText(), txtEmail.getText(),
                    txtSenha.getText(), txtConfirmacao.getText());
            Alertas.info("Cadastro", "Conta criada com sucesso! Faça login para continuar.");
            Navegador.mostrarLogin();
        } catch (IllegalArgumentException e) {
            Alertas.erro("Validação", e.getMessage());
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onVoltar() {
        Navegador.mostrarLogin();
    }
}

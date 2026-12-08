package com.example.modulonoticias.controller;

import com.example.modulonoticias.model.Usuario;
import com.example.modulonoticias.service.Sessao;
import com.example.modulonoticias.service.UsuarioService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class PerfilController {
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private Label lblPerfil;
    @FXML private PasswordField txtSenhaAtual;
    @FXML private PasswordField txtNovaSenha;
    @FXML private PasswordField txtConfirmacao;

    private final UsuarioService service = new UsuarioService();
    private PrincipalController principal;

    @FXML
    public void initialize() {
        carregar();
    }

    public void setPrincipal(PrincipalController principal) {
        this.principal = principal;
    }

    private void carregar() {
        Usuario u = Sessao.exigirLogin();
        txtNome.setText(u.getNome());
        txtEmail.setText(u.getEmail());
        lblPerfil.setText(u.getPerfil().getDescricao());
        txtSenhaAtual.clear();
        txtNovaSenha.clear();
        txtConfirmacao.clear();
    }

    @FXML
    private void onSalvar() {
        Usuario u = Sessao.exigirLogin();
        String nomeAnterior = u.getNome();
        String emailAnterior = u.getEmail();
        try {
            service.atualizarProprioCadastro(txtNome.getText(), txtEmail.getText(),
                    txtSenhaAtual.getText(), txtNovaSenha.getText(), txtConfirmacao.getText());
            carregar();
            principal.atualizarUsuario();
            Alertas.info("Sucesso", "Dados atualizados com sucesso.");
        } catch (IllegalArgumentException e) {
            Alertas.erro("Validação", e.getMessage());
        } catch (SQLException e) {
            u.setNome(nomeAnterior);
            u.setEmail(emailAnterior);
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }
}

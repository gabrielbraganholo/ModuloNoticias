package com.example.modulonoticias.controller;

import com.example.modulonoticias.model.Perfil;
import com.example.modulonoticias.model.Usuario;
import com.example.modulonoticias.service.UsuarioService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class UsuariosController {
    @FXML private TableView<Usuario> table;
    @FXML private TableColumn<Usuario, String> colNome;
    @FXML private TableColumn<Usuario, String> colEmail;
    @FXML private TableColumn<Usuario, String> colPerfil;
    @FXML private TableColumn<Usuario, String> colSituacao;
    @FXML private TableColumn<Usuario, String> colCriado;

    @FXML private Label lblFormulario;
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private ComboBox<Perfil> cbPerfil;
    @FXML private PasswordField txtSenha;
    @FXML private Label lblSenha;
    @FXML private Button btnAtivar;

    private final UsuarioService service = new UsuarioService();
    private final ObservableList<Usuario> dados = FXCollections.observableArrayList();

    private Usuario atual;
    private PrincipalController principal;

    public void setPrincipal(PrincipalController principal) {
        this.principal = principal;
    }

    @FXML
    public void initialize() {
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colPerfil.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPerfil().getDescricao()));
        colSituacao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAtivo() ? "Ativo" : "Desativado"));
        colCriado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCriadoEmTexto()));

        table.setItems(dados);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) preencherFormulario(sel);
        });
        cbPerfil.setItems(FXCollections.observableArrayList(Perfil.values()));

        recarregarTabela();
        onNovo();
    }

    private void preencherFormulario(Usuario u) {
        atual = u;
        lblFormulario.setText("Editando: " + u.getNome());
        txtNome.setText(u.getNome());
        txtEmail.setText(u.getEmail());
        cbPerfil.setValue(u.getPerfil());
        txtSenha.clear();
        lblSenha.setText("Nova senha (deixe em branco para manter a atual)");
        btnAtivar.setDisable(false);
        btnAtivar.setText(u.isAtivo() ? "Desativar" : "Ativar");
    }

    @FXML
    private void onNovo() {
        table.getSelectionModel().clearSelection();
        atual = null;
        lblFormulario.setText("Novo usuário");
        txtNome.clear();
        txtEmail.clear();
        cbPerfil.setValue(Perfil.EDITOR);
        txtSenha.clear();
        lblSenha.setText("Senha * (mínimo 6 caracteres)");
        btnAtivar.setDisable(true);
        btnAtivar.setText("Desativar");
        txtNome.requestFocus();
    }

    @FXML
    private void onSalvar() {
        try {
            if (atual == null) {
                service.cadastrarPeloAdministrador(txtNome.getText(), txtEmail.getText(),
                        txtSenha.getText(), cbPerfil.getValue());
            } else {
                service.atualizarPeloAdministrador(atual, txtNome.getText(), txtEmail.getText(),
                        cbPerfil.getValue(), txtSenha.getText());
            }
            recarregarTabela();
            onNovo();
            principal.atualizarUsuario();
            Alertas.info("Sucesso", "Usuário salvo com sucesso.");
        } catch (IllegalArgumentException e) {
            Alertas.erro("Validação", e.getMessage());
            recarregarTabela();
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
            recarregarTabela();
        }
    }

    @FXML
    private void onAlternarAtivo() {
        if (atual == null) return;
        boolean ativar = !atual.isAtivo();
        String acao = ativar ? "Ativar" : "Desativar";
        if (!Alertas.confirmar(acao + " o usuário " + atual.getNome() + "?")) return;
        try {
            service.alterarAtivo(atual, ativar);
            recarregarTabela();
            onNovo();
        } catch (IllegalArgumentException e) {
            Alertas.erro("Atenção", e.getMessage());
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }

    private void recarregarTabela() {
        try {
            dados.setAll(service.listar());
        } catch (IllegalArgumentException e) {
            Alertas.erro("Atenção", e.getMessage());
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }
}

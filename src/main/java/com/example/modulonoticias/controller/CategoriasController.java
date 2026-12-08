package com.example.modulonoticias.controller;

import com.example.modulonoticias.model.Categoria;
import com.example.modulonoticias.service.CategoriaService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class CategoriasController {
    @FXML private TableView<Categoria> table;
    @FXML private TableColumn<Categoria, Number> colId;
    @FXML private TableColumn<Categoria, String> colNome;
    @FXML private TableColumn<Categoria, String> colDescricao;

    @FXML private TextField txtId;
    @FXML private TextField txtNome;
    @FXML private TextField txtDescricao;

    private final CategoriaService service = new CategoriaService();
    private final ObservableList<Categoria> dados = FXCollections.observableArrayList();

    private Categoria atual = new Categoria();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colDescricao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescricao()));

        table.setItems(dados);
        table.setPlaceholder(new Label("Nenhuma categoria cadastrada."));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> preencherFormulario(sel));

        recarregarTabela();
    }

    private void preencherFormulario(Categoria c) {
        if (c == null) {
            atual = new Categoria();
            txtId.clear();
            txtNome.clear();
            txtDescricao.clear();
            return;
        }
        atual = c;
        txtId.setText(String.valueOf(c.getId()));
        txtNome.setText(c.getNome());
        txtDescricao.setText(c.getDescricao() == null ? "" : c.getDescricao());
    }

    @FXML
    private void onNovo() {
        table.getSelectionModel().clearSelection();
        preencherFormulario(null);
        txtNome.requestFocus();
    }

    @FXML
    private void onSalvar() {
        try {
            service.salvar(atual, txtNome.getText(), txtDescricao.getText());
            recarregarTabela();
            onNovo();
            Alertas.info("Sucesso", "Categoria salva com sucesso.");
        } catch (IllegalArgumentException e) {
            Alertas.erro("Validação", e.getMessage());
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onExcluir() {
        if (atual.isNova()) {
            Alertas.erro("Atenção", "Selecione uma categoria para excluir.");
            return;
        }
        if (!Alertas.confirmar("Excluir a categoria \"" + atual.getNome() + "\"?")) return;
        try {
            service.excluir(atual);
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
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }
}

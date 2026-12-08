package com.example.modulonoticias.controller;

import com.example.modulonoticias.model.Categoria;
import com.example.modulonoticias.model.Noticia;
import com.example.modulonoticias.service.CategoriaService;
import com.example.modulonoticias.service.NoticiaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class FeedController {
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private TextField txtBusca;

    @FXML private TableView<Noticia> table;
    @FXML private TableColumn<Noticia, String> colDestaque;
    @FXML private TableColumn<Noticia, String> colCategoria;
    @FXML private TableColumn<Noticia, String> colTitulo;
    @FXML private TableColumn<Noticia, String> colResumo;
    @FXML private TableColumn<Noticia, String> colAutor;
    @FXML private TableColumn<Noticia, String> colPublicacao;

    private final NoticiaService noticiaService = new NoticiaService();
    private final CategoriaService categoriaService = new CategoriaService();
    private final ObservableList<Noticia> dados = FXCollections.observableArrayList();

    private PrincipalController principal;

    @FXML
    public void initialize() {
        colDestaque.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isDestaque() ? "★" : ""));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria().getNome()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colResumo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getResumo()));
        colAutor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAutor().getNome()));
        colPublicacao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDataPublicacaoTexto()));

        table.setItems(dados);
        table.setPlaceholder(new Label("Nenhuma notícia encontrada."));
        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) onLer();
        });

        try {
            cbCategoria.setItems(FXCollections.observableArrayList(categoriaService.listar()));
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
        buscar();
    }

    public void setPrincipal(PrincipalController principal) {
        this.principal = principal;
    }

    @FXML
    private void buscar() {
        try {
            dados.setAll(noticiaService.listarFeed(cbCategoria.getValue(), txtBusca.getText()));
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onLimpar() {
        principal.mostrarFeed();
    }

    @FXML
    private void onLer() {
        Noticia n = table.getSelectionModel().getSelectedItem();
        if (n == null) {
            Alertas.erro("Atenção", "Selecione uma notícia para ler.");
            return;
        }
        principal.abrirNoticia(n);
    }
}

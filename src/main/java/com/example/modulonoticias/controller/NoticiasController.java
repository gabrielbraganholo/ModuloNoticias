package com.example.modulonoticias.controller;

import com.example.modulonoticias.model.Categoria;
import com.example.modulonoticias.model.Noticia;
import com.example.modulonoticias.model.SituacaoNoticia;
import com.example.modulonoticias.service.CategoriaService;
import com.example.modulonoticias.service.NoticiaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.sql.SQLException;

public class NoticiasController {
    @FXML private TableView<Noticia> table;
    @FXML private TableColumn<Noticia, String> colTitulo;
    @FXML private TableColumn<Noticia, String> colCategoria;
    @FXML private TableColumn<Noticia, String> colSituacao;
    @FXML private TableColumn<Noticia, String> colDestaque;
    @FXML private TableColumn<Noticia, String> colPublicacao;
    @FXML private TableColumn<Noticia, String> colAutor;

    @FXML private Label lblFormulario;
    @FXML private TextField txtTitulo;
    @FXML private TextArea txtResumo;
    @FXML private TextArea txtTexto;
    @FXML private TextField txtImagem;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private ComboBox<SituacaoNoticia> cbSituacao;
    @FXML private CheckBox chkDestaque;
    @FXML private Label lblAutor;

    private final NoticiaService noticiaService = new NoticiaService();
    private final CategoriaService categoriaService = new CategoriaService();
    private final ObservableList<Noticia> dados = FXCollections.observableArrayList();

    private Noticia atual = new Noticia();

    @FXML
    public void initialize() {
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria().getNome()));
        colSituacao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSituacao().getDescricao()));
        colDestaque.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isDestaque() ? "★" : ""));
        colPublicacao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDataPublicacaoTexto()));
        colAutor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAutor().getNome()));

        table.setItems(dados);
        table.setPlaceholder(new Label("Nenhuma notícia cadastrada."));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) preencherFormulario(sel);
        });

        cbSituacao.setItems(FXCollections.observableArrayList(SituacaoNoticia.values()));

        carregarCategorias();
        recarregarTabela();
        onNovo();
    }

    private void carregarCategorias() {
        try {
            cbCategoria.setItems(FXCollections.observableArrayList(categoriaService.listar()));
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }

    private void recarregarTabela() {
        try {
            dados.setAll(noticiaService.listarTodas());
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }

    private void preencherFormulario(Noticia n) {
        atual = n;
        lblFormulario.setText("Editando notícia #" + n.getId());
        txtTitulo.setText(n.getTitulo());
        txtResumo.setText(n.getResumo());
        txtTexto.setText(n.getTexto());
        txtImagem.setText(n.getImagemCapa() == null ? "" : n.getImagemCapa());
        cbCategoria.setValue(n.getCategoria());
        cbSituacao.setValue(n.getSituacao());
        chkDestaque.setSelected(n.isDestaque());
        lblAutor.setText("Autor: " + n.getAutor().getNome()
                + "   ·   Publicação: " + n.getDataPublicacaoTexto());
    }

    @FXML
    private void onNovo() {
        table.getSelectionModel().clearSelection();
        atual = new Noticia();
        lblFormulario.setText("Nova notícia");
        txtTitulo.clear();
        txtResumo.clear();
        txtTexto.clear();
        txtImagem.clear();
        cbCategoria.setValue(null);
        cbSituacao.setValue(SituacaoNoticia.RASCUNHO);
        chkDestaque.setSelected(false);
        lblAutor.setText("");
        txtTitulo.requestFocus();
    }

    @FXML
    private void onSalvar() {
        try {
            noticiaService.salvar(atual, txtTitulo.getText(), txtResumo.getText(), txtTexto.getText(),
                    txtImagem.getText(), cbCategoria.getValue(), cbSituacao.getValue(), chkDestaque.isSelected());
            recarregarTabela();
            onNovo();
            Alertas.info("Sucesso", "Notícia salva com sucesso.");
        } catch (IllegalArgumentException e) {
            Alertas.erro("Validação", e.getMessage());
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
            recarregarTabela();
        }
    }

    @FXML
    private void onExcluir() {
        if (atual.isNova()) {
            Alertas.erro("Atenção", "Selecione uma notícia para excluir.");
            return;
        }
        if (!Alertas.confirmar("Excluir a notícia \"" + atual.getTitulo() + "\"?\n"
                + "Dica: para tirar do feed sem apagar, use a situação \"Arquivada\".")) {
            return;
        }
        try {
            noticiaService.excluir(atual);
            recarregarTabela();
            onNovo();
        } catch (IllegalArgumentException e) {
            Alertas.erro("Atenção", e.getMessage());
        } catch (SQLException e) {
            Alertas.erro("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onEscolherImagem() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Escolher imagem de capa");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File arquivo = fc.showOpenDialog(Navegador.getStage());
        if (arquivo != null) {
            txtImagem.setText(arquivo.getAbsolutePath());
        }
    }
}

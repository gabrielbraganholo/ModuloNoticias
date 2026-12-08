package com.example.modulonoticias.controller;

import com.example.modulonoticias.model.Noticia;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;

public class NoticiaDetalheController {
    @FXML private Label lblCategoria;
    @FXML private Label lblTitulo;
    @FXML private Label lblInfo;
    @FXML private ImageView imgCapa;
    @FXML private Label lblResumo;
    @FXML private Label lblTexto;

    private PrincipalController principal;

    public void exibir(Noticia n, PrincipalController principal) {
        this.principal = principal;

        if (n.isDestaque()) {
            lblCategoria.setText("★ Destaque  ·  " + n.getCategoria().getNome());
        } else {
            lblCategoria.setText(n.getCategoria().getNome());
        }
        lblTitulo.setText(n.getTitulo());
        lblInfo.setText("Por " + n.getAutor().getNome() + "  ·  Publicada em " + n.getDataPublicacaoTexto());
        lblResumo.setText(n.getResumo());
        lblTexto.setText(n.getTexto());

        if (n.possuiImagem()) {
            String endereco = n.getImagemCapa();
            if (!endereco.startsWith("http")) {
                endereco = new File(endereco).toURI().toString();
            }
            imgCapa.setImage(new Image(endereco, true));
        }
    }

    @FXML
    private void onVoltar() {
        principal.mostrarFeed();
    }
}

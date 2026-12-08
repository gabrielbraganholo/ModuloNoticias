package com.example.modulonoticias.controller;

import com.example.modulonoticias.model.Noticia;
import com.example.modulonoticias.model.Perfil;
import com.example.modulonoticias.model.Usuario;
import com.example.modulonoticias.service.AutenticacaoService;
import com.example.modulonoticias.service.Sessao;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class PrincipalController {
    @FXML private BorderPane raiz;
    @FXML private Label lblUsuario;
    @FXML private Button btnFeed;
    @FXML private Button btnNoticias;
    @FXML private Button btnCategorias;
    @FXML private Button btnUsuarios;
    @FXML private Button btnPerfil;

    @FXML
    public void initialize() {
        Perfil p = Sessao.exigirLogin().getPerfil();
        atualizarUsuario();

        mostrarBotao(btnNoticias, p.podeGerenciarNoticias());
        mostrarBotao(btnCategorias, p.podeGerenciarCategorias());
        mostrarBotao(btnUsuarios, p.podeGerenciarUsuarios());

        mostrarFeed();
    }

    public void atualizarUsuario() {
        Usuario u = Sessao.getUsuarioLogado();
        lblUsuario.setText(u.getNome() + "  ·  " + u.getPerfil().getDescricao());
    }

    private void mostrarBotao(Button botao, boolean visivel) {
        botao.setVisible(visivel);
        botao.setManaged(visivel);
    }

    private void exibir(Parent tela, Button botaoAtivo) {
        raiz.setCenter(tela);
        btnFeed.getStyleClass().remove("menu-ativo");
        btnNoticias.getStyleClass().remove("menu-ativo");
        btnCategorias.getStyleClass().remove("menu-ativo");
        btnUsuarios.getStyleClass().remove("menu-ativo");
        btnPerfil.getStyleClass().remove("menu-ativo");
        botaoAtivo.getStyleClass().add("menu-ativo");
    }

    @FXML
    private void onFeed() {
        mostrarFeed();
    }

    public void mostrarFeed() {
        FXMLLoader loader = Navegador.carregar("FeedView.fxml");
        FeedController feed = loader.getController();
        feed.setPrincipal(this);
        exibir(loader.getRoot(), btnFeed);
    }

    public void abrirNoticia(Noticia noticia) {
        FXMLLoader loader = Navegador.carregar("NoticiaDetalheView.fxml");
        NoticiaDetalheController detalhe = loader.getController();
        detalhe.exibir(noticia, this);
        exibir(loader.getRoot(), btnFeed);
    }

    @FXML
    private void onNoticias() {
        exibir(Navegador.carregar("NoticiasView.fxml").getRoot(), btnNoticias);
    }

    @FXML
    private void onCategorias() {
        exibir(Navegador.carregar("CategoriasView.fxml").getRoot(), btnCategorias);
    }

    @FXML
    private void onUsuarios() {
        FXMLLoader loader = Navegador.carregar("UsuariosView.fxml");
        UsuariosController usuarios = loader.getController();
        usuarios.setPrincipal(this);
        exibir(loader.getRoot(), btnUsuarios);
    }

    @FXML
    private void onPerfil() {
        FXMLLoader loader = Navegador.carregar("PerfilView.fxml");
        PerfilController perfil = loader.getController();
        perfil.setPrincipal(this);
        exibir(loader.getRoot(), btnPerfil);
    }

    @FXML
    private void onSair() {
        new AutenticacaoService().logout();
        Navegador.mostrarLogin();
    }
}

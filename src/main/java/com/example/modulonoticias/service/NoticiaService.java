package com.example.modulonoticias.service;

import com.example.modulonoticias.dao.NoticiaDAO;
import com.example.modulonoticias.model.Categoria;
import com.example.modulonoticias.model.Noticia;
import com.example.modulonoticias.model.SituacaoNoticia;

import java.sql.SQLException;
import java.util.List;

public class NoticiaService {
    private final NoticiaDAO dao = new NoticiaDAO();

    public List<Noticia> listarFeed(Categoria categoria, String palavraChave) throws SQLException {
        Sessao.exigirLogin();
        int categoriaId = 0;
        if (categoria != null) {
            categoriaId = categoria.getId();
        }
        String texto = "";
        if (palavraChave != null) {
            texto = palavraChave.trim();
        }
        return dao.listarFeed(categoriaId, texto);
    }

    public List<Noticia> listarTodas() throws SQLException {
        exigirPermissao();
        return dao.listar();
    }

    public void salvar(Noticia n, String titulo, String resumo, String texto, String imagemCapa,
                       Categoria categoria, SituacaoNoticia situacao, boolean destaque) throws SQLException {
        exigirPermissao();
        String tituloValido = Validacao.texto(titulo, "Título", 200);
        String resumoValido = Validacao.texto(resumo, "Resumo", 500);
        String textoValido = Validacao.texto(texto, "Texto", 60000);
        String imagemValida = Validacao.textoOpcional(imagemCapa, "Imagem de capa", 500);
        if (categoria == null) throw new IllegalArgumentException("Selecione a categoria.");
        if (situacao == null) throw new IllegalArgumentException("Selecione a situação.");

        n.setTitulo(tituloValido);
        n.setResumo(resumoValido);
        n.setTexto(textoValido);
        n.setImagemCapa(imagemValida);
        n.setCategoria(categoria);
        n.setDestaque(destaque);
        n.alterarSituacao(situacao);
        if (n.getAutor() == null) {
            n.setAutor(Sessao.getUsuarioLogado());
        }

        if (n.getId() == null) {
            dao.inserir(n);
        } else {
            dao.atualizar(n);
        }
    }

    public void excluir(Noticia n) throws SQLException {
        exigirPermissao();
        dao.excluir(n.getId());
    }

    private void exigirPermissao() {
        if (!Sessao.exigirLogin().getPerfil().podeGerenciarNoticias()) {
            throw new IllegalArgumentException("Somente editores e administradores podem gerenciar notícias.");
        }
    }
}

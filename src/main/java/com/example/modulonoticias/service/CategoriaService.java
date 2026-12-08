package com.example.modulonoticias.service;

import com.example.modulonoticias.dao.CategoriaDAO;
import com.example.modulonoticias.model.Categoria;

import java.sql.SQLException;
import java.util.List;

public class CategoriaService {
    private final CategoriaDAO dao = new CategoriaDAO();

    public List<Categoria> listar() throws SQLException {
        return dao.listar();
    }

    public void salvar(Categoria c, String nome, String descricao) throws SQLException {
        exigirPermissao();
        String nomeValido = Validacao.texto(nome, "Nome", 60);
        String descricaoValida = Validacao.textoOpcional(descricao, "Descrição", 255);
        if (dao.nomeEmUso(nomeValido, c.getId())) {
            throw new IllegalArgumentException("Já existe uma categoria com este nome.");
        }
        c.setNome(nomeValido);
        c.setDescricao(descricaoValida);
        if (c.getId() == null) {
            dao.inserir(c);
        } else {
            dao.atualizar(c);
        }
    }

    public void excluir(Categoria c) throws SQLException {
        exigirPermissao();
        int qtd = dao.contarNoticias(c.getId());
        if (qtd > 0) {
            throw new IllegalArgumentException("A categoria possui " + qtd
                    + " notícia(s) e não pode ser excluída. Troque a categoria dessas notícias antes.");
        }
        dao.excluir(c.getId());
    }

    private void exigirPermissao() {
        if (!Sessao.exigirLogin().getPerfil().podeGerenciarCategorias()) {
            throw new IllegalArgumentException("Somente administradores podem gerenciar categorias.");
        }
    }
}

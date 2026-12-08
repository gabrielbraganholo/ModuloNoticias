package com.example.modulonoticias.dao;

import com.example.modulonoticias.db.Db;
import com.example.modulonoticias.model.Categoria;
import com.example.modulonoticias.model.Noticia;
import com.example.modulonoticias.model.SituacaoNoticia;
import com.example.modulonoticias.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoticiaDAO implements Dao<Noticia> {
    private static final String SELECT_BASE =
            "SELECT n.id, n.titulo, n.resumo, n.texto, n.imagem_capa, n.situacao, n.destaque, n.data_publicacao, "
          + "       c.id AS cat_id, c.nome AS cat_nome, c.descricao AS cat_descricao, "
          + "       u.id AS autor_id, u.nome AS autor_nome, u.email AS autor_email "
          + "FROM noticia n "
          + "JOIN categoria c ON c.id = n.categoria_id "
          + "JOIN usuario u ON u.id = n.autor_id ";

    @Override
    public void inserir(Noticia n) throws SQLException {
        final String sql = "INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, autor_id, "
                + "situacao, destaque, data_publicacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherCampos(ps, n);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) n.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public void atualizar(Noticia n) throws SQLException {
        if (n.getId() == null) throw new SQLException("ID nulo para atualizar.");
        final String sql = "UPDATE noticia SET titulo=?, resumo=?, texto=?, imagem_capa=?, categoria_id=?, "
                + "autor_id=?, situacao=?, destaque=?, data_publicacao=? WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            preencherCampos(ps, n);
            ps.setInt(10, n.getId());
            ps.executeUpdate();
        }
    }

    private void preencherCampos(PreparedStatement ps, Noticia n) throws SQLException {
        ps.setString(1, n.getTitulo());
        ps.setString(2, n.getResumo());
        ps.setString(3, n.getTexto());
        ps.setString(4, n.possuiImagem() ? n.getImagemCapa() : null);
        ps.setInt(5, n.getCategoria().getId());
        ps.setInt(6, n.getAutor().getId());
        ps.setString(7, n.getSituacao().name());
        ps.setBoolean(8, n.isDestaque());
        if (n.getDataPublicacao() == null) {
            ps.setNull(9, Types.TIMESTAMP);
        } else {
            ps.setTimestamp(9, Timestamp.valueOf(n.getDataPublicacao()));
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        final String sql = "DELETE FROM noticia WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Noticia buscarPorId(int id) throws SQLException {
        final String sql = SELECT_BASE + "WHERE n.id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    @Override
    public List<Noticia> listar() throws SQLException {
        final String sql = SELECT_BASE + "ORDER BY n.id DESC";
        List<Noticia> lista = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        }
        return lista;
    }

    public List<Noticia> listarFeed(int categoriaId, String texto) throws SQLException {
        final String sql = SELECT_BASE
                + "WHERE n.situacao = 'PUBLICADA' "
                + "AND (? = 0 OR n.categoria_id = ?) "
                + "AND (n.titulo LIKE ? OR n.resumo LIKE ? OR n.texto LIKE ?) "
                + "ORDER BY n.destaque DESC, n.data_publicacao DESC, n.id DESC";
        List<Noticia> lista = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoriaId);
            ps.setInt(2, categoriaId);
            ps.setString(3, "%" + texto + "%");
            ps.setString(4, "%" + texto + "%");
            ps.setString(5, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }
        }
        return lista;
    }

    private Noticia map(ResultSet rs) throws SQLException {
        Noticia n = new Noticia();
        n.setId(rs.getInt("id"));
        n.setTitulo(rs.getString("titulo"));
        n.setResumo(rs.getString("resumo"));
        n.setTexto(rs.getString("texto"));
        n.setImagemCapa(rs.getString("imagem_capa"));
        n.setSituacao(SituacaoNoticia.valueOf(rs.getString("situacao")));
        n.setDestaque(rs.getBoolean("destaque"));
        Timestamp publicacao = rs.getTimestamp("data_publicacao");
        n.setDataPublicacao(publicacao == null ? null : publicacao.toLocalDateTime());

        n.setCategoria(new Categoria(rs.getInt("cat_id"), rs.getString("cat_nome"), rs.getString("cat_descricao")));

        Usuario autor = new Usuario();
        autor.setId(rs.getInt("autor_id"));
        autor.setNome(rs.getString("autor_nome"));
        autor.setEmail(rs.getString("autor_email"));
        n.setAutor(autor);
        return n;
    }
}

package com.example.modulonoticias.dao;

import com.example.modulonoticias.db.Db;
import com.example.modulonoticias.model.Perfil;
import com.example.modulonoticias.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO implements Dao<Usuario> {
    private static final String COLUNAS = "id, nome, email, senha_hash, perfil, ativo, criado_em";

    @Override
    public void inserir(Usuario u) throws SQLException {
        final String sql = "INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.setBoolean(5, u.isAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) u.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public void atualizar(Usuario u) throws SQLException {
        if (u.getId() == null) throw new SQLException("ID nulo para atualizar.");
        final String sql = "UPDATE usuario SET nome=?, email=?, perfil=?, ativo=? WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPerfil().name());
            ps.setBoolean(4, u.isAtivo());
            ps.setInt(5, u.getId());
            ps.executeUpdate();
        }
    }

    public void atualizarSenha(int id, String senhaHash) throws SQLException {
        final String sql = "UPDATE usuario SET senha_hash=? WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, senhaHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void alterarAtivo(int id, boolean ativo) throws SQLException {
        final String sql = "UPDATE usuario SET ativo=? WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        final String sql = "DELETE FROM usuario WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Usuario buscarPorId(int id) throws SQLException {
        final String sql = "SELECT " + COLUNAS + " FROM usuario WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Usuario buscarPorEmail(String email) throws SQLException {
        final String sql = "SELECT " + COLUNAS + " FROM usuario WHERE email=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean emailEmUso(String email, Integer ignorarId) throws SQLException {
        final String sql = "SELECT COUNT(*) FROM usuario WHERE email=? AND id<>?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, ignorarId == null ? -1 : ignorarId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public List<Usuario> listar() throws SQLException {
        final String sql = "SELECT " + COLUNAS + " FROM usuario ORDER BY nome";
        List<Usuario> lista = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        }
        return lista;
    }

    private Usuario map(ResultSet rs) throws SQLException {
        Timestamp criado = rs.getTimestamp("criado_em");
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("senha_hash"),
                Perfil.valueOf(rs.getString("perfil")),
                rs.getBoolean("ativo"),
                criado == null ? null : criado.toLocalDateTime());
    }
}

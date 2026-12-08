package com.example.modulonoticias.service;

import com.example.modulonoticias.dao.UsuarioDAO;
import com.example.modulonoticias.model.Usuario;

import java.sql.SQLException;

public class AutenticacaoService {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario login(String email, String senha) throws SQLException {
        if (email == null || email.isBlank() || senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("Informe e-mail e senha.");
        }
        Usuario u = usuarioDAO.buscarPorEmail(email.trim().toLowerCase());

        if (u == null || !SenhaHasher.verificar(senha, u.getSenhaHash())) {
            throw new IllegalArgumentException("E-mail ou senha inválidos.");
        }
        if (!u.isAtivo()) {
            throw new IllegalArgumentException("Este usuário está desativado. Procure um administrador.");
        }
        Sessao.iniciar(u);
        return u;
    }

    public void logout() {
        Sessao.encerrar();
    }
}

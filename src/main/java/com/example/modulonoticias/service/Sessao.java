package com.example.modulonoticias.service;

import com.example.modulonoticias.model.Usuario;

public class Sessao {
    private static Usuario usuarioLogado;

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static void iniciar(Usuario usuario) {
        usuarioLogado = usuario;
    }

    public static void encerrar() {
        usuarioLogado = null;
    }

    public static Usuario exigirLogin() {
        if (usuarioLogado == null) {
            throw new IllegalArgumentException("Faça login para continuar.");
        }
        return usuarioLogado;
    }
}

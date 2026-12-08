package com.example.modulonoticias.service;

public class Validacao {
    public static String texto(String valor, String campo, int maximo) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        if (v.length() > maximo) {
            throw new IllegalArgumentException(campo + " deve ter no máximo " + maximo + " caracteres.");
        }
        return v;
    }

    public static String textoOpcional(String valor, String campo, int maximo) {
        String v = valor == null ? "" : valor.trim();
        if (v.length() > maximo) {
            throw new IllegalArgumentException(campo + " deve ter no máximo " + maximo + " caracteres.");
        }
        if (v.isEmpty()) {
            return null;
        }
        return v;
    }

    public static String email(String valor) {
        String v = texto(valor, "E-mail", 150).toLowerCase();
        if (!v.contains("@") || !v.contains(".") || v.contains(" ")) {
            throw new IllegalArgumentException("E-mail inválido.");
        }
        return v;
    }

    public static void senha(String senha, String confirmacao) {
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve ter pelo menos 6 caracteres.");
        }
        if (senha.length() > 100) {
            throw new IllegalArgumentException("A senha deve ter no máximo 100 caracteres.");
        }
        if (confirmacao != null && !senha.equals(confirmacao)) {
            throw new IllegalArgumentException("A confirmação não confere com a senha.");
        }
    }
}

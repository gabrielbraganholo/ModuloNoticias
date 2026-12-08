package com.example.modulonoticias.model;

public enum Perfil {
    ADMINISTRADOR("Administrador"),
    EDITOR("Editor"),
    LEITOR("Leitor");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean podeGerenciarUsuarios() {
        return this == ADMINISTRADOR;
    }

    public boolean podeGerenciarCategorias() {
        return this == ADMINISTRADOR;
    }

    public boolean podeGerenciarNoticias() {
        return this == ADMINISTRADOR || this == EDITOR;
    }

    @Override
    public String toString() {
        return descricao;
    }
}

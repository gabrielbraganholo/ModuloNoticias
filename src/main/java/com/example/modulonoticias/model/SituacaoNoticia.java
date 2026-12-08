package com.example.modulonoticias.model;

public enum SituacaoNoticia {
    RASCUNHO("Rascunho"),
    PUBLICADA("Publicada"),
    ARQUIVADA("Arquivada");

    private final String descricao;

    SituacaoNoticia(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}

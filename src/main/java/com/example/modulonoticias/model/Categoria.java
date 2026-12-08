package com.example.modulonoticias.model;

public class Categoria extends EntidadeBase {
    private String nome;
    private String descricao;

    public Categoria() {}

    public Categoria(Integer id, String nome, String descricao) {
        setId(id);
        this.nome = nome;
        this.descricao = descricao;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    @Override
    public String getDescricaoExibicao() {
        return nome;
    }
}

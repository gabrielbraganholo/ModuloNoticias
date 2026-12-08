package com.example.modulonoticias.model;

public abstract class EntidadeBase {
    private Integer id;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public boolean isNova() {
        return id == null;
    }

    public abstract String getDescricaoExibicao();

    @Override
    public String toString() {
        return getDescricaoExibicao();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        EntidadeBase outra = (EntidadeBase) obj;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        if (id == null) return 0;
        return id;
    }
}

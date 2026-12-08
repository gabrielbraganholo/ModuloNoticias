package com.example.modulonoticias.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Usuario extends EntidadeBase {
    private String nome;
    private String email;
    private String senhaHash;
    private Perfil perfil = Perfil.LEITOR;
    private boolean ativo = true;
    private LocalDateTime criadoEm;

    public Usuario() {}

    public Usuario(Integer id, String nome, String email, String senhaHash,
                   Perfil perfil, boolean ativo, LocalDateTime criadoEm) {
        setId(id);
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    public String getCriadoEmTexto() {
        if (criadoEm == null) return "-";
        return criadoEm.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    @Override
    public String getDescricaoExibicao() {
        return nome + " (" + email + ")";
    }
}

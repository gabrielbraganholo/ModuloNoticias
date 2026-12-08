package com.example.modulonoticias.service;

import com.example.modulonoticias.dao.UsuarioDAO;
import com.example.modulonoticias.model.Perfil;
import com.example.modulonoticias.model.Usuario;

import java.sql.SQLException;
import java.util.List;

public class UsuarioService {
    private final UsuarioDAO dao = new UsuarioDAO();

    public void cadastrarLeitor(String nome, String email, String senha, String confirmacao) throws SQLException {
        criar(nome, email, senha, confirmacao, Perfil.LEITOR);
    }

    public void cadastrarPeloAdministrador(String nome, String email, String senha, Perfil perfil) throws SQLException {
        exigirAdministrador();
        if (perfil == null) throw new IllegalArgumentException("Selecione o perfil.");
        criar(nome, email, senha, null, perfil);
    }

    private void criar(String nome, String email, String senha, String confirmacao, Perfil perfil) throws SQLException {
        Usuario u = new Usuario();
        u.setNome(Validacao.texto(nome, "Nome", 100));
        u.setEmail(Validacao.email(email));
        Validacao.senha(senha, confirmacao);
        if (dao.emailEmUso(u.getEmail(), null)) {
            throw new IllegalArgumentException("Já existe um usuário com este e-mail.");
        }
        u.setSenhaHash(SenhaHasher.gerarHash(senha));
        u.setPerfil(perfil);
        u.setAtivo(true);
        dao.inserir(u);
    }

    public void atualizarPeloAdministrador(Usuario u, String nome, String email, Perfil perfil, String novaSenha)
            throws SQLException {
        Usuario logado = exigirAdministrador();
        if (perfil == null) throw new IllegalArgumentException("Selecione o perfil.");
        String nomeValido = Validacao.texto(nome, "Nome", 100);
        String emailValido = Validacao.email(email);
        boolean trocarSenha = novaSenha != null && !novaSenha.isEmpty();
        if (trocarSenha) {
            Validacao.senha(novaSenha, null);
        }
        if (dao.emailEmUso(emailValido, u.getId())) {
            throw new IllegalArgumentException("Já existe um usuário com este e-mail.");
        }
        boolean ehOLogado = u.getId().equals(logado.getId());
        if (ehOLogado && perfil != logado.getPerfil()) {
            throw new IllegalArgumentException("Você não pode alterar o seu próprio perfil.");
        }

        u.setNome(nomeValido);
        u.setEmail(emailValido);
        u.setPerfil(perfil);
        dao.atualizar(u);

        if (trocarSenha) {
            u.setSenhaHash(SenhaHasher.gerarHash(novaSenha));
            dao.atualizarSenha(u.getId(), u.getSenhaHash());
        }

        if (ehOLogado) {
            logado.setNome(u.getNome());
            logado.setEmail(u.getEmail());
            if (trocarSenha) logado.setSenhaHash(u.getSenhaHash());
        }
    }

    public void alterarAtivo(Usuario u, boolean ativo) throws SQLException {
        Usuario logado = exigirAdministrador();
        if (!ativo && u.getId().equals(logado.getId())) {
            throw new IllegalArgumentException("Você não pode desativar o seu próprio usuário.");
        }
        dao.alterarAtivo(u.getId(), ativo);
        u.setAtivo(ativo);
    }

    public void atualizarProprioCadastro(String nome, String email, String senhaAtual,
                                         String novaSenha, String confirmacao) throws SQLException {
        Usuario logado = Sessao.exigirLogin();
        String nomeValido = Validacao.texto(nome, "Nome", 100);
        String emailValido = Validacao.email(email);
        if (dao.emailEmUso(emailValido, logado.getId())) {
            throw new IllegalArgumentException("Já existe um usuário com este e-mail.");
        }

        boolean trocarSenha = novaSenha != null && !novaSenha.isEmpty();
        if (trocarSenha) {
            if (!SenhaHasher.verificar(senhaAtual, logado.getSenhaHash())) {
                throw new IllegalArgumentException("Senha atual incorreta.");
            }
            Validacao.senha(novaSenha, confirmacao);
        }

        logado.setNome(nomeValido);
        logado.setEmail(emailValido);
        dao.atualizar(logado);

        if (trocarSenha) {
            logado.setSenhaHash(SenhaHasher.gerarHash(novaSenha));
            dao.atualizarSenha(logado.getId(), logado.getSenhaHash());
        }
    }

    public List<Usuario> listar() throws SQLException {
        exigirAdministrador();
        return dao.listar();
    }

    private Usuario exigirAdministrador() {
        Usuario logado = Sessao.exigirLogin();
        if (!logado.getPerfil().podeGerenciarUsuarios()) {
            throw new IllegalArgumentException("Somente administradores podem gerenciar usuários.");
        }
        return logado;
    }
}

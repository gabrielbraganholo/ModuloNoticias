-- Módulo de Notícias - Museu Treze de Maio
-- Script 1: criação do banco e das tabelas (MySQL 8+)

CREATE DATABASE IF NOT EXISTS museu_noticias
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE museu_noticias;

-- Usuários (equipe do museu, pesquisadores e comunidade)
-- A senha é guardada somente como hash PBKDF2 (nunca em texto puro).
CREATE TABLE IF NOT EXISTS usuario (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL,
    senha_hash  VARCHAR(255) NOT NULL,
    perfil      VARCHAR(20)  NOT NULL DEFAULT 'LEITOR',
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('ADMINISTRADOR', 'EDITOR', 'LEITOR'))
);

-- Categorias de notícia
CREATE TABLE IF NOT EXISTS categoria (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nome       VARCHAR(60)  NOT NULL,
    descricao  VARCHAR(255) NULL,
    CONSTRAINT uk_categoria_nome UNIQUE (nome)
);

-- Notícias
-- situacao: RASCUNHO | PUBLICADA | ARQUIVADA (só PUBLICADA aparece no feed)
CREATE TABLE IF NOT EXISTS noticia (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    titulo           VARCHAR(200) NOT NULL,
    resumo           VARCHAR(500) NOT NULL,
    texto            TEXT         NOT NULL,
    imagem_capa      VARCHAR(500) NULL,
    categoria_id     INT          NOT NULL,
    autor_id         INT          NOT NULL,
    situacao         VARCHAR(20)  NOT NULL DEFAULT 'RASCUNHO',
    destaque         BOOLEAN      NOT NULL DEFAULT FALSE,
    data_publicacao  DATETIME     NULL,
    criado_em        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_noticia_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id),
    CONSTRAINT fk_noticia_autor     FOREIGN KEY (autor_id)     REFERENCES usuario (id),
    CONSTRAINT ck_noticia_situacao CHECK (situacao IN ('RASCUNHO', 'PUBLICADA', 'ARQUIVADA')),
    -- Índice para o feed (filtra por situação e ordena por destaque/data)
    INDEX idx_noticia_feed (situacao, destaque, data_publicacao)
);

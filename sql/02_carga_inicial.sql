-- =====================================================================
-- Módulo de Notícias - Museu Treze de Maio
-- Script 2: carga inicial de dados para teste
-- Rodar DEPOIS do 01_criacao_tabelas.sql
--
-- Usuários de teste (e-mail / senha):
--   admin@museu.com   / admin123   -> Administrador
--   editor@museu.com  / editor123  -> Editor
--   leitor@museu.com  / leitor123  -> Leitor
-- As senhas estão gravadas como hash PBKDF2 (gerado pela classe SenhaHasher).
-- =====================================================================

USE museu_noticias;

-- Usuários
INSERT INTO usuario (id, nome, email, senha_hash, perfil, ativo) VALUES
(1, 'Administrador do Museu', 'admin@museu.com',
    'pbkdf2$120000$BV/yT0DYze3Z0EoZeTURaQ==$Q9HvUOzhkOKLi3BPRLEgE87M8f0hL26HBoKgDv64sAo=', 'ADMINISTRADOR', TRUE),
(2, 'Equipe de Comunicação', 'editor@museu.com',
    'pbkdf2$120000$YSQYyPp2OByr4cZkvj3SbQ==$L2nr/dglIGqPOQ6ABrSuwbZaT7PkxkwL2C4guUOrMio=', 'EDITOR', TRUE),
(3, 'Leitor de Teste', 'leitor@museu.com',
    'pbkdf2$120000$2npnjFRhZdGxYdJbmasL5Q==$V7c2rMT0vXxjNraGkSFEiEr6AfiDLc1ZJ2iUWYZCXbU=', 'LEITOR', TRUE);

-- Categorias
INSERT INTO categoria (id, nome, descricao) VALUES
(1, 'Exposições', 'Exposições temporárias e de longa duração do museu'),
(2, 'Eventos',    'Rodas de conversa, palestras, lançamentos e celebrações'),
(3, 'Acervo',     'Novas aquisições e curiosidades sobre o acervo'),
(4, 'Comunidade', 'Ações com a comunidade negra santa-mariense'),
(5, 'Oficinas',   'Oficinas, cursos e atividades educativas');

-- Notícias de exemplo (publicadas, rascunho e arquivada)
INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, autor_id, situacao, destaque, data_publicacao) VALUES
('Museu abre exposição sobre a história do Clube Treze de Maio',
 'Nova exposição reúne fotografias, documentos e depoimentos sobre mais de um século de história.',
 'O Museu Treze de Maio inaugura a exposição que percorre a trajetória do clube social negro desde a sua fundação. A mostra reúne fotografias, atas, objetos e depoimentos de antigos frequentadores, convidando o público a conhecer e valorizar a memória afro-brasileira de Santa Maria.\n\nA visitação é gratuita e acontece de terça a sábado.',
 NULL, 1, 2, 'PUBLICADA', TRUE, '2026-11-20 10:00:00'),

('Roda de conversa celebra o Dia da Consciência Negra',
 'Encontro reúne pesquisadores e lideranças comunitárias para debater memória e identidade.',
 'Em celebração ao 20 de novembro, o museu promove uma roda de conversa aberta ao público com pesquisadores, artistas e lideranças da comunidade negra santa-mariense. O encontro discute o papel dos clubes sociais negros na preservação da memória e da identidade.',
 NULL, 2, 2, 'PUBLICADA', FALSE, '2026-11-18 14:30:00'),

('Acervo recebe doação de fotografias históricas',
 'Conjunto com mais de 200 fotografias das décadas de 1940 a 1970 foi doado por famílias associadas.',
 'O acervo do museu foi ampliado com a doação de mais de duzentas fotografias que registram bailes, desfiles e encontros realizados no clube entre as décadas de 1940 e 1970. O material passa agora por catalogação e higienização antes de ser disponibilizado para pesquisa.',
 NULL, 3, 1, 'PUBLICADA', FALSE, '2026-11-10 09:15:00'),

('Inscrições abertas para oficina de turbantes',
 'Oficina gratuita ensina técnicas de amarração e a história dos turbantes na cultura afro-brasileira.',
 'Estão abertas as inscrições para a oficina de turbantes, que acontece no próximo sábado no salão do museu. A atividade é gratuita, com vagas limitadas, e aborda tanto as técnicas de amarração quanto o significado histórico e cultural dos turbantes.',
 NULL, 5, 2, 'PUBLICADA', FALSE, '2026-11-25 16:00:00'),

('Mutirão de catalogação com voluntários da comunidade',
 'Rascunho: chamada para voluntários ajudarem na organização do acervo documental.',
 'Texto em elaboração pela equipe de comunicação.',
 NULL, 4, 2, 'RASCUNHO', FALSE, NULL),

('Horário especial de funcionamento no feriado',
 'Aviso antigo sobre o horário de funcionamento no feriado de outubro.',
 'O museu funcionou em horário especial durante o feriado de outubro.',
 NULL, 2, 1, 'ARQUIVADA', FALSE, '2026-10-10 08:00:00');

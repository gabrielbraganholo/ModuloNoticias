# Módulo de Notícias — Museu Treze de Maio

Trabalho final da disciplina **Laboratório de Desenvolvimento de Software**.

Aplicação desktop em **Java + JavaFX** (telas em FXML / Scene Builder), com **Maven** e banco **MySQL** acessado via **JDBC + PreparedStatement**. A equipe do museu cadastra e publica notícias, e os usuários cadastrados acompanham as publicações por um feed.

## Funcionalidades

| Módulo | O que faz |
|---|---|
| **Usuários** | Auto-cadastro (entra como Leitor); login e logout; senhas guardadas como hash PBKDF2 com salt; perfis **Administrador**, **Editor** e **Leitor**; o usuário edita os próprios dados e a senha; o administrador cadastra usuários com qualquer perfil, edita, redefine a senha e ativa/desativa. |
| **Notícias** | Título, resumo, texto, imagem de capa, categoria, autor e data de publicação; situação **Rascunho / Publicada / Arquivada** (só as publicadas aparecem no feed); marcação de **destaque**. |
| **Categorias** | Cadastro de categorias (exposições, eventos, acervo, comunidade, oficinas…). Não é possível excluir uma categoria que tenha notícias. |
| **Feed** | Notícias publicadas com os **destaques no topo**, depois da mais recente para a mais antiga; **filtro por categoria**; **busca por palavra-chave** (título, resumo e texto); visualização completa da notícia. |

### Permissões por perfil

| Ação | Administrador | Editor | Leitor |
|---|:-:|:-:|:-:|
| Ler o feed e as notícias | ✔ | ✔ | ✔ |
| Editar os próprios dados | ✔ | ✔ | ✔ |
| Cadastrar / editar / publicar notícias | ✔ | ✔ | |
| Gerenciar categorias | ✔ | | |
| Gerenciar usuários | ✔ | | |

## Requisitos

- JDK 17 ou mais novo
- MySQL 8 ou mais novo
- IntelliJ IDEA (ou Maven 3.8+)
- Scene Builder (opcional, para editar as telas)

## Como executar

### 1. Preparar o banco de dados

No MySQL (Workbench ou terminal), execute os scripts **nesta ordem**:

```sql
SOURCE sql/01_criacao_tabelas.sql;   -- cria o banco museu_noticias e as tabelas
SOURCE sql/02_carga_inicial.sql;     -- usuários de teste, categorias e notícias de exemplo
```

> No Workbench: *File → Open SQL Script*, abra cada arquivo e execute.

### 2. Configurar a conexão

As credenciais **não ficam no código**. Copie o arquivo de exemplo e preencha com o usuário e a senha do seu MySQL:

```
copy db.properties.example db.properties
```

```properties
db.url=jdbc:mysql://localhost:3306/museu_noticias?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo
db.usuario=root
db.senha=sua_senha_aqui
```

O `db.properties` fica na **raiz do projeto** e está no `.gitignore`, então não vai para o GitHub.

### 3. Rodar

- **IntelliJ:** abra o projeto, aguarde o Maven baixar as dependências e rode a classe `MuseuApplication` (▶ verde), ou use o painel Maven → *Plugins → javafx → javafx:run*.
- **Terminal:** `mvnw.cmd clean javafx:run` (Windows) ou `./mvnw clean javafx:run` (Linux/Mac).

### Usuários de teste (carga inicial)

| E-mail | Senha | Perfil |
|---|---|---|
| admin@museu.com | admin123 | Administrador |
| editor@museu.com | editor123 | Editor |
| leitor@museu.com | leitor123 | Leitor |

O administrador da carga inicial é quem cadastra os outros editores e administradores.

## Estrutura do projeto

```
ModuloNoticias/
├── db.properties.example        # modelo da configuração do banco (o db.properties real não é versionado)
├── sql/
│   ├── 01_criacao_tabelas.sql
│   └── 02_carga_inicial.sql
└── src/main/
    ├── java/com/example/modulonoticias/
    │   ├── MuseuApplication.java       # classe principal (JavaFX)
    │   ├── model/       # Usuario, Noticia, Categoria, EntidadeBase (abstrata), Perfil, SituacaoNoticia
    │   ├── db/          # Db: conexão lendo o db.properties
    │   ├── dao/         # Dao<T> (interface), UsuarioDAO, CategoriaDAO, NoticiaDAO
    │   ├── service/     # regras de negócio, validações, permissões, sessão e SenhaHasher (PBKDF2)
    │   └── controller/  # controllers das telas + Navegador (troca de telas) e Alertas (mensagens)
    ├── java/module-info.java
    └── resources/com/example/modulonoticias/
        ├── view/        # telas .fxml
        └── css/         # estilo.css
```

Caminho de uma ação: **Tela (FXML) → Controller → Service → DAO → Db → MySQL**.
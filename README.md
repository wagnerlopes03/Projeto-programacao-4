# 🎀 Projeto Barbie - Colecionismo e Fórum (Programação 4)

Aplicação web desenvolvida como requisito da disciplina de Programação 4. O sistema é um portal para colecionadores e fãs da franquia Barbie, com catálogo de bonecas, notícias, perfil de usuário e um fórum de discussões.

**Alunos:** Ana Luiza Almeida e Wagner Lopes

🌐 **Aplicação publicada:** https://hi-barbie.onrender.com
*(No plano gratuito do Render, o primeiro acesso pode levar cerca de 50 segundos.)*

## 🚀 Funcionalidades

- 🔐 **Autenticação:** cadastro com validação (Bean Validation), login e logout.
- 📖 **Catálogo:** listagem de bonecas por categoria, filtro dinâmico e busca por nome.
- 💬 **Fórum (Dreamhouse Chat):** criação, edição e exclusão de tópicos pelo autor, vinculados a categorias.
- 👤 **Perfil:** edição de dados (nome, e-mail, boneca favorita) e exclusão da conta.
- 📰 **Notícias:** mural com as novidades do universo Barbie.

## 🛠️ Tecnologias

- **Backend:** Java 21, Spring Boot 3.3.4, Spring Data JPA/Hibernate, Bean Validation, Flyway
- **Frontend:** Thymeleaf, HTML5, CSS3 e JavaScript
- **Banco:** PostgreSQL (Neon, em nuvem)
- **Infra:** Docker (build em dois estágios) e Render

Arquitetura MVC em camadas: Controller → Service → Repository, com regras de negócio na camada Service.

## 🔑 Variáveis de ambiente

| Variável | Descrição |
|---|---|
| `DB_URL` | `jdbc:postgresql://HOST/BANCO?sslmode=require` |
| `DB_USER` | usuário do banco |
| `DB_PASSWORD` | senha do banco |
| `PORT` | porta HTTP (o Render define; padrão 8080) |

O arquivo `.env.example` mostra o formato. Nenhuma credencial real é versionada.

## ⚙️ Como executar localmente

1. Tenha o PostgreSQL rodando e crie um banco vazio (ex.: `db_barbie`). O Flyway cria as tabelas e os dados iniciais.
2. Defina as variáveis de ambiente. No IntelliJ: *Run > Edit Configurations > Environment variables*:
   ```
   DB_URL=jdbc:postgresql://localhost:5432/db_barbie;DB_USER=postgres;DB_PASSWORD=sua_senha
   ```
3. Execute `ProjetoApplication` e acesse http://localhost:8080

**Com Docker:** copie `.env.example` para `.env.dev`, preencha e rode:
```
docker compose --env-file .env.dev up --build
```

## 🗄️ Banco de dados

As migrations ficam em `src/main/resources/db/migration`. Migrations já aplicadas não devem ser editadas; mudanças no banco entram como uma nova versão.

## ⚠️ Observações

- As senhas ainda são armazenadas sem hash (melhoria futura).
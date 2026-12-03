# Torrefação 2026

<p align="center">
  <img src="https://media4.giphy.com/media/v1.Y2lkPTc5MGI3NjExNXlndW10NjY1NTY0eXVpbmtodG01Mm03cHlrNjg0b2Qwd244ODJ4bSZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/65J8DxZ9ojfBxBl3Gw/giphy.gif" alt="GIF animado da Torrefação 2026" width="400">
</p>

API didática em Spring Boot para controlar lotes de café de uma torrefação artesanal. O núcleo segue o escopo REST das Aulas 02 a 07 e inclui um painel web demonstrativo que consome a própria API.

## Tema

API didática para cadastrar lotes de café e organizá-los por perfil de torra, acompanhando o peso disponível e o preço por quilograma.

## Domínio

- `PerfilTorra`: classificação dos lotes, como torra clara, média ou escura.
- `LoteCafe`: lote identificado por código único, com descrição sensorial, peso disponível, preço por quilograma, peso mínimo, data da torra e status.
- `ProdutorCafe`: origem do café, identificada por CNPJ; sua associação ao lote é opcional.

```text
PerfilTorra  1 ─────── N LoteCafe
ProdutorCafe 1 ─────── N LoteCafe (associação opcional no lote)
```

O detalhamento do tema está em [docs/tema-do-projeto.md](docs/tema-do-projeto.md).

O valor disponível de cada lote é calculado pelo domínio multiplicando o peso disponível pelo preço por quilograma.

## Tecnologias e requisitos

- Java 21;
- Spring Boot 4.0.7;
- Maven 3.9.16 pelo Maven Wrapper incluído no projeto;
- PostgreSQL;
- Docker Desktop ou uma instalação local do PostgreSQL.

O projeto usa PostgreSQL em todos os perfis. Não há banco H2. O Liquibase cria e evolui o esquema, enquanto o Hibernate usa `ddl-auto=validate` para conferir se as entidades correspondem às migrações.

## Preparação do PostgreSQL

### Opção rápida com Docker Compose

Depois de criar o `.env` conforme a seção seguinte, execute:

```powershell
docker compose up -d
```

O arquivo [`compose.yaml`](compose.yaml) inicia o PostgreSQL 16 e, no primeiro uso do volume, cria automaticamente os bancos de desenvolvimento, testes, comparação e referência. Use esta opção somente se a porta `5432` não estiver sendo utilizada por outro PostgreSQL.

### Opção manual

Crie um usuário próprio da aplicação e quatro bancos. No `psql` ou no Query Tool do pgAdmin, substitua a senha do exemplo por uma senha local exclusiva:

```sql
CREATE ROLE torrefacao_app
    WITH LOGIN
    PASSWORD 'ESCOLHA_UMA_SENHA_LOCAL_FORTE';

CREATE DATABASE torrefacao2026_dev
    WITH OWNER torrefacao_app;

CREATE DATABASE torrefacao2026_test
    WITH OWNER torrefacao_app;

CREATE DATABASE torrefacao2026_diff
    WITH OWNER torrefacao_app;

CREATE DATABASE torrefacao2026_reference
    WITH OWNER torrefacao_app;
```

Alguns clientes PostgreSQL não permitem `CREATE DATABASE` dentro de um bloco transacional. Nesse caso, execute cada comando de criação de banco separadamente.

## Configuração local

Na raiz do projeto, copie o modelo de variáveis:

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

macOS ou Linux:

```bash
cp .env.example .env
```

Edite `.env` e informe a senha do usuário `torrefacao_app` nas variáveis `DB_DEV_PASSWORD`, `DB_TEST_PASSWORD`, `DB_DIFF_PASSWORD` e `DB_REFERENCE_PASSWORD`. Não acrescente espaços ao redor de `=` e não versione esse arquivo.

Os perfis têm estas finalidades:

| Profile | Banco | Uso |
|---|---|---|
| `dev` | `torrefacao2026_dev` | execução local |
| `test` | `torrefacao2026_test` | testes automatizados |
| `prod` | informado por `DB_URL` | implantação |
| `schema-reference` | `torrefacao2026_reference` | comparação didática de esquemas |

O profile `prod` não lê o `.env` local. Em implantação, `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` devem ser fornecidas como variáveis reais do ambiente.

## Executando a aplicação

O projeto não escolhe um ambiente implicitamente; ative `dev` de forma explícita.

### Maneira mais fácil no Windows

Com o Docker Desktop aberto e o `.env` configurado, dê dois cliques em
[`INICIAR-SISTEMA.bat`](INICIAR-SISTEMA.bat). O iniciador prepara o PostgreSQL,
executa a aplicação e abre o painel no navegador. Mantenha a janela aberta enquanto
estiver usando o sistema; para encerrar, pressione `Ctrl+C`.

### Pelo terminal

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

macOS ou Linux:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Após a inicialização:

- abra <http://localhost:8080> para usar o painel demonstrativo;
- abra <http://localhost:8080/api/health> para conferir a resposta técnica `OK` com status HTTP 200.

No painel é possível cadastrar perfis, produtores e lotes, consultar os dados persistidos e carregar registros de exemplo com um clique. A página é um recurso adicional para apresentação; todas as operações continuam passando pelos controllers REST exigidos na atividade.

## API

Os recursos disponíveis são:

| Recurso | Rotas |
|---|---|
| Saúde | `GET /api/health` |
| Perfis de torra | `POST /api/perfis-torra`, `GET /api/perfis-torra`, `GET /api/perfis-torra/{id}` |
| Produtores de café | `POST /api/produtores-cafe`, `GET /api/produtores-cafe`, `GET /api/produtores-cafe/{id}` |
| Lotes de café | `POST /api/lotes-cafe`, `GET /api/lotes-cafe`, `GET /api/lotes-cafe/{id}` |

Os cadastros recebem DTOs validados e a API devolve erros padronizados. Ao cadastrar um lote, envie `codigoLote`, `descricao`, `pesoDisponivel`, `precoPorQuilograma`, `pesoMinimo`, `perfilTorraId` e, se houver, `produtorCafeId`. A data da torra é registrada pela aplicação.

## Coleção Postman

A coleção completa está em [`postman/Torrefacao2026-Aula07.postman_collection.json`](postman/Torrefacao2026-Aula07.postman_collection.json). Ela possui 14 requisições e captura os IDs automaticamente. O fluxo cobre cadastros, consultas, listagens e os erros `400`, `404` e `409`.

Importe o arquivo no Postman e execute uma iteração na ordem original. Veja as instruções em [`postman/README.md`](postman/README.md).

## Executando os testes

Os testes de integração carregam o profile `test`, executam as migrações e acessam o banco PostgreSQL `torrefacao2026_test`. Portanto, o PostgreSQL precisa estar em execução e `DB_TEST_PASSWORD` precisa estar definido no `.env` ou no ambiente.

Windows PowerShell:

```powershell
.\mvnw.cmd test
```

macOS ou Linux:

```bash
./mvnw test
```

Validação final registrada em 10/09/2026: **36 testes, 0 falhas, 0 erros e 0 ignorados**, executados contra PostgreSQL real. O resultado e as demais evidências estão em [`docs/evidencia-execucao.md`](docs/evidencia-execucao.md).

## Geração assistida de changelog

O profile `schema-reference` usa `ddl-auto=create`: ele apaga e recria tabelas no banco indicado por `DB_REFERENCE_URL`. Use-o somente no banco descartável `torrefacao2026_reference`; nunca aponte essa URL para desenvolvimento, testes ou produção.

O import de `.env` feito pelo Spring não vale para o plugin Maven do Liquibase. Antes de usar `liquibase:diff`, carregue as variáveis no processo do terminal.

No PowerShell:

```powershell
Get-Content .env |
    Where-Object { $_ -and -not $_.StartsWith("#") } |
    ForEach-Object {
        $nome, $valor = $_ -split "=", 2
        Set-Item -Path "Env:$nome" -Value $valor
    }

.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=schema-reference"
.\mvnw.cmd liquibase:diff
```

No macOS ou Linux:

```bash
set -a
source .env
set +a

./mvnw spring-boot:run -Dspring-boot.run.profiles=schema-reference
./mvnw liquibase:diff
```

O rascunho será produzido em `target/liquibase-diff/changelog-gerado.yaml`. Revise-o antes de transformar qualquer trecho em uma migração versionada.

## Documentação da entrega

- [Tema do projeto](docs/tema-do-projeto.md)
- [Diagrama das entidades](docs/diagrama-entidades.md)
- [Justificativas das regras e constraints](docs/justificativas-regras-e-constraints.md)
- [Checklist das Aulas 02 a 07](docs/checklist-e-evidencias.md)
- [Evidência de execução](docs/evidencia-execucao.md)
- [Roteiro de apresentação](docs/roteiro-apresentacao.md)
- [Coleção Postman](postman/README.md)
## API autenticada

A API usa Bearer JWT. Para criar o primeiro administrador, defina
`INITIAL_ADMIN_LOGIN` e `INITIAL_ADMIN_PASSWORD` no `.env` local antes de iniciar.
Use uma senha com pelo menos 12 caracteres e até 72 bytes. Após criar a conta,
remova a senha de inicialização do arquivo. Em produção, configure `JWT_SECRET`
com pelo menos 32 bytes aleatórios codificados em Base64. No perfil local,
sem essa variável, a chave muda a cada reinício.

No Postman, envie `POST /api/auth/login` com `login` e `senha` no JSON.
Na autorização das requisições seguintes, selecione **Bearer Token** e use o
`accessToken` retornado. Para renovar ou encerrar a sessão, envie o
`refreshToken` no JSON em `POST /api/auth/refresh` ou `POST /api/auth/logout`.
Na renovação, guarde o novo par retornado. Reutilizar um refresh token antigo
revoga a família da sessão.

`ADMIN` pode cadastrar operadores via `POST /api/admin/operadores`, consultar
`GET /api/admin/auditoria` e inativar lotes. `OPERADOR` pode cadastrar e consultar
clientes e vendas e operar o estoque. A documentação Swagger está na rota
`/swagger-ui/index.html`. O relatório JaCoCo fica em `target/site/jacoco/index.html`
após executar os testes.

Importe a coleção [Estoque, vendas e segurança](postman/Torrefacao2026-Aulas08-17.postman_collection.json).
Preencha o login e a senha somente na sessão local do Postman. Para testar a venda,
informe um `loteId` ativo com saldo e ajuste a quantidade conforme o mínimo do lote.

Para registrar o responsável por uma venda, cadastre o colaborador com um token
de administrador em `POST /api/colaboradores`, enviando `nome` e `cpf`. A API
valida os dígitos do CPF e retorna apenas o ID e o nome. Informe esse ID como
`colaboradorId` no corpo da venda. O campo é opcional para preservar a
compatibilidade com vendas e clientes da versão anterior.

# Checklist de entrega e evidências

Este checklist consolida o que as Aulas 02 a 07 solicitam e aponta onde cada item pode ser comprovado no **Torrefação 2026**.

## Como usar

- `[x]` indica que o item está presente no projeto.
- `[ ]` indica uma conferência externa que deve ser feita imediatamente antes da entrega, como executar testes, revisar o Git ou confirmar a publicação.
- Não envie `.env`, senha, dump de banco, pasta `target` ou arquivos da IDE.

## Aula 02 — tema, projeto e primeira API

- [x] Tema próprio e de tamanho compatível: controle de lotes de uma torrefação.
- [x] Entidade de classificação: `PerfilTorra`.
- [x] Entidade principal: `LoteCafe`.
- [x] Relação obrigatória `PerfilTorra 1:N LoteCafe`.
- [x] Código único: `codigoLote`.
- [x] Descrição: `descricao`.
- [x] Medida quantitativa: `pesoDisponivel`, em quilogramas.
- [x] Valor monetário: `precoPorQuilograma`.
- [x] Data relevante: `dataTorra`.
- [x] Status: `ATIVO` ou `INATIVO`.
- [x] Tema documentado em [`tema-do-projeto.md`](tema-do-projeto.md).
- [x] Java 21, Spring Boot 4.0.7, Maven, Jar, Web MVC e Validation configurados no [`pom.xml`](../pom.xml).
- [x] Maven Wrapper incluído.
- [x] `spring.application.name=torrefacao2026`.
- [x] `GET /api/health` retorna corpo `OK`.
- [x] README contém preparação, execução, testes e API.
- [x] Repositório pessoal criado: <https://github.com/CauaCHO/torrefacao2026>.
- [ ] Confirmar que o `origin` local aponta para o repositório pessoal.
- [ ] Confirmar que o commit final foi publicado na branch `main`.

### Evidências principais da Aula 02

| Evidência | Local |
|---|---|
| definição formal do tema | [`docs/tema-do-projeto.md`](tema-do-projeto.md) |
| diagrama e cardinalidades | [`docs/diagrama-entidades.md`](diagrama-entidades.md) |
| configuração do projeto | [`pom.xml`](../pom.xml) |
| endpoint inicial | [`HealthController.java`](../src/main/java/com/curso/torrefacao/api/HealthController.java) |
| instruções reproduzíveis | [`README.md`](../README.md) |

## Aula 03 — domínio Java e testes unitários

- [x] Enum `Status` criado.
- [x] Entidades `PerfilTorra`, `LoteCafe` e `ProdutorCafe` criadas.
- [x] Campos privados e alterações feitas por comportamentos explícitos.
- [x] Construtores recusam estado inicial inválido.
- [x] Decimais representados por `BigDecimal`.
- [x] Data representada por `LocalDate`.
- [x] Cálculo `pesoDisponivel × precoPorQuilograma` implementado.
- [x] Entrada e retirada de peso recusam zero e valores negativos.
- [x] Retirada recusa peso superior ao disponível.
- [x] Associação perfil–lote mantém os dois lados.
- [x] Um lote não pode pertencer a dois perfis.
- [x] A coleção interna de lotes não é modificável pelo getter.
- [x] Existem 16 testes unitários puros de domínio, acima do mínimo de oito.
- [x] Há testes de caminhos válidos e inválidos.
- [x] Invariantes e decisões de tipos estão explicadas em [`justificativas-regras-e-constraints.md`](justificativas-regras-e-constraints.md).

### Evidências principais da Aula 03

| Evidência | Local |
|---|---|
| regra quantitativa e cálculo | [`LoteCafe.java`](../src/main/java/com/curso/torrefacao/domain/LoteCafe.java) |
| associação e coleção protegida | [`PerfilTorra.java`](../src/main/java/com/curso/torrefacao/domain/PerfilTorra.java) |
| status finito | [`Status.java`](../src/main/java/com/curso/torrefacao/domain/Status.java) |
| testes do lote | [`LoteCafeTest.java`](../src/test/java/com/curso/torrefacao/domain/LoteCafeTest.java) |
| testes da associação | [`PerfilTorraTest.java`](../src/test/java/com/curso/torrefacao/domain/PerfilTorraTest.java) |
| testes do produtor | [`ProdutorCafeTest.java`](../src/test/java/com/curso/torrefacao/domain/ProdutorCafeTest.java) |

## Aula 04 — JPA, PostgreSQL, profiles e Liquibase

- [x] JPA e driver PostgreSQL configurados.
- [x] PostgreSQL é usado também nos testes; não existe profile H2.
- [x] Profiles `dev`, `test` e `prod` separados.
- [x] Banco de desenvolvimento separado do banco de teste.
- [x] `.env.example` versionável sem senha real.
- [x] `.env` ignorado pelo Git.
- [x] Liquibase é a fonte de verdade do schema.
- [x] Hibernate usa `ddl-auto=validate`.
- [x] Changelog mestre inclui as migrações em ordem.
- [x] Existe pelo menos uma migração por entidade.
- [x] PKs, FKs, `UNIQUE`, `NOT NULL` e `CHECK` possuem nomes e justificativas.
- [x] Relação JPA consistente com a FK do banco.
- [x] Teste persiste, limpa o contexto e relê perfil, lote e produtor.
- [x] Testes exercitam as constraints de código, peso e CNPJ.
- [x] Teste confere os 17 changeSets do histórico Liquibase.
- [x] Suíte executada em PostgreSQL 16: 36 testes, zero falhas e zero erros.
- [x] `databasechangelog` consultado no banco de demonstração: 17 registros.

### Evidências principais da Aula 04

| Evidência | Local |
|---|---|
| changelog mestre | [`db.changelog-master.yaml`](../src/main/resources/db/changelog/db.changelog-master.yaml) |
| criação da classificação | [`001-create-perfil-torra.yaml`](../src/main/resources/db/changelog/changes/001-create-perfil-torra.yaml) |
| criação do lote e constraints | [`002-create-lote-cafe.yaml`](../src/main/resources/db/changelog/changes/002-create-lote-cafe.yaml) |
| profiles | [`application-dev.properties`](../src/main/resources/application-dev.properties), [`application-test.properties`](../src/test/resources/application-test.properties) e [`application-prod.properties`](../src/main/resources/application-prod.properties) |
| persistência e constraints no PostgreSQL | [`PersistenciaJpaTest.java`](../src/test/java/com/curso/torrefacao/domain/PersistenciaJpaTest.java) |

## Aula 05 — repositories, serviços e transações

- [x] Repository da classificação criado.
- [x] Repository da entidade principal criado.
- [x] Repository da entidade evolutiva criado.
- [x] Consulta por chave de negócio: `findByCodigoLote` e `existsByCodigoLote`.
- [x] Consulta pelo relacionamento: `findByPerfilTorraId`.
- [x] Consulta por status: `findByStatus`.
- [x] Cadastro de lote possui uma fronteira `@Transactional`.
- [x] Consultas usam `@Transactional(readOnly=true)`.
- [x] Serviços distinguem duplicidade e recurso inexistente.
- [x] Falha com perfil inexistente não salva o lote, demonstrando rollback.
- [x] Atualização de peso por dirty checking possui teste.
- [x] Regras estão separadas entre domínio, serviço e banco.

### Evidências principais da Aula 05

| Evidência | Local |
|---|---|
| consultas do lote | [`LoteCafeRepository.java`](../src/main/java/com/curso/torrefacao/repository/LoteCafeRepository.java) |
| cadastro transacional | [`LoteCafeService.java`](../src/main/java/com/curso/torrefacao/application/LoteCafeService.java) |
| rollback e dirty checking | [`LoteCafeServiceTest.java`](../src/test/java/com/curso/torrefacao/application/LoteCafeServiceTest.java) |

## Aula 06 — evolução segura do modelo

- [x] Nova entidade adicionada: `ProdutorCafe`.
- [x] Novo campo adicionado: `pesoMinimo`.
- [x] Associação do produtor é opcional para preservar lotes anteriores.
- [x] A migração nova não altera os changeSets 001 e 002.
- [x] `peso_minimo` foi adicionado, preenchido e somente então tornou-se `NOT NULL`.
- [x] Foram revisados problemas típicos do rascunho: IDs/nomeação, `NOT NULL` imediato, checks ausentes, FK/política de exclusão e rollback.
- [x] Migração definitiva possui nove passos revisados.
- [x] Testes confirmam CNPJ único, associação opcional e convergência com o Hibernate.
- [x] Teste de migração aplica 001+002, cria lote legado, aplica 003 e comprova a preservação da linha.
- [x] `target/liquibase-diff` não será versionado.

### Evidências principais da Aula 06

| Evidência | Local |
|---|---|
| evolução incremental | [`003-produtor-cafe-e-peso-minimo.yaml`](../src/main/resources/db/changelog/changes/003-produtor-cafe-e-peso-minimo.yaml) |
| preservação de dados antigos | [`MigracaoAula06Test.java`](../src/test/java/com/curso/torrefacao/domain/MigracaoAula06Test.java) |
| configuração do schema descartável | [`application-schema-reference.properties`](../src/main/resources/application-schema-reference.properties) |
| revisão e justificativas | [`justificativas-regras-e-constraints.md`](justificativas-regras-e-constraints.md) |

## Aula 07 — API REST, DTOs, mapeadores, erros e Postman

- [x] Três recursos com DTO de entrada e saída.
- [x] Validações coerentes aplicadas nos DTOs.
- [x] Três mapeadores manuais.
- [x] Controllers de cadastro, consulta por ID e listagem.
- [x] Cadastro retorna `201 Created` e cabeçalho `Location`.
- [x] Consultas retornam `200 OK`.
- [x] Erros `400`, `404` e `409` padronizados.
- [x] `ApiError` contém data/hora, status, tipo, mensagem, caminho e erros por campo.
- [x] Existem nove testes MockMvc, acima do mínimo de cinco.
- [x] Coleção Postman inclui caminho feliz e erros `400`, `404` e `409`.
- [x] A coleção captura automaticamente `perfilTorraId`, `produtorCafeId` e `loteCafeId`.
- [x] A coleção gera valores únicos a cada execução e não contém credenciais.
- [x] Escolha dos status HTTP documentada.
- [x] Coleção completa executada: 14 requisições e 39 verificações, todas aprovadas.

### Evidências principais da Aula 07

| Evidência | Local |
|---|---|
| DTOs de entrada e saída | [`api/dto`](../src/main/java/com/curso/torrefacao/api/dto) |
| mapeadores manuais | [`api/mapper`](../src/main/java/com/curso/torrefacao/api/mapper) |
| controllers | [`api/controller`](../src/main/java/com/curso/torrefacao/api/controller) |
| contrato de erro | [`ApiError.java`](../src/main/java/com/curso/torrefacao/api/exception/ApiError.java) e [`ApiExceptionHandler.java`](../src/main/java/com/curso/torrefacao/api/exception/ApiExceptionHandler.java) |
| testes HTTP automatizados | [`LoteCafeApiTest.java`](../src/test/java/com/curso/torrefacao/api/LoteCafeApiTest.java) |
| coleção da demonstração | [`Torrefacao2026-Aula07.postman_collection.json`](../postman/Torrefacao2026-Aula07.postman_collection.json) |
| instruções da coleção | [`postman/README.md`](../postman/README.md) |
| resultado da execução | [`evidencia-execucao.md`](evidencia-execucao.md) |

## Resumo quantitativo

| Item | Quantidade no projeto |
|---|---:|
| entidades JPA | 3 |
| migrations Liquibase | 3 arquivos |
| changeSets Liquibase | 17 |
| repositories | 3 |
| services | 3 |
| DTOs | 6 |
| mapeadores manuais | 3 |
| controllers de recurso | 3 |
| endpoints de recurso | 9, além do health |
| testes MockMvc | 9 |
| testes unitários puros de domínio | 16 |
| testes automatizados totais | 36 |

## Evidências finais a registrar

Preencha esta tabela no dia da entrega. Não é necessário salvar senhas ou mostrar o conteúdo do `.env`.

| Conferência | Comando ou ação | Resultado esperado | Resultado observado |
|---|---|---|---|
| aplicação inicia | `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` ou equivalente no Windows | servidor na porta 8080 | aprovado em porta de validação 8081 |
| health | abrir `http://localhost:8080/api/health` | `200 OK` e corpo `OK` | aprovado |
| testes Maven | `./mvnw test` ou `.\mvnw.cmd test` | 36 testes, 0 falhas e 0 erros | 36 / 0 / 0 |
| histórico Liquibase | `SELECT COUNT(*) FROM databasechangelog;` | 17 | 17 |
| Postman | Run collection, uma iteração, ordem original | todos os testes verdes | 14 requisições e 39 verificações aprovadas |
| arquivos indevidos | `git status` e revisão do repositório | sem `.env`, `target` ou IDE | ____________________ |
| publicação | abrir o repositório pessoal | branch `main` contém a entrega | ____________________ |

## Conferência final do Git

- [ ] `git status` não mostra alterações esquecidas.
- [ ] `git diff --check` não informa problemas.
- [ ] `.env` não está rastreado.
- [ ] `target`, `.idea` e arquivos locais não estão rastreados.
- [ ] A coleção Postman foi incluída.
- [ ] README e documentos abrem corretamente no GitHub.
- [ ] A suíte passou antes da criação da tag.
- [ ] A tag da Aula 07 aponta para o commit entregue, caso o professor exija tags.
- [ ] O link do repositório foi enviado ao professor.

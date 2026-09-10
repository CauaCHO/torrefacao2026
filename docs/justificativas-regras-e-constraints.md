# Justificativas das regras e constraints

Este texto registra as decisões de domínio, persistência, transação e contrato HTTP do **Torrefação 2026**, conforme a evolução proposta nas Aulas 02 a 07.

## 1. Correspondência entre o projeto de referência e o tema

| Conceito trabalhado no curso | Elemento do Torrefação 2026 | Justificativa |
|---|---|---|
| entidade de classificação | `PerfilTorra` | separa os lotes em torra clara, média, escura ou outros perfis definidos pelo usuário |
| entidade principal | `LoteCafe` | é o item administrado pela aplicação e concentra identificação, medida, valor, data e estado |
| código único | `codigoLote` | identifica um lote comercial sem depender do ID técnico do banco |
| descrição | `descricao` | registra nome comercial e características sensoriais do café |
| medida quantitativa | `pesoDisponivel` | informa, em quilogramas, quanto café ainda está disponível |
| valor monetário | `precoPorQuilograma` | representa o preço, em reais, cobrado por um quilograma |
| data relevante | `dataTorra` | registra quando o lote foi torrado |
| conjunto finito de estados | `Status` | limita o estado a `ATIVO` ou `INATIVO` |
| cálculo de domínio | `calcularValorDisponivel` | multiplica o peso disponível pelo preço por quilograma |
| entidade adicionada na evolução | `ProdutorCafe` | registra a origem do café por nome e CNPJ |
| medida adicionada na evolução | `pesoMinimo` | registra o limite de peso usado como referência para reposição |

O tema conserva a mesma estrutura didática do projeto de referência sem ser uma troca mecânica de nomes: peso em quilogramas, preço por quilograma, data de torra e origem do café têm significado próprio no domínio de uma torrefação.

## 2. Invariantes do domínio

Uma invariante é uma condição que deve continuar verdadeira durante toda a vida do objeto.

| Regra protegida | Onde é protegida | Motivo |
|---|---|---|
| código e descrição do lote não podem ser nulos ou vazios | construtor e `alterarDescricao` de `LoteCafe`; DTO; colunas `NOT NULL` | um lote sem identificação compreensível não pode ser administrado |
| peso disponível não pode ser negativo | construtor de `LoteCafe`; DTO; `ck_lote_cafe_peso_disponivel` | peso físico negativo não possui sentido |
| preço por quilograma não pode ser negativo | construtor e alteração de preço; DTO; `ck_lote_cafe_preco_por_quilograma` | impede valor monetário impossível |
| peso mínimo não pode ser negativo | construtor; DTO; `ck_lote_cafe_peso_minimo` | um limite de reposição negativo não possui sentido |
| entrada e retirada de peso devem ser maiores que zero | `adicionarPeso` e `retirarPeso` | evita operações sem efeito ou com sinal invertido |
| não se pode retirar mais peso do que existe | `retirarPeso` | impede saldo físico negativo |
| todo lote precisa de um perfil de torra | associação do domínio; serviço; `NOT NULL` e FK | o perfil é a classificação obrigatória do lote |
| um lote não pode pertencer a dois perfis | `LoteCafe.associarAo` | mantém a cardinalidade muitos-para-um coerente |
| a lista de lotes do perfil não pode ser alterada externamente | `PerfilTorra.getLotes` devolve uma cópia | impede que o chamador contorne `adicionarLote` |
| não pode haver dois códigos iguais no mesmo perfil | `PerfilTorra.adicionarLote` | protege a coleção durante o uso em memória |
| o código do lote deve ser único em toda a aplicação | `LoteCafeService`; `uk_lote_cafe_codigo_lote` | garante a identidade de negócio mesmo fora do Java |
| CNPJ deve conter 14 dígitos | `ProdutorCafe` e DTO | fornece uma validação estrutural coerente com o escopo da aula; dígitos verificadores ficam fora deste escopo |
| CNPJ do produtor deve ser único | `ProdutorCafeService`; `uk_produtor_cafe_cnpj` | evita cadastrar a mesma origem duas vezes |
| status só pode ser `ATIVO` ou `INATIVO` | enum Java e três constraints `CHECK` | impede estados arbitrários tanto no Java quanto no banco |

As validações se repetem em algumas camadas de propósito. O DTO rejeita entradas HTTP inadequadas cedo; o domínio continua protegendo o objeto quando ele é criado por outro caminho; e o banco protege a integridade caso os dados cheguem por outra aplicação ou por SQL.

## 3. Encapsulamento, tipos e comportamentos

- Os campos são privados e as alterações relevantes passam por métodos com significado, como `adicionarPeso`, `retirarPeso`, `ativar` e `inativar`.
- `BigDecimal` foi escolhido para peso e dinheiro porque oferece precisão decimal. `double` poderia introduzir erros binários de arredondamento.
- Peso usa três casas decimais (`NUMERIC(18,3)`), permitindo registrar gramas como fração de quilograma.
- Preço usa duas casas decimais (`NUMERIC(18,2)`), coerentes com centavos.
- `LocalDate` representa a data da torra sem horário ou fuso, pois o conceito relevante é o dia.
- `Status` é um enum persistido como texto (`EnumType.STRING`), mantendo o banco legível e evitando que a ordem do enum altere o significado dos dados.
- `calcularValorDisponivel` arredonda o resultado para duas casas com `HALF_UP`, compatível com uma resposta monetária.
- `codigoLote` e `dataTorra` não possuem operações de alteração depois da criação, preservando a identidade comercial e o fato histórico.

### Estados mutáveis e imutáveis

| Tipo | Exemplos | Razão |
|---|---|---|
| mutável de forma controlada | peso disponível, descrição, preço e status | podem mudar durante a operação da torrefação, sempre por comportamentos do domínio |
| definido na criação e sem alteração pública | código do lote, data da torra e peso mínimo | representam identidade, fato de criação ou configuração inicial deste recorte didático |
| técnico | `id` | é atribuído pelo banco e não controlado pelo cliente |

## 4. Associação e cardinalidade

O perfil controla a associação por `adicionarLote`. O método primeiro valida o lote, impede código repetido em sua coleção, chama a associação no lado do lote e só então o inclui na lista. Assim, os dois lados permanecem coerentes.

No JPA, `LoteCafe` é o lado proprietário porque sua tabela contém `perfil_torra_id`. A coleção de `PerfilTorra` usa `mappedBy = "perfilTorra"`. O produtor também é referenciado a partir do lote, mas sua FK aceita `NULL`, pois a associação foi introduzida depois e é opcional.

As duas chaves estrangeiras usam `ON DELETE RESTRICT`: um perfil ou produtor referenciado não pode ser excluído e deixar um lote órfão. O sistema prefere inativar registros por meio de `Status`.

## 5. Responsabilidade de cada camada

| Camada | Responsabilidade no projeto | Exemplo |
|---|---|---|
| `domain` | manter objetos válidos e executar regras do negócio | recusar retirada superior ao peso disponível |
| `repository` | consultar e persistir entidades | `findByCodigoLote`, `findByPerfilTorraId` e `findByStatus` |
| `application` | coordenar o caso de uso e sua transação | localizar perfil/produtor, associar e salvar o lote |
| `api/dto` | definir e validar o contrato JSON | exigir campos e limitar comprimentos |
| `api/mapper` | converter DTOs e entidades | registrar `dataTorra` no servidor e calcular o DTO de saída |
| `api/controller` | receber HTTP e selecionar a resposta | devolver `201 Created` e `Location` no cadastro |
| PostgreSQL | manter integridade persistente | PK, FK, `UNIQUE`, `NOT NULL` e `CHECK` |

As consultas usam transações somente de leitura. O cadastro e as alterações usam `@Transactional`, envolvendo o caso de uso completo. Se um perfil relacionado não existir, uma exceção interrompe o cadastro e o lote não é salvo; esse rollback é verificado em `LoteCafeServiceTest`.

## 6. Correspondência JPA, PostgreSQL e Liquibase

### `perfil_torra`

| Atributo Java | Mapeamento JPA | Coluna e tipo | Constraint | ChangeSet |
|---|---|---|---|---|
| `id` | `@Id`, `IDENTITY` | `id BIGINT` | `pk_perfil_torra`, `NOT NULL` | `001-01` |
| `nome` | `@Column(nullable=false, length=120)` | `nome VARCHAR(120)` | `NOT NULL` | `001-01` |
| `status` | `@Enumerated(STRING)` | `status VARCHAR(20)` | `NOT NULL`, `ck_perfil_torra_status` | `001-01`, `001-02` |
| `lotes` | `@OneToMany(mappedBy="perfilTorra")` | não cria coluna neste lado | relação representada pela FK do lote | `002-03` |

### `lote_cafe`

| Atributo Java | Mapeamento JPA | Coluna e tipo | Constraint | ChangeSet |
|---|---|---|---|---|
| `id` | `@Id`, `IDENTITY` | `id BIGINT` | `pk_lote_cafe`, `NOT NULL` | `002-01` |
| `codigoLote` | comprimento 50 | `codigo_lote VARCHAR(50)` | `NOT NULL`, `uk_lote_cafe_codigo_lote` | `002-01`, `002-02` |
| `descricao` | comprimento 150 | `descricao VARCHAR(150)` | `NOT NULL` | `002-01` |
| `pesoDisponivel` | precisão 18, escala 3 | `peso_disponivel NUMERIC(18,3)` | `NOT NULL`, `ck_lote_cafe_peso_disponivel` | `002-01`, `002-04` |
| `precoPorQuilograma` | precisão 18, escala 2 | `preco_por_quilograma NUMERIC(18,2)` | `NOT NULL`, `ck_lote_cafe_preco_por_quilograma` | `002-01`, `002-05` |
| `pesoMinimo` | precisão 18, escala 3 | `peso_minimo NUMERIC(18,3)` | `NOT NULL`, `ck_lote_cafe_peso_minimo` | `003-04` a `003-07` |
| `dataTorra` | coluna obrigatória | `data_torra DATE` | `NOT NULL` | `002-01` |
| `status` | `@Enumerated(STRING)` | `status VARCHAR(20)` | `NOT NULL`, `ck_lote_cafe_status` | `002-01`, `002-06` |
| `perfilTorra` | `@ManyToOne(optional=false)` | `perfil_torra_id BIGINT` | `NOT NULL`, `fk_lote_cafe_perfil_torra` | `002-01`, `002-03` |
| `produtorCafe` | `@ManyToOne` | `produtor_cafe_id BIGINT` | aceita `NULL`, `fk_lote_cafe_produtor_cafe` | `003-08`, `003-09` |

### `produtor_cafe`

| Atributo Java | Mapeamento JPA | Coluna e tipo | Constraint | ChangeSet |
|---|---|---|---|---|
| `id` | `@Id`, `IDENTITY` | `id BIGINT` | `pk_produtor_cafe`, `NOT NULL` | `003-01` |
| `nome` | comprimento 150 | `nome VARCHAR(150)` | `NOT NULL` | `003-01` |
| `cnpj` | comprimento 14 | `cnpj VARCHAR(14)` | `NOT NULL`, `uk_produtor_cafe_cnpj` | `003-01`, `003-02` |
| `status` | `@Enumerated(STRING)` | `status VARCHAR(20)` | `NOT NULL`, `ck_produtor_cafe_status` | `003-01`, `003-03` |

## 7. Justificativa individual das constraints

| Constraint ou regra | Justificativa |
|---|---|
| três PKs (`pk_*`) | dão identidade técnica estável a cada registro e permitem referências pelas FKs |
| todos os `NOT NULL` de identificadores | uma linha persistida precisa de identidade |
| `perfil_torra.nome NOT NULL` | não existe classificação útil sem nome |
| `perfil_torra.status NOT NULL` | todo perfil precisa possuir um estado conhecido |
| `lote_cafe.codigo_lote NOT NULL` | o código é a identidade de negócio do lote |
| `lote_cafe.descricao NOT NULL` | o lote precisa ser compreensível para quem o consulta |
| `peso_disponivel`, `preco_por_quilograma` e `peso_minimo NOT NULL` | cálculo e controle quantitativo não podem depender de valores ausentes |
| `data_torra NOT NULL` | a data é um fato obrigatório do lote |
| `lote_cafe.status NOT NULL` | todo lote precisa estar ativo ou inativo |
| `perfil_torra_id NOT NULL` | cada lote precisa da classificação obrigatória definida no contrato do curso |
| `produtor_cafe.nome NOT NULL` | um produtor cadastrado precisa ser identificável por nome |
| `produtor_cafe.cnpj NOT NULL` | o CNPJ é a chave de negócio escolhida para o produtor |
| `produtor_cafe.status NOT NULL` | todo produtor precisa possuir um estado conhecido |
| `uk_lote_cafe_codigo_lote` | impede que dois lotes representem o mesmo código comercial |
| `uk_produtor_cafe_cnpj` | impede duas linhas para o mesmo produtor identificado pelo CNPJ |
| `fk_lote_cafe_perfil_torra` | impede referência a um perfil inexistente e mantém o relacionamento obrigatório |
| `fk_lote_cafe_produtor_cafe` | quando informado, garante que o produtor realmente exista |
| três checks de status (`ck_*_status`) | limitam o texto aos mesmos valores válidos do enum Java |
| `ck_lote_cafe_peso_disponivel` | impede saldo físico negativo, inclusive em inserções SQL diretas |
| `ck_lote_cafe_preco_por_quilograma` | impede preço negativo, inclusive fora da API |
| `ck_lote_cafe_peso_minimo` | impede limite de reposição negativo |

O nome do perfil é verificado como duplicado pelo serviço com `existsByNomeIgnoreCase`. Essa verificação é uma regra da aplicação nesta versão; diferentemente de código do lote e CNPJ, não existe uma constraint `UNIQUE` para o nome no banco.

## 8. Evolução segura da Aula 06

A migração `003-produtor-cafe-e-peso-minimo.yaml` não edita as migrações antigas. Ela preserva o histórico e evolui o banco em passos:

1. cria `produtor_cafe`, sua unicidade de CNPJ e seu check de status;
2. adiciona `peso_minimo` permitindo `NULL` temporariamente;
3. preenche linhas antigas com zero;
4. somente depois torna `peso_minimo` obrigatório;
5. adiciona o check de valor não negativo;
6. adiciona `produtor_cafe_id` opcional e sua FK.

Adicionar a coluna obrigatória diretamente poderia falhar caso já existissem lotes. Manter o produtor opcional também evita inventar uma origem para registros históricos.

O schema oficial é produzido pelo Liquibase. O Hibernate usa `ddl-auto=validate` nos ambientes reais da aplicação, apenas verificando se classes e banco convergem. A criação automática pelo Hibernate é reservada ao banco descartável do profile `schema-reference`.

### Problemas revisados no rascunho gerado

O resultado automático serve somente como rascunho. Na revisão da evolução foram registrados, entre outros, estes problemas que exigem decisão humana:

1. IDs automáticos e nomes de autor/constraints não seguem necessariamente o padrão legível do curso; a migração final usa IDs `003-01` a `003-09`, autor estável e constraints nomeadas.
2. Uma ferramenta pode tentar criar `peso_minimo` já como `NOT NULL`; em tabela com dados isso falharia. A versão final separa adição, preenchimento e restrição.
3. Checks sem equivalente completo nas anotações, como status permitido e valores não negativos, podem ficar ausentes; eles foram acrescentados manualmente.
4. Uma FK gerada pode usar política de exclusão implícita; a versão revisada declara `RESTRICT` conscientemente.
5. Rascunhos não conhecem a intenção de preservar dados nem oferecem necessariamente rollback e comentários adequados; a migração definitiva registra ambos.

## 9. Contrato HTTP e justificativa dos status

| Status | Uso no projeto | Justificativa |
|---:|---|---|
| `200 OK` | health, consulta por ID e listagem | a requisição foi compreendida e a consulta terminou corretamente |
| `201 Created` | cadastro de perfil, produtor ou lote | um novo recurso foi criado; o cabeçalho `Location` informa seu endereço |
| `400 Bad Request` | campos inválidos ou JSON malformado | o cliente enviou uma representação que não respeita o contrato |
| `404 Not Found` | ID principal ou relacionado inexistente | o recurso solicitado, perfil ou produtor necessário não foi localizado |
| `409 Conflict` | código, CNPJ ou nome duplicado e violações de integridade conhecidas | a representação é compreensível, mas conflita com o estado atual dos dados |

Erros conhecidos não são convertidos em `500`. O `ApiExceptionHandler` produz um `ApiError` padronizado com data/hora, status, tipo, mensagem, caminho e mapa de campos inválidos. Stack traces, SQL e credenciais não são expostos ao cliente.

## 10. Evidências executáveis das regras

- `LoteCafeTest`: criação válida, cálculo, movimentações, saldo insuficiente, código em branco, peso negativo e status.
- `PerfilTorraTest`: associação bidirecional, lote nulo, código repetido, pertencimento a dois perfis e coleção protegida.
- `ProdutorCafeTest`: criação, CNPJ, nome e mudança de status.
- `PersistenciaJpaTest`: releitura das associações, 17 changeSets e violações de código, peso e CNPJ.
- `MigracaoAula06Test`: aplica a estrutura anterior e a migração 003 em schema isolado, comprovando preservação do lote, preenchimento do peso mínimo e produtor opcional.
- `LoteCafeServiceTest`: cadastro transacional, duplicidade, rollback com perfil inexistente e dirty checking.
- `LoteCafeApiTest`: sucessos `200/201` e erros `400/404/409` pela camada HTTP.

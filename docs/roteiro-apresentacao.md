# Roteiro de apresentação

Roteiro sugerido para uma apresentação de aproximadamente **10 minutos**. Ele foi escrito para ser seguido mesmo por quem ainda está começando com Spring Boot.

## Antes da apresentação

Faça esta preparação com antecedência:

1. Abra no VS Code a pasta que contém o `pom.xml`.
2. Inicie o Docker Desktop e confirme que o PostgreSQL está em execução.
3. Confira se o arquivo `.env` local possui a senha correta. Não abra nem compartilhe esse arquivo durante a apresentação.
4. No Windows, a maneira mais simples é dar dois cliques em `INICIAR-SISTEMA.bat`. Ele inicia o banco, executa a aplicação e abre o painel automaticamente.
5. Como alternativa, abra um terminal no VS Code e inicie manualmente a aplicação:

   ```powershell
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
   ```

6. Espere aparecer a mensagem de que o servidor iniciou na porta `8080`.
7. Deixe a janela aberta. Fechá-la ou pressionar `Ctrl+C` encerra o sistema.
8. Abra `http://localhost:8080` e, se o banco estiver vazio, clique em **Carregar exemplos**.
9. Importe no Postman o arquivo [`Torrefacao2026-Aula07.postman_collection.json`](../postman/Torrefacao2026-Aula07.postman_collection.json).
10. Confira na coleção se `baseUrl` é `http://localhost:8080`.
11. Faça uma execução de ensaio usando **Run collection**, uma iteração e a ordem original.

Se a máquina precisar de uma configuração específica de Java, faça-a antes de iniciar o Maven. Na máquina usada durante o desenvolvimento foi necessário informar no PowerShell:

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-23"
```

O projeto compila para Java 21; esse JDK mais novo é usado apenas porque está instalado nessa máquina.

## 1. Abertura — 30 segundos

Fale:

> Meu projeto se chama Torrefação 2026. Ele é uma API backend desenvolvida em Java com Spring Boot para controlar lotes de café. O sistema registra o perfil de torra, o produtor, o peso disponível, o preço por quilograma e as regras de integridade. Eu também criei um painel demonstrativo que consome essa mesma API, e depois mostrarei os contratos técnicos pelo Postman.

Se perguntarem se a página fazia parte da atividade, responda:

> O escopo obrigatório até a Aula 07 é o backend REST. O painel é um recurso adicional para facilitar a apresentação; os formulários não acessam o banco diretamente, eles chamam os mesmos endpoints e controllers da API.

## 2. Tema e entidades — 1 minuto

Abra [`docs/diagrama-entidades.md`](diagrama-entidades.md) no GitHub ou no VS Code e mostre o primeiro diagrama.

Fale:

> A entidade principal é o lote de café. Cada lote pertence obrigatoriamente a um perfil de torra, formando uma relação muitos-para-um. O produtor é opcional porque foi acrescentado na evolução do modelo e lotes antigos poderiam não possuir essa informação. O código do lote e o CNPJ são chaves de negócio únicas.

Aponte rapidamente:

- `PerfilTorra 1:N LoteCafe`;
- `ProdutorCafe 1:N LoteCafe`, com produtor opcional no lado do lote;
- `pesoDisponivel` em quilogramas;
- `precoPorQuilograma` em reais;
- cálculo `peso × preço`;
- status `ATIVO` ou `INATIVO`.

## 3. Painel e verificação de funcionamento — 1 minuto

Abra:

```text
http://localhost:8080
```

Mostre o indicador **API online**, os totais, os formulários e a tabela. Se precisar preparar os dados, clique em **Carregar exemplos**. Explique:

> Esta página é um cliente da API. Ao cadastrar ou carregar exemplos, o JavaScript envia requisições HTTP aos controllers, que passam pelos serviços, repositories e PostgreSQL. Os totais são montados usando os JSONs devolvidos pelo backend.

Em seguida, abra:

Abra no navegador:

```text
http://localhost:8080/api/health
```

Mostre o texto `OK` e fale:

> Esta rota é o health check. A resposta 200 com o corpo OK confirma que o servidor está atendendo requisições. As próximas chamadas também verificarão a integração com o banco.

## 4. Demonstração principal no Postman — 3 minutos

Abra a coleção **Torrefação 2026 - Aula 07** e escolha **Run collection**. Mantenha a ordem original e execute uma iteração.

A primeira requisição gera valores únicos e limpa os IDs da execução anterior. As requisições seguintes capturam os novos IDs automaticamente. Isso permite repetir a apresentação sem editar nome, CNPJ ou código manualmente.

Quando a execução terminar, mostre que os testes ficaram verdes. Depois abra individualmente estas respostas:

1. cadastro do perfil de torra;
2. cadastro do produtor;
3. cadastro do lote relacionado;
4. consulta do lote por ID;
5. listagem dos lotes.

Ao mostrar o cadastro, fale:

> O POST retorna 201 Created porque um recurso novo foi criado. O cabeçalho Location informa a URL desse recurso. A coleção guarda o ID retornado e usa esse valor nos próximos pedidos.

Ao mostrar o lote, aponte estes campos:

- `perfilTorraId` e `perfilTorraNome`;
- `produtorCafeId` e `produtorCafeNome`;
- `valorDisponivel`, calculado pelo domínio;
- `dataTorra`, preenchida pela aplicação;
- `status`, iniciado como `ATIVO`.

Fale:

> O DTO de entrada não permite que o cliente escolha ID, data, status ou valor calculado. Esses dados pertencem ao servidor. O DTO de saída apresenta somente o contrato escolhido para a API, sem expor diretamente a entidade JPA.

## 5. Validações e respostas de erro — 1 minuto

No resultado do Collection Runner, abra os três cenários negativos:

- dados inválidos: `400 Bad Request`;
- ID inexistente: `404 Not Found`;
- código repetido: `409 Conflict`.

Fale:

> Os erros também seguem um contrato. A resposta informa horário, status, tipo, mensagem, caminho e, quando necessário, os campos inválidos. Um erro conhecido do cliente não vira 500 e o sistema não devolve stack trace, SQL ou senha.

Explique os status em uma frase cada:

- `400`: o JSON ou seus campos não respeitam o contrato;
- `404`: o recurso solicitado ou relacionado não existe;
- `409`: os dados são compreensíveis, mas entram em conflito com algo já cadastrado.

## 6. Banco e evolução do modelo — 1 minuto

Abra a pasta `src/main/resources/db/changelog/changes` e mostre os três arquivos em ordem.

Fale:

> O Liquibase é a fonte de verdade do banco. A migração 001 cria os perfis; a 002 cria os lotes e suas regras; e a 003 acrescenta produtor e peso mínimo. Existem 17 changeSets. O Hibernate está em modo validate e apenas verifica se as classes correspondem ao banco.

Abra a migração 003 e explique:

> O peso mínimo foi primeiro adicionado como opcional, depois os registros antigos receberam zero e somente então a coluna virou obrigatória. O produtor permaneceu opcional. Essa sequência preserva os dados que já existiam.

Mencione que:

- código do lote e CNPJ possuem `UNIQUE`;
- pesos e preço possuem `CHECK` contra valores negativos;
- as FKs impedem referências inexistentes;
- o status é limitado a `ATIVO` e `INATIVO`.

## 7. Serviços, transação e testes — 1 minuto

Mostre [`LoteCafeService.java`](../src/main/java/com/curso/torrefacao/application/LoteCafeService.java) e depois a pasta de testes.

Fale:

> Os repositories acessam os dados, os serviços coordenam os casos de uso dentro de transações e as entidades protegem as regras do negócio. Se o perfil informado não existir, o cadastro falha e o lote não é salvo, demonstrando rollback.

Apresente os números:

- 36 testes automatizados no total;
- 16 testes unitários puros de domínio;
- 9 testes MockMvc da API;
- testes reais de persistência e constraints no PostgreSQL;
- teste que confere os 17 changeSets.

Se o ambiente de teste estiver preparado, execute em um segundo terminal:

```powershell
.\mvnw.cmd test
```

Mostre a linha final com 36 testes, zero falhas e zero erros. Caso a execução demore, deixe o resultado preparado antes da apresentação e apenas explique o que ele comprova.

## 8. Encerramento — 30 segundos

Fale:

> Com isso, o projeto demonstra modelagem de domínio, encapsulamento, relacionamento, persistência PostgreSQL, migrações Liquibase, repositories, serviços transacionais, evolução segura do banco, API REST, validação, tratamento de erros, Postman e testes automatizados. O código e toda a documentação estão publicados no meu repositório.

Abra o repositório:

<https://github.com/CauaCHO/torrefacao2026>

## Perguntas prováveis e respostas curtas

### “Por que usar `BigDecimal`?”

Porque peso e dinheiro precisam de precisão decimal; `double` pode produzir erros binários de arredondamento.

### “Por que o valor disponível não está em uma coluna?”

Porque é derivado do peso e do preço. Calculá-lo evita manter um terceiro valor que poderia ficar desatualizado.

### “Por que validar no Java e também no banco?”

O Java fornece uma mensagem rápida e protege os objetos. O banco é a última barreira caso dados sejam gravados por SQL ou por outra aplicação.

### “Qual é a diferença entre ID e código do lote?”

O ID é uma chave técnica gerada pelo banco. O código é a identificação comercial do lote e, por isso, também precisa ser único.

### “Por que o produtor é opcional?”

Ele foi acrescentado depois. Torná-lo obrigatório imediatamente exigiria inventar um produtor para os lotes antigos ou impedir a migração.

### “Por que não usar `ddl-auto=update`?”

Porque alterações automáticas não formam um histórico revisável. O Liquibase registra cada mudança; o Hibernate apenas valida a convergência.

### “O que é rollback?”

É desfazer todas as alterações de uma transação quando alguma etapa falha, evitando que o caso de uso deixe dados pela metade.

### “Qual é a diferença entre Postman e MockMvc?”

O Postman é um cliente externo usado para demonstração manual. MockMvc executa verificações automatizadas e repetíveis dentro da suíte de testes.

## Plano rápido para imprevistos

| Problema | O que conferir |
|---|---|
| Postman mostra “Could not connect” | aplicação ainda não iniciou ou o terminal foi fechado |
| aplicação não conecta ao banco | Docker/PostgreSQL, porta 5432 e senha local do `.env` |
| cadastro retorna `409` | execute primeiro a requisição 00, que gera dados únicos |
| lote retorna `404` ao cadastrar | confirme que os cadastros de perfil e produtor rodaram antes |
| lista retorna `[]` | o banco está vazio; execute a coleção desde a requisição 00 |
| uma rota `/api/...` mostra apenas JSON | comportamento correto; volte para `http://localhost:8080` para ver o painel |

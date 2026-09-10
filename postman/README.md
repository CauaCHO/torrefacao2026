# Coleção Postman — Torrefação 2026

Esta pasta contém a coleção completa de demonstração da API REST desenvolvida na Aula 07.

## Arquivo

- `Torrefacao2026-Aula07.postman_collection.json`

## Como importar

1. Inicie o PostgreSQL e a aplicação Spring Boot.
2. No Postman, clique em **Import**.
3. Selecione `Torrefacao2026-Aula07.postman_collection.json`.
4. Abra a coleção **Torrefação 2026 - Aula 07**.
5. Confirme em **Variables** que `baseUrl` está como `http://localhost:8080`.

## Como executar a demonstração completa

Use **Run collection** e execute uma iteração, mantendo a ordem original das requisições.

A ordem é importante porque a coleção:

1. verifica a saúde da aplicação e gera valores únicos;
2. cadastra um perfil de torra e guarda `perfilTorraId`;
3. cadastra um produtor e guarda `produtorCafeId`;
4. cadastra um lote relacionado e guarda `loteCafeId`;
5. consulta e lista os três recursos;
6. demonstra `400` por validação, `400` por JSON malformado, `404` e `409`.

Os nomes, o CNPJ e o código de lote são gerados novamente no início de cada execução. Isso permite repetir o roteiro sem alterar os dados manualmente.

## O que a coleção comprova

| Cenário | Resultado esperado |
|---|---:|
| Health check | `200 OK` |
| Cadastro dos três recursos | `201 Created` e cabeçalho `Location` |
| Listagem e consulta por ID | `200 OK` |
| Lote relacionado ao perfil e produtor | IDs e nomes dos relacionamentos na resposta |
| Dados de entrada inválidos | `400 Bad Request` com `fields` |
| JSON propositalmente malformado | `400 Bad Request` com a mensagem `JSON ausente ou inválido` |
| ID inexistente | `404 Not Found` |
| Código de lote duplicado | `409 Conflict` |

Cada requisição possui testes pós-resposta. O Collection Runner deve exibir todos os testes em verde quando a API estiver funcionando.

## Segurança

A coleção possui apenas o endereço local da API e variáveis de demonstração. Ela não contém senha do banco, token, cookie de sessão ou URL privada. Não adicione o conteúdo do arquivo `.env` às variáveis do Postman.

## Observação

Ao enviar uma requisição isoladamente, execute primeiro `00 - Health check e preparar execução`. Esse passo preenche os valores únicos e limpa os IDs da execução anterior.

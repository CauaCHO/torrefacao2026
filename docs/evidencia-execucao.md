# Evidência de execução

Registro da validação final realizada em **10 de setembro de 2026** antes da publicação.

## Ambiente validado

- Java utilizado pelo Maven: JDK 23.0.1, compilando com `release 21` definido no projeto.
- Spring Boot: 4.0.7.
- PostgreSQL: 16.15 em contêiner Docker.
- Maven: 3.9.16 pelo Maven Wrapper.
- Profile da aplicação: `dev`.
- Profile da suíte automatizada: `test`.

As senhas foram fornecidas somente como variáveis locais e não fazem parte do repositório.

## Suíte Maven

Comando equivalente executado:

```powershell
.\mvnw.cmd test
```

Resultado observado:

```text
Tests run: 36, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

A suíte inclui testes de domínio, serviços transacionais, API com MockMvc, persistência real no PostgreSQL, constraints e preservação de dados na migração da Aula 06.

## Liquibase

O histórico `databasechangelog` do banco de desenvolvimento foi consultado depois da inicialização.

```text
changeSets registrados: 17
```

Na segunda inicialização o Liquibase informou zero mudanças pendentes e reconheceu os 17 changeSets já executados.

## Aplicação e painel

- Health check: `GET /api/health` respondeu `200 OK` e corpo `OK`.
- Página inicial: carregada com sucesso e identificada pelo Spring como `static/index.html`.
- O painel exibiu a API online e consultou os três recursos.
- O botão de exemplos cadastrou perfis, produtores e três lotes.
- O painel recalculou peso total e valor disponível usando as respostas da API.
- Console do navegador: nenhum erro ou aviso registrado durante o fluxo validado.

## Coleção Postman

A coleção foi executada integralmente com Newman contra a aplicação em funcionamento.

```text
iterations:         1 executada, 0 falhas
requests:          14 executadas, 0 falhas
test-scripts:      14 executados, 0 falhas
assertions:        39 executadas, 0 falhas
```

Foram comprovados os fluxos `200`, `201`, `400` por validação, `400` por JSON malformado, `404` e `409`, incluindo os relacionamentos do lote e o valor calculado.

# Diagrama de entidades

Este documento apresenta o modelo de dados do **Torrefação 2026**. A entidade principal é `LoteCafe`, classificada obrigatoriamente por um `PerfilTorra` e associada, de forma opcional, a um `ProdutorCafe`.

## Visão geral

```mermaid
erDiagram
    PERFIL_TORRA ||--o{ LOTE_CAFE : "classifica"
    PRODUTOR_CAFE o|--o{ LOTE_CAFE : "fornece"

    PERFIL_TORRA {
        bigint id PK
        varchar nome
        varchar status
    }

    PRODUTOR_CAFE {
        bigint id PK
        varchar nome
        varchar cnpj UK
        varchar status
    }

    LOTE_CAFE {
        bigint id PK
        varchar codigo_lote UK
        varchar descricao
        numeric peso_disponivel
        numeric preco_por_quilograma
        numeric peso_minimo
        date data_torra
        varchar status
        bigint perfil_torra_id FK
        bigint produtor_cafe_id FK "opcional"
    }
```

## Leitura das cardinalidades

- Um perfil de torra pode classificar nenhum, um ou vários lotes.
- Cada lote pertence obrigatoriamente a exatamente um perfil de torra.
- Um produtor pode fornecer nenhum, um ou vários lotes.
- Cada lote pode não informar produtor ou pode informar exatamente um produtor.

O relacionamento obrigatório `PerfilTorra 1:N LoteCafe` atende ao contrato temático definido na Aula 02. A associação opcional com `ProdutorCafe` representa a evolução solicitada na Aula 06 sem invalidar lotes que já existiam antes dessa evolução.

## Modelo de domínio

```mermaid
classDiagram
    class Status {
        <<enumeration>>
        ATIVO
        INATIVO
    }

    class PerfilTorra {
        -Long id
        -String nome
        -Status status
        -List~LoteCafe~ lotes
        +adicionarLote(LoteCafe)
        +ativar()
        +inativar()
        +getLotes() List~LoteCafe~
    }

    class ProdutorCafe {
        -Long id
        -String nome
        -String cnpj
        -Status status
        +ativar()
        +inativar()
    }

    class LoteCafe {
        -Long id
        -String codigoLote
        -String descricao
        -BigDecimal pesoDisponivel
        -BigDecimal precoPorQuilograma
        -BigDecimal pesoMinimo
        -LocalDate dataTorra
        -Status status
        -PerfilTorra perfilTorra
        -ProdutorCafe produtorCafe
        +calcularValorDisponivel() BigDecimal
        +adicionarPeso(BigDecimal)
        +retirarPeso(BigDecimal)
        +alterarDescricao(String)
        +alterarPrecoPorQuilograma(BigDecimal)
        +associarProdutor(ProdutorCafe)
        +ativar()
        +inativar()
    }

    PerfilTorra "1" --> "0..*" LoteCafe : classifica
    ProdutorCafe "0..1" <-- "0..*" LoteCafe : origem opcional
    PerfilTorra --> Status
    ProdutorCafe --> Status
    LoteCafe --> Status
```

## Correspondência com o banco

| Classe Java | Tabela PostgreSQL | Identificação de negócio | Papel |
|---|---|---|---|
| `PerfilTorra` | `perfil_torra` | nome verificado pelo serviço sem diferenciar maiúsculas e minúsculas | classificação dos lotes |
| `LoteCafe` | `lote_cafe` | `codigo_lote`, único no banco | entidade principal administrada |
| `ProdutorCafe` | `produtor_cafe` | `cnpj`, único no banco | origem opcional do café |

O valor disponível de um lote não é armazenado: ele é calculado por `pesoDisponivel × precoPorQuilograma`, evitando manter no banco um valor derivado que poderia ficar desatualizado.

# Tema do projeto

## Identificação

- Nome do projeto: torrefacao2026
- Tema: controle de lotes de café de uma torrefação artesanal didática
- Objetivo em uma frase: cadastrar lotes de café e organizá-los por perfil de torra, acompanhando o peso disponível e o preço por quilograma

## Entidade de classificação

- Nome no singular: PerfilTorra
- Nome no plural: PerfisTorra
- Exemplo 1: Torra Clara
- Exemplo 2: Torra Média
- Status: ativo ou inativo

## Entidade principal

- Nome no singular: LoteCafe
- Nome no plural: LotesCafe
- Código único: código do lote
- Descrição: nome comercial e descrição sensorial do café
- Medida quantitativa: peso disponível em quilogramas
- Valor monetário: preço por quilograma
- Valor calculado: peso disponível multiplicado pelo preço por quilograma
- Data relevante: data da torra
- Status: ativo ou inativo

## Relacionamento

- Um perfil de torra pode possuir vários lotes de café.
- Cada lote de café pertence a um perfil de torra.

## Evolução do modelo

- Entidade adicionada: `ProdutorCafe`, identificado por nome e CNPJ.
- Campo adicionado ao lote: peso mínimo para referência de reposição.
- Um produtor pode estar associado a vários lotes.
- A associação do produtor no lote é opcional para preservar registros anteriores.
- A validação do CNPJ verifica a estrutura de 14 dígitos; o cálculo dos dígitos verificadores não faz parte do escopo didático.

## Três exemplos de registros

1. `LCF-2026-001` — Mantiqueira Doce — Torra Média — 18,50 kg — R$ 62,90/kg — torrado em 15/08/2026 — ativo.
2. `LCF-2026-002` — Cerrado Cacau — Torra Escura — 12,00 kg — R$ 58,50/kg — torrado em 21/08/2026 — ativo.
3. `LCF-2026-003` — Caparaó Floral — Torra Clara — 8,75 kg — R$ 71,90/kg — torrado em 28/08/2026 — ativo.

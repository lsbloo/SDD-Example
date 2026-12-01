<!--
Sync Impact Report
Version change: 1.0.0 → 1.1.0 (MINOR: guidance materially expanded)
Modified principles:
  - "I. Clean Code e SOLID" → split into "I. Clean Code" and "II. SOLID"
  - "II. Arquitetura Hexagonal" → "III. Arquitetura Hexagonal" (rules made testable)
  - "III. Limites e Direção das Dependências" → "IV. Camadas e Limites de Pacotes" (expanded)
  - "IV. Código-Fonte em Inglês" → "V. Código-Fonte em Inglês" (expanded)
  - "V. Documentação em Português do Brasil" → "VI. Documentação em Português do Brasil" (expanded)
Added sections: Padrões de Arquitetura e Estrutura de Pacotes (replaces "Arquitetura e Organização")
Removed sections: none ("Idioma e Documentação" content merged into principles V and VI)
Follow-up TODOs: TODO(RATIFICATION_DATE) — confirm the original adoption date.
-->

# Spec-Driven Development Constitution

## Core Principles

### I. Clean Code
Todo código-fonte MUST seguir Clean Code:
- Nomes MUST revelar intenção (`calculateInvoiceTotal`, não `calc`), sem abreviações ambíguas.
- Funções MUST fazer uma única coisa, com poucos parâmetros e um único nível de abstração.
- Código morto, código comentado e duplicação sem justificativa MUST ser removidos.
- Erros MUST ser tratados explicitamente; exceções MUST carregar contexto suficiente.
- Comentários MUST existir apenas quando explicam um porquê não óbvio; o código MUST
  ser autoexplicativo sempre que possível.

### II. SOLID
Todo código-fonte MUST respeitar os princípios SOLID:
- **S** (Responsabilidade Única): cada classe ou módulo MUST ter um único motivo para mudar.
- **O** (Aberto/Fechado): comportamentos variáveis MUST ser estendidos por novas
  implementações, não por alteração de código estável.
- **L** (Substituição de Liskov): implementações MUST honrar o contrato da abstração
  que implementam.
- **I** (Segregação de Interfaces): portas MUST ser pequenas e específicas ao cliente
  que as usa.
- **D** (Inversão de Dependência): módulos de alto nível MUST depender de abstrações
  definidas no núcleo, nunca de implementações concretas de infraestrutura.

### III. Arquitetura Hexagonal
Toda aplicação MUST adotar Arquitetura Hexagonal. O núcleo MUST permanecer independente
de frameworks, bancos de dados, filas, APIs externas e interfaces de usuário.
A comunicação com o mundo externo MUST ocorrer exclusivamente por portas definidas no
núcleo e implementadas ou consumidas por adaptadores. Regras de negócio MUST poder ser
testadas sem qualquer adaptador real.

### IV. Camadas e Limites de Pacotes
A organização de pacotes MUST seguir esta estrutura:
- `application/`: núcleo da aplicação.
  - `domain/`: entidades, objetos de valor e serviços de domínio, sem dependências de
    frameworks ou de infraestrutura.
  - `use_cases/`: casos de uso que orquestram o domínio por meio das portas.
  - `ports/`: contratos de entrada (`inbound`, usados pelo mundo externo para acionar o
    núcleo) e de saída (`outbound`, usados pelo núcleo para acessar o mundo externo).
- `adapters/`: adaptadores de entrada (ex.: HTTP, CLI, mensageria consumidora) e de
  saída (ex.: persistência, clientes de APIs externas), que implementam ou acionam as
  portas do núcleo.
- `config/`: toda configuração da aplicação, incluindo leitura de variáveis de ambiente
  e composição (injeção de dependências) que conecta portas aos adaptadores.

Dependências MUST fluir sempre para dentro: `adapters` → `application`, e `config` → todos
para compor a aplicação. `application` MUST NOT importar de `adapters` ou `config`.

### V. Código-Fonte em Inglês
Todo código-fonte MUST ser escrito em inglês, incluindo identificadores, nomes de
arquivos, nomes de pacotes, mensagens de log técnicas, nomes de testes e comentários
mantidos no código. Textos voltados ao usuário final MAY ser localizados, mas os
identificadores MUST permanecer em inglês.

### VI. Documentação em Português do Brasil
Toda documentação do projeto MUST ser escrita em Português do Brasil, incluindo
especificações, planos, tarefas, guias, READMEs e ADRs. Termos técnicos consagrados
em inglês (ex.: "adapter", "use case", "port") MAY ser mantidos quando tornarem o texto
mais preciso, e MUST ser explicados na primeira ocorrência quando não forem óbvios.
Blocos de código de exemplo MUST seguir o Princípio V.

## Governance

Esta constituição MUST orientar a criação, revisão e alteração de especificações,
planos, tarefas, código-fonte e documentação do projeto.

Alterações nesta constituição MUST ser registradas por meio de uma proposta
documentada, revisada e aprovada pelos responsáveis pelo projeto. A proposta MUST
explicar o motivo da mudança e avaliar seu impacto sobre os artefatos e práticas
existentes.

A versão MUST seguir SemVer: MAJOR para remoção ou redefinição incompatível de
princípios; MINOR para inclusão de princípio ou expansão material das regras;
PATCH para esclarecimentos e ajustes sem mudança semântica. Toda alteração aprovada
MUST atualizar a versão e a data de última emenda.

Revisões de especificações, planos, tarefas e código MUST verificar conformidade com
esta constituição. Desvios MUST ser corrigidos antes da aprovação ou acompanhados de
uma emenda aprovada que atualize as regras aplicáveis.

**Version**: 1.1.0 | **Ratified**: TODO(RATIFICATION_DATE): confirmar a data original de adoção | **Last Amended**: 2026-11-30

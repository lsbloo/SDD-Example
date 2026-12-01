# Plano de implementação: Cadastro de cliente com endereço por CEP

**Branch**: `001-customer-registration` | **Data**: 2026-12-01 | **Especificação**: [spec.md](./spec.md)

## Resumo

Criar serviço HTTP de cadastro que valide nome, CPF e CEP, consulte o endereço
e persista um cliente por CPF. A aplicação usará Java 21, Spring Boot e MongoDB,
com núcleo independente dos frameworks, adaptadores HTTP, OpenFeign e MongoDB,
e testes unitários e de integração com cobertura mínima verificada no build.
O contrato externo fornece logradouro, cidade e nome completo do estado; não
fornece bairro. O serviço externo responde 404 para CEP inexistente.

## Contexto técnico

- **Linguagem**: Java 21; Maven 3.6.3 ou superior.
- **Dependências**: Spring Boot 4.2.0, Spring Cloud 2026.0.0 com OpenFeign 5.1.0,
  Spring Web MVC, Spring Validation, Spring Data MongoDB e springdoc 3.2.1.
  Versões e ressalvas estão em [research.md](./research.md).
- **Dados**: MongoDB `mongodb://localhost:27017/hexagonal` por padrão; URI e
  endereço do serviço externo configuráveis. Índice único obrigatório em CPF.
- **Testes**: JUnit, Mockito, WireMock 3.13.2 standalone e MongoDB isolado por
  Testcontainers; Surefire e Failsafe no `mvn verify`. JaCoCo 0.8.16 deve
  contabilizar testes de ambas as fases e exigir 90% de linhas no projeto.
- **Plataforma e tipo**: serviço HTTP para JVM em servidor; sem interface gráfica.
- **Desempenho**: ao menos 95% das respostas em até 5 segundos; limite total de
  2 segundos por consulta ao endereço, inclusive conexão e leitura do corpo.
- **Carga de validação**: 1.000 requisições medidas, com até 10 simultâneas:
  800 cadastros válidos e 200 erros, divididos igualmente entre CPF inválido,
  CEP inexistente, CPF duplicado e indisponibilidade externa. Cada resposta deve
  ter o resultado esperado; o percentual de até 5 segundos inclui todas elas.
- **Escopo e escala**: uma operação de cadastro; volume e taxa não informados,
  sem meta de escalabilidade além da carga de validação acima. A consulta
  posterior para aceite é feita diretamente no banco, sem novo endpoint.
- **Segurança**: seguir controles existentes, sem criar autenticação específica;
  não registrar CPF ou corpos com dados pessoais em logs técnicos.

## Verificação da constituição

| Princípio | Pré-design | Pós-design |
|---|---|---|
| Clean Code e erros explícitos | Conforme: validações e falhas distintas. | Conforme: nenhum fallback de sucesso ou dado inventado. |
| SOLID | Conforme: portas específicas. | Conforme: persistência e consulta de endereço isoladas. |
| Arquitetura hexagonal | Conforme: domínio sem frameworks. | Conforme: testes do núcleo sem adaptadores reais. |
| Camadas e dependências | Conforme: divisão planejada. | Conforme: `adapters` dependem de `application`; `config` compõe. |
| Código em inglês | Conforme: identificadores e logs técnicos em inglês. | Conforme: nomes no contrato e na estrutura em inglês. |
| Documentação em português | Conforme. | Conforme: plano e artefatos em português brasileiro. |

Nenhuma violação constitucional requer exceção.

## Projeto

### Artefatos de planejamento

```text
specs/001-customer-registration/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    ├── openapi.yaml
    └── address-service.md
```

### Estrutura de código proposta

```text
pom.xml
src/
├── main/
│   ├── java/<base-package>/
│   │   ├── application/
│   │   │   ├── domain/
│   │   │   ├── use_cases/
│   │   │   └── ports/{inbound,outbound}/
│   │   ├── adapters/
│   │   │   ├── inbound/http/
│   │   │   └── outbound/{address,mongodb}/
│   │   └── config/
│   └── resources/
└── test/
    └── java/<base-package>/
        ├── unit/
        └── integration/
```

O pacote Java escolhido é `com.example.hexagonal`; a estrutura preserva os
limites exigidos pela constituição.

## Desenho e validação

1. O adaptador HTTP recebe `POST /customers`, usa Spring Validation para validar
   o corpo e traduz erros de domínio para o [contrato OpenAPI](./contracts/openapi.yaml).
   As regras de CPF e CEP também pertencem ao núcleo, sem dependência do framework.
2. O caso de uso normaliza CPF e CEP, valida dígitos verificadores, consulta a
   porta de persistência e a porta de endereços e grava apenas dados completos.
   O índice único do MongoDB é a autoridade final em concorrência; mapear
   violações desse índice para conflito de CPF.
3. O adaptador OpenFeign usa o [contrato do serviço](./contracts/address-service.md),
   não tenta novamente e aplica prazo global de 2 segundos. Limites separados de
   conexão e leitura, por si sós, não garantem esse prazo: implementar também
   limite global verificável, com cancelamento/liberação de recursos e execução
   limitada; uma resposta tardia jamais pode causar gravação.
4. Erros de validação, CEP inexistente, conflito, resposta incompleta,
   indisponibilidade, prazo excedido e erros de protocolo permanecem distintos.
   Não registrar nem retornar detalhes internos sensíveis.
5. Testar o núcleo com Mockito; testar HTTP, Feign e persistência juntos com
   WireMock e MongoDB real isolado. Verificar concorrência, timeout global
   incluindo resposta lenta e contrato Swagger. `mvn verify` reúne cobertura
   unitária e de integração e falha abaixo de 90% de linhas.
6. Validar o cenário de 95% em até 5 segundos por teste de desempenho que
   use a carga definida no contexto técnico e informe ambiente, volume,
   distribuição e amostra; o resultado comprova a meta apenas nas condições
   registradas. Não confundir cobertura com desempenho.

## Gestão de complexidade

Nenhuma exceção. O limite global e o índice único são necessários para os
requisitos explícitos de prazo e concorrência, respectivamente.

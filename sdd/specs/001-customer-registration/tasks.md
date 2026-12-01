---
description: "Tarefas para cadastro de cliente com endereço por CEP"
---

# Tarefas: Cadastro de cliente com endereço por CEP

**Entrada**: [spec.md](./spec.md), [plan.md](./plan.md),
[research.md](./research.md), [data-model.md](./data-model.md) e
[contratos](./contracts/).

**Convenção de caminhos**: o pacote base escolhido para o projeto é
`com.example.hexagonal`. `[P]` indica tarefas sem dependência entre si que
editam arquivos distintos, após seus pré-requisitos comuns.

## Fase 1: Preparação

- [X] T001 Criar `pom.xml` com Java 21, Spring Boot 4.2.0, BOM Spring Cloud 2026.0.0, Web MVC, Validation, Data MongoDB, OpenFeign e springdoc 3.2.1, conforme [research.md](./research.md).
- [X] T002 Configurar em `pom.xml` JUnit, Mockito, WireMock standalone 3.13.2, Testcontainers MongoDB, Surefire e Failsafe, além de JaCoCo 0.8.16 combinando as duas fases e exigindo pelo menos 90% de linhas no `verify`.
- [X] T003 Criar `src/main/java/com/example/hexagonal/config/Application.java` com varredura explícita de componentes em `com.example.hexagonal` e de clientes Feign no pacote dos adaptadores; verificar inicialização sem desabilitar o verificador de compatibilidade Spring Cloud.
- [X] T004 [P] Criar `src/main/resources/application.yml` com MongoDB `mongodb://localhost:27017/hexagonal`, URL padrão `http://localhost:8082` configurável e parâmetros externos de execução.

## Fase 2: Fundação compartilhada

**Objetivo**: estabelecer o domínio e as portas necessárias às histórias, sem
dependências de frameworks no núcleo.

- [X] T005 [P] Criar testes de unidade em `src/test/java/com/example/hexagonal/unit/CustomerValuesTest.java` para nome, CPF e CEP válidos, inválidos e normalizados segundo [data-model.md](./data-model.md).
- [X] T006 [P] Criar testes de unidade em `src/test/java/com/example/hexagonal/unit/AddressTest.java` para campos ausentes, vazios e válidos do endereço segundo [data-model.md](./data-model.md).
- [X] T007 Implementar `src/main/java/com/example/hexagonal/application/domain/Customer.java` e valores de domínio associados conforme [data-model.md](./data-model.md), campos `Cliente.id`, `Cliente.name`, `Cliente.cpf`, `Cliente.zipCode` e `Cliente.address`, incluindo normalização e regras independentes de Spring.
- [X] T008 Implementar `src/main/java/com/example/hexagonal/application/domain/Address.java` conforme [data-model.md](./data-model.md), campos `Endereço.street`, `Endereço.city` e `Endereço.state`, sem inventar campos ausentes.
- [X] T009 Criar `src/main/java/com/example/hexagonal/application/ports/inbound/RegisterCustomer.java` e `src/main/java/com/example/hexagonal/application/ports/outbound/CustomerRepository.java` e `AddressLookup.java` com contratos independentes de infraestrutura.
- [X] T010 Criar erros de domínio explícitos em `src/main/java/com/example/hexagonal/application/domain/CustomerRegistrationException.java` para entradas inválidas, conflito, CEP inexistente, endereço incompleto, indisponibilidade, prazo excedido e resposta externa inválida.

**Marco**: domínio e portas prontos; os testes de fundação devem passar antes
da integração das histórias.

## Fase 3: História 1 — Cadastrar cliente com endereço por CEP (P1, MVP)

**Objetivo**: consultar o endereço, salvar cliente completo e retornar o cadastro.

**Teste independente**: enviar nome, CPF e CEP válidos com serviço externo e
MongoDB disponíveis; confirmar HTTP 201 e documento persistido com o endereço
e identificadores normalizados, inclusive ao consultar diretamente o banco.

### Testes

- [X] T011 [P] [US1] Criar `src/test/java/com/example/hexagonal/unit/RegisterCustomerUseCaseTest.java` para sucesso, nome inválido, ordem de validação, falhas de persistência e ausência de gravação em falhas externas.
- [X] T012 [P] [US1] Criar `src/test/java/com/example/hexagonal/integration/CustomerRegistrationSuccessIT.java` com WireMock e MongoDB isolado para HTTP 201, corpo completo, CEP normalizado no Feign e dados persistidos.
- [X] T013 [P] [US1] Criar `src/test/java/com/example/hexagonal/integration/AddressServiceFailureIT.java` para campo externo ausente/nulo/em branco, JSON inválido, HTTP 5xx, conexão indisponível e erro inesperado, verificando a resposta e ausência de gravação.
- [X] T014 [P] [US1] Criar `src/test/java/com/example/hexagonal/integration/AddressTimeoutIT.java` para atraso global superior a 2 segundos, inclusive leitura lenta do corpo, sem repetição nem gravação tardia.
- [X] T015 [P] [US1] Criar `src/test/java/com/example/hexagonal/integration/OpenApiContractIT.java` para comparar operação, schemas e respostas gerados com `specs/001-customer-registration/contracts/openapi.yaml` e verificar Swagger UI.

### Implementação

- [X] T016 [US1] Implementar `src/main/java/com/example/hexagonal/application/use_cases/RegisterCustomerUseCase.java` com validação antes de acesso externo, verificação de CPF existente, consulta ao endereço e gravação somente após sucesso completo.
- [X] T017 [US1] Implementar `src/main/java/com/example/hexagonal/adapters/outbound/address/AddressFeignClient.java` e `src/main/java/com/example/hexagonal/adapters/outbound/address/FeignAddressAdapter.java` conforme `specs/001-customer-registration/contracts/address-service.md`, sem tentativas automáticas e com tradução explícita de respostas e falhas.
- [X] T018 [US1] Implementar em `src/main/java/com/example/hexagonal/adapters/outbound/address/AddressDeadline.java` e `src/main/java/com/example/hexagonal/config/AddressClientConfig.java` prazo global de 2 segundos para conexão e leitura completa, cancelamento e liberação de recursos, execução limitada e bloqueio de gravação após resposta tardia.
- [X] T019 [US1] Implementar `src/main/java/com/example/hexagonal/adapters/outbound/mongodb/CustomerDocument.java` e `src/main/java/com/example/hexagonal/adapters/outbound/mongodb/MongoCustomerAdapter.java` com endereço incorporado, geração de ID, tradução da violação do índice único para conflito de CPF e mapeamentos conforme [data-model.md](./data-model.md), incluindo `Cliente.id`, `Cliente.name`, `Cliente.cpf`, `Cliente.zipCode`, `Cliente.address`, `Endereço.street`, `Endereço.city` e `Endereço.state`.
- [X] T020 [US1] Configurar em `src/main/java/com/example/hexagonal/config/MongoIndexConfig.java` índice único para `Cliente.cpf` conforme [data-model.md](./data-model.md), verificando-o antes de aceitar requisições e falhando explicitamente se houver duplicatas ou erro.
- [X] T021 [US1] Implementar `src/main/java/com/example/hexagonal/adapters/inbound/http/CustomerController.java`, DTOs e Spring Validation para `POST /customers`, com 201 e corpo conforme `specs/001-customer-registration/contracts/openapi.yaml`.
- [X] T022 [US1] Implementar `src/main/java/com/example/hexagonal/adapters/inbound/http/ApiExceptionHandler.java` com respostas explícitas do contrato público, incluindo conflito de CPF e falhas de integração e persistência, sem expor dados sensíveis.
- [X] T023 [US1] Compor portas e adaptadores em `src/main/java/com/example/hexagonal/config/CustomerConfig.java` e configurar a documentação em `src/main/java/com/example/hexagonal/config/OpenApiConfig.java`, mantendo o núcleo independente de Spring.
- [X] T024 [US1] Executar os testes de sucesso, integração externa, prazo e contrato de `src/test/java/com/example/hexagonal/`, verificando descoberta do controlador e do cliente Feign no contexto, e corrigir a implementação até atender ao marco da história.

## Fase 4: História 2 — Rejeitar CEP inexistente ou inválido (P2)

**Objetivo**: rejeitar CEP malformado antes da consulta e traduzir o 404 externo.

**Teste independente**: enviar CEP malformado e CEP com 404 externo; confirmar
mensagem de endereço não encontrado e ausência de gravação nos dois casos.

- [X] T025 [P] [US2] Criar `src/test/java/com/example/hexagonal/unit/ZipCodeValidationTest.java` com CEPs válidos, mascarados e malformados, verificando ausência de consulta externa para inválidos.
- [X] T026 [P] [US2] Criar `src/test/java/com/example/hexagonal/integration/ZipCodeRejectionIT.java` para HTTP 400 em CEP malformado e 404 externo traduzido em HTTP 404, com mensagem de endereço não encontrado e nenhum documento.
- [X] T027 [US2] Executar T025 e T026 e corrigir eventuais lacunas na validação e normalização de `Cliente.zipCode` em `src/main/java/com/example/hexagonal/application/domain/Customer.java` conforme [data-model.md](./data-model.md), preservando a rejeição antes da consulta.
- [X] T028 [US2] Verificar com T026 o tratamento do 404 externo em `src/main/java/com/example/hexagonal/adapters/outbound/address/FeignAddressAdapter.java` e seu mapeamento em `src/main/java/com/example/hexagonal/adapters/inbound/http/ApiExceptionHandler.java`, corrigindo eventuais divergências dos contratos.

## Fase 5: História 3 — Impedir CPF já cadastrado (P2)

**Objetivo**: preservar unicidade mesmo com máscaras diferentes ou concorrência.

**Teste independente**: registrar um cliente e repetir o CPF em formato
alternativo, depois enviar duas requisições simultâneas para outro CPF;
verificar conflito, preservação do registro e exatamente um documento por CPF.

- [X] T029 [P] [US3] Criar `src/test/java/com/example/hexagonal/unit/DuplicateCustomerTest.java` para rejeição de CPF existente sem modificar o registro.
- [X] T030 [P] [US3] Criar `src/test/java/com/example/hexagonal/integration/DuplicateCustomerIT.java` com MongoDB real isolado para duplicação sequencial, máscaras equivalentes e corrida concorrente; verificar a falha explícita ao criar índice com dados duplicados em `src/test/java/com/example/hexagonal/config/MongoIndexIT.java`.
- [X] T031 [US3] Executar T029 e T030 e corrigir eventuais lacunas na tradução de violação do índice único em `src/main/java/com/example/hexagonal/adapters/outbound/mongodb/MongoCustomerAdapter.java` e `src/main/java/com/example/hexagonal/application/use_cases/RegisterCustomerUseCase.java`, sem alteração do cliente existente.
- [X] T032 [US3] Verificar em `src/main/java/com/example/hexagonal/adapters/inbound/http/ApiExceptionHandler.java` que ambas as rotas de duplicação retornam HTTP 409 e mensagem específica.

## Fase 6: História 4 — Validar CPF (P2)

**Objetivo**: rejeitar CPF inválido antes de consultar endereço ou gravar.

**Teste independente**: enviar CPF malformado, de dígitos verificadores
incorretos e com sequência repetida; conferir erro de validação, nenhuma
chamada ao serviço externo e nenhum documento criado.

- [X] T033 [P] [US4] Criar `src/test/java/com/example/hexagonal/unit/CpfValidationTest.java` para máscaras, dígitos verificadores, sequências repetidas e normalização.
- [X] T034 [P] [US4] Criar `src/test/java/com/example/hexagonal/integration/InvalidCpfIT.java` para HTTP 400, mensagem de CPF inválido, zero chamadas WireMock e zero gravações MongoDB.
- [X] T035 [US4] Executar T033 e T034 e corrigir eventuais lacunas na validação de `Cliente.cpf` em `src/main/java/com/example/hexagonal/application/domain/Customer.java` conforme [data-model.md](./data-model.md), inclusive execução anterior a consulta externa e gravação.
- [X] T036 [US4] Verificar com T034 em `src/main/java/com/example/hexagonal/adapters/inbound/http/ApiExceptionHandler.java` o mapeamento de CPF inválido para o erro específico do contrato público e corrigir eventuais divergências.

## Fase 7: Finalização e validação transversal

- [X] T037 Implementar e executar `src/test/java/com/example/hexagonal/integration/RegistrationPerformanceIT.java` com a carga do plano: 800 cadastros válidos com CPFs distintos e 50 casos de cada erro (CPF inválido, CEP inexistente, CPF duplicado e indisponibilidade externa), totalizando 1.000 requisições com até 10 simultâneas; verificar o resultado esperado de cada caso e ao menos 95% de todas as respostas em até 5 segundos, registrando ambiente, distribuição e resultados.
- [ ] T038 Executar os cenários aplicáveis de `specs/001-customer-registration/quickstart.md`, com dependências disponíveis, e corrigir eventuais divergências entre implementação, Swagger e contratos.
- [ ] T039 Executar `mvn verify` usando `pom.xml` após T037 e T038, confirmar execução dos testes unitários e de integração, incluindo o teste de desempenho, e validar relatório combinado JaCoCo com pelo menos 90% de linhas, sem exclusões arbitrárias.
- [X] T040 Revisar limites de pacotes em `src/main/java/com/example/hexagonal/` e confirmar que logs técnicos não contenham CPF nem corpos com dados pessoais.

## Dependências e ordem

```text
Preparação T001–T004
        ↓
Fundação T005–T010
        ↓
US1 T011–T024 (MVP com invariantes essenciais de CPF e unicidade)
        ↓
US2 T025–T028 → validação final
US3 T029–T032 → validação final
US4 T033–T036 → validação final
        ↓
Finalização T037–T040
```

US2, US3 e US4 dependem do fluxo e dos adaptadores da US1. Seus testes podem
ser preparados em paralelo após US1, mas as correções compartilham arquivos e
devem ser integradas sequencialmente. A fundação e a US1 já implementam as
regras essenciais; os testes posteriores são de regressão e podem passar de
imediato. Se falharem, corrigir as lacunas antes de concluir a história.

## Exemplos de paralelismo

- **US1**: T011–T015 usam arquivos de teste distintos e podem ser escritos
  simultaneamente após a fundação; T016–T024 seguem suas dependências.
- **US2**: T025 e T026 podem ser escritos em paralelo; T027 precede a validação
  integrada da história e T028 integra o adaptador e o tratamento HTTP.
- **US3**: T029 e T030 podem ser escritos em paralelo; T031 e T032 integram
  mudanças no caso de uso, no banco e no tratamento HTTP.
- **US4**: T033 e T034 podem ser escritos em paralelo; T035 e T036 integram
  mudanças na validação e no tratamento HTTP.

## Estratégia de entrega

Concluir preparação e fundação; entregar e validar US1 como MVP, preservando
desde o início as regras essenciais de entrada e unicidade. Em seguida,
concluir US2, US3 e US4 como incrementos de comportamento e de testes, sem
editar os mesmos arquivos simultaneamente. Finalizar com cobertura, contrato,
desempenho e verificação do guia.

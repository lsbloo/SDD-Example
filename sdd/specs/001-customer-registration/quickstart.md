# Guia de validação: Cadastro de cliente

Este guia será executável após a implementação. Requisitos: JDK 21, Maven,
Docker em execução para os testes de integração com MongoDB isolado e um MongoDB
local na porta padrão 27017 para execução manual. O serviço de endereços deve
estar disponível em `localhost:8082` e obedecer ao
[contrato externo](./contracts/address-service.md).

## Verificação automatizada

Na raiz do projeto:

```bash
mvn verify
```

O comando deve executar testes unitários e de integração com JUnit, Mockito,
WireMock e MongoDB isolado via Testcontainers. Deve falhar se a cobertura de
linhas JaCoCo do código de produção for inferior a 90%. Consultar
`target/site/jacoco/index.html` após a execução.

Os testes devem cobrir sucesso; CPF inválido sem consulta externa; formatos
com e sem máscara; CPF duplicado sequencial e concorrente; CEP inválido ou
inexistente; endereço incompleto; falha externa; e prazo total de 2 segundos.
O teste de concorrência usa o índice único real, não um repositório simulado.
O teste de desempenho mede 1.000 respostas, com até 10 requisições simultâneas:
800 cadastros válidos e 50 casos de cada erro (CPF inválido, CEP inexistente,
CPF duplicado e indisponibilidade externa). Ele verifica o resultado esperado
de cada requisição e exige pelo menos 95% das respostas em até 5 segundos,
registrando ambiente, distribuição e resultados.
O resultado demonstra a meta nas condições registradas, não em toda carga de
produção.

## Verificação manual

Com MongoDB disponível em `mongodb://localhost:27017/hexagonal` e o serviço
externo iniciado, executar na raiz:

```bash
mvn spring-boot:run
```

Em outro terminal:

```bash
curl -i -X POST http://localhost:8080/customers \
  -H 'Content-Type: application/json' \
  -d '{"name":"Maria Silva","cpf":"123.456.789-09","zipCode":"01310-100"}'
```

Para CEP encontrado e CPF ainda não cadastrado, esperar HTTP 201 com CPF e CEP
normalizados e endereço completo. Repetir a requisição deve retornar HTTP 409
sem criar outro cliente. Para CEP inexistente, o serviço externo deve retornar
404 e o cadastro deve responder 404 sem gravação. Um serviço externo com atraso
superior a 2 segundos deve resultar em 504 sem gravação.

A documentação interativa planejada estará em
`http://localhost:8080/swagger-ui/index.html`; consultar o
[contrato público](./contracts/openapi.yaml) para formas e erros completos.
Usar uma base de testes dedicada, sem apagar dados preexistentes.

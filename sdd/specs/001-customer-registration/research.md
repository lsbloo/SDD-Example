# Pesquisa técnica: Cadastro de cliente

## Versões e integração Spring

**Decisão:** Java 21, Maven, Spring Boot 4.2.0 e BOM Spring Cloud 2026.0.0,
que gerencia OpenFeign 5.1.0; adicionar `springdoc-openapi-starter-webmvc-ui`
3.2.1 e os módulos Spring Web MVC, Validation e Data MongoDB.

**Justificativa:** a documentação do [Spring Boot](https://docs.spring.io/spring-boot/system-requirements.html)
declara compatibilidade da versão 4.2.0 com Java 21. O
[BOM Spring Cloud 2026.0.0](https://repo.maven.apache.org/maven2/org/springframework/cloud/spring-cloud-dependencies/2026.0.0/spring-cloud-dependencies-2026.0.0.pom)
declara Boot 4.2.0 e OpenFeign 5.1.0; o [springdoc](https://springdoc.org/)
documenta a linha 3.2.1 para Boot 4. A
[tabela pública do Spring Cloud](https://spring.io/projects/spring-cloud) ainda
não lista o trem 2026.0: confirmar compatibilidade e inicialização reais no
primeiro build, sem desabilitar o verificador de compatibilidade.

**Alternativas:** Spring Boot 3.5 e Spring Cloud 2025.0, ou cliente HTTP manual;
a primeira usa linha mais antiga e o segundo não atende à escolha de Feign.

## Persistência e consistência

**Decisão:** MongoDB local `hexagonal`, documento de cliente com endereço
incorporado e índice único para CPF normalizado. Criar ou verificar o índice
antes de aceitar requisições e falhar explicitamente se isso for impossível.

**Justificativa:** a checagem de existência isolada não evita gravações
simultâneas; a restrição do banco é atômica. As regras e campos estão no
[modelo de dados](./data-model.md).

**Alternativas:** verificar apenas antes do salvamento, ou manter um endereço
separado; a primeira é vulnerável a corrida e a segunda é desnecessária para
o único endereço obtido no cadastro.

## Integração e prazo

**Decisão:** OpenFeign no adaptador de saída, URL configurável com padrão
`http://localhost:8082`, CEP sem máscara, HTTP 404 para CEP inexistente,
sem tentativas automáticas e com prazo global máximo de 2 segundos para conexão
e leitura completa. Tratar os demais resultados conforme o
[contrato externo](./contracts/address-service.md).

**Justificativa:** os limites de conexão e leitura do
[OpenFeign](https://docs.spring.io/spring-cloud-openfeign/reference/spring-cloud-openfeign.html)
são separados e não asseguram, sozinhos, o limite total exigido; além deles é
necessário um prazo global com liberação de recursos. Respostas tardias não
podem continuar o fluxo até a gravação.

**Alternativas:** confiar apenas em `readTimeout`, repetir requisições ou
salvar endereço parcial; nenhuma assegura simultaneamente prazo e integridade.

## Contrato de entrada e documentação

**Decisão:** API HTTP JSON `POST /customers`, Spring Validation no adaptador
e documentação OpenAPI/Swagger, conforme [contrato](./contracts/openapi.yaml).
Usar 201 para sucesso, erros diferenciados para CPF, CEP, endereço incompleto
e indisponibilidade. Sem controle de acesso adicional específico da
funcionalidade; evitar CPF e corpos de requisição em logs.

**Justificativa:** permite validar a integração e preserva as regras de domínio
no núcleo independente do Spring.

**Alternativas:** validar somente em anotações ou permitir um único erro
genérico; prejudicam respectivamente a independência do núcleo e o diagnóstico.

## Testes e cobertura

**Decisão:** JUnit e Mockito para unidade; WireMock standalone 3.13.2 e
Testcontainers para MongoDB real isolado nos testes de integração; Maven
Surefire e Failsafe; JaCoCo 0.8.16 com relatório combinado e verificação de
`LINE/COVEREDRATIO >= 0.90` no conjunto do código de produção em `verify`.

**Justificativa:** testar o índice real é necessário para concorrência.
[Testcontainers para MongoDB](https://java.testcontainers.org/modules/databases/mongodb/)
oferece uma instância isolada. A variante standalone de WireMock reduz conflitos
de dependências Jetty descritos pela
[documentação WireMock](https://wiremock.org/docs/solutions/spring-boot-integration/);
3.13.2 é uma versão estável publicada, evitando o 4.0 beta. O
[JaCoCo check](https://www.jacoco.org/jacoco/trunk/doc/check-mojo.html)
permite fixar o contador e faz o build falhar quando a meta não é atingida.

**Alternativas:** simular o repositório em todos os testes, usar MongoDB
compartilhado ou contar apenas testes unitários; não demonstram respectivamente
a unicidade real, o isolamento ou a cobertura total exigida.

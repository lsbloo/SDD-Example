# Feature Specification: Cadastro de Cliente com Endereço por CEP

**Feature Branch**: `001-customer-registration`

**Created**: 2026-11-30

**Status**: Draft

**Input**: User description: "Deve ser criado um endpoint de cadastro de cliente que receba nome, CPF e CEP na requisição; a partir do CEP informado, o sistema deve consultar uma API externa para obter os dados do endereço e, em seguida, salvar o cliente com as informações retornadas."

## Clarifications

### Session 2026-12-01

- Q: Após um cadastro bem-sucedido, quais dados a resposta do endpoint deve incluir? → A: Retornar o cadastro completo, incluindo CPF e endereço.
- Q: Se o serviço de CEP encontrar o CEP, mas não retornar um ou mais campos de endereço, o cadastro deve ser aceito? → A: Rejeitar o cadastro se qualquer campo de endereço estiver ausente.
- Q: Por quanto tempo o endpoint deve aguardar a consulta ao serviço de CEP antes de retornar erro de indisponibilidade? → A: Aguardar no máximo 2 segundos.
- Q: Como conciliar os campos do endereço com os dados fornecidos pelo serviço? → A: Não incluir bairro e armazenar o nome completo do estado.
- Q: Como o serviço de endereços informa que o CEP não foi encontrado? → A: Retorna HTTP 404.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Cadastrar cliente com endereço obtido pelo CEP (Priority: P1)

Como operador do sistema, quero cadastrar um cliente informando nome, CPF e CEP, para que o endereço seja preenchido automaticamente a partir do CEP sem digitação manual.

**Why this priority**: É o fluxo principal da funcionalidade. Sem ele, o cadastro de clientes com endereço não existe.

**Independent Test**: Pode ser testado enviando nome, CPF válido e CEP válido e verificando se o cliente foi salvo com o endereço retornado pela consulta de CEP.

**Acceptance Scenarios**:

1. **Given** que o usuário envia nome, CPF e CEP válidos, **When** a requisição de cadastro é processada, **Then** o sistema consulta o serviço externo de endereços com o CEP informado e salva o cliente com os dados de endereço retornados.
2. **Given** que o cadastro foi concluído com sucesso, **When** o registro persistido é consultado diretamente no banco de dados, **Then** os dados de endereço salvos correspondem aos retornados pelo serviço externo para aquele CEP.
3. **Given** que o cadastro foi concluído com sucesso, **When** a resposta da requisição é retornada, **Then** ela contém os dados completos do cliente cadastrado, incluindo CPF e endereço.

---

### User Story 2 - Rejeitar CEP inexistente ou inválido (Priority: P2)

Como operador do sistema, quero ser informado quando o CEP não corresponder a um endereço, para que eu corrija o dado antes de tentar novamente.

**Why this priority**: Impede a criação de clientes com endereço inexistente ou incorreto, protegendo a qualidade dos dados.

**Independent Test**: Pode ser testado enviando um CEP inexistente ou com formato inválido e verificando que o erro é retornado e nenhum cliente é criado.

**Acceptance Scenarios**:

1. **Given** que o usuário envia um CEP inexistente ou inválido, **When** a requisição de cadastro é processada, **Then** o sistema retorna um erro informando que o endereço não foi encontrado.
2. **Given** que o CEP não foi encontrado, **When** o erro é retornado, **Then** nenhum cliente é salvo.

---

### User Story 3 - Impedir cadastro com CPF já existente (Priority: P2)

Como operador do sistema, quero ser impedido de cadastrar um CPF que já pertence a outro cliente, para que cada CPF identifique um único cliente.

**Why this priority**: Garante a unicidade do cliente e evita duplicidade cadastral.

**Independent Test**: Pode ser testado cadastrando um cliente e tentando cadastrar novamente com o mesmo CPF, verificando o erro e que não há um segundo registro.

**Acceptance Scenarios**:

1. **Given** que o usuário envia um CPF já cadastrado no sistema, **When** a requisição de cadastro é processada, **Then** o sistema retorna um erro informando que o CPF já está em uso.
2. **Given** que o erro de CPF duplicado é retornado, **When** a operação termina, **Then** nenhum novo cliente é salvo e o cadastro existente permanece inalterado.

---

### User Story 4 - Validar formato do CPF (Priority: P2)

Como operador do sistema, quero receber um erro de validação quando o CPF informado for inválido, para que dados malformados não sejam armazenados.

**Why this priority**: Valida a entrada antes de qualquer consulta externa ou gravação, evitando trabalho desnecessário e dados inconsistentes.

**Independent Test**: Pode ser testado enviando CPFs com formato inválido e verificando o erro de validação.

**Acceptance Scenarios**:

1. **Given** que o usuário envia um CPF com formato inválido, **When** a requisição de cadastro é processada, **Then** o sistema retorna um erro de validação informando que o CPF é inválido.
2. **Given** que o CPF é inválido, **When** o erro é retornado, **Then** nenhuma consulta de CEP é realizada e nenhum cliente é salvo.

---

### Edge Cases

- O que acontece quando o serviço externo de CEP está indisponível ou não responde em até 2 segundos? O sistema deve retornar um erro de indisponibilidade e não salvar o cliente.
- Como o sistema trata CPF com máscara (ex.: `123.456.789-09`) em comparação com CPF sem máscara? Ambos devem ser tratados como o mesmo CPF.
- Como o sistema trata CEP com máscara (ex.: `01310-100`)? Deve ser aceito e normalizado para o mesmo CEP.
- O que acontece quando o nome está vazio ou ausente? O sistema deve retornar erro de validação e não salvar o cliente.
- O que acontece quando duas requisições com o mesmo CPF chegam simultaneamente? Apenas um cliente deve ser salvo; a outra recebe o erro de CPF já em uso.
- O que acontece quando o serviço de CEP encontra o CEP, mas não retorna um ou mais campos de endereço? O sistema deve retornar erro indicando endereço incompleto e não salvar o cliente.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: O sistema MUST permitir o cadastro de cliente a partir de uma requisição contendo nome, CPF e CEP.
- **FR-002**: O sistema MUST validar o formato do CPF antes de qualquer consulta externa ou gravação, incluindo os dígitos verificadores.
- **FR-003**: Quando o CPF for inválido, o sistema MUST retornar erro de validação informando que o CPF é inválido.
- **FR-004**: O sistema MUST validar que o CEP possui formato válido (8 dígitos, com ou sem máscara) antes de consultar o serviço externo.
- **FR-005**: O sistema MUST consultar um serviço externo de endereços usando o CEP informado para obter os dados de endereço.
- **FR-006**: Quando o CEP não corresponder a um endereço ou for inválido, o sistema MUST retornar erro informando que o endereço não foi encontrado e MUST NOT salvar o cliente.
- **FR-007**: O sistema MUST verificar se o CPF já está cadastrado antes de salvar o cliente.
- **FR-008**: Quando o CPF já estiver cadastrado, o sistema MUST retornar erro informando que o CPF já está em uso e MUST NOT salvar um novo cliente.
- **FR-009**: Ao cadastrar com sucesso, o sistema MUST salvar nome, CPF, CEP e os dados de endereço retornados pelo serviço externo (logradouro, cidade e nome completo do estado).
- **FR-010**: Quando o serviço externo de endereços estiver indisponível, o sistema MUST retornar erro de indisponibilidade e MUST NOT salvar o cliente.
- **FR-011**: O sistema MUST garantir que apenas um cliente seja salvo por CPF, mesmo sob requisições concorrentes.
- **FR-012**: Quando o cadastro for concluído com sucesso, o sistema MUST retornar os dados completos do cliente cadastrado, incluindo nome, CPF, CEP e endereço.
- **FR-013**: Quando o serviço de CEP não retornar um ou mais dos campos de endereço obrigatórios (logradouro, cidade e nome completo do estado), o sistema MUST retornar erro indicando endereço incompleto e MUST NOT salvar o cliente.
- **FR-014**: O sistema MUST aguardar no máximo 2 segundos pela resposta do serviço externo de endereços; se o prazo for excedido, MUST retornar erro de indisponibilidade e MUST NOT salvar o cliente.

### Key Entities *(include if feature involves data)*

- **Cliente**: pessoa cadastrada no sistema. Atributos principais: nome, CPF (identificador único), CEP e dados de endereço (logradouro, cidade e nome completo do estado).
- **Endereço**: logradouro, cidade e nome completo do estado obtidos a partir do CEP informado; pertence a um Cliente.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% das requisições com nome, CPF e CEP válidos e CPF ainda não cadastrado, para as quais o serviço responde dentro do prazo com todos os campos de endereço obrigatórios e a persistência está disponível, resultam em cliente salvo com esses dados.
- **SC-002**: 100% das tentativas com CPF inválido, CPF já cadastrado ou CEP não encontrado são recusadas com mensagem de erro específica e sem criação de registro.
- **SC-003**: Nenhum CPF aparece em mais de um cliente cadastrado, inclusive em cenários de envios simultâneos.
- **SC-004**: O operador recebe a resposta de cadastro (sucesso ou erro) em até 5 segundos em pelo menos 95% das requisições, considerando a consulta ao serviço externo de CEP.
- **SC-005**: Quando o serviço externo de endereços não responder em até 2 segundos, o sistema retorna erro de indisponibilidade sem salvar o cliente.

## Assumptions

- O CPF é validado pelo formato e pelos dígitos verificadores; CPFs com máscara são aceitos e normalizados.
- O CEP é aceito com ou sem máscara e deve conter 8 dígitos.
- Os campos de endereço salvos são logradouro, cidade e nome completo do estado, conforme os dados fornecidos pelo serviço de consulta de CEP; bairro não integra o cadastro.
- Erros de CEP inexistente e de CEP com formato inválido são tratados com a mesma mensagem de "endereço não encontrado", conforme o escopo solicitado.
- O cadastro não inclui número nem complemento do endereço, pois o CEP não fornece essas informações; estes dados ficam fora do escopo desta funcionalidade.
- A verificação posterior do cadastro é feita diretamente no banco de dados; um endpoint de consulta não faz parte desta funcionalidade.
- Não há autenticação ou controle de permissão específico nesta funcionalidade além do que já existir no sistema.
- O serviço externo de consulta de CEP está disponível e é a fonte oficial dos dados de endereço.

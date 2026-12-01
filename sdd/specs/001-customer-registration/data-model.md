# Modelo de dados: Cadastro de cliente

## Cliente

| Campo | Tipo | Regras |
|---|---|---|
| `id` | Identificador interno | Gerado pela persistência; não faz parte do contrato de resposta. |
| `name` | Texto | Obrigatório; não vazio nem composto apenas por espaços. |
| `cpf` | Texto | Obrigatório, normalizado para 11 dígitos; verificar formato, dígitos verificadores e sequência de dígitos repetidos. Único entre clientes. |
| `zipCode` | Texto | Obrigatório, normalizado para 8 dígitos. |
| `address` | Endereço | Obrigatório, obtido do serviço externo antes da gravação. |

O documento MongoDB contém o endereço incorporado. Um índice único em `cpf`
normalizado é condição para aceitar cadastros; sua criação ou verificação falha
explicitamente se o banco já contiver duplicatas. A restrição do banco resolve
corridas entre requisições simultâneas; uma violação de índice é traduzida para
o mesmo erro de CPF já cadastrado, sem modificar o documento existente.

## Endereço

| Campo | Tipo | Regras |
|---|---|---|
| `street` | Texto | Obrigatório e não vazio; logradouro recebido do serviço. |
| `city` | Texto | Obrigatório e não vazio; cidade recebida do serviço. |
| `state` | Texto | Obrigatório e não vazio; nome completo do estado recebido do serviço, sem conversão para sigla. |

Não há bairro, número ou complemento. A ausência, nulidade ou valor composto
apenas por espaços em qualquer campo obrigatório torna o endereço incompleto.
Não substituir dados ausentes por valores inventados.

## Ciclo e invariantes

O cadastro é uma operação única: validar e normalizar a entrada, consultar o
endereço dentro do prazo e gravar o documento completo. Falhas anteriores à
gravação não criam cliente. O índice único também garante a invariável para
requisições concorrentes. Atualização e exclusão estão fora do escopo.

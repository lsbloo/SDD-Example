# Contrato do serviço de endereços

Consulta: `GET http://localhost:8082/addresses/{zip_code}`. O parâmetro
`zip_code` é enviado normalizado, com oito dígitos, sem hífen.
O endereço-base deve ser configurável, mantendo esse valor como padrão.

Resposta de sucesso HTTP 200:

```json
{
  "street": "Rua Hexagonal",
  "city": "Uberlândia",
  "state": "Minas Gerais"
}
```

`street`, `city` e `state` são obrigatórios e não podem ser nulos ou vazios.
Um 200 com campo ausente, nulo ou em branco resulta em erro de endereço
incompleto; JSON ilegível ou estrutura incompatível resulta em erro de resposta
inválida. HTTP 404 significa CEP inexistente. Falha de conexão ou HTTP 5xx
significa indisponibilidade; outras respostas inesperadas são falhas de
integração, não CEP inexistente.

O prazo total da consulta é de no máximo 2 segundos, incluindo conexão e leitura,
sem novas tentativas. Ao exceder esse prazo, a operação retorna erro de
indisponibilidade por tempo esgotado e não grava o cliente. Os contratos do
endpoint público estão em [openapi.yaml](./openapi.yaml).

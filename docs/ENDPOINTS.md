# Documentação dos endpoints

URL base local: `http://localhost:8080`
URL base em produção: `https://somativadevops-backend-computacao-production.up.railway.app`

Todas as respostas são em JSON. Os erros seguem o mesmo formato:

```json
{
  "dataHora": "2026-11-27T16:25:08",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Máquina com id 99 não encontrada",
  "caminho": "/maquinas/99"
}
```

Nos erros de validação (HTTP 400) aparece também o campo `campos`, com a mensagem de cada campo inválido.

| Código | Quando acontece |
|---|---|
| 200 OK | consulta, atualização ou exclusão feita com sucesso |
| 201 Created | cadastro feito com sucesso (o cabeçalho `Location` traz o endereço do novo registro) |
| 400 Bad Request | campos obrigatórios vazios, valores negativos, horário fora do formato `HH:mm`, JSON mal formatado |
| 404 Not Found | id não encontrado ou endpoint inexistente |

---

## Geral

### GET /
Página inicial da API.

```json
{
  "mensagem": "Bem-vindo ao sistema de monitoramento de máquinas industriais da CloudTech Solutions",
  "aplicacao": "Monitoramento de Maquinas Industriais - CloudTech Solutions",
  "versao": "1.0.0",
  "modulos": ["Monitoramento de máquinas", "Registro de produção", "Biblioteca"],
  "documentacao": "/documentacao"
}
```

### GET /status
Verifica se a aplicação está online (RF05). Retorna HTTP 200.

```json
{
  "status": "online",
  "mensagem": "Aplicação de monitoramento em execução",
  "dataHora": "2026-11-27T16:25:08"
}
```

### GET /versao
Versão da aplicação (vem do `pom.xml`).

```json
{
  "aplicacao": "Monitoramento de Maquinas Industriais - CloudTech Solutions",
  "versao": "1.0.0",
  "java": "21.0.9"
}
```

### GET /documentacao
Lista os endpoints disponíveis (`endpoints`) e o detalhe de cada um (`detalhes`: método, endpoint e descrição).

### GET /actuator/health
Health check do Spring Boot Actuator, usado para monitoramento. Retorna `{"status": "UP", ...}`.

### GET /painel.html
Painel web simples: mostra o status da API, a tabela de máquinas com o total de consumo e peças, e formulários para cadastrar máquina e registrar produção.

---

## Máquinas

Campos da máquina:

| Campo | Tipo | Obrigatório | Descrição |
|---|---|---|---|
| id | número | gerado | identificação da máquina |
| nome | texto | sim | nome da máquina (até 100 caracteres) |
| tipo | texto | sim | tipo da máquina (CNC, Prensa, Torno...) |
| setor | texto | sim | setor da fábrica |
| status | texto | sim | status de funcionamento (em operação, parada, em manutenção) |

### GET /maquinas
Lista as máquinas cadastradas (RF03). Filtros opcionais: `?status=parada`, `?setor=Usinagem`.

```json
[
  { "id": 1, "nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em operação" },
  { "id": 2, "nome": "Prensa Hidráulica 01", "tipo": "Prensa", "setor": "Estamparia", "status": "parada" }
]
```

### GET /maquinas/{id}
Retorna uma máquina. HTTP 404 se o id não existir.

### POST /maquinas/cadastro
Cadastra uma máquina (RF01). Retorna HTTP 201.

Requisição:
```json
{
  "nome": "Máquina CNC 01",
  "tipo": "CNC",
  "setor": "Usinagem",
  "status": "em operação"
}
```

Resposta:
```json
{
  "id": 4,
  "nome": "Máquina CNC 01",
  "tipo": "CNC",
  "setor": "Usinagem",
  "status": "em operação"
}
```

### PUT /maquinas/{id}
Atualiza todos os dados da máquina. Mesmo corpo do cadastro. HTTP 200 ou 404.

### DELETE /maquinas/{id}
Exclui a máquina e os registros de produção dela. HTTP 200 ou 404.

```json
{
  "mensagem": "Máquina 3 removida com sucesso",
  "registrosDeProducaoRemovidos": 0
}
```

### GET /maquinas/{id}/historico
Histórico básico de produção e consumo da máquina.

```json
{
  "maquina": { "id": 1, "nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em operação" },
  "totalRegistros": 2,
  "consumoTotalKw": 24.3,
  "mediaConsumoKw": 12.15,
  "totalPecasProduzidas": 290,
  "pecasPorKw": 11.93,
  "registros": [
    { "id": 1, "maquinaId": 1, "consumoKw": 12.5, "horarioAcionamento": "08:30", "pecasProduzidas": 150, "dataRegistro": "2026-11-27" },
    { "id": 2, "maquinaId": 1, "consumoKw": 11.8, "horarioAcionamento": "13:00", "pecasProduzidas": 140, "dataRegistro": "2026-11-27" }
  ]
}
```

---

## Produção

Campos do registro de produção:

| Campo | Tipo | Obrigatório | Descrição |
|---|---|---|---|
| id | número | gerado | identificação do registro |
| maquinaId | número | sim | id de uma máquina cadastrada |
| consumoKw | decimal | sim | consumo de energia em kW (não pode ser negativo) |
| horarioAcionamento | texto | sim | horário no formato `HH:mm` |
| pecasProduzidas | inteiro | sim | quantidade de peças (não pode ser negativa) |
| dataRegistro | data | não | se não for enviada, usa a data do dia |

### GET /producao
Lista os registros de produção (RF04). Filtro opcional: `?maquinaId=1`.

### GET /producao/{id}
Retorna um registro. HTTP 404 se não existir.

### POST /producao
Registra os dados de produção (RF02). HTTP 201. Se a máquina não existir, HTTP 404.

```json
{
  "maquinaId": 1,
  "consumoKw": 12.5,
  "horarioAcionamento": "08:30",
  "pecasProduzidas": 150
}
```

### PUT /producao/{id}
Atualiza um registro. HTTP 200 ou 404.

### DELETE /producao/{id}
Exclui um registro. HTTP 200 ou 404.

### GET /producao/resumo
Total de registros, consumo e peças de cada máquina.

```json
[
  { "maquinaId": 1, "nome": "Máquina CNC 01", "status": "em operação", "totalRegistros": 2, "consumoTotalKw": 24.3, "totalPecasProduzidas": 290 }
]
```

---

## Biblioteca

Campos do livro: `id`, `titulo`, `autor`, `editora`, `ano`, `categoria`, `status` (`Disponível` ou `Emprestado`). Todos obrigatórios, exceto o id.

| Método | Endpoint | Resposta |
|---|---|---|
| GET | `/livros` | 200 - lista de livros |
| GET | `/livros/{id}` | 200 - livro / 404 - não encontrado |
| POST | `/livros/cadastrar` | 201 - livro cadastrado / 400 - dados inválidos |
| PUT | `/livros/alterar/{id}` | 200 - livro alterado / 404 |
| DELETE | `/livros/{id}` | 200 - livro removido / 404 |

Exemplo de cadastro:

```json
{
  "titulo": "Banco de Dados para Iniciantes",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2023,
  "categoria": "Informática",
  "status": "Disponível"
}
```

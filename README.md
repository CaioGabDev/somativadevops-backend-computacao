# Monitoramento de Máquinas Industriais - CloudTech Solutions

API REST desenvolvida em **Java 21 + Spring Boot** para o monitoramento de máquinas industriais. A aplicação permite cadastrar máquinas, registrar dados de produção (consumo em kW, horário de acionamento e peças produzidas), consultar o histórico de produção e consumo e verificar o status da aplicação. Também possui um módulo de gerenciamento do acervo de uma biblioteca.

O projeto aplica práticas de DevOps: versionamento com Git/GitHub (branches `main`, `develop` e `feature/*`), testes automatizados com **JUnit 5 + MockMvc**, integração contínua com **GitHub Actions**, containerização com **Docker** e deploy em nuvem na **Railway**.

![CI](https://github.com/CaioGabDev/somativadevops-backend-computacao/actions/workflows/pipeline.yml/badge.svg)

## Tecnologias

| Tecnologia | Uso |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 3.5 (Web, Validation, Actuator) | API REST, validação dos dados e health check |
| Maven (Maven Wrapper) | Dependências, build e testes |
| JUnit 5 + MockMvc | Testes automatizados dos endpoints |
| Thunder Client | Testes manuais das requisições |
| GitHub Actions | Pipeline de integração contínua |
| Docker | Padronização do ambiente de execução |
| Railway | Hospedagem da API na nuvem |

## Estrutura do projeto

```
monitoramento-maquinas/
├── src/
│   ├── main/java/br/com/cloudtech/monitoramento/
│   │   ├── MonitoramentoApplication.java
│   │   ├── models/          -> Maquina, Producao, Livro
│   │   ├── controller/      -> MaquinaController, ProducaoController, LivroController,
│   │   │                       HomeController, DocumentacaoController
│   │   ├── repository/      -> leitura e escrita dos dados em arquivos JSON
│   │   └── exception/       -> tratamento padronizado de erros (400 / 404)
│   ├── main/resources/
│   │   ├── application.properties
│   │   └── static/painel.html   -> painel web simples
│   └── test/java/...        -> testes JUnit 5 + MockMvc
├── tests/
│   └── thunder-client/      -> coleção de requisições e roteiro dos testes manuais
├── docs/                    -> documentação dos endpoints e relatório
├── .github/workflows/
│   ├── pipeline.yml         -> CI: build, testes, .jar e deploy
│   └── monitoramento.yml    -> verificação periódica do /status em produção
├── Dockerfile
├── railway.json
├── pom.xml
├── README.md
└── .gitignore
```

## Requisitos funcionais

| Requisito | Endpoint |
|---|---|
| RF01 - Cadastrar máquina | `POST /maquinas/cadastro` |
| RF02 - Registrar dados de produção | `POST /producao` |
| RF03 - Consultar máquinas cadastradas | `GET /maquinas` |
| RF04 - Consultar dados de produção | `GET /producao`, `GET /maquinas/{id}/historico`, `GET /producao/resumo` |
| RF05 - Verificar status da aplicação | `GET /status` |

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/` | Página inicial |
| GET | `/status` | Status da aplicação |
| GET | `/versao` | Versão da aplicação |
| GET | `/documentacao` | Lista dos endpoints |
| GET | `/maquinas` | Listar máquinas (filtros `?status=` e `?setor=`) |
| GET | `/maquinas/{id}` | Consultar máquina |
| POST | `/maquinas/cadastro` | Cadastrar máquina |
| PUT | `/maquinas/{id}` | Atualizar máquina |
| DELETE | `/maquinas/{id}` | Excluir máquina (e seus registros de produção) |
| GET | `/maquinas/{id}/historico` | Histórico de produção e consumo |
| GET | `/producao` | Listar registros de produção (filtro `?maquinaId=`) |
| GET | `/producao/{id}` | Consultar registro |
| GET | `/producao/resumo` | Totais de consumo e peças por máquina |
| POST | `/producao` | Registrar produção |
| PUT | `/producao/{id}` | Atualizar registro |
| DELETE | `/producao/{id}` | Excluir registro |
| GET | `/livros` | Listar livros |
| GET | `/livros/{id}` | Consultar livro |
| POST | `/livros/cadastrar` | Cadastrar livro |
| PUT | `/livros/alterar/{id}` | Alterar livro |
| DELETE | `/livros/{id}` | Excluir livro |
| GET | `/actuator/health` | Saúde da aplicação |
| GET | `/painel.html` | Painel web com tabela e formulários |

Exemplos de requisição e resposta de cada endpoint: [docs/ENDPOINTS.md](docs/ENDPOINTS.md).

## Documentos da entrega

| Arquivo | Conteúdo |
|---|---|
| [docs/ENDPOINTS.md](docs/ENDPOINTS.md) | Documentação dos endpoints |
| [docs/RELATORIO.md](docs/RELATORIO.md) | Relatório: fluxo DevOps, respostas das perguntas e análise |
| [docs/Relatorio-Somativa.docx](docs/Relatorio-Somativa.docx) | Mesmo relatório em Word, com os espaços para os prints |
| [docs/PASSO-A-PASSO-AULA.md](docs/PASSO-A-PASSO-AULA.md) | Passo a passo do deploy na Railway, testes no Thunder Client e prints |
| [tests/thunder-client/](tests/thunder-client/) | Coleção de requisições e roteiro dos testes manuais |

### Exemplo - cadastro de máquina

```http
POST /maquinas/cadastro
Content-Type: application/json

{
  "nome": "Máquina CNC 01",
  "tipo": "CNC",
  "setor": "Usinagem",
  "status": "em operação"
}
```

Resposta `201 Created`:

```json
{
  "id": 4,
  "nome": "Máquina CNC 01",
  "tipo": "CNC",
  "setor": "Usinagem",
  "status": "em operação"
}
```

### Exemplo - registro de produção

```http
POST /producao
Content-Type: application/json

{
  "maquinaId": 1,
  "consumoKw": 12.5,
  "horarioAcionamento": "08:30",
  "pecasProduzidas": 150
}
```

## Como executar localmente

Pré-requisito: **JDK 21** (ou superior). Não é preciso instalar o Maven, o projeto usa o Maven Wrapper.

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS / Git Bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Para gerar e executar o `.jar`:

```bash
./mvnw clean package
java -jar target/monitoramento-maquinas.jar
```

### Com Docker

```bash
docker build -t monitoramento-maquinas .
docker run -p 8080:8080 monitoramento-maquinas
```

### Variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `PORT` | `8080` | Porta HTTP (a Railway define automaticamente) |
| `DADOS_DIR` | `dados` | Pasta onde os arquivos JSON com os dados são gravados |

Os dados ficam em memória e são gravados em arquivos JSON (`maquinas.json`, `producao.json`, `livros.json`). Ao reiniciar, a aplicação lê os arquivos novamente. Na primeira execução são carregados alguns dados de exemplo.

## Testes automatizados

```bash
./mvnw test
```

São 30 testes com JUnit 5 e MockMvc, que verificam:

- página inicial respondendo com HTTP 200;
- `/status` retornando `"status": "online"`;
- cadastro de máquina (HTTP 201) e validação dos campos obrigatórios (HTTP 400);
- listagem, consulta, atualização e exclusão de máquinas;
- registro e consulta dos dados de produção e o histórico da máquina;
- livros: listagem, cadastro (201), consulta por id, alteração e id inexistente (404);
- documentação dos endpoints e versão da aplicação;
- leitura e escrita dos dados nos arquivos JSON.

## Testes manuais (Thunder Client)

Importe no Thunder Client o arquivo [tests/thunder-client/colecao-monitoramento-maquinas.json](tests/thunder-client/colecao-monitoramento-maquinas.json) (Collections > menu > Import). A variável `baseUrl` define se as requisições vão para o ambiente local ou para a Railway. O passo a passo está em [tests/thunder-client/ROTEIRO-TESTES-MANUAIS.md](tests/thunder-client/ROTEIRO-TESTES-MANUAIS.md).

## Integração contínua (GitHub Actions)

O workflow [.github/workflows/pipeline.yml](.github/workflows/pipeline.yml) é executado a cada `push` em qualquer branch e em pull requests para `main` e `develop`:

1. baixa o código-fonte do repositório;
2. configura o Java 21;
3. instala as dependências com o Maven;
4. compila a aplicação;
5. executa os testes JUnit 5 + MockMvc;
6. gera o `.jar` e publica o arquivo e os relatórios de teste como artefatos;
7. em `main`, executa o job de deploy na Railway e verifica o `/status` publicado.

## Deploy na Railway

1. Em [railway.com](https://railway.com), criar um projeto com **Deploy from GitHub repo** e escolher este repositório.
2. A Railway encontra o `Dockerfile` e o `railway.json` e faz o build da imagem.
3. Em **Settings > Networking**, clicar em **Generate Domain** (porta `8080`, a aplicação lê a variável `PORT`).
4. Em **Settings > Source**, deixar a branch `main` e ativar **Wait for CI**, assim o deploy só acontece se o pipeline passar.
5. Testar `https://somativadevops-backend-computacao-production.up.railway.app/status`.

URL pública: https://somativadevops-backend-computacao-production.up.railway.app

## Fluxo de branches

- `main`: versão estável, que vai para produção;
- `develop`: integração das funcionalidades;
- `feature/*`: uma branch para cada funcionalidade (`feature/cadastro-maquinas`, `feature/producao`, `feature/biblioteca`, `feature/testes`, `feature/ci-pipeline`, `feature/deploy-railway`, `feature/documentacao`).

Cada feature é integrada na `develop` com merge documentado e, ao final, a `develop` é integrada na `main` (versão `v1.0.0`).

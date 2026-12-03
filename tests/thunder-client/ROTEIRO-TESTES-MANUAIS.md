# Roteiro dos testes manuais - Thunder Client

Os testes automatizados (JUnit 5 + MockMvc) ficam em `src/test/java`, que é a pasta padrão do Maven. Esta pasta `tests/` guarda os testes manuais feitos com o Thunder Client.

## Preparação

1. Instalar a extensão **Thunder Client** no VS Code.
2. Abrir o Thunder Client > **Collections** > menu (☰) > **Import** e escolher o arquivo `colecao-monitoramento-maquinas.json`.
3. Nas configurações da coleção, conferir a variável `baseUrl`:
   - local: `http://localhost:8080`
   - produção: `https://somativadevops-backend-computacao-production.up.railway.app`
4. Subir a aplicação localmente com `./mvnw spring-boot:run` (para os testes locais).

## Casos de teste

Para cada requisição, tirar o print mostrando **método, URL, código de resposta e corpo retornado**.

| # | Método | URL | Corpo | Resultado esperado |
|---|---|---|---|---|
| 1 | GET | `/` | - | 200, mensagem de boas-vindas |
| 2 | GET | `/status` | - | 200, `"status": "online"` |
| 3 | GET | `/versao` | - | 200, versão 1.0.0 |
| 4 | GET | `/maquinas` | - | 200, lista de máquinas |
| 5 | POST | `/maquinas/cadastro` | nome, tipo, setor, status | 201, máquina com id |
| 6 | GET | `/maquinas/1` | - | 200, dados da máquina 1 |
| 7 | PUT | `/maquinas/1` | status `em manutenção` | 200, status alterado |
| 8 | DELETE | `/maquinas/3` | - | 200, mensagem de remoção |
| 9 | GET | `/maquinas/999` | - | 404, máquina não encontrada |
| 10 | POST | `/maquinas/cadastro` | nome vazio | 400, lista de campos inválidos |
| 11 | POST | `/producao` | maquinaId, consumoKw, horarioAcionamento, pecasProduzidas | 201, registro com id e data |
| 12 | GET | `/producao` | - | 200, lista de registros |
| 13 | PUT | `/producao/1` | novos valores | 200, registro alterado |
| 14 | DELETE | `/producao/2` | - | 200, mensagem de remoção |
| 15 | GET | `/maquinas/1/historico` | - | 200, totais de consumo e peças |
| 16 | GET | `/livros` | - | 200, lista de livros |
| 17 | POST | `/livros/cadastrar` | dados do livro | 201, livro cadastrado |
| 18 | GET | `/livros/1` | - | 200, dados do livro |
| 19 | PUT | `/livros/alterar/3` | dados alterados | 200, livro alterado |
| 20 | GET | `/livros/999` | - | 404, livro não encontrado |
| 21 | DELETE | `/livros/2` | - | 200, livro removido |
| 22 | GET | `/documentacao` | - | 200, lista de endpoints |

Depois de fazer os testes locais, trocar a `baseUrl` para a URL da Railway e repetir pelo menos os testes 2, 4, 5, 7, 8, 11 e 12 (GET, POST, PUT e DELETE em produção).

## Registro dos resultados

| # | Local (HTTP) | Railway (HTTP) | Observação |
|---|---|---|---|
| 1 | | | |
| 2 | | | |
| 4 | | | |
| 5 | | | |
| 7 | | | |
| 8 | | | |
| 9 | | | |
| 11 | | | |
| 12 | | | |
| 17 | | | |
| 19 | | | |
| 20 | | | |

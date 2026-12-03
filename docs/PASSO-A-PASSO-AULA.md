# Passo a passo para finalizar a entrega

> **Situação (03/12/2026):** deploy feito na Railway (https://somativadevops-backend-computacao-production.up.railway.app), com *Wait for CI* ativo na branch `main`. Os prints já estão em [`docs/prints/`](prints/), no [`RELATORIO.md`](RELATORIO.md) e no [`Relatorio-Somativa.docx`](Relatorio-Somativa.docx). Os testes manuais foram feitos no Hoppscotch; se o professor exigir o Thunder Client, basta repetir a seção 2 abaixo.

O código, os testes, o pipeline e a documentação já estão no GitHub.

O relatório em Word para colar os prints está em [`docs/Relatorio-Somativa.docx`](Relatorio-Somativa.docx) (no GitHub: abrir o arquivo > botão **Download raw file**).

---

## 1. Deploy na Railway (não precisa de Java no PC)

1. Entrar em https://railway.com e fazer login com o GitHub.
2. **New Project** > **Deploy from GitHub repo** > escolher `somativadevops-backend-computacao`.
   - Se o repositório não aparecer: **Configure GitHub App** e liberar o acesso a ele.
3. A Railway encontra o `Dockerfile` e começa o build sozinha (leva uns 3 a 5 minutos). Acompanhar em **Deployments** > **View logs**.
4. Clicar no serviço > **Settings** > **Networking** > **Generate Domain**. Se pedir a porta, colocar **8080**.
5. Ainda em **Settings** > **Source**: conferir a branch `main` e ativar **Wait for CI**.
6. Abrir no navegador: `https://SEU-DOMINIO.up.railway.app/status` → deve aparecer `"status": "online"`.

Se o deploy falhar, ver o log em **Deployments**. Problemas comuns:
- *Application failed to respond*: conferir se o domínio foi gerado com a porta 8080.
- *Healthcheck failed*: esperar mais um pouco, o Spring demora uns segundos para subir na primeira vez.

### Atualizar a URL no repositório (opcional, dá pra fazer pelo site do GitHub)
No GitHub, abrir o `README.md` > ícone do lápis > trocar `https://<preencher-com-o-dominio-da-railway>` pela URL real > **Commit changes**. Isso também dispara o pipeline e um novo deploy (bom para o print do fluxo funcionando).

### Monitoramento automático (opcional)
No GitHub: **Settings** > **Secrets and variables** > **Actions** > aba **Variables** > **New repository variable**:
- Nome: `RAILWAY_URL`  Valor: `https://SEU-DOMINIO.up.railway.app` (sem barra no final)

Depois em **Actions** > **Monitoramento - Disponibilidade da API** > **Run workflow**. O job consulta o `/status` em produção.

---

## 2. Testes no Thunder Client

1. VS Code > Extensões > instalar **Thunder Client**.
2. Opção A (coleção pronta): baixar `tests/thunder-client/colecao-monitoramento-maquinas.json` do GitHub > Thunder Client > **Collections** > ☰ > **Import**. Depois, nas configurações da coleção, trocar a variável `baseUrl` pela URL da Railway.
3. Opção B (digitando): **New Request**, escolher o método, colar a URL e, quando tiver corpo, ir em **Body** > **JSON**.

Trocar `URL` pela URL da Railway (ex.: `https://xxxx.up.railway.app`).

| Print | Método | Endereço | Body (JSON) | Esperado |
|---|---|---|---|---|
| 1 | GET | `URL/` | - | 200 |
| 2 | GET | `URL/status` | - | 200, online |
| 3 | GET | `URL/maquinas` | - | 200, lista |
| 4 | POST | `URL/maquinas/cadastro` | ver A | 201 |
| 5 | GET | `URL/maquinas/1` | - | 200 |
| 6 | PUT | `URL/maquinas/1` | ver B | 200 |
| 7 | DELETE | `URL/maquinas/3` | - | 200 |
| 8 | GET | `URL/maquinas/999` | - | 404 |
| 9 | POST | `URL/producao` | ver C | 201 |
| 10 | GET | `URL/producao` | - | 200 |
| 11 | GET | `URL/maquinas/1/historico` | - | 200 |
| 12 | POST | `URL/livros/cadastrar` | ver D | 201 |
| 13 | PUT | `URL/livros/alterar/1` | ver E | 200 |
| 14 | GET | `URL/livros/999` | - | 404 |
| 15 | GET | `URL/documentacao` | - | 200 |

**A** - cadastrar máquina
```json
{
  "nome": "Máquina CNC 02",
  "tipo": "CNC",
  "setor": "Usinagem",
  "status": "em operação"
}
```

**B** - alterar máquina
```json
{
  "nome": "Máquina CNC 01",
  "tipo": "CNC",
  "setor": "Usinagem",
  "status": "em manutenção"
}
```

**C** - registrar produção
```json
{
  "maquinaId": 1,
  "consumoKw": 12.5,
  "horarioAcionamento": "08:30",
  "pecasProduzidas": 150
}
```

**D** - cadastrar livro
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

**E** - alterar livro
```json
{
  "titulo": "Introdução à Programação - 2ª edição",
  "autor": "João Silva",
  "editora": "Tech Books",
  "ano": 2024,
  "categoria": "Tecnologia",
  "status": "Emprestado"
}
```

Obs.: na Railway os dados voltam ao exemplo inicial a cada novo deploy (máquinas 1, 2 e 3; livros 1 e 2). Se excluir a máquina 3 e precisar repetir o print, cadastre outra máquina e exclua o id novo.

---

## 3. Prints do GitHub (só pelo navegador)

| Print | Onde |
|---|---|
| Repositório | página inicial do repositório |
| Histórico de commits | botão **Commits** (ícone de relógio, acima da lista de arquivos) |
| Branches | botão **Branches** (ou `/branches`) |
| Merges | **Insights** > **Network** (mostra o gráfico das branches e merges) |
| Pipeline com sucesso | aba **Actions** > clicar em uma execução verde > clicar no job **Build e testes automatizados** para mostrar os passos |
| Resultado dos testes | na mesma execução, rolar até o **Summary** (tabela com os 30 testes) |
| Código dos testes | `src/test/java/br/com/cloudtech/monitoramento/controller/MaquinaControllerTest.java` |

Para o print dos testes rodando no terminal (se o PC da aula tiver JDK 21+):

```bash
git clone https://github.com/CaioGabDev/somativadevops-backend-computacao.git
cd somativadevops-backend-computacao
mvnw.cmd test        # Windows (cmd/PowerShell: .\mvnw.cmd test)
./mvnw test          # Git Bash / Linux
```

Se não tiver Java no PC, o print do GitHub Actions (passo "5. Executar os testes automatizados" + Summary) já comprova os testes.

---

## 4. Prints da aplicação

- `URL/status` no navegador (mostra `"status": "online"`).
- `URL/painel.html` no navegador (painel com a tabela de máquinas e formulários).
- Painel da Railway mostrando o deploy **Active/Success**.

---

## 5. Explicação oral (resumo para falar)

1. Cada funcionalidade foi feita em uma branch `feature/*`, a partir da `develop`, com commits descritivos.
2. Ao terminar, a feature foi integrada na `develop` com merge; no final a `develop` foi para a `main` como versão `v1.0.0`.
3. A cada push o GitHub Actions roda o `pipeline.yml`: baixa o código, configura o Java 21, instala as dependências com Maven, compila, roda os 30 testes JUnit + MockMvc e gera o `.jar`. Se um teste falha, o pipeline fica vermelho.
4. A Railway está ligada à `main` com **Wait for CI**: só publica se o pipeline passar. Ela usa o `Dockerfile` para montar a imagem, sempre com o mesmo ambiente (Java 21).
5. A porta vem da variável `PORT` da Railway (`server.port=${PORT:8080}`), e o `/status` é usado como health check.
6. Monitoramento: `/status`, `/actuator/health` e o workflow `monitoramento.yml`.
7. CI = integrar e testar automaticamente a cada alteração. CD = a aplicação sempre pronta para publicar e o deploy acontecendo automaticamente depois que o CI passa.

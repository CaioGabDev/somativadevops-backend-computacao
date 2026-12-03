# Relatório - Situação de Aprendizagem: Backend, DevOps e Computação em Nuvem

**Empresa:** CloudTech Solutions
**Projeto:** API REST de Monitoramento de Máquinas Industriais
**Aluno:** Caio Gabriel Lacerda Silva
**Repositório:** https://github.com/CaioGabDev/somativadevops-backend-computacao
**Aplicação publicada (Railway):** https://somativadevops-backend-computacao-production.up.railway.app

---

## 1. Objetivo

Desenvolver uma API REST em Java com Spring Boot para monitorar máquinas industriais (tipo, setor, status, consumo em kW, horário de acionamento e peças produzidas) e aplicar práticas de DevOps no processo: versionamento com Git/GitHub, testes automatizados com JUnit 5 e MockMvc, integração contínua com GitHub Actions, containerização com Docker e deploy em nuvem na Railway.

## 2. Problema e solução

| Problema no processo atual | Solução aplicada |
|---|---|
| Alterações no código não rastreadas | Git + GitHub com branches `main`, `develop` e `feature/*`, commits descritivos e merges documentados |
| Testes sem padronização | 30 testes automatizados com JUnit 5 e MockMvc + roteiro de testes manuais no Thunder Client |
| Deploy manual nos servidores | Pipeline no GitHub Actions + deploy automático na Railway a partir da branch `main` |
| Dificuldade para identificar erros | Respostas de erro padronizadas (400/404), endpoint `/status`, `/actuator/health` e workflow de monitoramento |

## 3. Arquitetura da aplicação

```
Cliente (Thunder Client / navegador / painel.html)
        │  HTTP + JSON
        ▼
controller/  ->  MaquinaController, ProducaoController, LivroController,
                 HomeController, DocumentacaoController
        │
        ▼
repository/  ->  dados em memória + gravação em arquivos JSON
        │
        ▼
models/      ->  Maquina, Producao, Livro
```

- **models:** classes `Maquina`, `Producao` e `Livro`, com as validações dos campos (`@NotBlank`, `@PositiveOrZero`, `@Pattern`).
- **controller:** recebem as requisições HTTP e devolvem as respostas com o código adequado (200, 201, 400, 404).
- **repository:** guardam os dados e gravam/leem os arquivos `maquinas.json`, `producao.json` e `livros.json`.
- **exception:** `TratadorDeErros` padroniza as mensagens de erro.

## 4. Requisitos atendidos

| Requisito | Endpoint | Situação |
|---|---|---|
| RF01 - Cadastrar máquina | `POST /maquinas/cadastro` | Atendido |
| RF02 - Registrar dados de produção | `POST /producao` | Atendido |
| RF03 - Consultar máquinas | `GET /maquinas` | Atendido |
| RF04 - Consultar produção e consumo | `GET /producao`, `GET /maquinas/{id}/historico`, `GET /producao/resumo` | Atendido |
| RF05 - Status da aplicação | `GET /status` | Atendido |
| Página inicial | `GET /` | Atendido |
| Versão | `GET /versao` | Atendido |
| Atualizar e excluir | `PUT` e `DELETE` em `/maquinas/{id}`, `/producao/{id}`, `/livros/...` | Atendido |
| Biblioteca | `/livros`, `/livros/{id}`, `/livros/cadastrar`, `/livros/alterar/{id}`, `/documentacao` | Atendido |

A documentação completa dos endpoints está em [ENDPOINTS.md](ENDPOINTS.md).

## 5. Evidências

### a) Repositório Git
![Página inicial do repositório no GitHub](prints/01-repositorio.jpg)
*Página inicial do repositório no GitHub*


### b) Histórico de commits
![Histórico de commits da branch main: branches feature/* e merges](prints/02-commits.jpg)
*Histórico de commits da branch main: branches feature/* e merges*


### c) Branches e merges
![Branches: main, develop e feature/*](prints/03-branches.jpg)
*Branches: main, develop e feature/**

![Insights > Network: gráfico das branches e dos merges](prints/04-network.jpg)
*Insights > Network: gráfico das branches e dos merges*


### d) Testes automatizados
![./mvnw -B test no GitHub Actions: Tests run: 30, Failures: 0, Errors: 0 - BUILD SUCCESS](prints/06-tests-run-30.jpg)
*./mvnw -B test no GitHub Actions: Tests run: 30, Failures: 0, Errors: 0 - BUILD SUCCESS*

![Resumo dos testes por classe (30 testes)](prints/06-resumo-testes.jpg)
*Resumo dos testes por classe (30 testes)*

![MaquinaControllerTest.java (JUnit 5 + MockMvc)](prints/05-codigo-teste.jpg)
*MaquinaControllerTest.java (JUnit 5 + MockMvc)*


### e) Pipeline executado com sucesso
![Aba Actions com as execuções do pipeline em verde](prints/07-actions.jpg)
*Aba Actions com as execuções do pipeline em verde*

![Execução na main: build e testes + deploy na Railway](prints/07-actions-run.jpg)
*Execução na main: build e testes + deploy na Railway*

![Passos do job: checkout, Java 21, dependências, compilação, testes e .jar](prints/08-passos-job.jpg)
*Passos do job: checkout, Java 21, dependências, compilação, testes e .jar*


### f) Testes manuais das requisições (GET, POST, PUT e DELETE)

Requisições feitas na API publicada com o Hoppscotch (cliente de API web, mesma função do Thunder Client), usando os métodos, endereços e corpos JSON do roteiro em `tests/thunder-client`.

![GET /maquinas - 200 OK](prints/09-get-maquinas.jpg)
*GET /maquinas - 200 OK*

![POST /maquinas/cadastro - 201 Created](prints/10-post-maquina.jpg)
*POST /maquinas/cadastro - 201 Created*

![PUT /maquinas/1 - 200 OK](prints/11-put-maquina.jpg)
*PUT /maquinas/1 - 200 OK*

![DELETE /maquinas/3 - 200 OK](prints/12-delete-maquina.jpg)
*DELETE /maquinas/3 - 200 OK*

![POST /producao - 201 Created](prints/13-post-producao.jpg)
*POST /producao - 201 Created*

![GET /maquinas/999 - 404 Not Found](prints/14-get-999.jpg)
*GET /maquinas/999 - 404 Not Found*

![POST /livros/cadastrar - 201 Created](prints/15-post-livro.jpg)
*POST /livros/cadastrar - 201 Created*

![PUT /livros/alterar/1 - 200 OK](prints/16-put-livro.jpg)
*PUT /livros/alterar/1 - 200 OK*


### g) Aplicação acessível na Railway
![Painel da Railway com o deploy ativo](prints/17-railway.jpg)
*Painel da Railway com o deploy ativo*

![Navegador acessando https://somativadevops-backend-computacao-production.up.railway.app/painel.html](prints/18-painel.jpg)
*Navegador acessando https://somativadevops-backend-computacao-production.up.railway.app/painel.html*


### h) Endpoint /status
![GET https://somativadevops-backend-computacao-production.up.railway.app/status retornando "online"](prints/19-status.jpg)
*GET https://somativadevops-backend-computacao-production.up.railway.app/status retornando "online"*


## 6. Fluxo DevOps implementado

```
 Desenvolvedor        GitHub              GitHub Actions                 Railway
 ─────────────        ──────              ──────────────                 ───────
 feature/* ──commit──▶ push ──────────▶ checkout
                                         setup Java 21
                                         dependências (Maven)
                                         compilação
                                         testes JUnit + MockMvc
                                         gera o .jar  ──(falhou? para aqui)
 merge ──▶ develop ──▶ push ──────────▶ mesmo pipeline
 merge ──▶ main ─────▶ push ──────────▶ mesmo pipeline ──(passou)──▶ build Docker
                                                                     deploy
                                                                     health check /status
                                         monitoramento.yml ─────────▶ consulta /status
```

1. **Planejamento e código:** cada funcionalidade é feita em uma branch `feature/*` criada a partir da `develop`.
2. **Versionamento:** commits pequenos e descritivos; a feature termina com um merge `--no-ff` na `develop`, o que deixa registrado no histórico o que entrou e quando.
3. **Integração contínua:** cada push dispara o `pipeline.yml`, que baixa o código, configura o Java, instala as dependências, compila, roda os testes e gera o `.jar`. Se algum teste falhar o pipeline fica vermelho e o problema aparece antes de chegar na `main`.
4. **Release:** com a `develop` estável, ela é integrada na `main` (versão `v1.0.0`, com tag).
5. **Entrega/deploy contínuo:** a Railway está ligada à branch `main` com a opção *Wait for CI*; só depois do pipeline passar ela gera a imagem Docker e publica a nova versão. O `railway.json` configura o health check em `/status`.
6. **Monitoramento:** o `/status` e o `/actuator/health` mostram se a API está no ar; o workflow `monitoramento.yml` consulta o `/status` de produção periodicamente e fica vermelho se a API cair.

**Diferença entre CI e CD:** na Integração Contínua o código de todos é integrado com frequência e cada alteração é compilada e testada automaticamente. Na Entrega Contínua a aplicação está sempre pronta para ser publicada (o `.jar` e a imagem são gerados pelo pipeline). No Deploy Contínuo a publicação em produção também é automática, sem ninguém copiar arquivos para o servidor, que é o que acontece com a Railway após o push na `main`.

## 7. Respostas às perguntas

**a) Como o controle de versão contribui para a rastreabilidade do projeto?**
Com o Git cada alteração fica registrada em um commit com autor, data e descrição, então dá para saber o que mudou, quem mudou e por quê. As branches separam cada funcionalidade (`feature/cadastro-maquinas`, `feature/producao`, `feature/testes`...) e os merges na `develop` e na `main` mostram quando cada uma entrou no sistema. Se aparecer um erro, é possível comparar versões, achar o commit que causou o problema e voltar para uma versão anterior. A tag `v1.0.0` marca exatamente o código que foi para produção.

**b) Qual é a importância dos testes automatizados em um processo de CI/CD?**
Eles são a "barreira de qualidade" do pipeline. Como rodam sozinhos a cada push, qualquer alteração que quebre um endpoint (por exemplo, o cadastro deixar de retornar 201 ou o `/status` parar de responder) é descoberta na hora, antes do deploy. Sem eles o pipeline só garantiria que o código compila, não que funciona. Também dão segurança para mexer no código, porque os 30 testes com MockMvc conferem as respostas HTTP de todos os endpoints em poucos segundos, coisa que levaria muito tempo testando manualmente.

**c) Como o Docker ajuda a padronizar o ambiente da aplicação?**
O `Dockerfile` descreve todo o ambiente: a versão do Java (21), o Maven usado no build e o comando para executar o `.jar`. A imagem gerada é a mesma no computador do desenvolvedor e na Railway, então acaba o problema de "na minha máquina funciona". O build em duas etapas também deixa a imagem final menor, com só o Java de execução (JRE) e o `.jar`.

**d) Quais etapas foram automatizadas no pipeline?**
Download do código (checkout), configuração do Java 21, instalação das dependências com o Maven, compilação, execução dos testes JUnit 5 + MockMvc, geração do `.jar`, publicação do `.jar` e dos relatórios de teste como artefatos, resumo dos testes na página do workflow e, na branch `main`, o deploy na Railway com verificação do `/status`. Também foi automatizada a verificação periódica da disponibilidade (`monitoramento.yml`).

**e) Como o monitoramento contribui para melhorar a disponibilidade da aplicação?**
O endpoint `/status` e o `/actuator/health` permitem saber rapidamente se a API está no ar. A Railway usa o `/status` como health check: se a nova versão não responder, ela não substitui a versão que está funcionando, e a política de reinício sobe a aplicação de novo se ela cair. O workflow de monitoramento avisa (fica vermelho no GitHub) quando a API para de responder. Assim o problema é percebido pela equipe antes dos clientes e o tempo fora do ar diminui.

**f) Quais problemas poderiam ocorrer se o deploy continuasse sendo manual?**
Erros humanos (copiar o arquivo errado, esquecer uma configuração, subir uma versão sem testar), demora para colocar correções no ar, diferença entre o ambiente de teste e o de produção, falta de registro de qual versão está publicada e dificuldade para voltar à versão anterior quando algo dá errado. Também dependeria de uma pessoa específica saber fazer o processo.

**g) Como a equipe poderia melhorar o processo DevOps em uma próxima versão?**
- Trocar os arquivos JSON por um banco de dados (PostgreSQL da própria Railway), porque o disco do container é apagado a cada novo deploy.
- Proteger a branch `main` no GitHub exigindo pull request revisado e pipeline aprovado antes do merge.
- Criar um ambiente de homologação (staging) na Railway ligado à `develop`.
- Medir a cobertura de testes com JaCoCo e adicionar análise de código (SonarCloud).
- Publicar a imagem Docker em um registry (GitHub Container Registry) com o número da versão.
- Documentar a API com Swagger/OpenAPI.
- Monitoramento mais completo com métricas (Prometheus/Grafana) e alertas por e-mail ou Discord.
- Autenticação nos endpoints de cadastro, alteração e exclusão.

## 8. Análise dos resultados

- Todos os requisitos funcionais (RF01 a RF05) e os endpoints pedidos foram implementados e testados.
- Os 30 testes automatizados passaram localmente e no GitHub Actions.
- Problemas encontrados durante o desenvolvimento:
  - **Porta na Railway:** a Railway define a porta pela variável `PORT`. Foi resolvido com `server.port=${PORT:8080}` no `application.properties`.
  - **Acentos no terminal do Windows:** ao testar com `curl` no terminal, o JSON com acentos chegava com outra codificação e a API respondia 400. No Thunder Client e no painel web, que enviam UTF-8, funcionou normalmente; o erro mostrou que a validação de JSON mal formatado estava funcionando.
  - **Dados de teste:** os testes gravam os arquivos em uma pasta temporária, para não misturar com os dados reais da aplicação.
- Limitação conhecida: na Railway os arquivos JSON ficam no disco do container, então os dados cadastrados voltam aos dados de exemplo a cada novo deploy (pode ser resolvido com um Volume da Railway montado em `/app/dados` ou com banco de dados).

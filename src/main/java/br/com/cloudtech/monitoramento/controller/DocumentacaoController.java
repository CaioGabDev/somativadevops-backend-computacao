package br.com.cloudtech.monitoramento.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lista os endpoints disponiveis na aplicacao.
 */
@RestController
public class DocumentacaoController {

    private static final List<String[]> ENDPOINTS = List.of(
            new String[] {"GET", "/", "Página inicial"},
            new String[] {"GET", "/status", "Status da aplicação"},
            new String[] {"GET", "/versao", "Versão da aplicação"},
            new String[] {"GET", "/documentacao", "Documentação dos endpoints"},
            new String[] {"GET", "/maquinas", "Listar máquinas (filtros opcionais ?status= e ?setor=)"},
            new String[] {"GET", "/maquinas/{id}", "Consultar máquina pelo id"},
            new String[] {"POST", "/maquinas/cadastro", "Cadastrar máquina"},
            new String[] {"PUT", "/maquinas/{id}", "Atualizar máquina"},
            new String[] {"DELETE", "/maquinas/{id}", "Excluir máquina"},
            new String[] {"GET", "/maquinas/{id}/historico", "Histórico de produção e consumo da máquina"},
            new String[] {"GET", "/producao", "Consultar registros de produção (filtro opcional ?maquinaId=)"},
            new String[] {"GET", "/producao/{id}", "Consultar registro de produção pelo id"},
            new String[] {"GET", "/producao/resumo", "Resumo de produção e consumo por máquina"},
            new String[] {"POST", "/producao", "Registrar dados de produção"},
            new String[] {"PUT", "/producao/{id}", "Atualizar registro de produção"},
            new String[] {"DELETE", "/producao/{id}", "Excluir registro de produção"},
            new String[] {"GET", "/livros", "Listar livros"},
            new String[] {"GET", "/livros/{id}", "Consultar livro pelo id"},
            new String[] {"POST", "/livros/cadastrar", "Cadastrar livro"},
            new String[] {"PUT", "/livros/alterar/{id}", "Alterar livro"},
            new String[] {"DELETE", "/livros/{id}", "Excluir livro"},
            new String[] {"GET", "/actuator/health", "Saúde da aplicação (monitoramento)"},
            new String[] {"GET", "/painel.html", "Painel web simples com tabela e formulários"});

    @GetMapping("/documentacao")
    public Map<String, Object> documentacao() {
        List<String> caminhos = ENDPOINTS.stream().map(e -> e[1]).distinct().toList();
        List<Map<String, String>> detalhes = ENDPOINTS.stream().map(e -> {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("metodo", e[0]);
            item.put("endpoint", e[1]);
            item.put("descricao", e[2]);
            return item;
        }).toList();

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("endpoints", caminhos);
        resposta.put("detalhes", detalhes);
        return resposta;
    }
}

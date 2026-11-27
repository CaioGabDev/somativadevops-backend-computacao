package br.com.cloudtech.monitoramento.controller;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints gerais da aplicacao: pagina inicial, status (RF05) e versao.
 */
@RestController
public class HomeController {

    @Value("${app.nome}")
    private String nomeAplicacao;

    @Value("${app.versao}")
    private String versao;

    @GetMapping("/")
    public Map<String, Object> paginaInicial() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("mensagem", "Bem-vindo ao sistema de monitoramento de máquinas industriais da CloudTech Solutions");
        resposta.put("aplicacao", nomeAplicacao);
        resposta.put("versao", versao);
        resposta.put("modulos", List.of("Monitoramento de máquinas", "Registro de produção", "Biblioteca"));
        resposta.put("documentacao", "/documentacao");
        return resposta;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("status", "online");
        resposta.put("mensagem", "Aplicação de monitoramento em execução");
        resposta.put("dataHora", LocalDateTime.now().withNano(0).toString());
        return resposta;
    }

    @GetMapping("/versao")
    public Map<String, Object> versao() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("aplicacao", nomeAplicacao);
        resposta.put("versao", versao);
        resposta.put("java", System.getProperty("java.version"));
        return resposta;
    }
}

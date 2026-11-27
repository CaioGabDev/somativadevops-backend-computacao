package br.com.cloudtech.monitoramento.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import br.com.cloudtech.monitoramento.TesteBase;

class HomeControllerTest extends TesteBase {

    @Test
    @DisplayName("GET / deve responder a página inicial com HTTP 200")
    void paginaInicialRespondeCorretamente() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensagem", containsString("Bem-vindo")));
    }

    @Test
    @DisplayName("GET /status deve retornar aplicação online com HTTP 200")
    void statusRetornaOnline() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"))
                .andExpect(jsonPath("$.mensagem").value("Aplicação de monitoramento em execução"));
    }

    @Test
    @DisplayName("GET /versao deve retornar a versão da aplicação")
    void versaoRetornaVersao() throws Exception {
        mockMvc.perform(get("/versao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").value("1.0.0"));
    }

    @Test
    @DisplayName("GET /documentacao deve listar os endpoints")
    void documentacaoListaEndpoints() throws Exception {
        mockMvc.perform(get("/documentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endpoints", hasItems("/", "/status", "/maquinas", "/maquinas/cadastro",
                        "/producao", "/versao", "/livros", "/livros/cadastrar", "/livros/alterar/{id}",
                        "/livros/{id}", "/documentacao")));
    }

    @Test
    @DisplayName("GET /painel.html deve abrir o painel web")
    void painelWebAbre() throws Exception {
        mockMvc.perform(get("/painel.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CloudTech Solutions")));
    }

    @Test
    @DisplayName("Endpoint inexistente deve retornar HTTP 404")
    void endpointInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/nao-existe"))
                .andExpect(status().isNotFound());
    }
}

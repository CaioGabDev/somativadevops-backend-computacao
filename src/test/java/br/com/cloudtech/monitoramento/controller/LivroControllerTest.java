package br.com.cloudtech.monitoramento.controller;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import br.com.cloudtech.monitoramento.TesteBase;

class LivroControllerTest extends TesteBase {

    private static final String LIVRO_JSON = """
            {
              "titulo": "Banco de Dados para Iniciantes",
              "autor": "Maria Souza",
              "editora": "EduTech",
              "ano": 2023,
              "categoria": "Informática",
              "status": "Disponível"
            }
            """;

    private long cadastrarLivro() throws Exception {
        String resposta = mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIVRO_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idDaResposta(resposta);
    }

    @Test
    @DisplayName("GET /livros deve retornar a lista de livros (HTTP 200)")
    void listaLivros() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)));
    }

    @Test
    @DisplayName("POST /livros/cadastrar deve cadastrar um livro (HTTP 201)")
    void cadastraLivro() throws Exception {
        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIVRO_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Banco de Dados para Iniciantes"))
                .andExpect(jsonPath("$.status").value("Disponível"));
    }

    @Test
    @DisplayName("GET /livros/{id} deve retornar os dados do livro")
    void consultaLivroPorId() throws Exception {
        long id = cadastrarLivro();

        mockMvc.perform(get("/livros/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.autor").value("Maria Souza"));
    }

    @Test
    @DisplayName("PUT /livros/alterar/{id} deve atualizar o livro (HTTP 200)")
    void alteraLivro() throws Exception {
        long id = cadastrarLivro();

        mockMvc.perform(put("/livros/alterar/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Banco de Dados Essencial",
                                  "autor": "Maria Souza",
                                  "editora": "EduTech",
                                  "ano": 2024,
                                  "categoria": "Banco de Dados",
                                  "status": "Emprestado"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
                .andExpect(jsonPath("$.ano").value(2024))
                .andExpect(jsonPath("$.status").value("Emprestado"));
    }

    @Test
    @DisplayName("GET /livros/{id} com id não cadastrado deve retornar HTTP 404")
    void livroInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/livros/{id}", 99999))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /livros/cadastrar com status inválido deve retornar HTTP 400")
    void livroComStatusInvalido() throws Exception {
        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIVRO_JSON.replace("Disponível", "Perdido")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.status").exists());
    }
}

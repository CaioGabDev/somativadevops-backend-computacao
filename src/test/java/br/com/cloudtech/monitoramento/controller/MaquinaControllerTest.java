package br.com.cloudtech.monitoramento.controller;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import br.com.cloudtech.monitoramento.TesteBase;

class MaquinaControllerTest extends TesteBase {

    private static final String MAQUINA_JSON = """
            {
              "nome": "Máquina CNC 01",
              "tipo": "CNC",
              "setor": "Usinagem",
              "status": "em operação"
            }
            """;

    private long cadastrarMaquina(String json) throws Exception {
        String resposta = mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idDaResposta(resposta);
    }

    @Test
    @DisplayName("POST /maquinas/cadastro deve cadastrar máquina com nome, tipo, setor e status (HTTP 201)")
    void cadastraMaquina() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MAQUINA_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Máquina CNC 01"))
                .andExpect(jsonPath("$.tipo").value("CNC"))
                .andExpect(jsonPath("$.setor").value("Usinagem"))
                .andExpect(jsonPath("$.status").value("em operação"));
    }

    @Test
    @DisplayName("GET /maquinas deve listar as máquinas cadastradas (HTTP 200)")
    void listaMaquinas() throws Exception {
        long id = cadastrarMaquina(MAQUINA_JSON);

        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[*].id", hasItem((int) id)));
    }

    @Test
    @DisplayName("GET /maquinas?status= deve filtrar pelo status")
    void filtraMaquinasPorStatus() throws Exception {
        cadastrarMaquina("""
                {"nome": "Torno 05", "tipo": "Torno", "setor": "Usinagem", "status": "parada"}
                """);

        mockMvc.perform(get("/maquinas").param("status", "parada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].status", everyItem(is("parada"))));
    }

    @Test
    @DisplayName("GET /maquinas/{id} deve retornar a máquina pelo id")
    void buscaMaquinaPorId() throws Exception {
        long id = cadastrarMaquina(MAQUINA_JSON);

        mockMvc.perform(get("/maquinas/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nome").value("Máquina CNC 01"));
    }

    @Test
    @DisplayName("GET /maquinas/{id} com id inexistente deve retornar HTTP 404")
    void maquinaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/maquinas/{id}", 99999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("PUT /maquinas/{id} deve atualizar a máquina (HTTP 200)")
    void atualizaMaquina() throws Exception {
        long id = cadastrarMaquina(MAQUINA_JSON);

        mockMvc.perform(put("/maquinas/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em manutenção"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("em manutenção"));

        mockMvc.perform(get("/maquinas/{id}", id))
                .andExpect(jsonPath("$.status").value("em manutenção"));
    }

    @Test
    @DisplayName("DELETE /maquinas/{id} deve excluir a máquina (HTTP 200) e depois retornar 404")
    void excluiMaquina() throws Exception {
        long id = cadastrarMaquina(MAQUINA_JSON);

        mockMvc.perform(delete("/maquinas/{id}", id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/maquinas/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /maquinas/cadastro sem campos obrigatórios deve retornar HTTP 400")
    void cadastroInvalidoRetorna400() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "", "tipo": "CNC"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.setor").exists())
                .andExpect(jsonPath("$.campos.status").exists());
    }

    @Test
    @DisplayName("GET /maquinas/{id}/historico deve somar produção e consumo")
    void historicoDaMaquina() throws Exception {
        long id = cadastrarMaquina(MAQUINA_JSON);
        for (String corpo : new String[] {
                "{\"maquinaId\": " + id + ", \"consumoKw\": 12.5, \"horarioAcionamento\": \"08:30\", \"pecasProduzidas\": 150}",
                "{\"maquinaId\": " + id + ", \"consumoKw\": 7.5, \"horarioAcionamento\": \"14:00\", \"pecasProduzidas\": 50}"}) {
            mockMvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON).content(corpo))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/maquinas/{id}/historico", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRegistros").value(2))
                .andExpect(jsonPath("$.consumoTotalKw").value(20.0))
                .andExpect(jsonPath("$.mediaConsumoKw").value(10.0))
                .andExpect(jsonPath("$.totalPecasProduzidas").value(200));
    }
}

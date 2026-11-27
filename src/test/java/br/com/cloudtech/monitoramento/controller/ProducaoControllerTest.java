package br.com.cloudtech.monitoramento.controller;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import br.com.cloudtech.monitoramento.TesteBase;

class ProducaoControllerTest extends TesteBase {

    private long maquinaId;

    @BeforeEach
    void cadastrarMaquina() throws Exception {
        String resposta = mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Prensa 07", "tipo": "Prensa", "setor": "Estamparia", "status": "em operação"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        maquinaId = idDaResposta(resposta);
    }

    private String producaoJson(double consumo, String horario, int pecas) {
        return """
                {"maquinaId": %d, "consumoKw": %s, "horarioAcionamento": "%s", "pecasProduzidas": %d}
                """.formatted(maquinaId, consumo, horario, pecas);
    }

    @Test
    @DisplayName("POST /producao deve registrar consumo, horário e peças produzidas (HTTP 201)")
    void registraProducao() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson(12.5, "08:30", 150)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.maquinaId").value(maquinaId))
                .andExpect(jsonPath("$.consumoKw").value(12.5))
                .andExpect(jsonPath("$.horarioAcionamento").value("08:30"))
                .andExpect(jsonPath("$.pecasProduzidas").value(150))
                .andExpect(jsonPath("$.dataRegistro").exists());
    }

    @Test
    @DisplayName("GET /producao deve consultar os dados de produção (HTTP 200)")
    void consultaProducao() throws Exception {
        mockMvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON)
                .content(producaoJson(10.0, "09:00", 100)));

        mockMvc.perform(get("/producao").param("maquinaId", String.valueOf(maquinaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[*].maquinaId", everyItem(is((int) maquinaId))));
    }

    @Test
    @DisplayName("POST /producao para máquina inexistente deve retornar HTTP 404")
    void producaoDeMaquinaInexistente() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maquinaId": 99999, "consumoKw": 5.0, "horarioAcionamento": "10:00", "pecasProduzidas": 10}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /producao com horário inválido e valores negativos deve retornar HTTP 400")
    void producaoInvalida() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson(-1.0, "25:99", -5)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.consumoKw").exists())
                .andExpect(jsonPath("$.campos.horarioAcionamento").exists())
                .andExpect(jsonPath("$.campos.pecasProduzidas").exists());
    }

    @Test
    @DisplayName("PUT e DELETE /producao/{id} devem atualizar e excluir o registro")
    void atualizaEExcluiProducao() throws Exception {
        String resposta = mockMvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson(12.5, "08:30", 150)))
                .andReturn().getResponse().getContentAsString();
        long id = idDaResposta(resposta);

        mockMvc.perform(put("/producao/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson(15.0, "08:45", 180)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consumoKw").value(15.0))
                .andExpect(jsonPath("$.pecasProduzidas").value(180));

        mockMvc.perform(delete("/producao/{id}", id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/producao/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /producao/resumo deve retornar o resumo por máquina")
    void resumoDeProducao() throws Exception {
        mockMvc.perform(get("/producao/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}

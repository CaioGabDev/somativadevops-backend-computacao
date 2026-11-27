package br.com.cloudtech.monitoramento;

import java.io.IOException;
import java.nio.file.Files;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Configuracao comum dos testes: sobe a aplicacao com MockMvc e grava os
 * arquivos de dados em uma pasta temporaria, sem mexer na pasta "dados" real.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class TesteBase {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @DynamicPropertySource
    static void pastaDeDados(DynamicPropertyRegistry registry) throws IOException {
        String pasta = Files.createTempDirectory("dados-teste").toString();
        registry.add("app.dados.diretorio", () -> pasta);
    }

    /** Le o campo "id" do JSON retornado por um cadastro. */
    protected long idDaResposta(String json) throws Exception {
        return objectMapper.readTree(json).get("id").asLong();
    }
}

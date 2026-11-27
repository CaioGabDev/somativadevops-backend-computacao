package br.com.cloudtech.monitoramento.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import br.com.cloudtech.monitoramento.models.Maquina;

/**
 * Verifica a leitura e a escrita dos dados no arquivo JSON.
 */
class RepositorioArquivoJsonTest {

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @TempDir
    Path pasta;

    @Test
    void criaArquivoComDadosIniciais() {
        MaquinaRepository repositorio = new MaquinaRepository(pasta.toString(), objectMapper);

        assertThat(Files.exists(pasta.resolve("maquinas.json"))).isTrue();
        assertThat(repositorio.listar()).hasSize(3);
    }

    @Test
    void dadosGravadosSaoLidosNovamenteAoReiniciar() {
        MaquinaRepository primeiro = new MaquinaRepository(pasta.toString(), objectMapper);
        Maquina salva = primeiro.salvar(new Maquina(null, "Robô de Solda 03", "Robô", "Soldagem", "em operação"));
        primeiro.remover(1L);

        // simula a aplicacao sendo reiniciada: um novo repositorio le o mesmo arquivo
        MaquinaRepository segundo = new MaquinaRepository(pasta.toString(), objectMapper);

        assertThat(segundo.listar()).hasSize(3);
        assertThat(segundo.buscarPorId(1L)).isEmpty();
        assertThat(segundo.buscarPorId(salva.getId()))
                .hasValueSatisfying(m -> assertThat(m.getNome()).isEqualTo("Robô de Solda 03"));

        // o proximo id continua a sequencia
        Maquina nova = segundo.salvar(new Maquina(null, "Esteira 01", "Esteira", "Expedição", "parada"));
        assertThat(nova.getId()).isEqualTo(salva.getId() + 1);
    }
}

package br.com.cloudtech.monitoramento.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.cloudtech.monitoramento.models.Producao;

@Repository
public class ProducaoRepository extends RepositorioArquivoJson<Producao> {

    public ProducaoRepository(@Value("${app.dados.diretorio}") String diretorio, ObjectMapper objectMapper) {
        super(diretorio, "producao.json", Producao.class, objectMapper);
    }

    public List<Producao> listarPorMaquina(Long maquinaId) {
        return listar().stream().filter(p -> p.getMaquinaId().equals(maquinaId)).toList();
    }

    @Override
    protected List<Producao> dadosIniciais() {
        LocalDate hoje = LocalDate.now();
        return List.of(
                new Producao(1L, 1L, 12.5, "08:30", 150, hoje),
                new Producao(2L, 1L, 11.8, "13:00", 140, hoje),
                new Producao(3L, 2L, 20.0, "07:45", 300, hoje));
    }
}

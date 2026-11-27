package br.com.cloudtech.monitoramento.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.cloudtech.monitoramento.models.Maquina;

@Repository
public class MaquinaRepository extends RepositorioArquivoJson<Maquina> {

    public MaquinaRepository(@Value("${app.dados.diretorio}") String diretorio, ObjectMapper objectMapper) {
        super(diretorio, "maquinas.json", Maquina.class, objectMapper);
    }

    @Override
    protected List<Maquina> dadosIniciais() {
        return List.of(
                new Maquina(1L, "Máquina CNC 01", "CNC", "Usinagem", "em operação"),
                new Maquina(2L, "Prensa Hidráulica 01", "Prensa", "Estamparia", "parada"),
                new Maquina(3L, "Injetora 02", "Injetora", "Plásticos", "em manutenção"));
    }
}

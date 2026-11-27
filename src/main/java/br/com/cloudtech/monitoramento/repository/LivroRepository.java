package br.com.cloudtech.monitoramento.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.cloudtech.monitoramento.models.Livro;

@Repository
public class LivroRepository extends RepositorioArquivoJson<Livro> {

    public LivroRepository(@Value("${app.dados.diretorio}") String diretorio, ObjectMapper objectMapper) {
        super(diretorio, "livros.json", Livro.class, objectMapper);
    }

    @Override
    protected List<Livro> dadosIniciais() {
        return List.of(
                new Livro(1L, "Introdução à Programação", "João Silva", "Tech Books", 2022, "Tecnologia", "Disponível"),
                new Livro(2L, "Redes de Computadores", "Carlos Mendes", "Net Books", 2021, "Redes", "Disponível"));
    }
}

package br.com.cloudtech.monitoramento.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.cloudtech.monitoramento.models.Identificavel;

/**
 * Repositorio generico que mantem os registros em memoria e grava tudo
 * em um arquivo JSON a cada alteracao. Ao iniciar, os dados sao lidos do arquivo.
 * Se o arquivo ainda nao existir, sao carregados os dados iniciais.
 */
public abstract class RepositorioArquivoJson<T extends Identificavel> {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private final Path arquivo;
    private final ObjectMapper objectMapper;
    private final JavaType tipoLista;
    private final List<T> itens = new ArrayList<>();
    private final AtomicLong sequencia = new AtomicLong(0);

    protected RepositorioArquivoJson(String diretorio, String nomeArquivo, Class<T> classe, ObjectMapper objectMapper) {
        this.arquivo = Path.of(diretorio).resolve(nomeArquivo);
        this.objectMapper = objectMapper;
        this.tipoLista = objectMapper.getTypeFactory().constructCollectionType(List.class, classe);
        carregar();
    }

    /** Dados usados quando o arquivo ainda nao existe. */
    protected abstract List<T> dadosIniciais();

    public synchronized List<T> listar() {
        return Collections.unmodifiableList(new ArrayList<>(itens));
    }

    public synchronized Optional<T> buscarPorId(Long id) {
        return itens.stream().filter(item -> item.getId().equals(id)).findFirst();
    }

    public synchronized T salvar(T item) {
        item.setId(sequencia.incrementAndGet());
        itens.add(item);
        gravar();
        return item;
    }

    public synchronized Optional<T> atualizar(Long id, T novo) {
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getId().equals(id)) {
                novo.setId(id);
                itens.set(i, novo);
                gravar();
                return Optional.of(novo);
            }
        }
        return Optional.empty();
    }

    public synchronized boolean remover(Long id) {
        boolean removido = itens.removeIf(item -> item.getId().equals(id));
        if (removido) {
            gravar();
        }
        return removido;
    }

    public synchronized int removerSe(java.util.function.Predicate<T> condicao) {
        int antes = itens.size();
        itens.removeIf(condicao);
        int removidos = antes - itens.size();
        if (removidos > 0) {
            gravar();
        }
        return removidos;
    }

    private void carregar() {
        try {
            if (Files.exists(arquivo)) {
                List<T> lidos = objectMapper.readValue(arquivo.toFile(), tipoLista);
                itens.addAll(lidos);
                log.info("{} registro(s) carregado(s) de {}", lidos.size(), arquivo.toAbsolutePath());
            } else {
                itens.addAll(dadosIniciais());
                log.info("Arquivo {} nao encontrado, usando dados iniciais", arquivo.toAbsolutePath());
            }
            long maiorId = itens.stream().mapToLong(Identificavel::getId).max().orElse(0);
            sequencia.set(maiorId);
            gravar();
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler o arquivo " + arquivo, e);
        }
    }

    private void gravar() {
        try {
            Files.createDirectories(arquivo.toAbsolutePath().getParent());
            // grava primeiro em um arquivo temporario para nao corromper os dados se algo falhar
            Path temporario = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temporario.toFile(), itens);
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao gravar o arquivo " + arquivo, e);
        }
    }
}

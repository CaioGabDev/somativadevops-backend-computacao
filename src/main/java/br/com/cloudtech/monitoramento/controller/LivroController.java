package br.com.cloudtech.monitoramento.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cloudtech.monitoramento.exception.RecursoNaoEncontradoException;
import br.com.cloudtech.monitoramento.models.Livro;
import br.com.cloudtech.monitoramento.repository.LivroRepository;
import jakarta.validation.Valid;

/**
 * Gerenciamento do acervo de livros da biblioteca.
 */
@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository livroRepository;

    public LivroController(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    @GetMapping
    public List<Livro> listar() {
        return livroRepository.listar();
    }

    @GetMapping("/{id}")
    public Livro buscar(@PathVariable Long id) {
        return livroRepository.buscarPorId(id).orElseThrow(() -> naoEncontrado(id));
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<Livro> cadastrar(@Valid @RequestBody Livro livro) {
        Livro salvo = livroRepository.salvar(livro);
        return ResponseEntity.created(URI.create("/livros/" + salvo.getId())).body(salvo);
    }

    @PutMapping("/alterar/{id}")
    public Livro alterar(@PathVariable Long id, @Valid @RequestBody Livro livro) {
        return livroRepository.atualizar(id, livro).orElseThrow(() -> naoEncontrado(id));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> excluir(@PathVariable Long id) {
        if (!livroRepository.remover(id)) {
            throw naoEncontrado(id);
        }
        return Map.of("mensagem", "Livro " + id + " removido com sucesso");
    }

    private RecursoNaoEncontradoException naoEncontrado(Long id) {
        return new RecursoNaoEncontradoException("Livro com id " + id + " não encontrado");
    }
}

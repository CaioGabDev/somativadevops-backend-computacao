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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.cloudtech.monitoramento.exception.RecursoNaoEncontradoException;
import br.com.cloudtech.monitoramento.models.Maquina;
import br.com.cloudtech.monitoramento.repository.MaquinaRepository;
import jakarta.validation.Valid;

/**
 * CRUD das maquinas industriais (RF01 e RF03).
 */
@RestController
@RequestMapping("/maquinas")
public class MaquinaController {

    private final MaquinaRepository maquinaRepository;

    public MaquinaController(MaquinaRepository maquinaRepository) {
        this.maquinaRepository = maquinaRepository;
    }

    // RF03 - lista as maquinas, com filtro opcional por status ou setor
    @GetMapping
    public List<Maquina> listar(@RequestParam(required = false) String status,
                                @RequestParam(required = false) String setor) {
        return maquinaRepository.listar().stream()
                .filter(m -> status == null || m.getStatus().equalsIgnoreCase(status))
                .filter(m -> setor == null || m.getSetor().equalsIgnoreCase(setor))
                .toList();
    }

    @GetMapping("/{id}")
    public Maquina buscar(@PathVariable Long id) {
        return maquinaRepository.buscarPorId(id).orElseThrow(() -> naoEncontrada(id));
    }

    // RF01 - cadastro de maquina
    @PostMapping("/cadastro")
    public ResponseEntity<Maquina> cadastrar(@Valid @RequestBody Maquina maquina) {
        Maquina salva = maquinaRepository.salvar(maquina);
        return ResponseEntity.created(URI.create("/maquinas/" + salva.getId())).body(salva);
    }

    @PutMapping("/{id}")
    public Maquina atualizar(@PathVariable Long id, @Valid @RequestBody Maquina maquina) {
        return maquinaRepository.atualizar(id, maquina)
                .orElseThrow(() -> naoEncontrada(id));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> excluir(@PathVariable Long id) {
        if (!maquinaRepository.remover(id)) {
            throw naoEncontrada(id);
        }
        return Map.of("mensagem", "Máquina " + id + " removida com sucesso");
    }

    private RecursoNaoEncontradoException naoEncontrada(Long id) {
        return new RecursoNaoEncontradoException("Máquina com id " + id + " não encontrada");
    }
}

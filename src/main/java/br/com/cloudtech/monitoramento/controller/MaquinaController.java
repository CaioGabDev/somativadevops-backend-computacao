package br.com.cloudtech.monitoramento.controller;

import java.net.URI;
import java.util.LinkedHashMap;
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
import br.com.cloudtech.monitoramento.models.Producao;
import br.com.cloudtech.monitoramento.repository.MaquinaRepository;
import br.com.cloudtech.monitoramento.repository.ProducaoRepository;
import jakarta.validation.Valid;

/**
 * CRUD das maquinas industriais (RF01 e RF03) e historico basico de producao.
 */
@RestController
@RequestMapping("/maquinas")
public class MaquinaController {

    private final MaquinaRepository maquinaRepository;
    private final ProducaoRepository producaoRepository;

    public MaquinaController(MaquinaRepository maquinaRepository, ProducaoRepository producaoRepository) {
        this.maquinaRepository = maquinaRepository;
        this.producaoRepository = producaoRepository;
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
        return buscarOuFalhar(id);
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
    public Map<String, Object> excluir(@PathVariable Long id) {
        if (!maquinaRepository.remover(id)) {
            throw naoEncontrada(id);
        }
        // os registros de producao da maquina removida tambem sao apagados
        int registros = producaoRepository.removerSe(p -> p.getMaquinaId().equals(id));

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("mensagem", "Máquina " + id + " removida com sucesso");
        resposta.put("registrosDeProducaoRemovidos", registros);
        return resposta;
    }

    // Historico basico de producao e consumo da maquina
    @GetMapping("/{id}/historico")
    public Map<String, Object> historico(@PathVariable Long id) {
        Maquina maquina = buscarOuFalhar(id);
        List<Producao> registros = producaoRepository.listarPorMaquina(id);

        double consumoTotal = registros.stream().mapToDouble(Producao::getConsumoKw).sum();
        int pecasTotal = registros.stream().mapToInt(Producao::getPecasProduzidas).sum();

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("maquina", maquina);
        resposta.put("totalRegistros", registros.size());
        resposta.put("consumoTotalKw", arredondar(consumoTotal));
        resposta.put("mediaConsumoKw", registros.isEmpty() ? 0 : arredondar(consumoTotal / registros.size()));
        resposta.put("totalPecasProduzidas", pecasTotal);
        resposta.put("pecasPorKw", consumoTotal == 0 ? 0 : arredondar(pecasTotal / consumoTotal));
        resposta.put("registros", registros);
        return resposta;
    }

    private Maquina buscarOuFalhar(Long id) {
        return maquinaRepository.buscarPorId(id).orElseThrow(() -> naoEncontrada(id));
    }

    private RecursoNaoEncontradoException naoEncontrada(Long id) {
        return new RecursoNaoEncontradoException("Máquina com id " + id + " não encontrada");
    }

    private double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}

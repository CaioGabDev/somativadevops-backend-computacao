package br.com.cloudtech.monitoramento.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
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
 * Registro e consulta dos dados de producao e consumo (RF02 e RF04).
 */
@RestController
@RequestMapping("/producao")
public class ProducaoController {

    private final ProducaoRepository producaoRepository;
    private final MaquinaRepository maquinaRepository;

    public ProducaoController(ProducaoRepository producaoRepository, MaquinaRepository maquinaRepository) {
        this.producaoRepository = producaoRepository;
        this.maquinaRepository = maquinaRepository;
    }

    // RF04 - consulta dos dados de producao (filtro opcional por maquina)
    @GetMapping
    public List<Producao> listar(@RequestParam(required = false) Long maquinaId) {
        if (maquinaId != null) {
            return producaoRepository.listarPorMaquina(maquinaId);
        }
        return producaoRepository.listar();
    }

    @GetMapping("/{id}")
    public Producao buscar(@PathVariable Long id) {
        return producaoRepository.buscarPorId(id).orElseThrow(() -> naoEncontrado(id));
    }

    // RF02 - registro de dados de producao
    @PostMapping
    public ResponseEntity<Producao> registrar(@Valid @RequestBody Producao producao) {
        validarMaquina(producao.getMaquinaId());
        if (producao.getDataRegistro() == null) {
            producao.setDataRegistro(LocalDate.now());
        }
        Producao salva = producaoRepository.salvar(producao);
        return ResponseEntity.created(URI.create("/producao/" + salva.getId())).body(salva);
    }

    @PutMapping("/{id}")
    public Producao atualizar(@PathVariable Long id, @Valid @RequestBody Producao producao) {
        Producao atual = buscar(id);
        validarMaquina(producao.getMaquinaId());
        if (producao.getDataRegistro() == null) {
            producao.setDataRegistro(atual.getDataRegistro());
        }
        return producaoRepository.atualizar(id, producao).orElseThrow(() -> naoEncontrado(id));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> excluir(@PathVariable Long id) {
        if (!producaoRepository.remover(id)) {
            throw naoEncontrado(id);
        }
        return Map.of("mensagem", "Registro de produção " + id + " removido com sucesso");
    }

    // Resumo de producao e consumo de todas as maquinas
    @GetMapping("/resumo")
    public List<Map<String, Object>> resumo() {
        List<Map<String, Object>> resumo = new ArrayList<>();
        for (Maquina maquina : maquinaRepository.listar()) {
            List<Producao> registros = producaoRepository.listarPorMaquina(maquina.getId());
            double consumo = registros.stream().mapToDouble(Producao::getConsumoKw).sum();
            int pecas = registros.stream().mapToInt(Producao::getPecasProduzidas).sum();

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("maquinaId", maquina.getId());
            item.put("nome", maquina.getNome());
            item.put("status", maquina.getStatus());
            item.put("totalRegistros", registros.size());
            item.put("consumoTotalKw", Math.round(consumo * 100.0) / 100.0);
            item.put("totalPecasProduzidas", pecas);
            resumo.add(item);
        }
        return resumo;
    }

    private void validarMaquina(Long maquinaId) {
        if (maquinaRepository.buscarPorId(maquinaId).isEmpty()) {
            throw new RecursoNaoEncontradoException("Máquina com id " + maquinaId + " não encontrada");
        }
    }

    private RecursoNaoEncontradoException naoEncontrado(Long id) {
        return new RecursoNaoEncontradoException("Registro de produção com id " + id + " não encontrado");
    }
}

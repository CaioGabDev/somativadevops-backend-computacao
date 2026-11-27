package br.com.cloudtech.monitoramento.models;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Registro de producao e consumo de uma maquina (RF02).
 */
public class Producao implements Identificavel {

    private Long id;

    @NotNull(message = "O id da máquina (maquinaId) é obrigatório")
    private Long maquinaId;

    @NotNull(message = "O consumo em kW é obrigatório")
    @PositiveOrZero(message = "O consumo em kW não pode ser negativo")
    private Double consumoKw;

    @NotBlank(message = "O horário de acionamento é obrigatório")
    @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$", message = "O horário deve estar no formato HH:mm (ex: 08:30)")
    private String horarioAcionamento;

    @NotNull(message = "A quantidade de peças produzidas é obrigatória")
    @PositiveOrZero(message = "A quantidade de peças não pode ser negativa")
    private Integer pecasProduzidas;

    private LocalDate dataRegistro;

    public Producao() {
    }

    public Producao(Long id, Long maquinaId, Double consumoKw, String horarioAcionamento,
                    Integer pecasProduzidas, LocalDate dataRegistro) {
        this.id = id;
        this.maquinaId = maquinaId;
        this.consumoKw = consumoKw;
        this.horarioAcionamento = horarioAcionamento;
        this.pecasProduzidas = pecasProduzidas;
        this.dataRegistro = dataRegistro;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public Long getMaquinaId() {
        return maquinaId;
    }

    public void setMaquinaId(Long maquinaId) {
        this.maquinaId = maquinaId;
    }

    public Double getConsumoKw() {
        return consumoKw;
    }

    public void setConsumoKw(Double consumoKw) {
        this.consumoKw = consumoKw;
    }

    public String getHorarioAcionamento() {
        return horarioAcionamento;
    }

    public void setHorarioAcionamento(String horarioAcionamento) {
        this.horarioAcionamento = horarioAcionamento;
    }

    public Integer getPecasProduzidas() {
        return pecasProduzidas;
    }

    public void setPecasProduzidas(Integer pecasProduzidas) {
        this.pecasProduzidas = pecasProduzidas;
    }

    public LocalDate getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(LocalDate dataRegistro) {
        this.dataRegistro = dataRegistro;
    }
}

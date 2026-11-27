package br.com.cloudtech.monitoramento.models;

/**
 * Contrato simples para os models que possuem um id gerado pelo sistema.
 */
public interface Identificavel {

    Long getId();

    void setId(Long id);
}

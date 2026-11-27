package br.com.cloudtech.monitoramento;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MonitoramentoApplicationTests extends TesteBase {

    @Test
    void contextoDaAplicacaoCarrega() {
        assertThat(mockMvc).isNotNull();
    }
}

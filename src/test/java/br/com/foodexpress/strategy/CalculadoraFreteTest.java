package br.com.foodexpress.strategy;

import br.com.foodexpress.config.ConfiguracoesFoodExpress;
import br.com.foodexpress.exception.RegraDeNegocioException;
import br.com.foodexpress.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Teste do padrão STRATEGY: o contexto escolhe o algoritmo pelo nome. Sem Spring, roda em milissegundos. */
class CalculadoraFreteTest {

    private final ConfiguracoesFoodExpress config = new ConfiguracoesFoodExpress();
    private final CalculadoraFrete calculadora = new CalculadoraFrete(Map.of(
            "MOTO", new FreteMotoStrategy(config),
            "BICICLETA", new FreteBicicletaStrategy(config),
            "RETIRADA", new FreteRetiradaStrategy()));

    @Test
    void motoCobraBasePorKm() {
        // 5,00 + 2,00 x 3,5 km = 12,00
        assertThat(calculadora.calcular("MOTO", new BigDecimal("70.00"), new BigDecimal("3.5")))
                .isEqualByComparingTo("12.00");
    }

    @Test
    void motoGratisAcimaDe120() {
        assertThat(calculadora.calcular("MOTO", new BigDecimal("120.00"), new BigDecimal("10")))
                .isEqualByComparingTo("0.00");
    }

    @Test
    void bicicletaTemTaxaFixa() {
        assertThat(calculadora.calcular("BICICLETA", new BigDecimal("40.00"), new BigDecimal("4")))
                .isEqualByComparingTo("5.00");
    }

    @Test
    void bicicletaRecusaDistanciaMaiorQueOLimite() {
        assertThatThrownBy(() -> calculadora.calcular("BICICLETA", new BigDecimal("40.00"), new BigDecimal("8")))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void retiradaNaoCobraNada() {
        assertThat(calculadora.calcular("retirada", new BigDecimal("40.00"), new BigDecimal("8")))
                .isEqualByComparingTo("0.00");
    }

    @Test
    void semModalUsaMotoComoPadrao() {
        assertThat(calculadora.calcular(null, new BigDecimal("50.00"), new BigDecimal("1")))
                .isEqualByComparingTo("7.00");
    }

    @Test
    void modalInvalidoLanca404() {
        assertThatThrownBy(() -> calculadora.calcular("DRONE", BigDecimal.TEN, BigDecimal.ONE))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

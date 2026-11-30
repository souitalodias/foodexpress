package br.com.foodexpress.factory;

import br.com.foodexpress.exception.ResourceNotFoundException;
import br.com.foodexpress.model.cupom.CupomFixo;
import br.com.foodexpress.model.cupom.CupomPercentual;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Teste do padrão FACTORY: o código decide qual classe concreta nasce. */
class CupomFactoryTest {

    private final CupomFactory factory = new CupomFactory();

    @Test
    void food10EhPercentual() {
        var cupom = factory.criar("food10");   // case-insensitive
        assertThat(cupom).isInstanceOf(CupomPercentual.class);
        assertThat(cupom.calcularDesconto(new BigDecimal("70.00"))).isEqualByComparingTo("7.00");
    }

    @Test
    void bemvindoEhFixoELimitadoAoSubtotal() {
        var cupom = factory.criar("BEMVINDO");
        assertThat(cupom).isInstanceOf(CupomFixo.class);
        assertThat(cupom.calcularDesconto(new BigDecimal("50.00"))).isEqualByComparingTo("10.00");
        assertThat(cupom.calcularDesconto(new BigDecimal("6.50"))).isEqualByComparingTo("6.50"); // R7: teto
    }

    @Test
    void codigoInvalidoLanca404() {
        assertThatThrownBy(() -> factory.criar("NAOEXISTE")).isInstanceOf(ResourceNotFoundException.class);
    }
}

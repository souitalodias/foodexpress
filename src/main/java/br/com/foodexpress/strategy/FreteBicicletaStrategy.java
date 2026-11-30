package br.com.foodexpress.strategy;

import br.com.foodexpress.config.ConfiguracoesFoodExpress;
import br.com.foodexpress.exception.RegraDeNegocioException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Modal BICICLETA: taxa fixa (só a base), mais barata, mas limitada a poucos km. */
@Component("BICICLETA")
public class FreteBicicletaStrategy implements StrategyFrete {

    private final ConfiguracoesFoodExpress config;

    public FreteBicicletaStrategy(ConfiguracoesFoodExpress config) {
        this.config = config;
    }

    @Override
    public BigDecimal calcular(BigDecimal subtotal, BigDecimal distanciaKm) {
        if (distanciaKm.compareTo(BigDecimal.valueOf(config.getLimiteKmBicicleta())) > 0) {
            throw new RegraDeNegocioException("Entrega de bicicleta só até "
                    + config.getLimiteKmBicicleta() + " km. Escolha o modal MOTO.");
        }
        return config.getTaxaBaseEntrega();
    }
}

package br.com.foodexpress.strategy;

import br.com.foodexpress.config.ConfiguracoesFoodExpress;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Modal MOTO: taxa base + (taxa por km x distância). Grátis acima de um valor de pedido. */
@Component("MOTO")   // o nome do bean vira a chave do Map<String, StrategyFrete>
public class FreteMotoStrategy implements StrategyFrete {

    private final ConfiguracoesFoodExpress config;   // Singleton injetado

    public FreteMotoStrategy(ConfiguracoesFoodExpress config) {
        this.config = config;
    }

    @Override
    public BigDecimal calcular(BigDecimal subtotal, BigDecimal distanciaKm) {
        if (subtotal.compareTo(config.getEntregaGratisAcimaDe()) >= 0) {
            return BigDecimal.ZERO;
        }
        return config.getTaxaBaseEntrega()
                .add(config.getTaxaPorKm().multiply(distanciaKm));
    }
}

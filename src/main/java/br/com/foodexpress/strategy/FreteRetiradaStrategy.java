package br.com.foodexpress.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Modal RETIRADA: o cliente busca no restaurante, então não há taxa de entrega. */
@Component("RETIRADA")
public class FreteRetiradaStrategy implements StrategyFrete {

    @Override
    public BigDecimal calcular(BigDecimal subtotal, BigDecimal distanciaKm) {
        return BigDecimal.ZERO;
    }
}

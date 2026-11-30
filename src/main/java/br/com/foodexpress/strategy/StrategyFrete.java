package br.com.foodexpress.strategy;

import java.math.BigDecimal;

/**
 * PADRÃO STRATEGY — a interface comum (o "contrato").
 * Cada forma de entrega (modal) é um algoritmo diferente atrás desta mesma interface.
 */
public interface StrategyFrete {
    BigDecimal calcular(BigDecimal subtotal, BigDecimal distanciaKm);
}

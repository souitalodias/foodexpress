package br.com.foodexpress.strategy;

import br.com.foodexpress.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * PADRÃO STRATEGY — o "Contexto".
 * Não sabe NENHUMA fórmula de frete: só escolhe a estratégia pelo nome e delega.
 * O Spring injeta {"MOTO": bean1, "BICICLETA": bean2, "RETIRADA": bean3} sozinho,
 * então um modal novo = uma classe nova com @Component("NOME"), sem alterar esta classe.
 */
@Component
public class CalculadoraFrete {

    private final Map<String, StrategyFrete> strategies;

    public CalculadoraFrete(Map<String, StrategyFrete> strategies) {
        this.strategies = strategies;
    }

    public boolean existe(String tipo) {
        return strategies.containsKey(normalizar(tipo));
    }

    public BigDecimal calcular(String tipo, BigDecimal subtotal, BigDecimal distanciaKm) {
        String chave = normalizar(tipo);
        var strategy = strategies.get(chave);
        if (strategy == null) {
            throw new ResourceNotFoundException("Modal de entrega inválido: " + tipo);
        }
        var km = distanciaKm == null ? BigDecimal.ZERO : distanciaKm;
        return strategy.calcular(subtotal, km).setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizar(String tipo) {
        return (tipo == null || tipo.isBlank()) ? "MOTO" : tipo.toUpperCase().trim();
    }
}

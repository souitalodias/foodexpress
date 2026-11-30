package br.com.foodexpress.factory;

import br.com.foodexpress.exception.ResourceNotFoundException;
import br.com.foodexpress.model.cupom.Cupom;
import br.com.foodexpress.model.cupom.CupomFixo;
import br.com.foodexpress.model.cupom.CupomPercentual;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * PADRÃO FACTORY (Simple Factory).
 *
 * Quem usa o cupom (CarrinhoService / PedidoService) só conhece o código ("FOOD10")
 * e a abstração Cupom. A decisão de QUAL classe concreta criar (percentual ou fixo)
 * fica concentrada aqui. Cupom novo = 1 linha nova no switch, sem mexer nos Services.
 */
@Component
public class CupomFactory {

    public Cupom criar(String codigo) {
        return switch (codigo == null ? "" : codigo.toUpperCase().trim()) {
            case "FOOD10"   -> new CupomPercentual("FOOD10", "10% de desconto no subtotal",
                    new BigDecimal("10"));
            case "PIZZA20"  -> new CupomPercentual("PIZZA20", "20% de desconto no subtotal",
                    new BigDecimal("20"));
            case "BEMVINDO" -> new CupomFixo("BEMVINDO", "R$ 10,00 de desconto na primeira compra",
                    new BigDecimal("10.00"));
            default -> throw new ResourceNotFoundException("Cupom inválido: " + codigo);
        };
    }
}

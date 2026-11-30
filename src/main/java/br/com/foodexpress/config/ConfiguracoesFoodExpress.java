package br.com.foodexpress.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * PADRÃO SINGLETON (escopo singleton do Spring).
 *
 * Guarda as taxas e regras globais da plataforma. Existe UMA única instância
 * no container: quem precisa das taxas recebe esta mesma instância por injeção
 * de dependência, então não há como duas partes do sistema "discordarem" do
 * valor da taxa de entrega.
 *
 * Imutável (só campos final + getters): é seguro compartilhar entre threads.
 */
@Component   // escopo padrão do Spring = singleton (1 instância por container)
public class ConfiguracoesFoodExpress {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracoesFoodExpress.class);

    private final String nomePlataforma = "FoodExpress";
    private final String moeda = "BRL";

    private final BigDecimal taxaBaseEntrega = new BigDecimal("5.00");      // todo delivery paga isso
    private final BigDecimal taxaPorKm = new BigDecimal("2.00");            // adicional por km (moto)
    private final BigDecimal entregaGratisAcimaDe = new BigDecimal("120.00");
    private final int limiteKmBicicleta = 5;                                // bike só até 5 km

    @PostConstruct
    void logInstancia() {
        // Aparece UMA vez no console ao subir: prova de que só existe 1 instância.
        log.info("ConfiguracoesFoodExpress criada: identityHashCode={}", System.identityHashCode(this));
    }

    public String getNomePlataforma() { return nomePlataforma; }
    public String getMoeda() { return moeda; }
    public BigDecimal getTaxaBaseEntrega() { return taxaBaseEntrega; }
    public BigDecimal getTaxaPorKm() { return taxaPorKm; }
    public BigDecimal getEntregaGratisAcimaDe() { return entregaGratisAcimaDe; }
    public int getLimiteKmBicicleta() { return limiteKmBicicleta; }
}

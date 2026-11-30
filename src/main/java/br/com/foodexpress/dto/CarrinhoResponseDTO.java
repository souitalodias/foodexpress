package br.com.foodexpress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Carrinho com totais calculados pelo Service")
public record CarrinhoResponseDTO(
        @Schema(example = "1")
        Long id,
        List<ItemResponseDTO> itens,

        @Schema(description = "Código do cupom aplicado (null se nenhum)", example = "FOOD10")
        String cupom,
        @Schema(description = "Desconto em reais", example = "7.00")
        BigDecimal desconto,
        @Schema(description = "Modal de entrega vigente (Strategy)", example = "MOTO",
                allowableValues = {"MOTO", "BICICLETA", "RETIRADA"})
        String modalEntrega,
        @Schema(description = "Distância da entrega em km", example = "3.5")
        BigDecimal distanciaKm,

        @Schema(example = "70.00")
        BigDecimal subtotal,
        @Schema(description = "Taxa de entrega calculada pela Strategy", example = "12.00")
        BigDecimal frete,
        @Schema(example = "75.00")
        BigDecimal total) {
}

package br.com.foodexpress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Pedido confirmado (snapshot de preço nos itens)")
public record PedidoResponseDTO(
        @Schema(example = "1")
        Long id,

        @Schema(example = "FE-0001")
        String numero,

        @Schema(example = "CRIADO", allowableValues = {"CRIADO", "PAGO", "EM_PREPARO", "ENVIADO", "ENTREGUE", "CANCELADO"})
        String status,

        @Schema(example = "70.00")
        BigDecimal subtotal,

        @Schema(description = "Taxa de entrega", example = "12.00")
        BigDecimal frete,

        @Schema(description = "Desconto do cupom", example = "7.00")
        BigDecimal desconto,

        @Schema(description = "Cupom usado (null se nenhum)", example = "FOOD10")
        String cupom,

        @Schema(example = "75.00")
        BigDecimal total,
        List<ItemResponseDTO> itens) {
}

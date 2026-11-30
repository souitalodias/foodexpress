package br.com.foodexpress.controller;

import br.com.foodexpress.dto.*;
import br.com.foodexpress.service.CarrinhoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import br.com.foodexpress.security.ClienteAutenticado;

@RestController
@RequestMapping("/carrinho")
@Tag(name = "Carrinho")
public class CarrinhoController {

    private final CarrinhoService carrinhoService;

    public CarrinhoController(CarrinhoService carrinhoService) {
        this.carrinhoService = carrinhoService;
    }

    @GetMapping
    @Operation(summary = "Obter carrinho do cliente",
               description = "Retorna itens, cupom, estratégia de frete e totais calculados.")
    @ApiResponse(responseCode = "200", description = "Carrinho retornado (pode estar vazio)")
    @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    public CarrinhoResponseDTO obter(@AuthenticationPrincipal ClienteAutenticado cliente) {
        return carrinhoService.obter(cliente.id());
    }

    @PostMapping("/itens")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Adicionar item ao carrinho",
               description = "Aplica a regra R1 (disponibilidade); soma quantidade se o prato já estiver no carrinho.")
    @ApiResponse(responseCode = "201", description = "Item adicionado")
    @ApiResponse(responseCode = "400", description = "DTO inválido (quantidade < 1)")
    @ApiResponse(responseCode = "404", description = "Cliente ou prato não encontrado")
    @ApiResponse(responseCode = "409", description = "Prato sem estoque")
    public CarrinhoResponseDTO adicionar(
            @Parameter(description = "ID do cliente", required = true, example = "1")
            @AuthenticationPrincipal ClienteAutenticado cliente,
            @Valid @RequestBody ItemCarrinhoDTO dto) {
        return carrinhoService.adicionarItem(cliente.id(), dto);
    }

    @PutMapping("/itens/{itemId}")
    @Operation(summary = "Alterar quantidade do item no carrinho",
               description = "Aplica a quantidade do item. Quantidade <= 0 remove o item.")
    @ApiResponse(responseCode = "200", description = "Quantidade alterada")
    @ApiResponse(responseCode = "404", description = "Item não encontrado")
    @ApiResponse(responseCode = "409", description = "Estoque insuficiente")
    public CarrinhoResponseDTO alterar(
            @Parameter(description = "ID do cliente", required = true, example = "1")
            @AuthenticationPrincipal ClienteAutenticado cliente,
            @Parameter(description = "ID do item do carrinho", required = true, example = "1")
            @PathVariable Long itemId,
            @Parameter(description = "Nova quantidade", required = true, example = "1")
            @RequestParam int quantidade) {
        return carrinhoService.alterarQuantidade(cliente.id(), itemId, quantidade);
    }

    @DeleteMapping("/itens/{itemId}")
    @Operation(summary = "Remover item", description = "Remove o item do carrinho (orphanRemoval).")
    @ApiResponse(responseCode = "200", description = "Item removido")
    public CarrinhoResponseDTO remover(
            @Parameter(description = "ID do cliente", required = true, example = "1")
            @AuthenticationPrincipal ClienteAutenticado cliente,
            @Parameter(description = "ID item do carrinho", required = true, example = "1")
            @PathVariable Long itemId) {
        return carrinhoService.removerItem(cliente.id(), itemId);
    }

    @PostMapping("/cupom")
    @Operation(summary = "Aplicar cupom",
               description = "Aplica cupom da CuponFactory. Campanhas vigentes: FOOD10 (10%) e  BENVINDO (R$ 15).")
    @ApiResponse(responseCode = "200", description = "Cupom aplicado")
    @ApiResponse(responseCode = "404", description = "Cupom inválido")
    public CarrinhoResponseDTO aplicarCupom(
            @Parameter(description = "ID do cliente", required = true, example = "1")
            @AuthenticationPrincipal ClienteAutenticado cliente,
            @Parameter(description = "Código do cupom", required = true, example = "FOOD10")
            @RequestParam String codigo) {
        return carrinhoService.aplicarCupom(cliente.id(), codigo);
    }

    @DeleteMapping("/cupom")
    @Operation(summary = "Remover cupom",
               description = "Remove o cupom aplicado ao carrinho.")
    @ApiResponse(responseCode = "200", description = "Cupom removido")
    public CarrinhoResponseDTO removerCupom(
            @Parameter(description = "ID do cliente", required = true, example = "1")
            @AuthenticationPrincipal ClienteAutenticado cliente) {
        return carrinhoService.removerCupom(cliente.id());
    }

    @PostMapping("/entrega")
    @Operation(summary = "Definir modal de entrega (Strategy)",
               description = "Modais: MOTO (base + R$ 2/km, grátis acima de R$ 120), "
                       + "BICICLETA (taxa fixa, até 5 km) e RETIRADA (taxa zero).")
    @ApiResponse(responseCode = "200", description = "Modal definido")
    @ApiResponse(responseCode = "404", description = "Modal inválido")
    public CarrinhoResponseDTO definirEntrega(
            @AuthenticationPrincipal ClienteAutenticado cliente,
            @Parameter(description = "MOTO, BICICLETA ou RETIRADA", required = true, example = "MOTO")
            @RequestParam String tipo,
            @Parameter(description = "Distância em km (ignorada na RETIRADA)", example = "3.5")
            @RequestParam(defaultValue = "0") BigDecimal distanciaKm) {
        return carrinhoService.definirModalEntrega(cliente.id(), tipo, distanciaKm);
    }
}

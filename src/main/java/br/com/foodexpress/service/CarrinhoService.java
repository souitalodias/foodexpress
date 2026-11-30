package br.com.foodexpress.service;

import br.com.foodexpress.dto.*;
import br.com.foodexpress.exception.RegraDeNegocioException;
import br.com.foodexpress.exception.ResourceNotFoundException;
import br.com.foodexpress.factory.CupomFactory;
import br.com.foodexpress.model.*;
import br.com.foodexpress.repository.*;
import br.com.foodexpress.strategy.CalculadoraFrete;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CarrinhoService {

    private final CarrinhoRepository carrinhoRepository;
    private final PratoRepository pratoRepository;
    private final ClienteRepository clienteRepository;
    private final CupomFactory cupomFactory;            // PADRÃO FACTORY
    private final CalculadoraFrete calculadoraFrete;    // PADRÃO STRATEGY (contexto)

    public CarrinhoService(CarrinhoRepository carrinhoRepository,
                           PratoRepository pratoRepository,
                           ClienteRepository clienteRepository,
                           CupomFactory cupomFactory,
                           CalculadoraFrete calculadoraFrete) {
        this.carrinhoRepository = carrinhoRepository;
        this.pratoRepository = pratoRepository;
        this.clienteRepository = clienteRepository;
        this.cupomFactory = cupomFactory;
        this.calculadoraFrete = calculadoraFrete;
    }

    @Transactional
    public CarrinhoResponseDTO obter(Long clienteId) {
        return paraResponse(buscarOuCriar(clienteId));
    }

    @Transactional
    public CarrinhoResponseDTO adicionarItem(Long clienteId, ItemCarrinhoDTO dto) {
        var carrinho = buscarOuCriar(clienteId);
        var prato = pratoRepository.findById(dto.pratoId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prato não encontrado: " + dto.pratoId()));

        if (prato.getEstoque() <= 0) {
            throw new RegraDeNegocioException("Prato indisponível: " + prato.getNome());
        }

        carrinho.getItens().stream()
                .filter(i -> i.getPrato().getId().equals(dto.pratoId()))
                .findFirst()
                .ifPresentOrElse(
                        item -> setQuantidade(item, item.getQuantidade() + dto.quantidade()),
                        () -> {
                            var item = new ItemCarrinho(carrinho, prato, dto.quantidade());
                            setQuantidade(item, dto.quantidade());
                            carrinho.getItens().add(item);
                        });
        return paraResponse(carrinho);
    }

    @Transactional
    public CarrinhoResponseDTO alterarQuantidade(Long clienteId, Long itemId, int quantidade) {
        var carrinho = buscarOuCriar(clienteId);
        var item = carrinho.getItens().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado: " + itemId));

        if (quantidade <= 0) {
            carrinho.getItens().remove(item);        // orphanRemoval dá DELETE
        } else {
            setQuantidade(item, quantidade);
        }
        return paraResponse(carrinho);
    }

    @Transactional
    public CarrinhoResponseDTO removerItem(Long clienteId, Long itemId) {
        var carrinho = buscarOuCriar(clienteId);
        carrinho.getItens().removeIf(i -> i.getId().equals(itemId));
        return paraResponse(carrinho);
    }

    @Transactional
    public CarrinhoResponseDTO aplicarCupom(Long clienteId, String codigo) {
        var carrinho = buscarOuCriar(clienteId);
        var cupom = cupomFactory.criar(codigo);      // 404 se inválido
        carrinho.setCodigoCupom(cupom.getCodigo());
        return paraResponse(carrinho);
    }

    @Transactional
    public CarrinhoResponseDTO removerCupom(Long clienteId) {
        var carrinho = buscarOuCriar(clienteId);
        carrinho.setCodigoCupom(null);
        return paraResponse(carrinho);
    }

    // Escolha do modal de entrega (Strategy) + distância usada no cálculo
    @Transactional
    public CarrinhoResponseDTO definirModalEntrega(Long clienteId, String tipo, BigDecimal distanciaKm) {
        if (!calculadoraFrete.existe(tipo)) {
            throw new ResourceNotFoundException("Modal de entrega inválido: " + tipo);
        }
        if (distanciaKm == null || distanciaKm.signum() < 0) {
            throw new RegraDeNegocioException("Distância inválida: informe um valor maior ou igual a 0");
        }
        var carrinho = buscarOuCriar(clienteId);
        carrinho.setEstrategiaFrete(tipo.toUpperCase().trim());
        carrinho.setDistanciaKm(distanciaKm);
        return paraResponse(carrinho);
    }

    // R1: quantidade nunca excede a disponibilidade do prato
    private void setQuantidade(ItemCarrinho item, int quantidade) {
        if (quantidade > item.getPrato().getEstoque()) {
            throw new RegraDeNegocioException("Quantidade indisponível para "
                    + item.getPrato().getNome()
                    + " (disponível: " + item.getPrato().getEstoque() + ")");
        }
        item.setQuantidade(quantidade);
    }

    private Carrinho buscarOuCriar(Long clienteId) {
        return carrinhoRepository.findByClienteId(clienteId)
                .orElseGet(() -> {
                    var cliente = clienteRepository.findById(clienteId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Cliente não encontrado: " + clienteId));
                    return carrinhoRepository.save(new Carrinho(cliente));
                });
    }

    private CarrinhoResponseDTO paraResponse(Carrinho c) {
        var itens = c.getItens().stream()
                .map(i -> new ItemResponseDTO(i.getId(), i.getPrato().getId(),
                        i.getPrato().getNome(), i.getQuantidade(),
                        i.getPrecoUnitario(), i.getSubtotal()))
                .toList();

        var subtotal = c.getItens().stream()
                .map(ItemCarrinho::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Strategy: sem modal escolhido, assume MOTO
        var modal = c.getEstrategiaFrete() == null ? "MOTO" : c.getEstrategiaFrete();
        var distancia = c.getDistanciaKm() == null ? BigDecimal.ZERO : c.getDistanciaKm();
        // carrinho vazio não cobra entrega
        var frete = c.getItens().isEmpty()
                ? BigDecimal.ZERO
                : calculadoraFrete.calcular(modal, subtotal, distancia);

        BigDecimal desconto = BigDecimal.ZERO;
        String cupomAplicado = null;
        if (c.getCodigoCupom() != null) {
            var cupom = cupomFactory.criar(c.getCodigoCupom());   // Factory
            desconto = cupom.calcularDesconto(subtotal);
            cupomAplicado = cupom.getCodigo();
        }

        var total = subtotal.add(frete).subtract(desconto);

        return new CarrinhoResponseDTO(c.getId(), itens, cupomAplicado, desconto,
                modal, distancia, subtotal, frete, total);
    }
}

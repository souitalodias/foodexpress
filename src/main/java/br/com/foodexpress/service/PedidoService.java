package br.com.foodexpress.service;

import br.com.foodexpress.dto.*;
import br.com.foodexpress.exception.RegraDeNegocioException;
import br.com.foodexpress.exception.ResourceNotFoundException;
import br.com.foodexpress.model.*;
import br.com.foodexpress.repository.*;
import br.com.foodexpress.factory.CupomFactory;
import br.com.foodexpress.strategy.CalculadoraFrete;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CarrinhoRepository carrinhoRepository;
    private final EnderecoRepository enderecoRepository;
    private final CarrinhoService carrinhoService;
    private final CalculadoraFrete calculadoraFrete;
    private final CupomFactory cupomFactory;

    public PedidoService(PedidoRepository pedidoRepository,
                         CarrinhoRepository carrinhoRepository,
                         EnderecoRepository enderecoRepository,
                         CarrinhoService carrinhoService,
                         CalculadoraFrete calculadoraFrete,
                         CupomFactory cupomFactory) {
        this.pedidoRepository = pedidoRepository;
        this.carrinhoRepository = carrinhoRepository;
        this.enderecoRepository = enderecoRepository;
        this.carrinhoService = carrinhoService;
        this.calculadoraFrete = calculadoraFrete;
        this.cupomFactory = cupomFactory;
    }


    @Transactional
    public PedidoResponseDTO finalizar(Long clienteId, PedidoRequestDTO dto) {
        var carrinho = carrinhoRepository.findByClienteId(clienteId)
                .filter(c -> !c.getItens().isEmpty())
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Carrinho vazio: adicione itens antes de finalizar"));

        var endereco = enderecoRepository.findById(dto.enderecoId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Endereço não encontrado: " + dto.enderecoId()));

        var pedido = new Pedido();
        pedido.setCliente(carrinho.getCliente());
        pedido.setEndereco(endereco);
        pedido.setStatus(PedidoStatus.CRIADO);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (var item : carrinho.getItens()) {
            var prato = item.getPrato();

            // R1 de novo, agora no momento crítico
            if (prato.getEstoque() < item.getQuantidade()) {
                throw new RegraDeNegocioException("Estoque insuficiente para " + prato.getNome());
            }
            prato.setEstoque(prato.getEstoque() - item.getQuantidade());  // baixa

            // SNAPSHOT: congela o preço do momento da compra
            var itemPedido = new ItemPedido(pedido, prato,
                    item.getQuantidade(), item.getPrecoUnitario());
            pedido.getItens().add(itemPedido);
            subtotal = subtotal.add(itemPedido.getSubtotal());
        }

        // STRATEGY: taxa de entrega conforme o modal escolhido no carrinho
        var modal = carrinho.getEstrategiaFrete() == null ? "MOTO" : carrinho.getEstrategiaFrete();
        var distancia = carrinho.getDistanciaKm() == null ? BigDecimal.ZERO : carrinho.getDistanciaKm();
        var frete = calculadoraFrete.calcular(modal, subtotal, distancia);

        // FACTORY: reconstrói o cupom pelo código guardado no carrinho
        BigDecimal desconto = BigDecimal.ZERO;
        if (carrinho.getCodigoCupom() != null) {
            var cupom = cupomFactory.criar(carrinho.getCodigoCupom());
            desconto = cupom.calcularDesconto(subtotal);
            pedido.setCodigoCupom(cupom.getCodigo());
        }

        pedido.setSubtotal(subtotal);
        pedido.setFrete(frete);
        pedido.setDesconto(desconto);
        pedido.setTotal(subtotal.add(frete).subtract(desconto));   // R2: subtotal + frete - desconto

        pedidoRepository.save(pedido);
        pedido.setNumero(String.format("FE-%04d", pedido.getId()));  // dirty checking persiste

        carrinho.getItens().clear();   // carrinho zerado após a compra
        carrinho.setCodigoCupom(null);   // cupom não sobrevive à compra
        carrinho.setEstrategiaFrete(null); // modal volta ao padrão após a compra
        carrinho.setDistanciaKm(null);
        return paraResponse(pedido);
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscar(Long clienteId, Long pedidoId) {
        return paraResponse(buscarPedido(clienteId, pedidoId));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> historico(Long clienteId) {
        return pedidoRepository.findByClienteIdOrderByDataCriacaoDesc(clienteId)
                .stream().map(this::paraResponse).toList();
    }

    // R4: cancelamento só com status CRIADO — e devolve o estoque
    @Transactional
    public PedidoResponseDTO cancelar(Long clienteId, Long pedidoId) {
        var pedido = buscarPedido(clienteId, pedidoId);
        if (pedido.getStatus() != PedidoStatus.CRIADO) {
            throw new RegraDeNegocioException(
                    "Só é possível cancelar pedidos com status CRIADO");
        }
        pedido.setStatus(PedidoStatus.CANCELADO);
        pedido.getItens().forEach(i -> i.getPrato()
                .setEstoque(i.getPrato().getEstoque() + i.getQuantidade()));
        return paraResponse(pedido);
    }

    private Pedido buscarPedido(Long clienteId, Long pedidoId) {
        var pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pedido não encontrado: " + pedidoId));
        if (!pedido.getCliente().getId().equals(clienteId)) {
            throw new ResourceNotFoundException("Pedido não encontrado: " + pedidoId);
        }
        return pedido;
    }

    private PedidoResponseDTO paraResponse(Pedido p) {
        var itens = p.getItens().stream()
                .map(i -> new ItemResponseDTO(i.getId(), i.getPrato().getId(),
                        i.getPrato().getNome(), i.getQuantidade(),
                        i.getPrecoUnitario(), i.getSubtotal()))
                .toList();
        return new PedidoResponseDTO(p.getId(), p.getNumero(), p.getStatus().name(),
                p.getSubtotal(), p.getFrete(), p.getDesconto(), p.getCodigoCupom(),
                p.getTotal(), itens);
    }
}
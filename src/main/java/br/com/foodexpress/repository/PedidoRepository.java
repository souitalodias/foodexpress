package br.com.foodexpress.repository;

import br.com.foodexpress.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByClienteIdOrderByDataCriacaoDesc(Long clienteId);
}
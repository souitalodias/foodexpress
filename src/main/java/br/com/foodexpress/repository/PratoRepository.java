package br.com.foodexpress.repository;

import br.com.foodexpress.model.Prato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PratoRepository extends JpaRepository<Prato, Long> {
    List<Prato> findByAtivoTrue();
    List<Prato> findByCategoriaId(Long categoriaId);
}
package br.com.foodexpress.repository;

import br.com.foodexpress.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    boolean existsByEmail(String email);   // método derivado: WHERE email = ?
    Optional<Cliente> findByEmail(String email);
}
package br.com.foodexpress.service;

import br.com.foodexpress.exception.ResourceNotFoundException;
import br.com.foodexpress.model.Prato;
import br.com.foodexpress.repository.PratoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PratoService {

    private final PratoRepository pratoRepository;

    public PratoService(PratoRepository pratoRepository) {
        this.pratoRepository = pratoRepository;
    }

    public List<Prato> listar() {
        return pratoRepository.findByAtivoTrue();
    }

    public Prato buscar(Long id) {
        return pratoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prato não encontrado: " + id));
    }
}

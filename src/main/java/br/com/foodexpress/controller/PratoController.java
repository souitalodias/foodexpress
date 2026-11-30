package br.com.foodexpress.controller;

import br.com.foodexpress.model.Prato;
import br.com.foodexpress.service.PratoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pratos")
@Tag(name="Catálogo")
public class PratoController {

    private final PratoService pratoService;

    // Injeção de dependência via construtor
    public PratoController(PratoService pratoService) {

        this.pratoService = pratoService;
    }

    @GetMapping
    @Operation(summary = "Listar pratos ativos",
                description = "Retorna todos os pratos ativos do catalogo.")
    @ApiResponse(responseCode = "200", description = "Lista de pratos")
    public List<Prato> listar() {

        return pratoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhar prato", description = "Busca prato pelo ID.")
    @ApiResponse(responseCode = "200", description = "Prato encontraado.")
    @ApiResponse(responseCode = "404", description = "Prato não encontrado.")
    public Prato buscar(
            @Parameter(description = "ID do prato", required = true, example = "1")
            @PathVariable Long id) {

        return pratoService.buscar(id);
    }

}
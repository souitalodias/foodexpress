package br.com.foodexpress.controller;

import br.com.foodexpress.dto.LoginDTO;
import br.com.foodexpress.dto.TokenResponseDTO;
import br.com.foodexpress.repository.ClienteRepository;
import br.com.foodexpress.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ClienteRepository clienteRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          ClienteRepository clienteRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.clienteRepository = clienteRepository;
    }

    @PostMapping("/login")
    public TokenResponseDTO login(@Valid @RequestBody LoginDTO dto) {
        // valida credenciais (BCrypt via UsuarioDetailsService); lança BadCredentials se errado
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.email(), dto.senha()));

        var cliente = clienteRepository.findByEmail(dto.email()).orElseThrow();
        var token = jwtService.gerarToken(cliente.getId(), cliente.getEmail(), cliente.getPapel());

        return new TokenResponseDTO(token, "Bearer",
                System.currentTimeMillis() + jwtService.getExpiracaoMs(),
                cliente.getId(), cliente.getEmail());
    }
}
package br.ifmg.questionarios.controller;

import br.ifmg.questionarios.dto.AuthLoginRequestDTO;
import br.ifmg.questionarios.dto.AuthLoginResponseDTO;
import br.ifmg.questionarios.dto.NewPasswordDTO;
import br.ifmg.questionarios.dto.RequestTokenDTO;
import br.ifmg.questionarios.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticacao", description = "Login de professores com JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthLoginResponseDTO> login(@RequestBody @Valid AuthLoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/recover-token")
    public ResponseEntity<Void> createRecoverToken(@RequestBody @Valid RequestTokenDTO request) {
        authService.createRecoverToken(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/new-password")
    public ResponseEntity<Void> newPassword(@RequestBody @Valid NewPasswordDTO request) {
        authService.saveNewPassword(request);
        return ResponseEntity.noContent().build();
    }
}

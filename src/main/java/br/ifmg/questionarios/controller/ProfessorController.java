package br.ifmg.questionarios.controller;

import br.ifmg.questionarios.dto.ProfessorRequestDTO;
import br.ifmg.questionarios.dto.ProfessorEmailUpdateRequestDTO;
import br.ifmg.questionarios.dto.ProfessorNameUpdateRequestDTO;
import br.ifmg.questionarios.dto.ProfessorPasswordUpdateRequestDTO;
import br.ifmg.questionarios.dto.ProfessorResponseDTO;
import br.ifmg.questionarios.service.ProfessorService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/professores")
@Tag(name = "Professores", description = "Cadastro e gerenciamento de professores")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @PostMapping
    public ResponseEntity<ProfessorResponseDTO> cadastrar(@RequestBody @Valid ProfessorRequestDTO request) {
        ProfessorResponseDTO response = professorService.cadastrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<ProfessorResponseDTO>> listar() {
        return ResponseEntity.ok(professorService.listar());
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ProfessorResponseDTO> meuPerfil(Authentication authentication) {
        return ResponseEntity.ok(professorService.buscarPerfil(authentication.getName()));
    }

    @PutMapping("/me/nome")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ProfessorResponseDTO> atualizarNome(@RequestBody @Valid ProfessorNameUpdateRequestDTO request,
                                                           Authentication authentication) {
        return ResponseEntity.ok(professorService.atualizarNome(authentication.getName(), request));
    }

    @PutMapping("/me/email")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ProfessorResponseDTO> atualizarEmail(@RequestBody @Valid ProfessorEmailUpdateRequestDTO request,
                                                            Authentication authentication) {
        return ResponseEntity.ok(professorService.atualizarEmail(authentication.getName(), request));
    }

    @PutMapping("/me/senha")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> alterarSenha(@RequestBody @Valid ProfessorPasswordUpdateRequestDTO request,
                                             Authentication authentication) {
        professorService.alterarSenha(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }
}

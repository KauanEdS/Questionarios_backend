package br.ifmg.questionarios.controller;

import br.ifmg.questionarios.dto.AlunoRequestDTO;
import br.ifmg.questionarios.dto.AlunoResponseDTO;
import br.ifmg.questionarios.service.AlunoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/alunos")
@Tag(name = "Alunos", description = "Cadastro e listagem de alunos")
@SecurityRequirement(name = "bearerAuth")
public class AlunoController {

    private final AlunoService alunoService;

    public AlunoController(AlunoService alunoService) {
        this.alunoService = alunoService;
    }

    @PostMapping
    public ResponseEntity<AlunoResponseDTO> cadastrar(@RequestBody @Valid AlunoRequestDTO request) {
        AlunoResponseDTO response = alunoService.cadastrar(request);
        adicionarLinks(response);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AlunoResponseDTO>> listar() {
        List<AlunoResponseDTO> alunos = alunoService.listar();
        alunos.forEach(this::adicionarLinks);
        return ResponseEntity.ok(alunos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlunoResponseDTO> buscar(@PathVariable Long id) {
        AlunoResponseDTO response = new AlunoResponseDTO(alunoService.buscarEntidadePorId(id));
        adicionarLinks(response);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlunoResponseDTO> atualizar(@PathVariable Long id, @RequestBody @Valid AlunoRequestDTO request) {
        AlunoResponseDTO response = alunoService.atualizar(id, request);
        adicionarLinks(response);
        return ResponseEntity.ok(response);
    }

    private void adicionarLinks(AlunoResponseDTO response) {
        response.add(linkTo(methodOn(AlunoController.class).buscar(response.getId())).withSelfRel());
    }
}

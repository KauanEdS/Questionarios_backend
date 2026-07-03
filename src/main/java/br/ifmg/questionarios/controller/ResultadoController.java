package br.ifmg.questionarios.controller;

import br.ifmg.questionarios.dto.EstatisticaQuestionarioResponseDTO;
import br.ifmg.questionarios.dto.RespostasResponseDTO;
import br.ifmg.questionarios.dto.ResultadoResponseDTO;
import br.ifmg.questionarios.service.QuestionarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@Tag(name = "Resultados", description = "Resultados e respostas por token")
public class ResultadoController {

    private final QuestionarioService questionarioService;

    public ResultadoController(QuestionarioService questionarioService) {
        this.questionarioService = questionarioService;
    }

    @GetMapping("/resultados/{token}")
    public ResponseEntity<ResultadoResponseDTO> resultado(@PathVariable String token) {
        ResultadoResponseDTO response = questionarioService.resultado(token);
        adicionarLinksResultado(response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/respostas/{token}")
    public ResponseEntity<RespostasResponseDTO> respostas(@PathVariable String token) {
        RespostasResponseDTO response = questionarioService.respostas(token);
        adicionarLinksRespostas(response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/estatisticas/{token}")
    public ResponseEntity<EstatisticaQuestionarioResponseDTO> estatisticas(@PathVariable String token) {
        EstatisticaQuestionarioResponseDTO response = questionarioService.estatisticasPorToken(token);
        adicionarLinksEstatisticas(response, token);
        return ResponseEntity.ok(response);
    }

    private void adicionarLinksResultado(ResultadoResponseDTO response) {
        response.add(linkTo(methodOn(ResultadoController.class)
                .resultado(response.getToken())).withSelfRel());
        response.add(linkTo(methodOn(ResultadoController.class)
                .respostas(response.getToken())).withRel("respostas"));
        response.add(linkTo(methodOn(QuestionarioController.class)
                .estatisticas(response.getQuestionarioId(), null)).withRel("estatisticas-professor"));
        response.add(linkTo(methodOn(ResultadoController.class)
                .estatisticas(response.getToken())).withRel("estatisticas"));
    }

    private void adicionarLinksRespostas(RespostasResponseDTO response) {
        response.add(linkTo(methodOn(ResultadoController.class)
                .respostas(response.getToken())).withSelfRel());
        response.add(linkTo(methodOn(ResultadoController.class)
                .resultado(response.getToken())).withRel("resultado"));
        response.add(linkTo(methodOn(ResultadoController.class)
                .estatisticas(response.getToken())).withRel("estatisticas"));
    }

    private void adicionarLinksEstatisticas(EstatisticaQuestionarioResponseDTO response, String token) {
        response.add(linkTo(methodOn(ResultadoController.class)
                .estatisticas(token)).withSelfRel());
        response.add(linkTo(methodOn(ResultadoController.class)
                .resultado(token)).withRel("resultado"));
        response.add(linkTo(methodOn(ResultadoController.class)
                .respostas(token)).withRel("respostas"));
    }
}

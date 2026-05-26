package br.ifmg.questionarios.controller;

import br.ifmg.questionarios.dto.RespostasResponse;
import br.ifmg.questionarios.dto.ResultadoResponse;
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
    public ResponseEntity<ResultadoResponse> resultado(@PathVariable String token) {
        ResultadoResponse response = questionarioService.resultado(token);
        adicionarLinksResultado(response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/respostas/{token}")
    public ResponseEntity<RespostasResponse> respostas(@PathVariable String token) {
        return ResponseEntity.ok(questionarioService.respostas(token));
    }

    private void adicionarLinksResultado(ResultadoResponse response) {
        response.add(linkTo(methodOn(ResultadoController.class)
                .resultado(response.getToken())).withSelfRel());
        response.add(linkTo(methodOn(ResultadoController.class)
                .respostas(response.getToken())).withRel("respostas"));
        response.add(linkTo(methodOn(QuestionarioController.class)
                .estatisticas(response.getQuestionarioId(), null)).withRel("estatisticas"));
    }
}

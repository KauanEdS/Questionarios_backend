package br.ifmg.questionarios.controller;

import br.ifmg.questionarios.dto.EnvioQuestionarioResponse;
import br.ifmg.questionarios.dto.EstatisticaQuestionarioResponse;
import br.ifmg.questionarios.dto.PerguntaRequest;
import br.ifmg.questionarios.dto.QuestionarioAcessoResponse;
import br.ifmg.questionarios.dto.QuestionarioRequest;
import br.ifmg.questionarios.dto.QuestionarioResponse;
import br.ifmg.questionarios.dto.ResponderQuestionarioRequest;
import br.ifmg.questionarios.dto.ResultadoResponse;
import br.ifmg.questionarios.service.QuestionarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/questionarios")
@Tag(name = "Questionarios", description = "Criacao, envio, acesso e resposta de questionarios")
public class QuestionarioController {

    private final QuestionarioService questionarioService;

    public QuestionarioController(QuestionarioService questionarioService) {
        this.questionarioService = questionarioService;
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<QuestionarioResponse> criar(@RequestBody @Valid QuestionarioRequest request,
                                                      Authentication authentication) {
        QuestionarioResponse response = questionarioService.criar(request, authentication.getName());
        adicionarLinksQuestionario(response);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<QuestionarioResponse>> listar(Authentication authentication) {
        List<QuestionarioResponse> questionarios = questionarioService.listar(authentication.getName());
        questionarios.forEach(this::adicionarLinksQuestionario);
        return ResponseEntity.ok(questionarios);
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<QuestionarioResponse> buscarPorId(@PathVariable Long id, Authentication authentication) {
        QuestionarioResponse response = questionarioService.buscarPorId(id, authentication.getName());
        adicionarLinksQuestionario(response);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/perguntas")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<QuestionarioResponse> adicionarPergunta(@PathVariable Long id,
                                                                 @RequestBody @Valid PerguntaRequest request,
                                                                 Authentication authentication) {
        QuestionarioResponse response = questionarioService.adicionarPergunta(id, request, authentication.getName());
        adicionarLinksQuestionario(response);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/enviar/{alunoId}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<EnvioQuestionarioResponse> enviar(@PathVariable Long id, @PathVariable Long alunoId,
                                                           Authentication authentication) {
        return ResponseEntity.ok(questionarioService.enviarParaAluno(id, alunoId, authentication.getName()));
    }

    @GetMapping("/acesso/{token}")
    public ResponseEntity<QuestionarioAcessoResponse> acessar(@PathVariable String token) {
        return ResponseEntity.ok(questionarioService.acessarPorToken(token));
    }

    @PostMapping("/responder/{token}")
    public ResponseEntity<ResultadoResponse> responder(@PathVariable String token,
                                                       @RequestBody @Valid ResponderQuestionarioRequest request) {
        ResultadoResponse response = questionarioService.responder(token, request);
        adicionarLinksResultado(response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/estatisticas")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<EstatisticaQuestionarioResponse> estatisticas(@PathVariable Long id,
                                                                       Authentication authentication) {
        return ResponseEntity.ok(questionarioService.estatisticas(id, authentication.getName()));
    }

    private void adicionarLinksQuestionario(QuestionarioResponse response) {
        response.add(linkTo(methodOn(QuestionarioController.class)
                .buscarPorId(response.getId(), null)).withSelfRel());
        response.add(linkTo(methodOn(QuestionarioController.class)
                .adicionarPergunta(response.getId(), null, null)).withRel("perguntas"));
        response.add(linkTo(methodOn(QuestionarioController.class)
                .estatisticas(response.getId(), null)).withRel("estatisticas"));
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

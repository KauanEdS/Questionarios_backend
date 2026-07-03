package br.ifmg.questionarios.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ResponderQuestionarioRequestDTO(
        @Valid
        @NotEmpty(message = "Envie ao menos uma resposta")
        List<RespostaPerguntaRequestDTO> respostas
) {
}

package br.ifmg.questionarios.dto;

import jakarta.validation.constraints.NotNull;

public record RespostaPerguntaRequestDTO(
        @NotNull(message = "ID da pergunta e obrigatorio")
        Long perguntaId,

        @NotNull(message = "ID da alternativa e obrigatorio")
        Long alternativaId
) {
}

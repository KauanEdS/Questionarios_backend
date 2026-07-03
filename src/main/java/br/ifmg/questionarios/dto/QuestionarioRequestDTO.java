package br.ifmg.questionarios.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public record QuestionarioRequestDTO(
        @NotBlank(message = "Titulo e obrigatorio")
        @Size(min = 3, max = 160, message = "Titulo deve ter entre 3 e 160 caracteres")
        String titulo,

        String descricao,

        @NotNull(message = "Tempo de validade do token e obrigatorio")
        @Min(value = 1, message = "Tempo de validade deve ser de pelo menos 1 minuto")
        Integer tempoValidadeTokenEmMinutos,

        @Valid
        List<PerguntaRequestDTO> perguntas
) {
    public List<PerguntaRequestDTO> perguntasSeguras() {
        return perguntas == null ? new ArrayList<>() : perguntas;
    }
}

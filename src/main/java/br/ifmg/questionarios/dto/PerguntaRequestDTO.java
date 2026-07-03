package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.TipoPergunta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record PerguntaRequestDTO(
        @NotBlank(message = "Enunciado e obrigatorio")
        String enunciado,

        @NotNull(message = "Tipo da pergunta e obrigatorio")
        TipoPergunta tipo,

        @NotNull(message = "Pontuacao e obrigatoria")
        @DecimalMin(value = "0.01", message = "Pontuacao deve ser maior que zero")
        BigDecimal pontuacao,

        @Valid
        @NotEmpty(message = "A pergunta deve possuir alternativas")
        @Size(min = 2, message = "A pergunta deve possuir pelo menos duas alternativas")
        List<AlternativaRequestDTO> alternativas
) {
}

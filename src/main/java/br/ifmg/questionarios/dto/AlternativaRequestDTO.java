package br.ifmg.questionarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AlternativaRequestDTO(
        @NotBlank(message = "Texto da alternativa e obrigatorio")
        String texto,

        @NotNull(message = "Informe se a alternativa e correta")
        Boolean correta
) {
}

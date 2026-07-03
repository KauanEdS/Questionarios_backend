package br.ifmg.questionarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfessorNameUpdateRequestDTO(
        @NotBlank(message = "Nome e obrigatorio")
        @Size(min = 2, max = 120, message = "Nome deve ter entre 2 e 120 caracteres")
        String nome
) {
}

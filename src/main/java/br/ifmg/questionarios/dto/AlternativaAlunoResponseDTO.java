package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.Alternativa;

public class AlternativaAlunoResponseDTO {

    private Long id;
    private String texto;

    public AlternativaAlunoResponseDTO(Alternativa alternativa) {
        this.id = alternativa.getId();
        this.texto = alternativa.getTexto();
    }

    public Long getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }
}

package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.Alternativa;

public class AlternativaProfessorResponse {

    private Long id;
    private String texto;
    private boolean correta;

    public AlternativaProfessorResponse(Alternativa alternativa) {
        this.id = alternativa.getId();
        this.texto = alternativa.getTexto();
        this.correta = alternativa.isCorreta();
    }

    public Long getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }

    public boolean isCorreta() {
        return correta;
    }
}

package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.Professor;

public class ProfessorResponseDTO {

    private Long id;
    private String nome;
    private String email;

    public ProfessorResponseDTO(Professor professor) {
        this.id = professor.getId();
        this.nome = professor.getNome();
        this.email = professor.getEmail();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }
}

package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.Aluno;
import org.springframework.hateoas.RepresentationModel;

public class AlunoResponseDTO extends RepresentationModel<AlunoResponseDTO> {

    private Long id;
    private String nome;
    private String email;
    private String matricula;

    public AlunoResponseDTO(Aluno aluno) {
        this.id = aluno.getId();
        this.nome = aluno.getNome();
        this.email = aluno.getEmail();
        this.matricula = aluno.getMatricula();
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

    public String getMatricula() {
        return matricula;
    }
}

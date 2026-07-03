package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.Questionario;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;
import java.util.List;

public class QuestionarioResponseDTO extends RepresentationModel<QuestionarioResponseDTO> {

    private Long id;
    private String titulo;
    private String descricao;
    private LocalDateTime dataCriacao;
    private Integer tempoValidadeTokenEmMinutos;
    private ProfessorResponseDTO professor;
    private List<PerguntaProfessorResponseDTO> perguntas;

    public QuestionarioResponseDTO(Questionario questionario) {
        this.id = questionario.getId();
        this.titulo = questionario.getTitulo();
        this.descricao = questionario.getDescricao();
        this.dataCriacao = questionario.getDataCriacao();
        this.tempoValidadeTokenEmMinutos = questionario.getTempoValidadeTokenEmMinutos();
        this.professor = new ProfessorResponseDTO(questionario.getProfessor());
        this.perguntas = questionario.getPerguntas().stream()
                .map(PerguntaProfessorResponseDTO::new)
                .toList();
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public Integer getTempoValidadeTokenEmMinutos() {
        return tempoValidadeTokenEmMinutos;
    }

    public ProfessorResponseDTO getProfessor() {
        return professor;
    }

    public List<PerguntaProfessorResponseDTO> getPerguntas() {
        return perguntas;
    }
}

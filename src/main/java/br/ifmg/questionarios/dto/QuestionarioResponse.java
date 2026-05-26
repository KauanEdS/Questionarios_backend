package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.Questionario;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;
import java.util.List;

public class QuestionarioResponse extends RepresentationModel<QuestionarioResponse> {

    private Long id;
    private String titulo;
    private String descricao;
    private LocalDateTime dataCriacao;
    private Integer tempoValidadeTokenEmMinutos;
    private ProfessorResponse professor;
    private List<PerguntaProfessorResponse> perguntas;

    public QuestionarioResponse(Questionario questionario) {
        this.id = questionario.getId();
        this.titulo = questionario.getTitulo();
        this.descricao = questionario.getDescricao();
        this.dataCriacao = questionario.getDataCriacao();
        this.tempoValidadeTokenEmMinutos = questionario.getTempoValidadeTokenEmMinutos();
        this.professor = new ProfessorResponse(questionario.getProfessor());
        this.perguntas = questionario.getPerguntas().stream()
                .map(PerguntaProfessorResponse::new)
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

    public ProfessorResponse getProfessor() {
        return professor;
    }

    public List<PerguntaProfessorResponse> getPerguntas() {
        return perguntas;
    }
}

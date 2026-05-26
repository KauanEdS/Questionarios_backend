package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.TokenAcesso;

import java.time.LocalDateTime;
import java.util.List;

public class QuestionarioAcessoResponse {

    private String token;
    private LocalDateTime dataExpiracao;
    private AlunoResponse aluno;
    private Long questionarioId;
    private String titulo;
    private String descricao;
    private List<PerguntaAlunoResponse> perguntas;

    public QuestionarioAcessoResponse(TokenAcesso tokenAcesso) {
        this.token = tokenAcesso.getToken();
        this.dataExpiracao = tokenAcesso.getDataExpiracao();
        this.aluno = new AlunoResponse(tokenAcesso.getAluno());
        this.questionarioId = tokenAcesso.getQuestionario().getId();
        this.titulo = tokenAcesso.getQuestionario().getTitulo();
        this.descricao = tokenAcesso.getQuestionario().getDescricao();
        this.perguntas = tokenAcesso.getQuestionario().getPerguntas().stream()
                .map(PerguntaAlunoResponse::new)
                .toList();
    }

    public String getToken() {
        return token;
    }

    public LocalDateTime getDataExpiracao() {
        return dataExpiracao;
    }

    public AlunoResponse getAluno() {
        return aluno;
    }

    public Long getQuestionarioId() {
        return questionarioId;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public List<PerguntaAlunoResponse> getPerguntas() {
        return perguntas;
    }
}

package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.TokenAcesso;

import java.time.LocalDateTime;

public class EnvioQuestionarioResponse {

    private String token;
    private String link;
    private LocalDateTime dataExpiracao;
    private AlunoResponse aluno;
    private Long questionarioId;
    private String questionarioTitulo;

    public EnvioQuestionarioResponse(TokenAcesso tokenAcesso, String link) {
        this.token = tokenAcesso.getToken();
        this.link = link;
        this.dataExpiracao = tokenAcesso.getDataExpiracao();
        this.aluno = new AlunoResponse(tokenAcesso.getAluno());
        this.questionarioId = tokenAcesso.getQuestionario().getId();
        this.questionarioTitulo = tokenAcesso.getQuestionario().getTitulo();
    }

    public String getToken() {
        return token;
    }

    public String getLink() {
        return link;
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

    public String getQuestionarioTitulo() {
        return questionarioTitulo;
    }
}

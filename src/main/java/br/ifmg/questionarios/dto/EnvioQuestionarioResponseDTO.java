package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.TokenAcesso;

import java.time.LocalDateTime;

public class EnvioQuestionarioResponseDTO {

    private String token;
    private String link;
    private LocalDateTime dataExpiracao;
    private AlunoResponseDTO aluno;
    private Long questionarioId;
    private String questionarioTitulo;

    public EnvioQuestionarioResponseDTO(TokenAcesso tokenAcesso, String link) {
        this.token = tokenAcesso.getToken();
        this.link = link;
        this.dataExpiracao = tokenAcesso.getDataExpiracao();
        this.aluno = new AlunoResponseDTO(tokenAcesso.getAluno());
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

    public AlunoResponseDTO getAluno() {
        return aluno;
    }

    public Long getQuestionarioId() {
        return questionarioId;
    }

    public String getQuestionarioTitulo() {
        return questionarioTitulo;
    }
}

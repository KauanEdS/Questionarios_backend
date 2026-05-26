package br.ifmg.questionarios.dto;

import java.util.List;

public class RespostasResponse {

    private String token;
    private AlunoResponse aluno;
    private Long questionarioId;
    private String questionarioTitulo;
    private List<RespostaAlunoResponse> respostas;

    public RespostasResponse(String token, AlunoResponse aluno, Long questionarioId,
                             String questionarioTitulo, List<RespostaAlunoResponse> respostas) {
        this.token = token;
        this.aluno = aluno;
        this.questionarioId = questionarioId;
        this.questionarioTitulo = questionarioTitulo;
        this.respostas = respostas;
    }

    public String getToken() {
        return token;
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

    public List<RespostaAlunoResponse> getRespostas() {
        return respostas;
    }
}

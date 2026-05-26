package br.ifmg.questionarios.dto;

import java.util.List;

public class EstatisticaQuestionarioResponse {

    private Long questionarioId;
    private String titulo;
    private long totalQuestionariosRespondidos;
    private List<EstatisticaPerguntaResponse> perguntas;

    public EstatisticaQuestionarioResponse(Long questionarioId, String titulo, long totalQuestionariosRespondidos,
                                           List<EstatisticaPerguntaResponse> perguntas) {
        this.questionarioId = questionarioId;
        this.titulo = titulo;
        this.totalQuestionariosRespondidos = totalQuestionariosRespondidos;
        this.perguntas = perguntas;
    }

    public Long getQuestionarioId() {
        return questionarioId;
    }

    public String getTitulo() {
        return titulo;
    }

    public long getTotalQuestionariosRespondidos() {
        return totalQuestionariosRespondidos;
    }

    public List<EstatisticaPerguntaResponse> getPerguntas() {
        return perguntas;
    }
}

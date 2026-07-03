package br.ifmg.questionarios.dto;

import org.springframework.hateoas.RepresentationModel;

import java.util.List;

public class EstatisticaQuestionarioResponseDTO extends RepresentationModel<EstatisticaQuestionarioResponseDTO> {

    private Long questionarioId;
    private String titulo;
    private long totalQuestionariosRespondidos;
    private List<EstatisticaPerguntaResponseDTO> perguntas;

    public EstatisticaQuestionarioResponseDTO(Long questionarioId, String titulo, long totalQuestionariosRespondidos,
                                           List<EstatisticaPerguntaResponseDTO> perguntas) {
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

    public List<EstatisticaPerguntaResponseDTO> getPerguntas() {
        return perguntas;
    }
}

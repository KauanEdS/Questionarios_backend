package br.ifmg.questionarios.dto;

import java.math.BigDecimal;

public class EstatisticaPerguntaResponseDTO {

    private Long perguntaId;
    private String enunciado;
    private long quantidadeCorretas;
    private long quantidadeIncorretas;
    private BigDecimal percentualAcertos;
    private BigDecimal percentualErros;

    public EstatisticaPerguntaResponseDTO(Long perguntaId, String enunciado, long quantidadeCorretas,
                                       long quantidadeIncorretas, BigDecimal percentualAcertos,
                                       BigDecimal percentualErros) {
        this.perguntaId = perguntaId;
        this.enunciado = enunciado;
        this.quantidadeCorretas = quantidadeCorretas;
        this.quantidadeIncorretas = quantidadeIncorretas;
        this.percentualAcertos = percentualAcertos;
        this.percentualErros = percentualErros;
    }

    public Long getPerguntaId() {
        return perguntaId;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public long getQuantidadeCorretas() {
        return quantidadeCorretas;
    }

    public long getQuantidadeIncorretas() {
        return quantidadeIncorretas;
    }

    public BigDecimal getPercentualAcertos() {
        return percentualAcertos;
    }

    public BigDecimal getPercentualErros() {
        return percentualErros;
    }
}

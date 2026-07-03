package br.ifmg.questionarios.dto;

import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ResultadoResponseDTO extends RepresentationModel<ResultadoResponseDTO> {

    private String token;
    private AlunoResponseDTO aluno;
    private Long questionarioId;
    private String questionarioTitulo;
    private BigDecimal notaFinal;
    private BigDecimal pontuacaoMaxima;
    private long quantidadeAcertos;
    private long quantidadeErros;
    private BigDecimal percentualAproveitamento;

    public ResultadoResponseDTO(String token, AlunoResponseDTO aluno, Long questionarioId, String questionarioTitulo,
                             BigDecimal notaFinal, BigDecimal pontuacaoMaxima, long quantidadeAcertos,
                             long quantidadeErros) {
        this.token = token;
        this.aluno = aluno;
        this.questionarioId = questionarioId;
        this.questionarioTitulo = questionarioTitulo;
        this.notaFinal = notaFinal.setScale(2, RoundingMode.HALF_UP);
        this.pontuacaoMaxima = pontuacaoMaxima.setScale(2, RoundingMode.HALF_UP);
        this.quantidadeAcertos = quantidadeAcertos;
        this.quantidadeErros = quantidadeErros;
        this.percentualAproveitamento = calcularPercentual(notaFinal, pontuacaoMaxima);
    }

    private BigDecimal calcularPercentual(BigDecimal notaFinal, BigDecimal pontuacaoMaxima) {
        if (pontuacaoMaxima.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return notaFinal.multiply(BigDecimal.valueOf(100))
                .divide(pontuacaoMaxima, 2, RoundingMode.HALF_UP);
    }

    public String getToken() {
        return token;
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

    public BigDecimal getNotaFinal() {
        return notaFinal;
    }

    public BigDecimal getPontuacaoMaxima() {
        return pontuacaoMaxima;
    }

    public long getQuantidadeAcertos() {
        return quantidadeAcertos;
    }

    public long getQuantidadeErros() {
        return quantidadeErros;
    }

    public BigDecimal getPercentualAproveitamento() {
        return percentualAproveitamento;
    }
}

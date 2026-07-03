package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.Pergunta;
import br.ifmg.questionarios.entity.TipoPergunta;

import java.math.BigDecimal;
import java.util.List;

public class PerguntaAlunoResponseDTO {

    private Long id;
    private String enunciado;
    private TipoPergunta tipo;
    private BigDecimal pontuacao;
    private List<AlternativaAlunoResponseDTO> alternativas;

    public PerguntaAlunoResponseDTO(Pergunta pergunta) {
        this.id = pergunta.getId();
        this.enunciado = pergunta.getEnunciado();
        this.tipo = pergunta.getTipo();
        this.pontuacao = pergunta.getPontuacao();
        this.alternativas = pergunta.getAlternativas().stream()
                .map(AlternativaAlunoResponseDTO::new)
                .toList();
    }

    public Long getId() {
        return id;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public TipoPergunta getTipo() {
        return tipo;
    }

    public BigDecimal getPontuacao() {
        return pontuacao;
    }

    public List<AlternativaAlunoResponseDTO> getAlternativas() {
        return alternativas;
    }
}

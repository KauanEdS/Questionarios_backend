package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.RespostaAluno;

import java.math.BigDecimal;

public class RespostaAlunoResponseDTO {

    private Long id;
    private Long perguntaId;
    private String enunciado;
    private BigDecimal pontuacao;
    private Long alternativaEscolhidaId;
    private String alternativaEscolhidaTexto;
    private boolean correta;

    public RespostaAlunoResponseDTO(RespostaAluno resposta) {
        this.id = resposta.getId();
        this.perguntaId = resposta.getPergunta().getId();
        this.enunciado = resposta.getPergunta().getEnunciado();
        this.pontuacao = resposta.getPergunta().getPontuacao();
        this.alternativaEscolhidaId = resposta.getAlternativaEscolhida().getId();
        this.alternativaEscolhidaTexto = resposta.getAlternativaEscolhida().getTexto();
        this.correta = resposta.isCorreta();
    }

    public Long getId() {
        return id;
    }

    public Long getPerguntaId() {
        return perguntaId;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public BigDecimal getPontuacao() {
        return pontuacao;
    }

    public Long getAlternativaEscolhidaId() {
        return alternativaEscolhidaId;
    }

    public String getAlternativaEscolhidaTexto() {
        return alternativaEscolhidaTexto;
    }

    public boolean isCorreta() {
        return correta;
    }
}

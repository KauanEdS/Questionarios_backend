package br.ifmg.questionarios.dto;

import br.ifmg.questionarios.entity.TokenAcesso;

import java.time.LocalDateTime;
import java.util.List;

public class QuestionarioAcessoResponseDTO {

    private String token;
    private LocalDateTime dataExpiracao;
    private AlunoResponseDTO aluno;
    private Long questionarioId;
    private String titulo;
    private String descricao;
    private List<PerguntaAlunoResponseDTO> perguntas;

    public QuestionarioAcessoResponseDTO(TokenAcesso tokenAcesso) {
        this.token = tokenAcesso.getToken();
        this.dataExpiracao = tokenAcesso.getDataExpiracao();
        this.aluno = new AlunoResponseDTO(tokenAcesso.getAluno());
        this.questionarioId = tokenAcesso.getQuestionario().getId();
        this.titulo = tokenAcesso.getQuestionario().getTitulo();
        this.descricao = tokenAcesso.getQuestionario().getDescricao();
        this.perguntas = tokenAcesso.getQuestionario().getPerguntas().stream()
                .map(PerguntaAlunoResponseDTO::new)
                .toList();
    }

    public String getToken() {
        return token;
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

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public List<PerguntaAlunoResponseDTO> getPerguntas() {
        return perguntas;
    }
}

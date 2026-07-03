package br.ifmg.questionarios.dto;

import org.springframework.hateoas.RepresentationModel;

import java.util.List;

public class RespostasResponseDTO extends RepresentationModel<RespostasResponseDTO> {

    private String token;
    private AlunoResponseDTO aluno;
    private Long questionarioId;
    private String questionarioTitulo;
    private List<RespostaAlunoResponseDTO> respostas;

    public RespostasResponseDTO(String token, AlunoResponseDTO aluno, Long questionarioId,
                             String questionarioTitulo, List<RespostaAlunoResponseDTO> respostas) {
        this.token = token;
        this.aluno = aluno;
        this.questionarioId = questionarioId;
        this.questionarioTitulo = questionarioTitulo;
        this.respostas = respostas;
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

    public List<RespostaAlunoResponseDTO> getRespostas() {
        return respostas;
    }
}

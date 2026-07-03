package br.ifmg.questionarios.dto;

public class AuthLoginResponseDTO {

    private String token;
    private String tipo = "Bearer";
    private Long expiresInMinutes;
    private ProfessorResponseDTO professor;

    public AuthLoginResponseDTO(String token, Long expiresInMinutes, ProfessorResponseDTO professor) {
        this.token = token;
        this.expiresInMinutes = expiresInMinutes;
        this.professor = professor;
    }

    public String getToken() {
        return token;
    }

    public String getTipo() {
        return tipo;
    }

    public Long getExpiresInMinutes() {
        return expiresInMinutes;
    }

    public ProfessorResponseDTO getProfessor() {
        return professor;
    }
}

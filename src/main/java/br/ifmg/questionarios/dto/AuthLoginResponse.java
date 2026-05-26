package br.ifmg.questionarios.dto;

public class AuthLoginResponse {

    private String token;
    private String tipo = "Bearer";
    private Long expiresInMinutes;
    private ProfessorResponse professor;

    public AuthLoginResponse(String token, Long expiresInMinutes, ProfessorResponse professor) {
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

    public ProfessorResponse getProfessor() {
        return professor;
    }
}

package br.ifmg.questionarios.service;

import br.ifmg.questionarios.dto.AuthLoginRequest;
import br.ifmg.questionarios.dto.AuthLoginResponse;
import br.ifmg.questionarios.dto.ProfessorResponse;
import br.ifmg.questionarios.entity.Professor;
import br.ifmg.questionarios.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final ProfessorService professorService;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, ProfessorService professorService,
                       JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.professorService = professorService;
        this.jwtService = jwtService;
    }

    public AuthLoginResponse login(AuthLoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha())
        );

        Professor professor = professorService.buscarPorEmail(request.email());
        String token = jwtService.generateToken(professor);
        return new AuthLoginResponse(token, jwtService.getExpirationMinutes(), new ProfessorResponse(professor));
    }
}

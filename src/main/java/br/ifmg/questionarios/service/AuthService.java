package br.ifmg.questionarios.service;

import br.ifmg.questionarios.dto.AuthLoginRequestDTO;
import br.ifmg.questionarios.dto.AuthLoginResponseDTO;
import br.ifmg.questionarios.dto.NewPasswordDTO;
import br.ifmg.questionarios.dto.ProfessorResponseDTO;
import br.ifmg.questionarios.dto.RequestTokenDTO;
import br.ifmg.questionarios.entity.PasswordRecover;
import br.ifmg.questionarios.entity.Professor;
import br.ifmg.questionarios.exception.ResourceNotFoundException;
import br.ifmg.questionarios.repository.PasswordRecoveryRepository;
import br.ifmg.questionarios.repository.ProfessorRepository;
import br.ifmg.questionarios.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final ProfessorService professorService;
    private final JwtService jwtService;
    private final ProfessorRepository professorRepository;
    private final PasswordRecoveryRepository passwordRecoverRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailQuestionarioService emailQuestionarioService;

    @Value("${email.password-recover.uri}")
    private String recoverUri;

    @Value("${email.password-recover.token.minutes}")
    private Long tokenMinutes;

    public AuthService(AuthenticationManager authenticationManager, ProfessorService professorService,
                       JwtService jwtService, ProfessorRepository professorRepository,
                       PasswordRecoveryRepository passwordRecoverRepository, PasswordEncoder passwordEncoder,
                       EmailQuestionarioService emailQuestionarioService) {
        this.authenticationManager = authenticationManager;
        this.professorService = professorService;
        this.jwtService = jwtService;
        this.professorRepository = professorRepository;
        this.passwordRecoverRepository = passwordRecoverRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailQuestionarioService = emailQuestionarioService;
    }

    public AuthLoginResponseDTO login(AuthLoginRequestDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha())
        );

        Professor professor = professorService.buscarPorEmail(request.email());
        String token = jwtService.generateToken(professor);
        return new AuthLoginResponseDTO(token, jwtService.getExpirationMinutes(), new ProfessorResponseDTO(professor));
    }

    @Transactional
    public void createRecoverToken(RequestTokenDTO request) {
        Professor professor = professorRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado"));

        passwordRecoverRepository.deleteByEmail(professor.getEmail());

        String token = UUID.randomUUID().toString();
        Instant expiration = Instant.now().plusSeconds(tokenMinutes * 60L);

        PasswordRecover passwordRecover = new PasswordRecover();
        passwordRecover.setToken(token);
        passwordRecover.setEmail(professor.getEmail());
        passwordRecover.setExpiration(expiration);
        passwordRecoverRepository.save(passwordRecover);

        String link = recoverUri + token;
        emailQuestionarioService.enviarRecuperacaoSenha(professor.getEmail(), link, token, expiration);
    }

    @Transactional
    public void saveNewPassword(NewPasswordDTO request) {
        List<PasswordRecover> list = passwordRecoverRepository.searchValidTokens(request.getToken(), Instant.now());

        if (list.isEmpty()) {
            throw new ResourceNotFoundException("Token nao encontrado ou expirado");
        }

        PasswordRecover passwordRecover = list.get(0);

        Professor professor = professorRepository.findByEmail(passwordRecover.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado"));

        professor.setSenha(passwordEncoder.encode(request.getPassword()));
        professorRepository.save(professor);
        passwordRecoverRepository.delete(passwordRecover);
    }
}

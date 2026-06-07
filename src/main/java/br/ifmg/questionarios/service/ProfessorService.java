package br.ifmg.questionarios.service;

import br.ifmg.questionarios.dto.ProfessorRequest;
import br.ifmg.questionarios.dto.ProfessorEmailUpdateRequest;
import br.ifmg.questionarios.dto.ProfessorNameUpdateRequest;
import br.ifmg.questionarios.dto.ProfessorPasswordUpdateRequest;
import br.ifmg.questionarios.dto.ProfessorResponse;
import br.ifmg.questionarios.entity.Professor;
import br.ifmg.questionarios.exception.BusinessException;
import br.ifmg.questionarios.exception.ResourceNotFoundException;
import br.ifmg.questionarios.repository.ProfessorRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfessorService implements UserDetailsService {

    private final ProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfessorService(ProfessorRepository professorRepository, PasswordEncoder passwordEncoder) {
        this.professorRepository = professorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ProfessorResponse cadastrar(ProfessorRequest request) {
        if (professorRepository.existsByEmail(request.email())) {
            throw new BusinessException("Ja existe professor cadastrado com este email");
        }

        Professor professor = new Professor();
        professor.setNome(request.nome());
        professor.setEmail(request.email());
        professor.setSenha(passwordEncoder.encode(request.senha()));

        return new ProfessorResponse(professorRepository.save(professor));
    }

    @Transactional(readOnly = true)
    public Professor buscarPorEmail(String email) {
        return professorRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado"));
    }

    @Transactional(readOnly = true)
    public List<ProfessorResponse> listar() {
        return professorRepository.findAll().stream()
                .map(ProfessorResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProfessorResponse buscarPerfil(String professorEmail) {
        return new ProfessorResponse(buscarPorEmail(professorEmail));
    }

    @Transactional
    public ProfessorResponse atualizarNome(String professorEmail, ProfessorNameUpdateRequest request) {
        Professor professor = buscarPorEmail(professorEmail);
        professor.setNome(request.nome());
        return new ProfessorResponse(professorRepository.save(professor));
    }

    @Transactional
    public ProfessorResponse atualizarEmail(String professorEmail, ProfessorEmailUpdateRequest request) {
        Professor professor = buscarPorEmail(professorEmail);

        if (professorRepository.existsByEmailAndIdNot(request.email(), professor.getId())) {
            throw new BusinessException("Ja existe professor cadastrado com este email");
        }

        professor.setEmail(request.email());
        return new ProfessorResponse(professorRepository.save(professor));
    }

    @Transactional
    public void alterarSenha(String professorEmail, ProfessorPasswordUpdateRequest request) {
        Professor professor = buscarPorEmail(professorEmail);

        if (!passwordEncoder.matches(request.senhaAtual(), professor.getSenha())) {
            throw new BusinessException("Senha atual invalida");
        }

        professor.setSenha(passwordEncoder.encode(request.novaSenha()));
        professorRepository.save(professor);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return professorRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Professor nao encontrado"));
    }
}

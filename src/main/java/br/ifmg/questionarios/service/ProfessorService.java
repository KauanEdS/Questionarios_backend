package br.ifmg.questionarios.service;

import br.ifmg.questionarios.dto.ProfessorRequestDTO;
import br.ifmg.questionarios.dto.ProfessorEmailUpdateRequestDTO;
import br.ifmg.questionarios.dto.ProfessorNameUpdateRequestDTO;
import br.ifmg.questionarios.dto.ProfessorPasswordUpdateRequestDTO;
import br.ifmg.questionarios.dto.ProfessorResponseDTO;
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
    public ProfessorResponseDTO cadastrar(ProfessorRequestDTO request) {
        if (professorRepository.existsByEmail(request.email())) {
            throw new BusinessException("Ja existe professor cadastrado com este email");
        }

        Professor professor = new Professor();
        professor.setNome(request.nome());
        professor.setEmail(request.email());
        professor.setSenha(passwordEncoder.encode(request.senha()));

        return new ProfessorResponseDTO(professorRepository.save(professor));
    }

    @Transactional(readOnly = true)
    public Professor buscarPorEmail(String email) {
        return professorRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado"));
    }

    @Transactional(readOnly = true)
    public List<ProfessorResponseDTO> listar() {
        return professorRepository.findAll().stream()
                .map(ProfessorResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProfessorResponseDTO buscarPerfil(String professorEmail) {
        return new ProfessorResponseDTO(buscarPorEmail(professorEmail));
    }

    @Transactional
    public ProfessorResponseDTO atualizarNome(String professorEmail, ProfessorNameUpdateRequestDTO request) {
        Professor professor = buscarPorEmail(professorEmail);
        professor.setNome(request.nome());
        return new ProfessorResponseDTO(professorRepository.save(professor));
    }

    @Transactional
    public ProfessorResponseDTO atualizarEmail(String professorEmail, ProfessorEmailUpdateRequestDTO request) {
        Professor professor = buscarPorEmail(professorEmail);

        if (professorRepository.existsByEmailAndIdNot(request.email(), professor.getId())) {
            throw new BusinessException("Ja existe professor cadastrado com este email");
        }

        professor.setEmail(request.email());
        return new ProfessorResponseDTO(professorRepository.save(professor));
    }

    @Transactional
    public void alterarSenha(String professorEmail, ProfessorPasswordUpdateRequestDTO request) {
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

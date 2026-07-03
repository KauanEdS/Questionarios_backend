package br.ifmg.questionarios.service;

import br.ifmg.questionarios.dto.AlunoRequestDTO;
import br.ifmg.questionarios.dto.AlunoResponseDTO;
import br.ifmg.questionarios.entity.Aluno;
import br.ifmg.questionarios.exception.BusinessException;
import br.ifmg.questionarios.exception.ResourceNotFoundException;
import br.ifmg.questionarios.repository.AlunoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;

    public AlunoService(AlunoRepository alunoRepository) {
        this.alunoRepository = alunoRepository;
    }

    @Transactional
    public AlunoResponseDTO cadastrar(AlunoRequestDTO request) {
        if (alunoRepository.existsByEmail(request.email())) {
            throw new BusinessException("Ja existe aluno cadastrado com este email");
        }
        if (alunoRepository.existsByMatricula(request.matricula())) {
            throw new BusinessException("Ja existe aluno cadastrado com esta matricula");
        }

        Aluno aluno = new Aluno();
        aluno.setNome(request.nome());
        aluno.setEmail(request.email());
        aluno.setMatricula(request.matricula());

        return new AlunoResponseDTO(alunoRepository.save(aluno));
    }

    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> listar() {
        return alunoRepository.findAll().stream()
                .map(AlunoResponseDTO::new)
                .toList();
    }

    @Transactional
    public AlunoResponseDTO atualizar(Long id, AlunoRequestDTO request) {
        Aluno aluno = buscarEntidadePorId(id);

        if (alunoRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new BusinessException("Ja existe aluno cadastrado com este email");
        }
        if (alunoRepository.existsByMatriculaAndIdNot(request.matricula(), id)) {
            throw new BusinessException("Ja existe aluno cadastrado com esta matricula");
        }

        aluno.setNome(request.nome());
        aluno.setEmail(request.email());
        aluno.setMatricula(request.matricula());

        return new AlunoResponseDTO(alunoRepository.save(aluno));
    }

    @Transactional(readOnly = true)
    public Aluno buscarEntidadePorId(Long id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno nao encontrado"));
    }
}

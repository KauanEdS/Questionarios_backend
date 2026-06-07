package br.ifmg.questionarios.service;

import br.ifmg.questionarios.dto.AlunoRequest;
import br.ifmg.questionarios.dto.AlunoResponse;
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
    public AlunoResponse cadastrar(AlunoRequest request) {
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

        return new AlunoResponse(alunoRepository.save(aluno));
    }

    @Transactional(readOnly = true)
    public List<AlunoResponse> listar() {
        return alunoRepository.findAll().stream()
                .map(AlunoResponse::new)
                .toList();
    }

    @Transactional
    public AlunoResponse atualizar(Long id, AlunoRequest request) {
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

        return new AlunoResponse(alunoRepository.save(aluno));
    }

    @Transactional(readOnly = true)
    public Aluno buscarEntidadePorId(Long id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno nao encontrado"));
    }
}

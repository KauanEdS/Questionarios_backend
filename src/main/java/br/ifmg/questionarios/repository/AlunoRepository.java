package br.ifmg.questionarios.repository;

import br.ifmg.questionarios.entity.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    boolean existsByEmail(String email);

    boolean existsByMatricula(String matricula);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByMatriculaAndIdNot(String matricula, Long id);
}

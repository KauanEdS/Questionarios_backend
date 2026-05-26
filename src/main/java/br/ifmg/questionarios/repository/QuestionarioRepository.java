package br.ifmg.questionarios.repository;

import br.ifmg.questionarios.entity.Questionario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionarioRepository extends JpaRepository<Questionario, Long> {

    List<Questionario> findByProfessorIdOrderByDataCriacaoDesc(Long professorId);
}

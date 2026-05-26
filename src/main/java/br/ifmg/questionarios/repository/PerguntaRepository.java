package br.ifmg.questionarios.repository;

import br.ifmg.questionarios.entity.Pergunta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PerguntaRepository extends JpaRepository<Pergunta, Long> {

    List<Pergunta> findByQuestionarioId(Long questionarioId);
}

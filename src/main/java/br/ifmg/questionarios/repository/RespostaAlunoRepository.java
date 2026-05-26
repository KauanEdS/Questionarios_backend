package br.ifmg.questionarios.repository;

import br.ifmg.questionarios.entity.RespostaAluno;
import br.ifmg.questionarios.entity.TokenAcesso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RespostaAlunoRepository extends JpaRepository<RespostaAluno, Long> {

    List<RespostaAluno> findByTokenAcesso(TokenAcesso tokenAcesso);

    List<RespostaAluno> findByQuestionarioId(Long questionarioId);
}

package br.ifmg.questionarios.repository;

import br.ifmg.questionarios.entity.Alternativa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlternativaRepository extends JpaRepository<Alternativa, Long> {
}

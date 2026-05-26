package br.ifmg.questionarios.repository;

import br.ifmg.questionarios.entity.TokenAcesso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenAcessoRepository extends JpaRepository<TokenAcesso, Long> {

    Optional<TokenAcesso> findByToken(String token);

    boolean existsByToken(String token);
}

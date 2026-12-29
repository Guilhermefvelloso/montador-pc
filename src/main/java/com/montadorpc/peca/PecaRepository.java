package com.montadorpc.peca;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PecaRepository extends JpaRepository<Peca, Long> {

    Optional<Peca> findByCodigo(String codigo);

    List<Peca> findAllByCodigoIn(Collection<String> codigos);

    List<Peca> findAllByOrderByPrecoAscIdAsc();

    @Query("select p from Peca p where type(p) = :classe order by p.preco, p.id")
    List<Peca> listarPorClasse(Class<? extends Peca> classe);
}

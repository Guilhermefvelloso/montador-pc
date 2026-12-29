package com.montadorpc.salvas;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Toda busca leva o dono junto, para ninguém alcançar a montagem de outra pessoa. */
interface MontagemSalvaRepository extends JpaRepository<MontagemSalva, Long> {

    List<MontagemSalva> findAllByUsuarioIdOrderByAtualizadaEmDescIdDesc(Long usuarioId);

    Optional<MontagemSalva> findByIdAndUsuarioId(Long id, Long usuarioId);
}

package com.turismo.repository;

import com.turismo.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
    Optional<Favorito> findByPontoIdAndUsuarioId(Long pontoId, Long usuarioId);
    List<Favorito> findByUsuarioId(Long usuarioId);
    boolean existsByPontoIdAndUsuarioId(Long pontoId, Long usuarioId);
}


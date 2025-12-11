package com.turismo.repository;

import com.turismo.model.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {
    Optional<Avaliacao> findByPontoIdAndUsuarioId(Long pontoId, Long usuarioId);
    
    @Query("SELECT AVG(a.nota) FROM Avaliacao a WHERE a.ponto.id = :pontoId")
    Double calcularMediaNota(@Param("pontoId") Long pontoId);
    
    long countByPontoId(Long pontoId);
    
    List<Avaliacao> findByPontoId(Long pontoId);
}


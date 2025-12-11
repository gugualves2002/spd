package com.turismo.repository;

import com.turismo.model.PontoTuristico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PontoTuristicoRepository extends JpaRepository<PontoTuristico, Long> {
    
    Optional<PontoTuristico> findByNomeAndCidade(String nome, String cidade);
    
    Page<PontoTuristico> findByCidade(String cidade, Pageable pageable);
    
    Page<PontoTuristico> findByEstado(String estado, Pageable pageable);
    
    Page<PontoTuristico> findByPais(String pais, Pageable pageable);
    
    @Query("SELECT p FROM PontoTuristico p WHERE p.notaMedia >= :notaMinima")
    Page<PontoTuristico> findByNotaMediaGreaterThanEqual(@Param("notaMinima") Double notaMinima, Pageable pageable);
    
    @Query("SELECT p FROM PontoTuristico p WHERE " +
           "(:cidade IS NULL OR p.cidade = :cidade) AND " +
           "(:notaMinima IS NULL OR p.notaMedia >= :notaMinima)")
    Page<PontoTuristico> findByCidadeAndNotaMedia(
        @Param("cidade") String cidade,
        @Param("notaMinima") Double notaMinima,
        Pageable pageable
    );
    
    @Query(value = "SELECT * FROM pontos_turisticos p WHERE " +
           "(:lat IS NULL OR :lng IS NULL OR " +
           "(6371 * acos(cos(radians(:lat)) * cos(radians(p.latitude)) * " +
           "cos(radians(p.longitude) - radians(:lng)) + " +
           "sin(radians(:lat)) * sin(radians(p.latitude)))) <= :raio)",
           nativeQuery = true)
    List<PontoTuristico> findNearby(
        @Param("lat") BigDecimal latitude,
        @Param("lng") BigDecimal longitude,
        @Param("raio") Double raioKm
    );
    
    List<PontoTuristico> findAll();
    
    @Query("SELECT DISTINCT p.cidade FROM PontoTuristico p WHERE p.cidade IS NOT NULL ORDER BY p.cidade")
    List<String> findDistinctCidades();
    
    @Query("SELECT DISTINCT p.estado FROM PontoTuristico p WHERE p.estado IS NOT NULL ORDER BY p.estado")
    List<String> findDistinctEstados();
    
    @Query("SELECT p FROM PontoTuristico p WHERE " +
           "(:cidade IS NULL OR p.cidade = :cidade) AND " +
           "(:estado IS NULL OR p.estado = :estado) AND " +
           "(:notaMinima IS NULL OR p.notaMedia >= :notaMinima)")
    Page<PontoTuristico> findByFiltersCustom(
        @Param("cidade") String cidade,
        @Param("estado") String estado,
        @Param("notaMinima") Double notaMinima,
        Pageable pageable
    );
}


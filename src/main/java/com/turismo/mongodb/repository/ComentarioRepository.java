package com.turismo.mongodb.repository;

import com.turismo.mongodb.model.Comentario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComentarioRepository extends MongoRepository<Comentario, String> {
    Page<Comentario> findByPontoIdOrderByCreatedAtDesc(Long pontoId, Pageable pageable);
    List<Comentario> findByPontoId(Long pontoId);
    List<Comentario> findByUsuarioId(Long usuarioId);
    void deleteByPontoId(Long pontoId);
    void deleteByUsuarioId(Long usuarioId);
}


package com.turismo.mongodb.repository;

import com.turismo.mongodb.model.Foto;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FotoRepository extends MongoRepository<Foto, String> {
    List<Foto> findByPontoId(Long pontoId);
    long countByPontoId(Long pontoId);
    void deleteByPontoId(Long pontoId);
    void deleteByUsuarioId(Long usuarioId);
}


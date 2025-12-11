package com.turismo.mongodb.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Document(collection = "comentarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comentario {

    @Id
    private String id;

    private Long pontoId;
    private Long usuarioId;
    
    @org.springframework.data.mongodb.core.mapping.Field("texto")
    private String texto;
    
    private LocalDateTime createdAt;
    private Map<String, Object> metadata;
    private List<Resposta> respostas = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Resposta {
        private Long usuarioId;
        private String texto;
        private LocalDateTime data;
    }
}


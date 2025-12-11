package com.turismo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class ComentarioDTO {
    private String id;
    
    @NotNull(message = "Ponto turístico é obrigatório")
    private Long pontoId;
    
    @NotBlank(message = "Comentário não pode ser vazio")
    @Size(max = 500, message = "Comentário deve ter no máximo 500 caracteres")
    private String texto;
    
    private Long usuarioId;
    private String usuarioLogin;
    private LocalDateTime createdAt;
    private Map<String, Object> metadata;
    private List<ComentarioDTO.RespostaDTO> respostas;

    @Data
    public static class RespostaDTO {
        private Long usuarioId;
        private String texto;
        private LocalDateTime data;
    }
}


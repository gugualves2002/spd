package com.turismo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AvaliacaoDTO {
    private Long id;
    
    @NotNull(message = "Ponto turístico é obrigatório")
    private Long pontoId;
    
    @Min(value = 1, message = "Nota deve ser entre 1 e 5")
    @Max(value = 5, message = "Nota deve ser entre 1 e 5")
    @NotNull(message = "Nota é obrigatória")
    private Integer nota;
    
    private String comentario;
    private Long usuarioId;
    private String usuarioLogin;
    private LocalDateTime createdAt;
}


package com.turismo.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class FotoDTO {
    @NotNull(message = "Ponto turístico é obrigatório")
    private Long pontoId;
    
    @Size(max = 100, message = "Título deve ter no máximo 100 caracteres")
    private String titulo;
    
    @NotNull(message = "Arquivo é obrigatório")
    private MultipartFile arquivo;
}


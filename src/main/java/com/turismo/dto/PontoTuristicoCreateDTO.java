package com.turismo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PontoTuristicoCreateDTO {
    @NotBlank(message = "Nome é obrigatório")
    private String nome;
    
    @NotBlank(message = "Descrição é obrigatória")
    private String descricao;
    
    @NotBlank(message = "Cidade é obrigatória")
    private String cidade;
    
    private String estado;
    private String pais;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String endereco;
}


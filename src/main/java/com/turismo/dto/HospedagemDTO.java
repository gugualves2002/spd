package com.turismo.dto;

import com.turismo.model.Hospedagem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HospedagemDTO {
    private Long id;
    
    @NotNull(message = "Ponto turístico é obrigatório")
    private Long pontoId;
    
    @NotBlank(message = "Nome é obrigatório")
    private String nome;
    
    private String endereco;
    private String telefone;
    private BigDecimal precoMedio;
    private Hospedagem.TipoHospedagem tipo;
    private String linkReserva;
}


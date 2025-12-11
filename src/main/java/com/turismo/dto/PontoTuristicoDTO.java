package com.turismo.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PontoTuristicoDTO {
    private Long id;
    private String nome;
    private String descricao;
    private String cidade;
    private String estado;
    private String pais;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String endereco;
    private Long criadoPorId;
    private String criadoPorLogin;
    private Double notaMedia;
    private LocalDateTime createdAt;
    private String fotoUrl; // URL da primeira foto do ponto turístico
}


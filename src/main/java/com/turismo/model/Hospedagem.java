package com.turismo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "hospedagens")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Hospedagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ponto_id", nullable = false)
    @NotNull(message = "Ponto turístico é obrigatório")
    private PontoTuristico ponto;

    @NotBlank(message = "Nome é obrigatório")
    @Column(nullable = false)
    private String nome;

    @Column
    private String endereco;

    @Column
    private String telefone;

    @Positive(message = "Preço médio deve ser positivo")
    @Column(name = "preco_medio", precision = 10, scale = 2)
    private BigDecimal precoMedio;

    @Enumerated(EnumType.STRING)
    @Column
    private TipoHospedagem tipo;

    @Column(name = "link_reserva")
    private String linkReserva;

    public enum TipoHospedagem {
        HOTEL, POUSADA, HOSTEL, APARTAMENTO, OUTRO
    }
}


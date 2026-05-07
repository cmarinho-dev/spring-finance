package br.com.financas.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * Pagamento de uma conta recorrente em um determinado mes/ano.
 * Permite marcar a conta de Maio como paga sem afetar Junho.
 */
@Entity
@Table(name = "pagamento_conta",
       uniqueConstraints = @UniqueConstraint(columnNames = {"conta_id", "ano_mes_referencia"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagamentoConta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conta_id", nullable = false)
    private ContaRecorrente conta;

    /** Mes/ano de referencia (ex: 2026-05). */
    @Column(name = "ano_mes_referencia", nullable = false, length = 7)
    private String anoMesReferencia;

    @Column(name = "valor_pago", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorPago;

    @Column(name = "data_pagamento", nullable = false)
    private LocalDate dataPagamento;

    @Column(length = 300)
    private String observacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void onCreate() {
        this.criadoEm = LocalDateTime.now();
    }

    @Transient
    public YearMonth getReferencia() {
        return YearMonth.parse(anoMesReferencia);
    }
}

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
 * Registro de pagamento (total ou parcial) de uma fatura de cartao.
 * A fatura em si eh calculada dinamicamente; aqui guardamos apenas os pagamentos.
 */
@Entity
@Table(name = "pagamento_fatura")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagamentoFatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cartao_id", nullable = false)
    private Cartao cartao;

    /** Mes/ano de referencia da fatura (ex: 2026-05). */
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

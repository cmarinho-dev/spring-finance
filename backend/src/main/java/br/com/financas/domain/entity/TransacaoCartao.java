package br.com.financas.domain.entity;

import br.com.financas.domain.enums.Categoria;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Compra realizada no cartao de credito. Pode ser parcelada.
 * Cada compra eh registrada uma vez aqui; o calculo de em qual fatura ela cai
 * eh feito dinamicamente pelo FaturaService com base no diaFechamento do cartao
 * e na parcela atual.
 */
@Entity
@Table(name = "transacao_cartao")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransacaoCartao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cartao_id", nullable = false)
    private Cartao cartao;

    @Column(nullable = false, length = 200)
    private String descricao;

    /** Valor TOTAL da compra (somatorio de todas as parcelas). */
    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "data_compra", nullable = false)
    private LocalDate dataCompra;

    @Column(name = "total_parcelas", nullable = false)
    @Builder.Default
    private Integer totalParcelas = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Categoria categoria;

    @Column(length = 300)
    private String observacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void onCreate() {
        this.criadoEm = LocalDateTime.now();
    }

    /** Valor de cada parcela. */
    @Transient
    public BigDecimal getValorParcela() {
        if (valorTotal == null || totalParcelas == null || totalParcelas == 0) {
            return BigDecimal.ZERO;
        }
        return valorTotal.divide(BigDecimal.valueOf(totalParcelas), 2, java.math.RoundingMode.HALF_UP);
    }
}

package br.com.financas.domain.entity;

import br.com.financas.domain.enums.BandeiraCartao;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Cartao de credito.
 * - diaFechamento: dia do mes em que o ciclo da fatura fecha.
 * - diaVencimento: dia do mes em que a fatura deve ser paga.
 */
@Entity
@Table(name = "cartao")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cartao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 80)
    private String apelido;

    @Column(name = "ultimos_quatro_digitos", length = 4)
    private String ultimosQuatroDigitos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BandeiraCartao bandeira;

    @Column(name = "limite_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal limiteTotal;

    @Column(name = "dia_fechamento", nullable = false)
    private Integer diaFechamento;

    @Column(name = "dia_vencimento", nullable = false)
    private Integer diaVencimento;

    /** Quantos dias antes do fechamento avisar. */
    @Column(name = "dias_alerta_fechamento", nullable = false)
    @Builder.Default
    private Integer diasAlertaFechamento = 3;

    /** Quantos dias antes do vencimento avisar. */
    @Column(name = "dias_alerta_vencimento", nullable = false)
    @Builder.Default
    private Integer diasAlertaVencimento = 5;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    void onCreate() {
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = LocalDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        this.atualizadoEm = LocalDateTime.now();
    }
}

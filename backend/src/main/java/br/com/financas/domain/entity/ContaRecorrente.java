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
 * Conta mensal recorrente. Ex: aluguel, condominio, agua, luz, internet.
 * O usuario informa o dia do vencimento (1-31) e o sistema gera os alertas a cada mes.
 */
@Entity
@Table(name = "conta_recorrente")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContaRecorrente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 120)
    private String descricao;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    /** Dia do mes em que a conta vence (1 a 31). */
    @Column(name = "dia_vencimento", nullable = false)
    private Integer diaVencimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Categoria categoria;

    /** Quantos dias antes do vencimento o sistema deve emitir alerta. */
    @Column(name = "dias_alerta", nullable = false)
    @Builder.Default
    private Integer diasAlerta = 3;

    /** Data em que a recorrencia comecou. */
    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    /** Data em que a recorrencia termina (opcional). */
    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativa = true;

    @Column(length = 500)
    private String observacao;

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

package br.com.financas.domain.enums;

public enum StatusFatura {
    ABERTA,      // periodo de compra ainda em andamento
    FECHADA,     // ja fechou, aguardando pagamento
    PAGA,        // ja paga
    VENCIDA      // passou da data de vencimento sem pagamento
}

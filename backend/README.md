# Financas API — Backend Spring Boot

Backend completo para gestao financeira pessoal: contas recorrentes, cartoes de credito, faturas, alertas de fechamento/vencimento e gastos excepcionais.

## Stack

- Java 21
- Spring Boot 3.3
- Spring Data JPA + Hibernate
- Bean Validation
- H2 (desenvolvimento) / PostgreSQL (producao)
- OpenAPI / Swagger UI
- Lombok
- Maven

## Arquitetura

```
br.com.financas
├── api
│   ├── controller       Endpoints REST
│   ├── dto              Requests e Responses (records)
│   └── exception        Excecoes e GlobalExceptionHandler
├── config               CORS, OpenAPI
├── domain
│   ├── entity           Entidades JPA
│   ├── enums            Categoria, BandeiraCartao, FormaPagamento, etc.
│   └── repository       Spring Data Repositories
└── service              Regras de negocio
```

## Como rodar

Pre-requisitos: Java 21 + Maven 3.9+.

```bash
cd backend
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- **Console H2**: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:financasdb`, user: `sa`, sem senha)

Os dados de exemplo em `src/main/resources/data.sql` sao carregados automaticamente.

## Trocar para PostgreSQL

Edite `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/financas
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

E desative o H2 (comente as linhas correspondentes).

## Endpoints principais

### Contas Recorrentes (aluguel, agua, luz, internet...)

| Metodo | URL | Descricao |
|---|---|---|
| GET | `/api/contas-recorrentes` | Lista todas. `?apenasAtivas=true` filtra ativas. |
| GET | `/api/contas-recorrentes/{id}` | Busca por id. |
| POST | `/api/contas-recorrentes` | Cria conta. |
| PUT | `/api/contas-recorrentes/{id}` | Atualiza. |
| DELETE | `/api/contas-recorrentes/{id}` | Remove. |
| POST | `/api/contas-recorrentes/{id}/pagamentos` | Marca conta como paga em determinado mes. |
| DELETE | `/api/contas-recorrentes/pagamentos/{pagamentoId}` | Reverte pagamento. |

Exemplo POST:
```json
{
  "descricao": "Aluguel",
  "valor": 1800.00,
  "diaVencimento": 5,
  "categoria": "MORADIA",
  "diasAlerta": 5,
  "dataInicio": "2026-01-01",
  "ativa": true,
  "observacao": "Apartamento"
}
```

### Cartoes de Credito

| Metodo | URL | Descricao |
|---|---|---|
| GET | `/api/cartoes` | Lista cartoes. `?apenasAtivos=true` filtra. |
| POST | `/api/cartoes` | Cadastra. |
| PUT | `/api/cartoes/{id}` | Atualiza. |
| DELETE | `/api/cartoes/{id}` | Remove. |

Exemplo POST:
```json
{
  "apelido": "Nubank Roxinho",
  "ultimosQuatroDigitos": "1234",
  "bandeira": "MASTERCARD",
  "limiteTotal": 8000.00,
  "diaFechamento": 25,
  "diaVencimento": 5,
  "diasAlertaFechamento": 3,
  "diasAlertaVencimento": 5
}
```

### Transacoes de Cartao (com parcelamento)

| Metodo | URL | Descricao |
|---|---|---|
| GET | `/api/transacoes-cartao?cartaoId=1` | Lista compras. |
| POST | `/api/transacoes-cartao` | Cadastra compra (parcelada ou nao). |
| PUT | `/api/transacoes-cartao/{id}` | Atualiza. |
| DELETE | `/api/transacoes-cartao/{id}` | Remove. |

Exemplo POST:
```json
{
  "cartaoId": 1,
  "descricao": "Tenis novo",
  "valorTotal": 599.90,
  "dataCompra": "2026-04-20",
  "totalParcelas": 3,
  "categoria": "VESTUARIO"
}
```

### Faturas (calculadas dinamicamente)

| Metodo | URL | Descricao |
|---|---|---|
| GET | `/api/cartoes/{id}/faturas/atual` | Fatura corrente. |
| GET | `/api/cartoes/{id}/faturas/proximas?quantidade=6` | Proximas N faturas. |
| GET | `/api/cartoes/{id}/faturas/2026-05` | Fatura de um mes especifico. |
| POST | `/api/cartoes/{id}/faturas/pagamentos` | Registra pagamento (total ou parcial). |
| GET | `/api/cartoes/{id}/faturas/pagamentos` | Lista pagamentos. |
| DELETE | `/api/cartoes/{id}/faturas/pagamentos/{pagamentoId}` | Reverte pagamento. |

Cada fatura traz `valorTotal`, `valorPago`, `saldoEmAberto`, `dataFechamento`, `dataVencimento`, `status` (`ABERTA`, `FECHADA`, `PAGA`, `VENCIDA`) e a lista de itens com a parcela correspondente.

### Gastos Excepcionais (pontuais)

| Metodo | URL | Descricao |
|---|---|---|
| GET | `/api/gastos-excepcionais` | Lista. `?inicio=2026-01-01&fim=2026-12-31` filtra. |
| POST | `/api/gastos-excepcionais` | Cadastra. |
| PUT | `/api/gastos-excepcionais/{id}` | Atualiza. |
| DELETE | `/api/gastos-excepcionais/{id}` | Remove. |

Exemplo POST:
```json
{
  "descricao": "Conserto da geladeira",
  "valor": 380.00,
  "data": "2026-04-30",
  "categoria": "OUTROS",
  "formaPagamento": "PIX"
}
```

### Alertas (calculados dinamicamente)

| Metodo | URL | Descricao |
|---|---|---|
| GET | `/api/alertas` | Lista todos os alertas ativos. |

Tipos de alerta:
- `CONTA_A_VENCER` / `CONTA_VENCIDA`
- `CARTAO_FECHANDO` / `CARTAO_FECHADO`
- `CARTAO_A_VENCER` / `CARTAO_VENCIDO`
- `LIMITE_CARTAO_ALTO` (>= 80% do limite)

Cada alerta carrega `severidade` (`INFO`, `ATENCAO`, `CRITICO`).

### Dashboard

| Metodo | URL | Descricao |
|---|---|---|
| GET | `/api/dashboard?mes=2026-05` | Resumo do mes (sem param = mes atual). |

Retorna: total de contas recorrentes, total de faturas, total de gastos excepcionais, total geral, totais por categoria, alertas ativos e faturas de todos os cartoes.

## Regras de negocio importantes

### Calculo de fatura
- A fatura YYYY-MM contem todas as compras (ou parcelas) cuja janela cai entre o dia de fechamento do mes anterior e o dia de fechamento do mes da referencia.
- Compras feitas APOS o fechamento de um mes caem na fatura do mes seguinte (regra padrao de cartao de credito).
- Compras parceladas em N vezes sao distribuidas em N faturas consecutivas, cada uma com valor `valorTotal / N`.
- Se `diaVencimento <= diaFechamento`, o vencimento da fatura cai no mes seguinte ao fechamento.

### Alertas
- Calculados em tempo real a cada chamada (sem job/cron). Nada eh persistido como "alerta".
- Cada conta/cartao tem seus proprios `diasAlerta...` configuraveis.

## Categorias

`MORADIA`, `AGUA`, `LUZ`, `INTERNET`, `TELEFONE`, `STREAMING`, `ALIMENTACAO`, `TRANSPORTE`, `SAUDE`, `EDUCACAO`, `LAZER`, `VESTUARIO`, `PETS`, `IMPOSTOS`, `SEGUROS`, `INVESTIMENTOS`, `OUTROS`.

## Proximos passos sugeridos

- Adicionar Spring Security + autenticacao JWT (multi-usuario)
- Adicionar tabela `usuario` e relacionar todas as entidades a ela
- Job agendado (`@Scheduled`) para envio de notificacoes por email
- Exportacao de relatorios em PDF/CSV
- Frontend (React/Next.js) consumindo esta API

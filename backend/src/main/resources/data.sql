-- Dados de exemplo carregados na inicializacao (somente em modo desenvolvimento com H2)
-- As tabelas sao criadas pelo Hibernate (ddl-auto=update)

-- ===== Usuario de Exemplo =====
-- Senha: 123456 (bcrypt hash)
INSERT INTO usuario (nome, email, senha, ativo, criado_em, atualizado_em)
VALUES ('Usuario Demo', 'demo@financas.com', '$2a$10$rBV2JVvKZu1TE4Qa5bJOPebHd5lz1xP3Q5xK.fAYw7nF2mJ5sJLHa', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ===== Contas Recorrentes =====
INSERT INTO conta_recorrente (usuario_id, descricao, valor, dia_vencimento, categoria, dias_alerta, data_inicio, ativa, observacao, criado_em, atualizado_em)
VALUES
(1, 'Aluguel', 1800.00, 5, 'MORADIA', 5, '2025-01-01', true, 'Apartamento centro', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'Condominio', 480.00, 10, 'MORADIA', 3, '2025-01-01', true, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'Conta de Agua', 95.00, 15, 'AGUA', 3, '2025-01-01', true, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'Conta de Luz', 220.00, 20, 'LUZ', 3, '2025-01-01', true, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'Internet Fibra', 99.90, 12, 'INTERNET', 2, '2025-01-01', true, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'Netflix', 39.90, 18, 'STREAMING', 2, '2025-01-01', true, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'Plano Celular', 59.90, 25, 'TELEFONE', 3, '2025-01-01', true, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ===== Cartoes =====
INSERT INTO cartao (usuario_id, apelido, ultimos_quatro_digitos, bandeira, limite_total, dia_fechamento, dia_vencimento, dias_alerta_fechamento, dias_alerta_vencimento, ativo, criado_em, atualizado_em)
VALUES
(1, 'Nubank Roxinho', '1234', 'MASTERCARD', 8000.00, 25, 5, 3, 5, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'Itau Click', '5678', 'VISA', 5000.00, 20, 1, 3, 5, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ===== Transacoes de Cartao =====
INSERT INTO transacao_cartao (cartao_id, descricao, valor_total, data_compra, total_parcelas, categoria, observacao, criado_em)
VALUES
(1, 'Mercado do mes', 850.30, CURRENT_DATE - 5, 1, 'ALIMENTACAO', NULL, CURRENT_TIMESTAMP),
(1, 'Tenis novo', 599.90, CURRENT_DATE - 10, 3, 'VESTUARIO', 'Parcelado em 3x', CURRENT_TIMESTAMP),
(1, 'Restaurante', 145.00, CURRENT_DATE - 2, 1, 'ALIMENTACAO', NULL, CURRENT_TIMESTAMP),
(2, 'Combustivel', 280.00, CURRENT_DATE - 7, 1, 'TRANSPORTE', NULL, CURRENT_TIMESTAMP),
(2, 'Curso online', 1200.00, CURRENT_DATE - 15, 6, 'EDUCACAO', 'Parcelado em 6x', CURRENT_TIMESTAMP);

-- ===== Gastos Excepcionais =====
INSERT INTO gasto_excepcional (descricao, valor, data, categoria, forma_pagamento, observacao, criado_em)
VALUES
('Conserto da geladeira', 380.00, CURRENT_DATE - 3, 'OUTROS', 'PIX', 'Tecnico veio em casa', CURRENT_TIMESTAMP),
('Presente aniversario', 220.00, CURRENT_DATE - 12, 'LAZER', 'DEBITO', NULL, CURRENT_TIMESTAMP),
('Consulta medica', 350.00, CURRENT_DATE - 1, 'SAUDE', 'PIX', NULL, CURRENT_TIMESTAMP);

-- V3__ajustes_indices.sql
-- Índices e constraints adicionais para desempenho

-- Busca por prato ativo
CREATE INDEX idx_prato_ativo ON pratos(ativo);

-- Busca por nome de prato (LIKE prefix)
CREATE INDEX idx_prato_nome ON pratos(nome);

-- Histórico recente de pedidos por cliente
CREATE INDEX idx_pedido_data ON pedidos(data_criacao DESC);

-- Constraint de estoque não-negativo
ALTER TABLE pratos ADD CONSTRAINT ck_prato_estoque CHECK (estoque >= 0);
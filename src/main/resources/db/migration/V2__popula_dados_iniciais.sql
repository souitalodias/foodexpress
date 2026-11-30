-- V2__popula_dados_iniciais.sql
-- Seed do FoodExpress: categorias (Composite), pratos, cliente de teste e endereço

-- Categorias raiz (ids 1, 2, 3)
INSERT INTO categorias (nome, descricao) VALUES ('Lanches', 'Hambúrgueres e sanduíches');
INSERT INTO categorias (nome, descricao) VALUES ('Pizzas', 'Pizzas salgadas e doces');
INSERT INTO categorias (nome, descricao) VALUES ('Bebidas', 'Refrigerantes e sucos');

-- Subcategorias (Composite): ids 4 a 8
INSERT INTO categorias (nome, descricao, categoria_pai_id) VALUES ('Hambúrgueres', 'Artesanais e clássicos', 1);
INSERT INTO categorias (nome, descricao, categoria_pai_id) VALUES ('Pizzas Salgadas', 'Tradicionais', 2);
INSERT INTO categorias (nome, descricao, categoria_pai_id) VALUES ('Pizzas Doces', 'Sobremesa', 2);
INSERT INTO categorias (nome, descricao, categoria_pai_id) VALUES ('Refrigerantes', 'Latas e garrafas', 3);
INSERT INTO categorias (nome, descricao, categoria_pai_id) VALUES ('Sucos', 'Naturais', 3);

-- Pratos (associados às folhas da árvore). "estoque" = porções disponíveis.
INSERT INTO pratos (nome, descricao, preco, sku, estoque, restaurante, categoria_id) VALUES
    ('Pizza Margherita',  'Molho, mussarela e manjericão - 8 fatias', 42.00, 'PIZ-001', 15, 'Pizzaria Napoli', 5),
    ('Pizza de Chocolate','Chocolate ao leite e morango - 8 fatias',  38.00, 'PIZ-002', 10, 'Pizzaria Napoli', 6),
    ('X-Burger Clássico', 'Pão, hambúrguer 150g, queijo e salada',    28.90, 'HAM-001', 20, 'Burger do Zé',    4),
    ('X-Bacon',           'Pão, hambúrguer 150g, queijo e bacon',     34.90, 'HAM-002', 12, 'Burger do Zé',    4),
    ('Coca-Cola Lata',    'Lata 350ml',                                6.50, 'REF-001', 50, 'Burger do Zé',    7),
    ('Suco de Laranja',   'Natural 400ml',                             9.00, 'SUC-001', 30, 'Pizzaria Napoli', 8);

-- Cliente de teste (a senha vira BCrypt na V4)
INSERT INTO clientes (nome, email, senha_hash, telefone, papel) VALUES
    ('Maria Souza', 'maria@email.com', '123456', '(11) 98888-7777', 'CLIENTE');

-- Endereço do cliente de teste (id 1)
INSERT INTO enderecos (cep, logradouro, numero, complemento, bairro, cidade, uf, cliente_id) VALUES
    ('01310100', 'Av. Paulista', '1000', 'Apto 42', 'Bela Vista', 'São Paulo', 'SP', 1);

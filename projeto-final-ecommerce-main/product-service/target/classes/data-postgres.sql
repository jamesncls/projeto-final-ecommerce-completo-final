INSERT INTO product (id, name, description, price, category, stock_quantity)
VALUES
    (gen_random_uuid(), 'Camiseta Básica Branca', 'Camiseta de algodão 100% orgânico, gola redonda.', 49.90, 'Basica', 100),
    (gen_random_uuid(), 'Camiseta Estampada "Code"', 'Estampa minimalista com tema de programação.', 69.90, 'Estampada', 50),
    (gen_random_uuid(), 'Camiseta Polo Azul', 'Polo clássica em piquet, cor azul marinho.', 89.90, 'Polo', 30),
    (gen_random_uuid(), 'Camiseta Longline Preta', 'Modelagem alongada, ideal para um look moderno.', 79.90, 'Longline', 40),
    (gen_random_uuid(), 'Camiseta Vintage Cinza', 'Estampa retrô, tecido com efeito desgastado.', 59.90, 'Vintage', 60)
ON CONFLICT (id) DO NOTHING;

INSERT INTO product_sizes (product_id, sizes)
SELECT id, 'P' FROM product WHERE name = 'Camiseta Básica Branca'
UNION ALL SELECT id, 'M' FROM product WHERE name = 'Camiseta Básica Branca'
UNION ALL SELECT id, 'G' FROM product WHERE name = 'Camiseta Básica Branca';

INSERT INTO product_colors (product_id, colors)
SELECT id, 'Branco' FROM product WHERE name = 'Camiseta Básica Branca';

INSERT INTO product_sizes (product_id, sizes)
SELECT id, 'M' FROM product WHERE name = 'Camiseta Estampada "Code"'
UNION ALL SELECT id, 'G' FROM product WHERE name = 'Camiseta Estampada "Code"';

INSERT INTO product_colors (product_id, colors)
SELECT id, 'Preto' FROM product WHERE name = 'Camiseta Estampada "Code"'
UNION ALL SELECT id, 'Cinza' FROM product WHERE name = 'Camiseta Estampada "Code"';

INSERT INTO product_sizes (product_id, sizes)
SELECT id, 'P' FROM product WHERE name = 'Camiseta Polo Azul'
UNION ALL SELECT id, 'M' FROM product WHERE name = 'Camiseta Polo Azul'
UNION ALL SELECT id, 'G' FROM product WHERE name = 'Camiseta Polo Azul'
UNION ALL SELECT id, 'GG' FROM product WHERE name = 'Camiseta Polo Azul';

INSERT INTO product_colors (product_id, colors)
SELECT id, 'Azul Marinho' FROM product WHERE name = 'Camiseta Polo Azul';

INSERT INTO product_sizes (product_id, sizes)
SELECT id, 'M' FROM product WHERE name = 'Camiseta Longline Preta'
UNION ALL SELECT id, 'G' FROM product WHERE name = 'Camiseta Longline Preta';

INSERT INTO product_colors (product_id, colors)
SELECT id, 'Preto' FROM product WHERE name = 'Camiseta Longline Preta';

INSERT INTO product_sizes (product_id, sizes)
SELECT id, 'P' FROM product WHERE name = 'Camiseta Vintage Cinza'
UNION ALL SELECT id, 'M' FROM product WHERE name = 'Camiseta Vintage Cinza';

INSERT INTO product_colors (product_id, colors)
SELECT id, 'Cinza' FROM product WHERE name = 'Camiseta Vintage Cinza'
UNION ALL SELECT id, 'Verde Musgo' FROM product WHERE name = 'Camiseta Vintage Cinza';

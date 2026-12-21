-- [DADO] Datos iniciales. No hay usuarios: se crean con el registro.

-- RESTAURANTES
INSERT INTO restaurantes (id, nombre, ciudad) VALUES
    (1, 'La Tasca de Lola', 'Madrid'),
    (2, 'Sushi Kame', 'Madrid'),
    (3, 'El Racó del Mar', 'Valencia');

-- MENÚS
INSERT INTO menus (id, nombre, disponible, restaurante_id) VALUES
    (1, 'Menú del día', TRUE, 1),
    (2, 'Menú de fin de semana', FALSE, 1),
    (3, 'Menú degustación', TRUE, 2),
    (4, 'Menú arroces', TRUE, 3);

-- PLATOS
INSERT INTO platos (id, nombre, categoria, precio, vegetariano, menu_id) VALUES
    (1,  'Gazpacho', 'ENTRANTE', 4.50, TRUE, 1),
    (2,  'Lentejas estofadas', 'PRINCIPAL', 8.00, FALSE, 1),
    (3,  'Flan casero', 'POSTRE', 3.50, TRUE, 1),
    (4,  'Croquetas de jamón', 'ENTRANTE', 7.00, FALSE, 2),
    (5,  'Cochinillo asado', 'PRINCIPAL', 22.00, FALSE, 2),
    (6,  'Edamame', 'ENTRANTE', 5.00, TRUE, 3),
    (7,  'Nigiri de salmón', 'PRINCIPAL', 12.50, FALSE, 3),
    (8,  'Mochi de té verde', 'POSTRE', 6.00, TRUE, 3),
    (9,  'Esgarraet', 'ENTRANTE', 9.00, FALSE, 4),
    (10, 'Paella de verduras', 'PRINCIPAL', 14.00, TRUE, 4),
    (11, 'Arroz a banda', 'PRINCIPAL', 16.50, FALSE, 4);

-- Reiniciar contadores para que los POST no choquen con estos ids
ALTER TABLE restaurantes ALTER COLUMN id RESTART WITH 4;
ALTER TABLE menus        ALTER COLUMN id RESTART WITH 5;
ALTER TABLE platos       ALTER COLUMN id RESTART WITH 12;

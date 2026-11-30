INSERT INTO clientes (id, razon_social, rut, direccion, activo)
SELECT 'CLI-101', 'Constructora El Roble SpA', '77.123.456-7', 'Aníbal Pinto 450, Concepción', TRUE
WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE id = 'CLI-101');

INSERT INTO clientes (id, razon_social, rut, direccion, activo)
SELECT 'CLI-102', 'Minera San Pedro Ltda.', '88.987.654-3', 'Ruta 160 Km 12, Coronel', TRUE
WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE id = 'CLI-102');
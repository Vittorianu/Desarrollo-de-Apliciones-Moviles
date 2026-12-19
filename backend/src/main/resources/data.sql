INSERT INTO clientes (id, razon_social, rut, direccion, activo)
SELECT 'CLI-101', 'Constructora El Roble SpA', '77.123.456-7', 'Aníbal Pinto 450, Concepción', TRUE
WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE id = 'CLI-101');

INSERT INTO clientes (id, razon_social, rut, direccion, activo)
SELECT 'CLI-102', 'Minera San Pedro Ltda.', '88.987.654-3', 'Ruta 160 Km 12, Coronel', TRUE
WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE id = 'CLI-102');

INSERT INTO registros_comerciales (id, tipo_recurso, contenido_json)
SELECT 'COT-1001', 'cotizaciones', '{"id":"COT-1001","folio":"COT-2026-001","empresaId":"EMP-001","usuarioPropietarioId":"USR-03","clienteId":"CLI-101","clienteNombre":"Constructora El Roble SpA","contactoEmail":"rgomez@elroble.cl","fechaCreacion":"2026-11-25","fechaVencimiento":"2026-12-25","moneda":"CLP","items":[{"id":"ITM-1","descripcion":"Suministro e instalacion de sensores IoT","unidad":"UN","cantidad":2.0,"precioUnitario":450000.0,"porcentajeDescuento":5.0,"porcentajeImpuesto":19.0,"esExento":false},{"id":"ITM-2","descripcion":"Mantenimiento preventivo anual","unidad":"SER","cantidad":1.0,"precioUnitario":300000.0,"porcentajeDescuento":0.0,"porcentajeImpuesto":19.0,"esExento":false}],"valorConversionCLP":1.0,"fechaIndicador":"2026-11-25","fuenteIndicador":"Mindicador.cl","estadoComercial":"ENVIADA","estadoSync":"SINCRONIZADO","observaciones":""}'
WHERE NOT EXISTS (SELECT 1 FROM registros_comerciales WHERE id = 'COT-1001');

INSERT INTO registros_comerciales (id, tipo_recurso, contenido_json)
SELECT 'COT-1002', 'cotizaciones', '{"id":"COT-1002","folio":"COT-2026-002","empresaId":"EMP-001","usuarioPropietarioId":"USR-03","clienteId":"CLI-102","clienteNombre":"Minera San Pedro Ltda.","contactoEmail":"psoto@sanpedro.cl","fechaCreacion":"2026-11-28","fechaVencimiento":"2026-12-28","moneda":"USD","items":[{"id":"ITM-3","descripcion":"Licencia de Software SaaS Trato Hecho Enterprise","unidad":"LIC","cantidad":1.0,"precioUnitario":1200.0,"porcentajeDescuento":10.0,"porcentajeImpuesto":19.0,"esExento":true}],"valorConversionCLP":950.0,"fechaIndicador":"2026-11-28","fuenteIndicador":"Mindicador.cl","estadoComercial":"ACEPTADA","estadoSync":"SINCRONIZADO","observaciones":""}'
WHERE NOT EXISTS (SELECT 1 FROM registros_comerciales WHERE id = 'COT-1002');

INSERT INTO registros_comerciales (id, tipo_recurso, contenido_json)
SELECT 'COT-1003', 'cotizaciones', '{"id":"COT-1003","folio":"COT-2026-003","empresaId":"EMP-001","usuarioPropietarioId":"USR-03","clienteId":"CLI-101","clienteNombre":"Constructora El Roble SpA","contactoEmail":"rgomez@elroble.cl","fechaCreacion":"2026-11-22","fechaVencimiento":"2026-12-22","moneda":"CLP","items":[{"id":"ITM-4","descripcion":"Mantencion de equipamiento industrial","unidad":"SER","cantidad":1.0,"precioUnitario":185000.0,"porcentajeDescuento":0.0,"porcentajeImpuesto":19.0,"esExento":false}],"valorConversionCLP":1.0,"fechaIndicador":"2026-11-22","fuenteIndicador":"Mindicador.cl","estadoComercial":"FACTURADA","estadoSync":"SINCRONIZADO","observaciones":""}'
WHERE NOT EXISTS (SELECT 1 FROM registros_comerciales WHERE id = 'COT-1003');

INSERT INTO registros_comerciales (id, tipo_recurso, contenido_json)
SELECT 'OC-DEMO-1', 'ordenes-compra', '{"id":"OC-DEMO-1","cotizacionId":"COT-1002","numeroOrden":"OC-7781","fecha":"2026-11-29","observaciones":"Compra de licencias SaaS"}'
WHERE NOT EXISTS (SELECT 1 FROM registros_comerciales WHERE id = 'OC-DEMO-1');

INSERT INTO registros_comerciales (id, tipo_recurso, contenido_json)
SELECT 'FAC-DEMO-1', 'facturas', '{"id":"FAC-DEMO-1","cotizacionId":"COT-1003","folioFactura":"F-2026-003","fecha":"2026-11-27","montoTotal":220150.0}'
WHERE NOT EXISTS (SELECT 1 FROM registros_comerciales WHERE id = 'FAC-DEMO-1');
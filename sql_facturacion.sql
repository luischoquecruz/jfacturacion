-- Tabla de Facturas
CREATE TABLE IF NOT EXISTS factura (
    id SERIAL PRIMARY KEY,
    numero_factura INTEGER NOT NULL,
    numero_autorizacion VARCHAR(100),
    cuf VARCHAR(100),
    codigo_control VARCHAR(50),
    nit_ci VARCHAR(20),
    razon_social VARCHAR(255),
    monto_total NUMERIC(12,2) DEFAULT 0,
    monto_total_sujeto_iva NUMERIC(12,2) DEFAULT 0,
    descuento NUMERIC(12,2) DEFAULT 0,
    ice NUMERIC(12,2) DEFAULT 0,
    importe_excento NUMERIC(12,2) DEFAULT 0,
    fecha_emision TIMESTAMP,
    estado VARCHAR(20) DEFAULT 'VALIDA',
    llave_dosificacion TEXT,
    fecha_limite_emision DATE,
    leyenda TEXT,
    codigo_qr TEXT,
    pdf_generado BYTEA,
    xml_generado TEXT,
    cufd VARCHAR(100),
    cuis VARCHAR(100),
    tipo_documento_sector INTEGER DEFAULT 1,
    codigo_metodo_pago INTEGER DEFAULT 1,
    numero_tarjeta VARCHAR(50),
    id_pedido INTEGER NOT NULL REFERENCES pedido(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_factura_pedido ON factura(id_pedido);
CREATE INDEX idx_factura_fecha ON factura(fecha_emision);
CREATE INDEX idx_factura_estado ON factura(estado);
CREATE INDEX idx_factura_numero ON factura(numero_factura);

-- Tabla de Detalle de Factura
CREATE TABLE IF NOT EXISTS factura_detalle (
    id SERIAL PRIMARY KEY,
    id_factura INTEGER NOT NULL REFERENCES factura(id) ON DELETE CASCADE,
    descripcion VARCHAR(500),
    cantidad NUMERIC(12,2) DEFAULT 1,
    precio_unitario NUMERIC(12,2) DEFAULT 0,
    monto_descuento NUMERIC(12,2) DEFAULT 0,
    subtotal NUMERIC(12,2) DEFAULT 0,
    numero_serie VARCHAR(100),
    numero_imei VARCHAR(100),
    posicion INTEGER DEFAULT 0
);

CREATE INDEX idx_factura_detalle_factura ON factura_detalle(id_factura);

-- Parámetros SIN adicionales para facturación (insertar si no existen)
INSERT INTO _parametros (id, valor, descripcion) 
SELECT 'numero_autorizacion', '', 'Número de autorización de dosificación SIN'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'numero_autorizacion');

INSERT INTO _parametros (id, valor, descripcion) 
SELECT 'llave_dosificacion', '', 'Llave de dosificación proporcionada por el SIN'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'llave_dosificacion');

INSERT INTO _parametros (id, valor, descripcion) 
SELECT 'fecha_limite_emision', '', 'Fecha límite de emisión de facturas'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'fecha_limite_emision');

INSERT INTO _parametros (id, valor, descripcion) 
SELECT 'leyenda', 'Ley N° 453: El proveedor debe informar al consumidor sobre el valor adicional que corresponde al uso de servicios digitales y otros, conforme a normativa vigente.', 'Leyenda de factura'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'leyenda');

-- Parámetros SIAT Electrónico
INSERT INTO _parametros (id, valor, descripcion)
SELECT 'codigo_ambiente', '2', 'Codigo ambiente SIAT (2=pruebas, 1=produccion)'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'codigo_ambiente');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'codigo_emision', '1', 'Codigo tipo emision (1=online, 2=offline)'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'codigo_emision');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'codigo_modalidad', '1', 'Codigo modalidad facturacion'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'codigo_modalidad');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'codigo_sistema', '', 'Codigo de sistema asignado por el SIN'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'codigo_sistema');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'codigo_sucursal', '0', 'Codigo de sucursal (0=Casa Matriz)'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'codigo_sucursal');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'punto_venta', '1', 'Codigo punto de venta (0=ninguno)'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'punto_venta');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'codigo_documento_sector', '1', 'Codigo documento sector'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'codigo_documento_sector');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'tipo_factura_documento', '1', 'Tipo factura documento'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'tipo_factura_documento');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'cuis', '', 'Codigo Unico de Identificacion del Sistema (obtenido de servicio)'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'cuis');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'cufd', '', 'Codigo Unico de Facturacion Diaria (obtenido de servicio)'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'cufd');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'api_key', '', 'Token API proporcionado por el SIN para autenticacion'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'api_key');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'nit', '', 'NIT del contribuyente'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'nit');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'certificado_p12', '', 'Ruta del archivo PKCS12 para firma digital'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'certificado_p12');

INSERT INTO _parametros (id, valor, descripcion)
SELECT 'certificado_password', '', 'Contrasenia del certificado PKCS12'
WHERE NOT EXISTS (SELECT 1 FROM _parametros WHERE id = 'certificado_password');

-- Migraciones para nuevos campos
ALTER TABLE factura ADD COLUMN IF NOT EXISTS tipo_documento_identidad INTEGER DEFAULT 1;
ALTER TABLE factura ADD COLUMN IF NOT EXISTS complemento VARCHAR(5);
ALTER TABLE cliente ADD COLUMN IF NOT EXISTS tipo_documento_identidad INTEGER DEFAULT 1;
ALTER TABLE cliente ADD COLUMN IF NOT EXISTS complemento VARCHAR(5);

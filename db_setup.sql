-- ============================================================================
-- SCRIPT: db_setup.sql
-- BASE DE DATOS: db_spademo (PostgreSQL)
-- Generado automaticamente a partir de las clases JPA del proyecto
-- JSaunaRFacturacion
-- Uso: psql -U postgres -f db_setup.sql
-- ============================================================================

-- 1. ELIMINAR Y RECREAR LA BASE DE DATOS
-- ============================================================================
\echo '============================================='
\echo ' Eliminando base de datos db_spademo...'
\echo '============================================='

-- Terminar conexiones activas a la base de datos
SELECT pg_terminate_backend(pid)
FROM pg_stat_activity
WHERE datname = 'db_spademo' AND pid <> pg_backend_pid();

DROP DATABASE IF EXISTS db_spademo;

\echo ' Creando base de datos db_spademo...'
CREATE DATABASE db_spademo
    WITH OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'es_ES.UTF-8'
    LC_CTYPE = 'es_ES.UTF-8'
    TEMPLATE = template0;

-- Conectar a la nueva base de datos (para psql)
\connect db_spademo

\echo '============================================='
\echo ' Base de datos db_spademo creada exitosamente'
\echo '============================================='

-- ============================================================================
-- 2. CREACION DE TODAS LAS TABLAS
-- ============================================================================
-- Las tablas se crean en orden de dependencias de claves foraneas.
-- NOTA: JPA por defecto nombra las tablas segun el nombre de la clase.
--       Algunas clases usan @Table(name="...") para nombres personalizados.
-- ============================================================================

-- ---------------------------------------------------------
-- Tabla: _parametros (impuestos.Parametros)
-- PK: id VARCHAR, no tiene claves foraneas
-- ---------------------------------------------------------
CREATE TABLE _parametros (
    id VARCHAR(255) NOT NULL,
    valor VARCHAR(255),
    vigencia TIMESTAMP,
    descripcion VARCHAR(255),
    CONSTRAINT pk_parametros PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: _empresa (impuestos.Empresa)
-- PK: id SERIAL (IDENTITY)
-- ---------------------------------------------------------
CREATE TABLE _empresa (
    id SERIAL NOT NULL,
    razon VARCHAR(255),
    nit VARCHAR(255),
    correo VARCHAR(255),
    CONSTRAINT pk_empresa PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: curso
-- PK: id SERIAL
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE curso (
    id SERIAL NOT NULL,
    nombre VARCHAR(255),
    duracion INTEGER,
    costo REAL,
    habilitado BOOLEAN,
    profesor VARCHAR(255),
    CONSTRAINT pk_curso PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: producto
-- PK: id SERIAL
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE producto (
    id SERIAL NOT NULL,
    nombre VARCHAR(255),
    descripcion VARCHAR(255),
    categoria VARCHAR(255),
    habilitado BOOLEAN,
    cantidad INTEGER DEFAULT 0,
    precio REAL DEFAULT 0,
    bajas INTEGER,
    ventas INTEGER,
    compras INTEGER,
    control_stock BOOLEAN,
    CONSTRAINT pk_producto PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: alimento_cocina (AlimentoCocina)
-- PK: id SERIAL
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE alimento_cocina (
    id SERIAL NOT NULL,
    nombre VARCHAR(255),
    descripcion VARCHAR(255),
    precio REAL,
    categoria VARCHAR(255),
    habilitado BOOLEAN,
    CONSTRAINT pk_alimento_cocina PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: promocion
-- PK: id SERIAL
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE promocion (
    id SERIAL NOT NULL,
    cantidad INTEGER,
    descripcion VARCHAR(255),
    vigente BOOLEAN,
    CONSTRAINT pk_promocion PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: tiket
-- PK: fecha DATE
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE tiket (
    fecha DATE NOT NULL,
    conteo INTEGER,
    CONSTRAINT pk_tiket PRIMARY KEY (fecha)
);

-- ---------------------------------------------------------
-- Tabla: usuario (Usuario)
-- PK: id VARCHAR (no auto-generado)
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE usuario (
    id VARCHAR(255) NOT NULL,
    clave VARCHAR(255),
    nombre VARCHAR(255),
    permiso BOOLEAN,
    cargo VARCHAR(255),
    CONSTRAINT pk_usuario PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: rol
-- PK: id SERIAL
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE rol (
    id SERIAL NOT NULL,
    nombre VARCHAR(255),
    CONSTRAINT pk_rol PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: permisos (tabla de relacion ManyToMany Rol <-> Usuario)
-- FK: id_rol -> rol(id), id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE permisos (
    id_rol INTEGER NOT NULL,
    id_usuario VARCHAR(255) NOT NULL,
    CONSTRAINT pk_permisos PRIMARY KEY (id_rol, id_usuario),
    CONSTRAINT fk_permisos_rol FOREIGN KEY (id_rol) REFERENCES rol(id),
    CONSTRAINT fk_permisos_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

-- ---------------------------------------------------------
-- Tabla: cliente (Cliente)
-- PK: ci VARCHAR (no auto-generado)
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE cliente (
    ci VARCHAR(255) NOT NULL,
    nombre VARCHAR(255),
    telefono VARCHAR(255),
    direccion VARCHAR(255),
    visitas INTEGER,
    fecha_registro TIMESTAMP,
    observacion VARCHAR(255),
    tipo_documento_identidad INTEGER DEFAULT 1,
    complemento VARCHAR(5),
    CONSTRAINT pk_cliente PRIMARY KEY (ci)
);

-- ---------------------------------------------------------
-- Tabla: casillero
-- PK: id SERIAL
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE casillero (
    id SERIAL NOT NULL,
    disponible BOOLEAN,
    asignado VARCHAR(255),
    CONSTRAINT pk_casillero PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: cuarto_privado (CuartoPrivado)
-- PK: id SERIAL
-- Sin claves foraneas
-- ---------------------------------------------------------
CREATE TABLE cuarto_privado (
    id SERIAL NOT NULL,
    disponible BOOLEAN,
    hora_disponible TIMESTAMP,
    asignado VARCHAR(255),
    descripcion VARCHAR(255),
    precio REAL,
    CONSTRAINT pk_cuarto_privado PRIMARY KEY (id)
);

-- ---------------------------------------------------------
-- Tabla: pedido (Pedido)
-- PK: id SERIAL
-- FK: ci_cliente -> cliente(ci), id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE pedido (
    id SERIAL NOT NULL,
    fecha TIMESTAMP,
    finalizado BOOLEAN,
    anulado BOOLEAN,
    total REAL,
    descuento REAL,
    subtotal REAL,
    efectivo REAL,
    cambio REAL,
    tiquete INTEGER,
    ci_cliente VARCHAR(255),
    id_usuario VARCHAR(255),
    CONSTRAINT pk_pedido PRIMARY KEY (id),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (ci_cliente) REFERENCES cliente(ci),
    CONSTRAINT fk_pedido_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

CREATE INDEX idx_pedido_cliente ON pedido(ci_cliente);
CREATE INDEX idx_pedido_usuario ON pedido(id_usuario);

-- ---------------------------------------------------------
-- Tabla: pedido_casillero (tabla de relacion ManyToMany Casillero <-> Pedido)
-- FK: id_casillero -> casillero(id), id_pedido -> pedido(id)
-- ---------------------------------------------------------
CREATE TABLE pedido_casillero (
    id_casillero INTEGER NOT NULL,
    id_pedido INTEGER NOT NULL,
    CONSTRAINT pk_pedido_casillero PRIMARY KEY (id_casillero, id_pedido),
    CONSTRAINT fk_pedido_casillero_casillero FOREIGN KEY (id_casillero) REFERENCES casillero(id),
    CONSTRAINT fk_pedido_casillero_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id)
);

-- ---------------------------------------------------------
-- Tabla: compra
-- PK: id SERIAL
-- FK: id_producto -> producto(id), id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE compra (
    id SERIAL NOT NULL,
    fecha TIMESTAMP,
    cantidad INTEGER,
    precio_u REAL,
    total REAL,
    cant_disponible INTEGER,
    id_producto INTEGER,
    id_usuario VARCHAR(255),
    CONSTRAINT pk_compra PRIMARY KEY (id),
    CONSTRAINT fk_compra_producto FOREIGN KEY (id_producto) REFERENCES producto(id),
    CONSTRAINT fk_compra_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

CREATE INDEX idx_compra_producto ON compra(id_producto);

-- ---------------------------------------------------------
-- Tabla: inversion
-- PK: id SERIAL
-- FK: id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE inversion (
    id SERIAL NOT NULL,
    fecha TIMESTAMP,
    monto REAL,
    concepto VARCHAR(255),
    fecha_cierre TIMESTAMP,
    disponible BOOLEAN,
    id_usuario VARCHAR(255),
    CONSTRAINT pk_inversion PRIMARY KEY (id),
    CONSTRAINT fk_inversion_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

CREATE INDEX idx_inversion_usuario ON inversion(id_usuario);

-- ---------------------------------------------------------
-- Tabla: baja
-- PK: id SERIAL
-- FK: id_producto -> producto(id), id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE baja (
    id SERIAL NOT NULL,
    fecha TIMESTAMP,
    cantidad INTEGER,
    motivo VARCHAR(255),
    id_producto INTEGER,
    id_usuario VARCHAR(255),
    CONSTRAINT pk_baja PRIMARY KEY (id),
    CONSTRAINT fk_baja_producto FOREIGN KEY (id_producto) REFERENCES producto(id),
    CONSTRAINT fk_baja_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

CREATE INDEX idx_baja_producto ON baja(id_producto);

-- ---------------------------------------------------------
-- Tabla: recaudacion
-- PK: id SERIAL
-- FK: id_usuario -> usuario(id) (referente/creador)
--     referencia -> usuario(id) (referencia/usuario1)
-- ---------------------------------------------------------
CREATE TABLE recaudacion (
    id SERIAL NOT NULL,
    monto REAL,
    fecha TIMESTAMP,
    descripcion VARCHAR(255),
    id_usuario VARCHAR(255),
    referencia VARCHAR(255),
    CONSTRAINT pk_recaudacion PRIMARY KEY (id),
    CONSTRAINT fk_recaudacion_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id),
    CONSTRAINT fk_recaudacion_referencia FOREIGN KEY (referencia) REFERENCES usuario(id)
);

CREATE INDEX idx_recaudacion_usuario ON recaudacion(id_usuario);

-- ---------------------------------------------------------
-- Tabla: mensualidad
-- PK: id SERIAL
-- FK: ci_cliente -> cliente(ci), id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE mensualidad (
    id SERIAL NOT NULL,
    fecha TIMESTAMP,
    observacion VARCHAR(255),
    baja BOOLEAN,
    notificacion DATE,
    costo REAL DEFAULT 0,
    ci_cliente VARCHAR(255),
    id_usuario VARCHAR(255),
    CONSTRAINT pk_mensualidad PRIMARY KEY (id),
    CONSTRAINT fk_mensualidad_cliente FOREIGN KEY (ci_cliente) REFERENCES cliente(ci),
    CONSTRAINT fk_mensualidad_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

CREATE INDEX idx_mensualidad_cliente ON mensualidad(ci_cliente);

-- ---------------------------------------------------------
-- Tabla: pagos_clientes (PagosClientes)
-- PK: id SERIAL
-- FK: ci_cliente -> cliente(ci), id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE pagos_clientes (
    id SERIAL NOT NULL,
    fecha TIMESTAMP,
    concepto VARCHAR(255),
    monto REAL DEFAULT 0,
    anulado BOOLEAN DEFAULT FALSE,
    observacion VARCHAR(255),
    ci_cliente VARCHAR(255),
    id_usuario VARCHAR(255),
    CONSTRAINT pk_pagos_clientes PRIMARY KEY (id),
    CONSTRAINT fk_pagos_clientes_cliente FOREIGN KEY (ci_cliente) REFERENCES cliente(ci),
    CONSTRAINT fk_pagos_clientes_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

CREATE INDEX idx_pagos_clientes_cliente ON pagos_clientes(ci_cliente);

-- ---------------------------------------------------------
-- Tabla: venta (Venta) - PK compuesta: (id_pedido, posicion)
-- FK: id_pedido -> pedido(id) (insertable=false, updatable=false)
-- ---------------------------------------------------------
CREATE TABLE venta (
    id_pedido INTEGER NOT NULL,
    posicion INTEGER NOT NULL,
    fecha TIMESTAMP NOT NULL,
    descripcion VARCHAR(255),
    cantidad REAL,
    precio REAL,
    descuento REAL,
    subtotal REAL,
    tipo VARCHAR(255),
    utilidad REAL,
    CONSTRAINT pk_venta PRIMARY KEY (id_pedido, posicion),
    CONSTRAINT fk_venta_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id)
);

CREATE INDEX idx_venta_pedido ON venta(id_pedido);

-- ---------------------------------------------------------
-- Tabla: pedido_producto (PedidoProducto) - PK compuesta: (id_pedido, id_producto)
-- FK: id_pedido -> pedido(id), id_producto -> producto(id)
-- ---------------------------------------------------------
CREATE TABLE pedido_producto (
    id_pedido INTEGER NOT NULL,
    id_producto INTEGER NOT NULL,
    cantidad INTEGER,
    precio REAL,
    subtotal REAL,
    observacion VARCHAR(255),
    fecha TIME,
    CONSTRAINT pk_pedido_producto PRIMARY KEY (id_pedido, id_producto),
    CONSTRAINT fk_pedido_producto_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id),
    CONSTRAINT fk_pedido_producto_producto FOREIGN KEY (id_producto) REFERENCES producto(id)
);

CREATE INDEX idx_pedido_producto_pedido ON pedido_producto(id_pedido);
CREATE INDEX idx_pedido_producto_producto ON pedido_producto(id_producto);

-- ---------------------------------------------------------
-- Tabla: pedido_alimento (PedidoAlimento) - PK compuesta: (id_pedido, id_alimento)
-- FK: id_pedido -> pedido(id), id_alimento -> alimento_cocina(id)
-- ---------------------------------------------------------
CREATE TABLE pedido_alimento (
    id_pedido INTEGER NOT NULL,
    id_alimento INTEGER NOT NULL,
    cantidad INTEGER,
    precio REAL,
    subtotal REAL,
    observacion VARCHAR(255),
    estado VARCHAR(255),
    entregado BOOLEAN DEFAULT FALSE,
    fecha TIME,
    CONSTRAINT pk_pedido_alimento PRIMARY KEY (id_pedido, id_alimento),
    CONSTRAINT fk_pedido_alimento_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id),
    CONSTRAINT fk_pedido_alimento_alimento FOREIGN KEY (id_alimento) REFERENCES alimento_cocina(id)
);

CREATE INDEX idx_pedido_alimento_pedido ON pedido_alimento(id_pedido);

-- ---------------------------------------------------------
-- Tabla: pedido_cuarto (PedidoCuarto) - PK compuesta: (id_pedido, id_cuarto)
-- FK: id_pedido -> pedido(id), id_cuarto -> cuarto_privado(id)
-- ---------------------------------------------------------
CREATE TABLE pedido_cuarto (
    id_pedido INTEGER NOT NULL,
    id_cuarto INTEGER NOT NULL,
    hora_inicio TIMESTAMP,
    hora_final TIMESTAMP,
    costo REAL,
    observaciones VARCHAR(255),
    horas REAL,
    subtotal REAL,
    fecha TIME,
    CONSTRAINT pk_pedido_cuarto PRIMARY KEY (id_pedido, id_cuarto),
    CONSTRAINT fk_pedido_cuarto_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id),
    CONSTRAINT fk_pedido_cuarto_cuarto FOREIGN KEY (id_cuarto) REFERENCES cuarto_privado(id)
);

CREATE INDEX idx_pedido_cuarto_pedido ON pedido_cuarto(id_pedido);

-- ---------------------------------------------------------
-- Tabla: pedido_historial (PedidoHistorial)
-- PK: fecha TIMESTAMP (manual, no serial)
-- FK: id_pedido -> pedido(id), id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE pedido_historial (
    fecha TIMESTAMP NOT NULL,
    descripcion VARCHAR(255),
    cantidad REAL,
    precio REAL,
    descuento REAL,
    subtotal REAL,
    tipo VARCHAR(255),
    estado VARCHAR(255),
    id_pedido INTEGER NOT NULL,
    id_usuario VARCHAR(255),
    CONSTRAINT pk_pedido_historial PRIMARY KEY (fecha),
    CONSTRAINT fk_pedido_historial_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id),
    CONSTRAINT fk_pedido_historial_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

CREATE INDEX idx_pedido_historial_pedido ON pedido_historial(id_pedido);

-- ---------------------------------------------------------
-- Tabla: asistencia (Asistencia) - PK compuesta: (fecha, id_curso, ci_cliente)
-- FK: ci_cliente -> cliente(ci), id_curso -> curso(id)
-- ---------------------------------------------------------
CREATE TABLE asistencia (
    fecha DATE NOT NULL,
    id_curso INTEGER NOT NULL,
    ci_cliente VARCHAR(255) NOT NULL,
    estado VARCHAR(255),
    observacion VARCHAR(255),
    CONSTRAINT pk_asistencia PRIMARY KEY (fecha, id_curso, ci_cliente),
    CONSTRAINT fk_asistencia_cliente FOREIGN KEY (ci_cliente) REFERENCES cliente(ci),
    CONSTRAINT fk_asistencia_curso FOREIGN KEY (id_curso) REFERENCES curso(id)
);

CREATE INDEX idx_asistencia_cliente ON asistencia(ci_cliente);
CREATE INDEX idx_asistencia_curso ON asistencia(id_curso);

-- ---------------------------------------------------------
-- Tabla: pagos (Pagos) - PK compuesta: (fecha, ci_cliente, id_curso)
-- FK: ci_cliente -> cliente(ci), id_curso -> curso(id), id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE pagos (
    fecha TIMESTAMP NOT NULL,
    ci_cliente VARCHAR(255) NOT NULL,
    id_curso INTEGER NOT NULL,
    concepto VARCHAR(255),
    monto REAL,
    id_usuario VARCHAR(255),
    CONSTRAINT pk_pagos PRIMARY KEY (fecha, ci_cliente, id_curso),
    CONSTRAINT fk_pagos_cliente FOREIGN KEY (ci_cliente) REFERENCES cliente(ci),
    CONSTRAINT fk_pagos_curso FOREIGN KEY (id_curso) REFERENCES curso(id),
    CONSTRAINT fk_pagos_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

CREATE INDEX idx_pagos_cliente ON pagos(ci_cliente);
CREATE INDEX idx_pagos_curso ON pagos(id_curso);

-- ---------------------------------------------------------
-- Tabla: participantes (Participantes) - PK compuesta: (ci_cliente, id_curso)
-- FK: ci_cliente -> cliente(ci), id_curso -> curso(id)
-- ---------------------------------------------------------
CREATE TABLE participantes (
    ci_cliente VARCHAR(255) NOT NULL,
    id_curso INTEGER NOT NULL,
    fecha_registro TIMESTAMP,
    baja BOOLEAN,
    notificacion TIMESTAMP,
    CONSTRAINT pk_participantes PRIMARY KEY (ci_cliente, id_curso),
    CONSTRAINT fk_participantes_cliente FOREIGN KEY (ci_cliente) REFERENCES cliente(ci),
    CONSTRAINT fk_participantes_curso FOREIGN KEY (id_curso) REFERENCES curso(id)
);

CREATE INDEX idx_participantes_cliente ON participantes(ci_cliente);
CREATE INDEX idx_participantes_curso ON participantes(id_curso);

-- ---------------------------------------------------------
-- Tabla: reserva (Reserva) - PK compuesta: (fecha, id_cuarto, hr_inicio)
-- FK: id_cliente -> cliente(ci), id_cuarto -> cuarto_privado(id),
--     id_usuario -> usuario(id)
-- ---------------------------------------------------------
CREATE TABLE reserva (
    fecha DATE NOT NULL,
    id_cuarto INTEGER NOT NULL,
    hr_inicio TIMESTAMP NOT NULL,
    hr_final TIMESTAMP,
    horas REAL,
    observacion VARCHAR(255),
    id_pedido INTEGER,
    id_cliente VARCHAR(255),
    id_usuario VARCHAR(255),
    CONSTRAINT pk_reserva PRIMARY KEY (fecha, id_cuarto, hr_inicio),
    CONSTRAINT fk_reserva_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(ci),
    CONSTRAINT fk_reserva_cuarto FOREIGN KEY (id_cuarto) REFERENCES cuarto_privado(id),
    CONSTRAINT fk_reserva_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

CREATE INDEX idx_reserva_cliente ON reserva(id_cliente);
CREATE INDEX idx_reserva_cuarto ON reserva(id_cuarto);

-- ---------------------------------------------------------
-- Tabla: factura (Factura)
-- PK: id SERIAL
-- FK: id_pedido -> pedido(id) NOT NULL
-- ---------------------------------------------------------
CREATE TABLE factura (
    id SERIAL NOT NULL,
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
    tipo_documento_identidad INTEGER DEFAULT 1,
    complemento VARCHAR(5),
    id_pedido INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT pk_factura PRIMARY KEY (id),
    CONSTRAINT fk_factura_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id)
);

CREATE INDEX idx_factura_pedido ON factura(id_pedido);
CREATE INDEX idx_factura_fecha ON factura(fecha_emision);
CREATE INDEX idx_factura_estado ON factura(estado);
CREATE INDEX idx_factura_numero ON factura(numero_factura);

-- ---------------------------------------------------------
-- Tabla: factura_detalle (FacturaDetalle)
-- PK: id SERIAL
-- FK: id_factura -> factura(id) ON DELETE CASCADE
-- ---------------------------------------------------------
CREATE TABLE factura_detalle (
    id SERIAL NOT NULL,
    descripcion VARCHAR(500),
    cantidad NUMERIC(12,2) DEFAULT 1,
    precio_unitario NUMERIC(12,2) DEFAULT 0,
    monto_descuento NUMERIC(12,2) DEFAULT 0,
    subtotal NUMERIC(12,2) DEFAULT 0,
    numero_serie VARCHAR(100),
    numero_imei VARCHAR(100),
    posicion INTEGER DEFAULT 0,
    id_factura INTEGER NOT NULL,
    CONSTRAINT pk_factura_detalle PRIMARY KEY (id),
    CONSTRAINT fk_factura_detalle_factura FOREIGN KEY (id_factura) REFERENCES factura(id) ON DELETE CASCADE
);

CREATE INDEX idx_factura_detalle_factura ON factura_detalle(id_factura);

-- ============================================================================
-- 3. DATOS INICIALES - Tabla _parametros
-- ============================================================================
\echo ' Insertando parametros iniciales...'

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('numero_autorizacion', '', 'Numero de autorizacion de dosificacion SIN');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('llave_dosificacion', '', 'Llave de dosificacion proporcionada por el SIN');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('fecha_limite_emision', '', 'Fecha limite de emision de facturas');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('leyenda', 'Ley N° 453: El proveedor debe informar al consumidor sobre el valor adicional que corresponde al uso de servicios digitales y otros, conforme a normativa vigente.', 'Leyenda de factura');

-- Parametros SIAT Electronico
INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('codigo_ambiente', '2', 'Codigo ambiente SIAT (2=pruebas, 1=produccion)');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('codigo_emision', '1', 'Codigo tipo emision (1=online, 2=offline)');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('codigo_modalidad', '1', 'Codigo modalidad facturacion');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('codigo_sistema', '', 'Codigo de sistema asignado por el SIN');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('codigo_sucursal', '0', 'Codigo de sucursal (0=Casa Matriz)');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('punto_venta', '1', 'Codigo punto de venta (0=ninguno)');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('codigo_documento_sector', '1', 'Codigo documento sector');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('tipo_factura_documento', '1', 'Tipo factura documento');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('cuis', '', 'Codigo Unico de Identificacion del Sistema (obtenido de servicio)');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('cufd', '', 'Codigo Unico de Facturacion Diaria (obtenido de servicio)');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('api_key', '', 'Token API proporcionado por el SIN para autenticacion');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('nit', '', 'NIT del contribuyente');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('certificado_p12', '', 'Ruta del archivo PKCS12 para firma digital');

INSERT INTO _parametros (id, valor, descripcion) VALUES
    ('certificado_password', '', 'Contrasenia del certificado PKCS12');

-- ============================================================================
-- 4. DATOS INICIALES - Empresa de ejemplo
-- ============================================================================
\echo ' Insertando empresa de ejemplo...'

INSERT INTO _empresa (razon, nit, correo) VALUES
    ('Sauna R SPA Demo', '1234567890', 'admin@saunarspa.com');

-- ============================================================================
-- 5. USUARIO ADMIN DE EJEMPLO
-- ============================================================================
\echo ' Insertando usuario admin de ejemplo...'

INSERT INTO usuario (id, clave, nombre, permiso, cargo) VALUES
    ('admin', 'admin123', 'Administrador', TRUE, 'Administrador');

-- ============================================================================
-- 6. ROL POR DEFECTO
-- ============================================================================
\echo ' Insertando rol por defecto...'

INSERT INTO rol (id, nombre) VALUES
    (1, 'Administrador');

INSERT INTO permisos (id_rol, id_usuario) VALUES
    (1, 'admin');

-- ============================================================================
-- RESUMEN
-- ============================================================================
\echo '============================================='
\echo ' RESUMEN DE TABLAS CREADAS:'
\echo '============================================='
\echo ' 1. _parametros         (parametros SIAT/SIN)'
\echo ' 2. _empresa            (datos empresa)'
\echo ' 3. curso               (cursos/disiplinas)'
\echo ' 4. producto            (productos/inventario)'
\echo ' 5. alimento_cocina     (alimentos de cocina)'
\echo ' 6. promocion           (promociones)'
\echo ' 7. tiket               (tiket diario)'
\echo ' 8. usuario             (usuarios del sistema)'
\echo ' 9. rol                 (roles de usuario)'
\echo '10. permisos            (relacion rol-usuario)'
\echo '11. cliente             (clientes)'
\echo '12. casillero           (casilleros)'
\echo '13. cuarto_privado      (cuartos privados)'
\echo '14. pedido              (pedidos)'
\echo '15. pedido_casillero    (relacion casillero-pedido)'
\echo '16. compra              (compras de producto)'
\echo '17. inversion           (inversiones)'
\echo '18. baja                (bajas de producto)'
\echo '19. recaudacion         (recaudaciones)'
\echo '20. mensualidad         (mensualidades)'
\echo '21. pagos_clientes      (pagos a clientes)'
\echo '22. venta               (ventas por pedido)'
\echo '23. pedido_producto     (productos en pedido)'
\echo '24. pedido_alimento     (alimentos en pedido)'
\echo '25. pedido_cuarto       (cuartos en pedido)'
\echo '26. pedido_historial    (historial de pedidos)'
\echo '27. asistencia          (asistencia a cursos)'
\echo '28. pagos               (pagos de cursos)'
\echo '29. participantes       (participantes en cursos)'
\echo '30. reserva             (reservas de cuartos)'
\echo '31. factura             (facturacion SIN/SIAT)'
\echo '32. factura_detalle     (detalle de facturas)'
\echo '============================================='
\echo ' Base de datos db_spademo lista para usar!'
\echo '============================================='
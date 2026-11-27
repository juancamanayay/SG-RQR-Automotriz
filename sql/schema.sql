SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS rqr_automotriz CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE rqr_automotriz;

-- ===== Avance 3: catálogo de ciudades (lista desplegable del CRUD de Clientes) =====
CREATE TABLE IF NOT EXISTS ciudad (
    id_ciudad INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    telefono   VARCHAR(20),
    email      VARCHAR(120),
    id_ciudad  INT NULL,
    FOREIGN KEY (id_ciudad) REFERENCES ciudad(id_ciudad)
);

CREATE TABLE IF NOT EXISTS vehiculo (
    id_vehiculo INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente  INT NOT NULL,
    placa       VARCHAR(10) NOT NULL UNIQUE,
    marca       VARCHAR(50),
    modelo      VARCHAR(50),
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
);

CREATE TABLE IF NOT EXISTS servicio (
    id_servicio  INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    descripcion  VARCHAR(255),
    precio       DECIMAL(10,2),
    duracion_min INT
);

-- ===== Avance 3: catálogo de estados de cita (lista desplegable del CRUD de Citas) =====
CREATE TABLE IF NOT EXISTS estado_cita (
    codigo      VARCHAR(20) PRIMARY KEY,
    descripcion VARCHAR(60) NOT NULL,
    orden       INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS cita (
    id_cita     INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente  INT NOT NULL,
    id_vehiculo INT NOT NULL,
    id_servicio INT NOT NULL,
    fecha       DATE NOT NULL,
    hora        TIME NOT NULL,
    estado      VARCHAR(20) DEFAULT 'PENDIENTE',
    FOREIGN KEY (id_cliente)  REFERENCES cliente(id_cliente),
    FOREIGN KEY (id_vehiculo) REFERENCES vehiculo(id_vehiculo),
    FOREIGN KEY (id_servicio) REFERENCES servicio(id_servicio)
);

-- ===== Avance 3: usuarios del sistema (login) =====
-- perfil: CLIENTE | ADMINISTRADOR     estado: ACTIVO | INACTIVO (dado de baja)
-- clave: hash BCrypt (60 caracteres), nunca la clave en texto plano
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    dni        VARCHAR(8)   NOT NULL UNIQUE,
    nombres    VARCHAR(80)  NOT NULL,
    apellidos  VARCHAR(80)  NOT NULL,
    usuario    VARCHAR(30)  NOT NULL UNIQUE,
    clave      VARCHAR(100) NOT NULL,
    perfil     VARCHAR(20)  NOT NULL DEFAULT 'CLIENTE',
    estado     VARCHAR(10)  NOT NULL DEFAULT 'ACTIVO',
    id_cliente INT NULL,
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
);

-- Catálogos (solo se insertan si la tabla está vacía)
INSERT INTO servicio(nombre, descripcion, precio, duracion_min)
SELECT * FROM (
    SELECT 'Pulido de lunas' AS nombre, 'Pulido y recuperación de lunas' AS descripcion, 120.00 AS precio, 90 AS duracion_min
    UNION ALL SELECT 'Reparación de quiñes', 'Reparación localizada de daños en lunas', 80.00, 60
    UNION ALL SELECT 'Desabollado PDR', 'Desabollado sin pintura', 180.00, 120
) AS t
WHERE (SELECT COUNT(*) FROM servicio) = 0;

INSERT INTO ciudad(nombre)
SELECT * FROM (
    SELECT 'Lima' AS nombre
    UNION ALL SELECT 'Arequipa' UNION ALL SELECT 'Trujillo' UNION ALL SELECT 'Chiclayo'
    UNION ALL SELECT 'Piura' UNION ALL SELECT 'Cusco' UNION ALL SELECT 'Huancayo' UNION ALL SELECT 'Iquitos'
) AS t
WHERE (SELECT COUNT(*) FROM ciudad) = 0;

INSERT INTO estado_cita(codigo, descripcion, orden)
SELECT * FROM (
    SELECT 'PENDIENTE' AS codigo, 'Pendiente' AS descripcion, 1 AS orden
    UNION ALL SELECT 'CONFIRMADA', 'Confirmada', 2
    UNION ALL SELECT 'ATENDIDA', 'Atendida', 3
    UNION ALL SELECT 'CANCELADA', 'Cancelada', 4
) AS t
WHERE (SELECT COUNT(*) FROM estado_cita) = 0;

-- El administrador inicial (admin / admin123) lo crea la aplicación al arrancar por primera vez.

-- ===== Trabajo final: venta y comprobante (boleta o factura), 1:1 con cita =====
CREATE TABLE IF NOT EXISTS comprobante (
    id_comprobante    INT AUTO_INCREMENT PRIMARY KEY,
    id_cita           INT NOT NULL UNIQUE,
    tipo              VARCHAR(10) NOT NULL,
    serie             VARCHAR(4) NOT NULL,
    numero            INT NOT NULL,
    fecha_emision     DATETIME NOT NULL,
    doc_cliente       VARCHAR(11) NOT NULL,
    nombre_cliente    VARCHAR(150) NOT NULL,
    direccion_cliente VARCHAR(150),
    metodo_pago       VARCHAR(20) NOT NULL,
    subtotal          DECIMAL(10,2) NOT NULL,
    igv               DECIMAL(10,2) NOT NULL,
    total             DECIMAL(10,2) NOT NULL,
    monto_recibido    DECIMAL(10,2) NOT NULL,
    vuelto            DECIMAL(10,2) NOT NULL,
    emitido_por       VARCHAR(80),
    CONSTRAINT uk_comprobante_serie_numero UNIQUE (serie, numero),
    FOREIGN KEY (id_cita) REFERENCES cita(id_cita)
);

-- El cobro deja la cita en ENTREGADA
INSERT IGNORE INTO estado_cita(codigo, descripcion, orden) VALUES ('ENTREGADA', 'Entregada (cobrada)', 5);

SHOW TABLES;

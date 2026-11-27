-- Datos de ejemplo 

SET NAMES utf8mb4;
USE rqr_automotriz;

INSERT INTO cliente(nombre, telefono, email, id_ciudad) VALUES
 ('Carlos Ramírez', '987654321', 'carlos@correo.com', (SELECT id_ciudad FROM ciudad WHERE nombre = 'Lima')),
 ('María López',    '985432100', 'maria@correo.com',   (SELECT id_ciudad FROM ciudad WHERE nombre = 'Chiclayo')),
 ('Ana Torres',     '963874252', 'ana@correo.com',     (SELECT id_ciudad FROM ciudad WHERE nombre = 'Arequipa'));

INSERT INTO vehiculo(id_cliente, placa, marca, modelo) VALUES
 (1, 'ABC-123', 'Toyota',  'Corolla'),
 (2, 'XYZ-789', 'Hyundai', 'Tucson'),
 (3, 'DEF-456', 'Kia',     'Rio');

INSERT INTO cita(id_cliente, id_vehiculo, id_servicio, fecha, hora, estado) VALUES
 (1, 1, 1, CURDATE(), '09:00:00', 'PENDIENTE'),
 (2, 2, 3, CURDATE(), '11:30:00', 'CONFIRMADA'),
 (3, 3, 2, CURDATE(), '15:00:00', 'ATENDIDA');   -- lista para cobrar


INSERT INTO usuario(dni, nombres, apellidos, usuario, clave, perfil, estado, id_cliente) VALUES
 ('70000001', 'Carlos', 'Ramírez', 'carlos', '$2a$10$MK6U6EpKU.WnPSIwP8w9XO3JYPZZvLwAuT1otpJwvx7eoDLQX4rme', 'CLIENTE', 'ACTIVO', 1);

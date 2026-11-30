
-- Crea la tabla de usuarios.
CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    apellido VARCHAR(255) DEFAULT NULL,
    email VARCHAR(255) DEFAULT NULL,
    nombre VARCHAR(255) DEFAULT NULL,
    activo BIT(1) NOT NULL,
    fecha_alta DATETIME(6) NOT NULL,
    telefono VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY UK7a6nioycwi246dw0dn2etj3ye (telefono)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- Crea la tabla de cuentas.
CREATE TABLE cuentas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    estado ENUM('ACTIVA', 'BLOQUEADA', 'CERRADA') NOT NULL,
    fecha_creacion DATETIME(6) NOT NULL,
    moneda VARCHAR(3) NOT NULL,
    numero_cuenta VARCHAR(255) NOT NULL,
    saldo DECIMAL(15,2) NOT NULL,
    tipo ENUM('CAJA_AHORRO', 'CUENTA_CORRIENTE') NOT NULL,
    usuario_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY UK7h7mqvcau3mcl0mbrkdrt7fnh (numero_cuenta),
    KEY FK5shkp5faemuqyxk8waqnckp5r (usuario_id),
    CONSTRAINT FK5shkp5faemuqyxk8waqnckp5r
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

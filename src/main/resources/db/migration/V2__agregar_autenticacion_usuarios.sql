
-- Agrega los campos necesarios para autenticación y autorización.
ALTER TABLE usuarios
    MODIFY COLUMN email VARCHAR(255) NOT NULL,
    ADD COLUMN password_hash VARCHAR(255) DEFAULT NULL,
    ADD COLUMN rol VARCHAR(20) NOT NULL DEFAULT 'USER';

-- Garantiza que cada usuario tenga un email único.
ALTER TABLE usuarios
    ADD CONSTRAINT UK_usuarios_email UNIQUE (email);

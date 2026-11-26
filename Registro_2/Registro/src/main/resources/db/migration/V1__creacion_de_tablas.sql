CREATE TABLE registro (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nombre_completo VARCHAR(150) NOT NULL,
    correo          VARCHAR(150) NOT NULL,
    `contraseña`    VARCHAR(150) NOT NULL,
    rol             VARCHAR(30)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_registro_correo UNIQUE (correo),
    CONSTRAINT ck_registro_rol CHECK (rol IN ('USER', 'ADMIN', 'REPARTIDOR', 'OPERADOR'))
);
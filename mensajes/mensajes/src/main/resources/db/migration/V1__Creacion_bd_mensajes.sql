CREATE TABLE mensajes (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id      BIGINT       NOT NULL,
    usuario_email   VARCHAR(150) NOT NULL,
    titulo          VARCHAR(200) NOT NULL,
    body            TEXT         NOT NULL,
    respuesta       TEXT         NULL,
    estado          VARCHAR(30)  NOT NULL DEFAULT 'PENDIENTE',
    fecha_creacion  DATETIME     NOT NULL,
    fecha_respuesta DATETIME     NULL
);

CREATE INDEX idx_mensajes_usuario ON mensajes (usuario_id);
CREATE INDEX idx_mensajes_estado ON mensajes (estado);
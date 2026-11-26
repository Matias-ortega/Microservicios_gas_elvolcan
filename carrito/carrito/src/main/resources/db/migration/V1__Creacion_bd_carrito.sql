CREATE TABLE carrito_item (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id  BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad    INT    NOT NULL,
    CONSTRAINT uk_usuario_producto UNIQUE (usuario_id, producto_id)
);

CREATE INDEX idx_carrito_usuario ON carrito_item (usuario_id);

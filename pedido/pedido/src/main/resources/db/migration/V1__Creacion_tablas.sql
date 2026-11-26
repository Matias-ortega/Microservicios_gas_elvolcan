CREATE TABLE pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    cliente VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    ultimos_digitos VARCHAR(4) NOT NULL,
    total DECIMAL(12,2) NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'pendiente',
    repartidor VARCHAR(150),
    fecha DATETIME NOT NULL
);

CREATE TABLE pedido_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    cantidad INT NOT NULL,
    CONSTRAINT fk_pedido_item FOREIGN KEY (pedido_id) REFERENCES pedido(id) ON DELETE CASCADE
);
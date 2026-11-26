CREATE TABLE productos (
    id          BIGINT         NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(150)   NOT NULL,
    descripcion VARCHAR(1000)  NULL,
    precio      DECIMAL(10,2)  NOT NULL,
    stock       INT            NOT NULL DEFAULT 0,
    imagen      VARCHAR(500)   NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_productos_precio CHECK (precio >= 0),
    CONSTRAINT chk_productos_stock  CHECK (stock >= 0)
);

CREATE INDEX idx_productos_nombre ON productos (nombre);

CREATE TABLE vehiculos (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    placa        VARCHAR(20)  NOT NULL,
    tipo         VARCHAR(50)  NOT NULL,
    modelo       VARCHAR(100),
    estado       VARCHAR(20),
    nivel_bateria DOUBLE PRECISION
);

INSERT INTO vehiculos (placa, tipo, modelo, estado, nivel_bateria)
VALUES ('ABC-123', 'AUTO', 'Sedan Electric', 'DISPONIBLE', 100.0),
       ('DEF-456', 'MOTO', 'Sport Electric', 'DISPONIBLE', 85.0),
       ('GHI-789', 'AUTO', 'SUV Hybrid',     'NO_DISPONIBLE', 60.0);

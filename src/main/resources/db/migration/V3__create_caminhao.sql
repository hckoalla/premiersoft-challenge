CREATE TABLE caminhao (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    placa VARCHAR(20) NOT NULL,
    CONSTRAINT uk_caminhao_placa UNIQUE (placa)
);

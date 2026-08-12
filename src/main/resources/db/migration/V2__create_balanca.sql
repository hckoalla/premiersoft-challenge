CREATE TABLE balanca (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(100) NOT NULL,
    tara DOUBLE NOT NULL,
    token VARCHAR(36) NOT NULL,
    filial_id BIGINT NOT NULL,
    CONSTRAINT uk_balanca_codigo UNIQUE (codigo),
    CONSTRAINT uk_balanca_token UNIQUE (token),
    CONSTRAINT fk_balanca_filial FOREIGN KEY (filial_id) REFERENCES filial (id)
);

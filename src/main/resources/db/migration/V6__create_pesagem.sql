CREATE TABLE pesagem (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transacao_transporte_id BIGINT NOT NULL,
    balanca_id BIGINT NOT NULL,
    peso_bruto_estabilizado DOUBLE NOT NULL,
    tara DOUBLE NOT NULL,
    peso_liquido DOUBLE NOT NULL,
    data_hora TIMESTAMP(6) NOT NULL,
    custo_da_carga DOUBLE NOT NULL,
    CONSTRAINT uk_pesagem_transacao UNIQUE (transacao_transporte_id),
    CONSTRAINT fk_pesagem_transacao FOREIGN KEY (transacao_transporte_id) REFERENCES transacao_transporte (id),
    CONSTRAINT fk_pesagem_balanca FOREIGN KEY (balanca_id) REFERENCES balanca (id)
);

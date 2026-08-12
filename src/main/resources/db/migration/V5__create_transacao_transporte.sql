CREATE TABLE transacao_transporte (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    caminhao_id BIGINT NOT NULL,
    tipo_grao_id BIGINT NOT NULL,
    filial_id BIGINT NOT NULL,
    data_hora_inicio TIMESTAMP(6) NOT NULL,
    data_hora_fim TIMESTAMP(6) NULL,
    CONSTRAINT fk_transacao_caminhao FOREIGN KEY (caminhao_id) REFERENCES caminhao (id),
    CONSTRAINT fk_transacao_tipo_grao FOREIGN KEY (tipo_grao_id) REFERENCES tipo_grao (id),
    CONSTRAINT fk_transacao_filial FOREIGN KEY (filial_id) REFERENCES filial (id)
);

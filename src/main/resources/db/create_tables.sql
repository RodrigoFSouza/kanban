DROP TABLE IF EXISTS projeto_responsavel;
DROP TABLE IF EXISTS projetos;
DROP TABLE IF EXISTS responsaveis;
DROP TABLE IF EXISTS secretarias;

-- Secretaria
CREATE TABLE secretarias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP,
    usuario_criacao VARCHAR(100),
    usuario_atualizacao VARCHAR(100)
);

-- Responsáveis
CREATE TABLE responsaveis (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    cargo VARCHAR(100),
    secretaria_id BIGINT,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP,
    usuario_criacao VARCHAR(100),
    usuario_atualizacao VARCHAR(100),
    FOREIGN KEY (secretaria_id) REFERENCES secretarias(id)
);

-- Projetos
CREATE TABLE projetos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    status VARCHAR(50),
    data_inicio_previsto TIMESTAMP,
    data_previsao_termino TIMESTAMP,
    data_inicio_realizado TIMESTAMP,
    data_termino_realizado TIMESTAMP,
    dias_atraso INT,
    percentual_tempo_restante DECIMAL(5,2),
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP,
    usuario_criacao VARCHAR(100),
    usuario_atualizacao VARCHAR(100)
);

-- Relação Projeto ↔ Responsável (N:N)
CREATE TABLE projeto_responsavel (
    projeto_id BIGINT NOT NULL,
    responsavel_id BIGINT NOT NULL,
    PRIMARY KEY (projeto_id, responsavel_id),
    FOREIGN KEY (projeto_id) REFERENCES projetos(id),
    FOREIGN KEY (responsavel_id) REFERENCES responsaveis(id)
);
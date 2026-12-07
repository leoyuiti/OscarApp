DROP DATABASE IF EXISTS oscar;
CREATE DATABASE oscar CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE oscar;

CREATE TABLE usuario (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    login       VARCHAR(50)  NOT NULL,
    nome        VARCHAR(100) NOT NULL,
    senha_hash  CHAR(64)     NOT NULL,
    criado_em   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_login (login)
) ENGINE=InnoDB;

CREATE TABLE sessao (
    id          INT UNSIGNED     NOT NULL AUTO_INCREMENT,
    usuario_id  INT UNSIGNED     NOT NULL,
    token       TINYINT UNSIGNED NOT NULL,
    ativa       TINYINT(1)       NOT NULL DEFAULT 1,
    criado_em   TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_sessao_usuario_ativa (usuario_id, ativa),
    CONSTRAINT fk_sessao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT ck_sessao_token CHECK (token BETWEEN 0 AND 100)
) ENGINE=InnoDB;

CREATE TABLE filme (
    id      VARCHAR(20)  NOT NULL,
    nome    VARCHAR(150) NOT NULL,
    genero  VARCHAR(80)  NULL,
    foto    VARCHAR(255) NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE diretor (
    id    VARCHAR(20)  NOT NULL,
    nome  VARCHAR(150) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE voto (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    usuario_id  INT UNSIGNED NOT NULL,
    filme_id    VARCHAR(20)  NOT NULL,
    diretor_id  VARCHAR(20)  NOT NULL,
    sessao_id   INT UNSIGNED NOT NULL,
    criado_em   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_voto_usuario (usuario_id),
    CONSTRAINT fk_voto_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_voto_filme   FOREIGN KEY (filme_id)   REFERENCES filme (id),
    CONSTRAINT fk_voto_diretor FOREIGN KEY (diretor_id) REFERENCES diretor (id),
    CONSTRAINT fk_voto_sessao  FOREIGN KEY (sessao_id)  REFERENCES sessao (id)
) ENGINE=InnoDB;

INSERT INTO usuario (login, nome, senha_hash) VALUES
    ('ana',   'Ana Souza',      SHA2('oscar123', 256)),
    ('bruno', 'Bruno Lima',     SHA2('oscar123', 256)),
    ('carla', 'Carla Mendes',   SHA2('oscar123', 256)),
    ('diego', 'Diego Ferreira', SHA2('oscar123', 256)),
    ('elisa', 'Elisa Rocha',    SHA2('oscar123', 256));

INSERT INTO filme (id, nome, genero, foto) VALUES
    ('1',  'Piratas do Caribe', 'Aventura', 'http://200.236.3.97/imagens/piratas.jpeg'),
    ('10', 'La La Land',        'Musical',  'http://200.236.3.97/imagens/land.jpeg');
INSERT INTO diretor (id, nome) VALUES
    ('1',  'James Cameron'),
    ('15', 'Steven Spielberg');

INSERT INTO sessao (usuario_id, token, ativa) VALUES
    (1, 37, 1),
    (2, 64, 1),
    (3, 12, 1);

INSERT INTO voto (usuario_id, filme_id, diretor_id, sessao_id) VALUES (1, '1', '1', 1);

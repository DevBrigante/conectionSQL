-- escola.sql — Execute this script once to set up the database
CREATE DATABASE IF NOT EXISTS escola
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE escola;

CREATE TABLE IF NOT EXISTS alunos (
    mat       VARCHAR(10)  NOT NULL PRIMARY KEY,
    nome      VARCHAR(80)  NOT NULL,
    endereco  VARCHAR(100),
    rg        VARCHAR(20),
    cpf       VARCHAR(14),
    celular   VARCHAR(15)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

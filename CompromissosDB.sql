CREATE DATABASE IF NOT EXISTS compromissosDB;
USE compromissosDB;

CREATE TABLE IF NOT EXISTS compromisso (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    descricao text,
    data VARCHAR(10) NOT NULL,
    horario VARCHAR(10) NOT NULL,
    nomeContato VARCHAR(100) NOT NULL,
    telefone VARCHAR(100) NOT NULL,
    situacao BOOLEAN NOT NULL
);

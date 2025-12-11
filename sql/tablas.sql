/*SCRIPT PARA LA CREACION DE LA BASE DE DATOS*/

CREATE DATABASE IF NOT EXISTS railway;
USE railway;

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email_verificado BOOLEAN DEFAULT FALSE,
    codigo_verificacion VARCHAR(10),
    expiracion_codigo DATETIME
);

CREATE TABLE IF NOT EXISTS usuario_roles (
    usuario_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, role_id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS lugares (
    id_lugar BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE,
    descripcion TEXT,
    precio DECIMAL(10, 2),
    duracion_tour INT,
    imagen_url VARCHAR(500),
    detalle TEXT,
    link_direccion VARCHAR(500),
    control_cupos BOOLEAN DEFAULT FALSE,
    stock_adulto INT DEFAULT 0,
    stock_nino INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS lugar_categorias (
    id_lugar BIGINT NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS lugar_actividades (
    id_lugar BIGINT NOT NULL,
    actividad VARCHAR(100) NOT NULL,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS lugar_idiomas (
    id_lugar BIGINT NOT NULL,
    idioma VARCHAR(50) NOT NULL,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS actividades_programadas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_lugar BIGINT NOT NULL,
    actividad VARCHAR(500) NOT NULL,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS permitido (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_lugar BIGINT NOT NULL,
    item VARCHAR(500) NOT NULL,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS no_permitido (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_lugar BIGINT NOT NULL,
    item VARCHAR(500) NOT NULL,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS no_apto_para (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_lugar BIGINT NOT NULL,
    item VARCHAR(500) NOT NULL,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS incluye (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_lugar BIGINT NOT NULL,
    item VARCHAR(500) NOT NULL,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS boletos (
    id_boleto BIGINT PRIMARY KEY AUTO_INCREMENT,
   id_usuario BIGINT NOT NULL,
    id_lugar BIGINT NOT NULL,
    fecha_visita DATE NOT NULL,
    num_adultos INT NOT NULL DEFAULT 1,
    num_ninos INT NOT NULL DEFAULT 0,
    idioma VARCHAR(50),
    precio_total DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(50) DEFAULT 'PENDIENTE',
    fecha_compra DATETIME DEFAULT CURRENT_TIMESTAMP,
    codigo_transaccion VARCHAR(255),
    nombre_lugar VARCHAR(255),
    estado_boleto VARCHAR(50) DEFAULT 'DISPONIBLE',
    fecha_uso DATE,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS resenas (
    id_resena BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_usuario BIGINT NOT NULL,
    id_lugar BIGINT NOT NULL,
    calificacion INT NOT NULL CHECK (calificacion BETWEEN 1 AND 5),
    comentario TEXT,
    fecha_resena DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_lugar) REFERENCES lugares(id_lugar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS codigos_temporales (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL,
    codigo VARCHAR(10) NOT NULL,
    fecha_expiracion DATETIME NOT NULL,
    usado BOOLEAN DEFAULT FALSE,
    INDEX idx_email (email),
    INDEX idx_codigo (codigo)
);

INSERT IGNORE INTO roles (id, name) VALUES 
(1, 'ROLE_ADMIN'),
(2, 'ROLE_USUARIO'),
(3, 'ROLE_TRABAJADOR');
CREATE DATABASE IF NOT EXISTS bodega_toscana
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bodega_toscana;

CREATE TABLE IF NOT EXISTS proveedores (
    rut VARCHAR(12) PRIMARY KEY,
    razon_social VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE IF NOT EXISTS pallets (
    sscc CHAR(18) PRIMARY KEY,
    rut_proveedor VARCHAR(12) NOT NULL,
    tipo ENUM('Vino', 'Destilado') NOT NULL,
    marca VARCHAR(80) NOT NULL,
    anio_produccion INT NOT NULL,
    cantidad_cajas INT NOT NULL,
    estado ENUM('Recepcionado', 'Almacenado', 'Despachado') NOT NULL DEFAULT 'Recepcionado',
    cepa VARCHAR(50) NULL,
    tonalidad VARCHAR(20) NULL,
    grado_alcoholico DECIMAL(4,1) NULL,
    sabor VARCHAR(30) NULL,
    CONSTRAINT fk_pallet_proveedor FOREIGN KEY (rut_proveedor)
        REFERENCES proveedores(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);
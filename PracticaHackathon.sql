-- SQL Server: conservar el modelo de pedidos y agregar el almacenamiento
-- que necesita el frontend Taskly (/api/tasks).
-- Se puede volver a ejecutar sin duplicar la base, las tablas ni los datos demo.

IF DB_ID(N'PracticaHackathon') IS NULL
BEGIN
    EXEC(N'CREATE DATABASE PracticaHackathon');
END;
GO

USE PracticaHackathon;
GO

IF OBJECT_ID(N'dbo.ubigeo', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ubigeo (
        ubigeo_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ubigeo PRIMARY KEY,
        code CHAR(6) NOT NULL CONSTRAINT UQ_ubigeo_code UNIQUE,
        district NVARCHAR(100) NOT NULL,
        province NVARCHAR(100) NOT NULL,
        department NVARCHAR(100) NOT NULL,
        CONSTRAINT CK_ubigeo_code_digits CHECK (code NOT LIKE '%[^0-9]%')
    );
END;
GO

IF OBJECT_ID(N'dbo.customer', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.customer (
        customer_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_customer PRIMARY KEY,
        name NVARCHAR(100) NULL,
        last_name NVARCHAR(100) NULL,
        document_type NVARCHAR(20) NULL,
        document_number VARCHAR(20) NULL,
        phone VARCHAR(20) NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.orders', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.orders (
        order_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_orders PRIMARY KEY,
        order_type NVARCHAR(50) NULL,
        [date] DATE NULL,
        state NVARCHAR(50) NULL,
        description NVARCHAR(200) NULL,
        customer_customer_id INT NOT NULL,
        CONSTRAINT FK_orders_customer FOREIGN KEY (customer_customer_id)
            REFERENCES dbo.customer(customer_id)
    );
END;
GO

IF OBJECT_ID(N'dbo.shipment', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.shipment (
        shipment_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_shipment PRIMARY KEY,
        [date] DATE NULL,
        recipient_name NVARCHAR(100) NULL,
        state NVARCHAR(50) NULL,
        order_order_id INT NOT NULL,
        Ubigeo_code CHAR(6) NOT NULL,
        CONSTRAINT FK_shipment_orders FOREIGN KEY (order_order_id)
            REFERENCES dbo.orders(order_id),
        CONSTRAINT FK_shipment_ubigeo FOREIGN KEY (Ubigeo_code)
            REFERENCES dbo.ubigeo(code)
    );
END;
GO

IF OBJECT_ID(N'dbo.delivery', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.delivery (
        delivery_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_delivery PRIMARY KEY,
        [date] DATE NULL,
        state NVARCHAR(50) NULL,
        address_provided NVARCHAR(200) NULL,
        shipment_shipment_id INT NOT NULL,
        CONSTRAINT FK_delivery_shipment FOREIGN KEY (shipment_shipment_id)
            REFERENCES dbo.shipment(shipment_id)
    );
END;
GO

-- Contrato de datos usado por TaskService:
-- id, title, description y active.
IF OBJECT_ID(N'dbo.Tasks', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Tasks (
        id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Tasks PRIMARY KEY,
        title NVARCHAR(120) NOT NULL,
        description NVARCHAR(300) NULL,
        active BIT NOT NULL CONSTRAINT DF_Tasks_active DEFAULT (1),
        created_at DATETIME2(0) NOT NULL CONSTRAINT DF_Tasks_created_at DEFAULT (SYSUTCDATETIME()),
        updated_at DATETIME2(0) NOT NULL CONSTRAINT DF_Tasks_updated_at DEFAULT (SYSUTCDATETIME()),
        CONSTRAINT CK_Tasks_title_not_empty CHECK (LEN(LTRIM(RTRIM(title))) > 0)
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_orders_customer_date' AND object_id = OBJECT_ID(N'dbo.orders'))
    CREATE INDEX IX_orders_customer_date ON dbo.orders(customer_customer_id, [date]);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_shipment_order' AND object_id = OBJECT_ID(N'dbo.shipment'))
    CREATE INDEX IX_shipment_order ON dbo.shipment(order_order_id);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_delivery_shipment' AND object_id = OBJECT_ID(N'dbo.delivery'))
    CREATE INDEX IX_delivery_shipment ON dbo.delivery(shipment_shipment_id);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_Tasks_active_id' AND object_id = OBJECT_ID(N'dbo.Tasks'))
    CREATE INDEX IX_Tasks_active_id ON dbo.Tasks(active, id);
GO

-- Datos de ejemplo originales. Las comprobaciones evitan duplicarlos al
-- ejecutar nuevamente el script.
INSERT INTO dbo.customer (name, last_name, document_type, document_number, phone)
SELECT v.name, v.last_name, v.document_type, v.document_number, v.phone
FROM (VALUES
    (N'Lucia', N'Quispe', N'DNI', '60000001', '900000001'),
    (N'Ana', N'Lopez', N'DNI', '60000002', '900000002'),
    (N'Juana', N'Mesa', N'DNI', '60000003', '900000003'),
    (N'Diego', N'Muñoz', N'DNI', '60000004', '900000004'),
    (N'Jose', N'Perez', N'DNI', '60000005', '900000005'),
    (N'Julia', N'Mamani', N'DNI', '60000006', '900000006'),
    (N'Alfonso', N'Quispe', N'DNI', '60000007', '900000007'),
    (N'Mario', N'Lopez', N'DNI', '60000008', '900000008'),
    (N'Alonso', N'Sanchez', N'DNI', '60000009', '900000009'),
    (N'Juan', N'Condor', N'DNI', '60000010', '900000010')
) AS v(name, last_name, document_type, document_number, phone)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.customer c WHERE c.document_number = v.document_number
);
GO

INSERT INTO dbo.ubigeo (code, district, province, department)
SELECT v.code, v.district, v.province, v.department
FROM (VALUES
    ('150101', N'Lima', N'Lima', N'Lima'),
    ('150102', N'Ancon', N'Lima', N'Lima'),
    ('150103', N'Ate', N'Lima', N'Lima'),
    ('150104', N'Barranco', N'Lima', N'Lima'),
    ('150105', N'Breña', N'Lima', N'Lima'),
    ('150106', N'Carabayllo', N'Lima', N'Lima'),
    ('150107', N'Chaclacayo', N'Lima', N'Lima'),
    ('150108', N'Chorrillos', N'Lima', N'Lima'),
    ('150109', N'Cieneguilla', N'Lima', N'Lima'),
    ('150110', N'Comas', N'Lima', N'Lima')
) AS v(code, district, province, department)
WHERE NOT EXISTS (SELECT 1 FROM dbo.ubigeo u WHERE u.code = v.code);
GO

INSERT INTO dbo.orders (order_type, [date], state, description, customer_customer_id)
SELECT v.order_type, v.order_date, v.state, v.description, c.customer_id
FROM (VALUES
    (N'Online', CONVERT(DATE, '20260101', 112), N'Pendiente', N'Pedido 1', '60000001'),
    (N'Presencial', CONVERT(DATE, '20260102', 112), N'Pagado', N'Pedido 2', '60000002'),
    (N'Online', CONVERT(DATE, '20260103', 112), N'Enviado', N'Pedido 3', '60000003'),
    (N'Presencial', CONVERT(DATE, '20260104', 112), N'Pendiente', N'Pedido 4', '60000004'),
    (N'Online', CONVERT(DATE, '20260105', 112), N'Pagado', N'Pedido 5', '60000005'),
    (N'Online', CONVERT(DATE, '20260106', 112), N'Enviado', N'Pedido 6', '60000006'),
    (N'Presencial', CONVERT(DATE, '20260107', 112), N'Pendiente', N'Pedido 7', '60000007'),
    (N'Online', CONVERT(DATE, '20260108', 112), N'Pagado', N'Pedido 8', '60000008'),
    (N'Presencial', CONVERT(DATE, '20260109', 112), N'Enviado', N'Pedido 9', '60000009'),
    (N'Online', CONVERT(DATE, '20260110', 112), N'Pendiente', N'Pedido 10', '60000010')
) AS v(order_type, order_date, state, description, document_number)
INNER JOIN dbo.customer c ON c.document_number = v.document_number
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.orders o
    WHERE o.customer_customer_id = c.customer_id AND o.description = v.description
);
GO

INSERT INTO dbo.shipment ([date], recipient_name, state, order_order_id, Ubigeo_code)
SELECT v.shipment_date, v.recipient_name, v.state, o.order_id, v.ubigeo_code
FROM (VALUES
    (CONVERT(DATE, '20260101', 112), N'Lucia Quispe', N'En camino', N'Pedido 1', '60000001', '150101'),
    (CONVERT(DATE, '20260102', 112), N'Ana Lopez', N'Entregado', N'Pedido 2', '60000002', '150102'),
    (CONVERT(DATE, '20260103', 112), N'Juana Mesa', N'En camino', N'Pedido 3', '60000003', '150103'),
    (CONVERT(DATE, '20260104', 112), N'Diego Muñoz', N'Pendiente', N'Pedido 4', '60000004', '150104'),
    (CONVERT(DATE, '20260105', 112), N'Jose Perez', N'Entregado', N'Pedido 5', '60000005', '150105'),
    (CONVERT(DATE, '20260106', 112), N'Julia Mamani', N'En camino', N'Pedido 6', '60000006', '150106'),
    (CONVERT(DATE, '20260107', 112), N'Alfonso Quispe', N'Pendiente', N'Pedido 7', '60000007', '150107'),
    (CONVERT(DATE, '20260108', 112), N'Mario Lopez', N'Entregado', N'Pedido 8', '60000008', '150108'),
    (CONVERT(DATE, '20260109', 112), N'Alonso Sanchez', N'En camino', N'Pedido 9', '60000009', '150109'),
    (CONVERT(DATE, '20260110', 112), N'Juan Condor', N'Pendiente', N'Pedido 10', '60000010', '150110')
) AS v(shipment_date, recipient_name, state, order_description, document_number, ubigeo_code)
INNER JOIN dbo.orders o ON o.description = v.order_description
INNER JOIN dbo.customer c ON c.customer_id = o.customer_customer_id
    AND c.document_number = v.document_number
INNER JOIN dbo.ubigeo u ON u.code = v.ubigeo_code
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.shipment s WHERE s.order_order_id = o.order_id
);
GO

INSERT INTO dbo.delivery ([date], state, address_provided, shipment_shipment_id)
SELECT v.delivery_date, v.state, v.address_provided, s.shipment_id
FROM (VALUES
    (CONVERT(DATE, '20260101', 112), N'Entregado', N'Av. Lima 100', N'Pedido 1', '60000001'),
    (CONVERT(DATE, '20260102', 112), N'Entregado', N'Av. Peru 200', N'Pedido 2', '60000002'),
    (CONVERT(DATE, '20260103', 112), N'Pendiente', N'Av. Sol 300', N'Pedido 3', '60000003'),
    (CONVERT(DATE, '20260104', 112), N'En camino', N'Av. Central 400', N'Pedido 4', '60000004'),
    (CONVERT(DATE, '20260105', 112), N'Entregado', N'Av. Brasil 500', N'Pedido 5', '60000005'),
    (CONVERT(DATE, '20260106', 112), N'Pendiente', N'Av. Arequipa 600', N'Pedido 6', '60000006'),
    (CONVERT(DATE, '20260107', 112), N'En camino', N'Av. Tacna 700', N'Pedido 7', '60000007'),
    (CONVERT(DATE, '20260108', 112), N'Entregado', N'Av. Grau 800', N'Pedido 8', '60000008'),
    (CONVERT(DATE, '20260109', 112), N'Pendiente', N'Av. Abancay 900', N'Pedido 9', '60000009'),
    (CONVERT(DATE, '20260110', 112), N'En camino', N'Av. Wilson 1000', N'Pedido 10', '60000010')
) AS v(delivery_date, state, address_provided, order_description, document_number)
INNER JOIN dbo.orders o ON o.description = v.order_description
INNER JOIN dbo.customer c ON c.customer_id = o.customer_customer_id
    AND c.document_number = v.document_number
INNER JOIN dbo.shipment s ON s.order_order_id = o.order_id
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.delivery d WHERE d.shipment_shipment_id = s.shipment_id
);
GO

-- Verificación rápida de los datos conservados y de la tabla del frontend.
SELECT 'customer' AS Tabla, COUNT(*) AS Total FROM dbo.customer
UNION ALL SELECT 'ubigeo', COUNT(*) FROM dbo.ubigeo
UNION ALL SELECT 'orders', COUNT(*) FROM dbo.orders
UNION ALL SELECT 'shipment', COUNT(*) FROM dbo.shipment
UNION ALL SELECT 'delivery', COUNT(*) FROM dbo.delivery
UNION ALL SELECT 'Tasks', COUNT(*) FROM dbo.Tasks;
GO

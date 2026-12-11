PRAGMA foreign_keys = ON;

BEGIN TRANSACTION;

CREATE TABLE IF NOT EXISTS accesorio (
    id_producto INTEGER PRIMARY KEY,
    tipo TEXT NOT NULL,

    FOREIGN KEY (id_producto)
        REFERENCES producto(id_producto)
);
CREATE TABLE IF NOT EXISTS accesorio_plataforma (
    id_producto INTEGER NOT NULL,
    id_plataforma INTEGER NOT NULL,

    PRIMARY KEY (id_producto, id_plataforma),

    FOREIGN KEY (id_producto)
        REFERENCES accesorio(id_producto),

    FOREIGN KEY (id_plataforma)
        REFERENCES plataforma(id_plataforma)
);
CREATE TABLE IF NOT EXISTS aviso_disponibilidad (
    id_aviso INTEGER PRIMARY KEY AUTOINCREMENT,

    id_cliente INTEGER NOT NULL,
    id_producto INTEGER NOT NULL,

    fecha_solicitud TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_notificacion TEXT,

    estado TEXT NOT NULL DEFAULT 'PENDIENTE'
        CHECK (
            estado IN (
                'PENDIENTE',
                'NOTIFICADO',
                'CANCELADO'
            )
        ),

    FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_usuario),

    FOREIGN KEY (id_producto)
        REFERENCES producto(id_producto)
);
CREATE TABLE IF NOT EXISTS cliente (
    id_usuario INTEGER PRIMARY KEY,
    nombre TEXT NOT NULL,
    apellidos TEXT NOT NULL,
    telefono TEXT,

    FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario)
);
CREATE TABLE IF NOT EXISTS consola (
    id_producto INTEGER PRIMARY KEY,
    id_plataforma INTEGER NOT NULL,
    modelo TEXT NOT NULL,
    almacenamiento_gb INTEGER NOT NULL
        CHECK (almacenamiento_gb > 0),

    FOREIGN KEY (id_producto)
        REFERENCES producto(id_producto),

    FOREIGN KEY (id_plataforma)
        REFERENCES plataforma(id_plataforma)
);
CREATE TABLE IF NOT EXISTS linea_pedido (
    id_linea INTEGER PRIMARY KEY AUTOINCREMENT,

    id_pedido INTEGER NOT NULL,
    id_producto INTEGER NOT NULL,

    cantidad INTEGER NOT NULL
        CHECK (cantidad > 0),

    precio_unitario_centimos INTEGER NOT NULL
        CHECK (precio_unitario_centimos >= 0),

    UNIQUE (id_pedido, id_producto),

    FOREIGN KEY (id_pedido)
        REFERENCES pedido(id_pedido),

    FOREIGN KEY (id_producto)
        REFERENCES producto(id_producto)
);
CREATE TABLE IF NOT EXISTS pedido (
    id_pedido INTEGER PRIMARY KEY AUTOINCREMENT,

    id_cliente INTEGER NOT NULL,
    id_promocion INTEGER,

    fecha_pedido TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,

    estado TEXT NOT NULL DEFAULT 'CONFIRMADO'
        CHECK (
            estado IN (
                'CONFIRMADO',
                'EN_PREPARACION',
                'ENTREGADO',
                'CANCELADO'
            )
        ),

    subtotal_centimos INTEGER NOT NULL
        CHECK (subtotal_centimos >= 0),

    descuento_centimos INTEGER NOT NULL DEFAULT 0
        CHECK (descuento_centimos >= 0),

    total_centimos INTEGER NOT NULL
        CHECK (total_centimos >= 0),

    CHECK (descuento_centimos <= subtotal_centimos),

    CHECK (
        total_centimos =
        subtotal_centimos - descuento_centimos
    ),

    FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_usuario),

    FOREIGN KEY (id_promocion)
        REFERENCES promocion(id_promocion)
);
CREATE TABLE IF NOT EXISTS plataforma (
    id_plataforma INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS producto (
    id_producto INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    descripcion TEXT,
    marca TEXT NOT NULL,
    precio_centimos INTEGER NOT NULL CHECK (precio_centimos >= 0),
    stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    disponible INTEGER NOT NULL DEFAULT 1 CHECK (disponible IN (0, 1)),
    categoria TEXT NOT NULL CHECK (
        categoria IN ('VIDEOJUEGO', 'CONSOLA', 'ACCESORIO')
    )
);
CREATE TABLE IF NOT EXISTS promocion (
    id_promocion INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    descripcion TEXT,

    tipo_descuento TEXT NOT NULL CHECK (
        tipo_descuento IN ('PORCENTAJE', 'IMPORTE_FIJO')
    ),

    valor INTEGER NOT NULL CHECK (
        (tipo_descuento = 'PORCENTAJE' AND valor BETWEEN 1 AND 100)
        OR
        (tipo_descuento = 'IMPORTE_FIJO' AND valor > 0)
    ),

    fecha_inicio TEXT NOT NULL,
    fecha_fin TEXT NOT NULL,

    categoria_objetivo TEXT,
    id_producto_objetivo INTEGER,

    activa INTEGER NOT NULL DEFAULT 1
        CHECK (activa IN (0, 1)),

    CHECK (
        categoria_objetivo IS NULL
        OR id_producto_objetivo IS NULL
    ),

    CHECK (fecha_fin >= fecha_inicio),

    FOREIGN KEY (id_producto_objetivo)
        REFERENCES producto(id_producto),

    CHECK (
        categoria_objetivo IS NULL
        OR categoria_objetivo IN (
            'VIDEOJUEGO', 'CONSOLA', 'ACCESORIO'
        )
    )
);
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
    correo TEXT NOT NULL UNIQUE COLLATE NOCASE,
    contrasena_hash TEXT NOT NULL,
    rol TEXT NOT NULL CHECK (
        rol IN ('ADMINISTRADOR', 'CLIENTE')
    ),
    activo INTEGER NOT NULL DEFAULT 1 CHECK (
        activo IN (0, 1)
    )
);
CREATE TABLE IF NOT EXISTS videojuego (
    id_producto INTEGER PRIMARY KEY,
    id_plataforma INTEGER NOT NULL,
    genero TEXT NOT NULL,
    clasificacion_edad INTEGER NOT NULL
        CHECK (clasificacion_edad IN (3, 7, 12, 16, 18)),

    FOREIGN KEY (id_producto)
        REFERENCES producto(id_producto),

    FOREIGN KEY (id_plataforma)
        REFERENCES plataforma(id_plataforma)
);

INSERT OR IGNORE INTO "plataforma" ("id_plataforma","nombre") VALUES
    (1,'PC'),
    (2,'PlayStation'),
    (3,'Xbox'),
    (4,'Nintendo');

COMMIT;

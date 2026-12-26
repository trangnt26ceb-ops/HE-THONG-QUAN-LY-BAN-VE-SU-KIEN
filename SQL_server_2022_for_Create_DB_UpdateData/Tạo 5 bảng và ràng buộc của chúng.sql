-- ============================================================
-- 1. TAO 5 BANG VA CAC RANG BUOC
-- ============================================================

-- Bang 1: users (Tai khoan Admin va Staff)
CREATE TABLE dbo.users (
    user_id       INT IDENTITY(1,1) NOT NULL,
    full_name     NVARCHAR(100)     NOT NULL,
    username      VARCHAR(50)       NOT NULL,
    password_hash VARCHAR(64)       NOT NULL, -- Chuoi SHA-256 gom 64 ky tu hex
    role          VARCHAR(10)       NOT NULL,
    is_active     BIT               NOT NULL DEFAULT 1,

    CONSTRAINT PK_users PRIMARY KEY (user_id),
    CONSTRAINT UQ_users_username UNIQUE (username),
    CONSTRAINT CK_users_role CHECK (role IN ('ADMIN', 'STAFF'))
);
GO

-- Bang 2: events (Thong tin su kien)
CREATE TABLE dbo.events (
    event_id    INT IDENTITY(1,1) NOT NULL,
    event_name  NVARCHAR(150)     NOT NULL,
    description NVARCHAR(500)     NULL,
    location    NVARCHAR(200)     NOT NULL,
    start_time  DATETIME2         NOT NULL,
    end_time    DATETIME2         NOT NULL,

    CONSTRAINT PK_events PRIMARY KEY (event_id),
    CONSTRAINT CK_events_time CHECK (end_time > start_time)
);
GO

-- Bang 3: ticket_types (Hang ve theo tung su kien)
CREATE TABLE dbo.ticket_types (
    ticket_type_id INT IDENTITY(1,1) NOT NULL,
    event_id       INT               NOT NULL,
    ticket_name    NVARCHAR(50)      NOT NULL,
    price          DECIMAL(12,2)     NOT NULL,
    total_quantity INT               NOT NULL,
    sold_quantity  INT               NOT NULL DEFAULT 0,
    max_per_order  INT               NOT NULL DEFAULT 5,

    CONSTRAINT PK_ticket_types PRIMARY KEY (ticket_type_id),
    CONSTRAINT FK_ticket_types_events FOREIGN KEY (event_id)
        REFERENCES dbo.events(event_id),
    CONSTRAINT CK_ticket_types_price CHECK (price >= 0),
    CONSTRAINT CK_ticket_types_total CHECK (total_quantity > 0),
    CONSTRAINT CK_ticket_types_sold CHECK (sold_quantity >= 0 AND sold_quantity <= total_quantity),
    CONSTRAINT CK_ticket_types_max_per_order CHECK (max_per_order > 0)
);
GO

-- Bang 4: orders (Don hang ban ve tai quay)
CREATE TABLE dbo.orders (
    order_id       INT IDENTITY(1,1) NOT NULL,
    user_id        INT               NOT NULL,
    ticket_type_id INT               NOT NULL,
    customer_name  NVARCHAR(100)     NOT NULL,
    customer_phone VARCHAR(20)       NOT NULL,
    customer_email VARCHAR(100)      NULL,
    quantity       INT               NOT NULL,
    total_amount   DECIMAL(14,2)     NOT NULL,
    order_time     DATETIME2         NOT NULL DEFAULT SYSDATETIME(),
    payment_status VARCHAR(20)       NOT NULL DEFAULT 'PAID',

    CONSTRAINT PK_orders PRIMARY KEY (order_id),
    CONSTRAINT FK_orders_users FOREIGN KEY (user_id)
        REFERENCES dbo.users(user_id),
    CONSTRAINT FK_orders_ticket_types FOREIGN KEY (ticket_type_id)
        REFERENCES dbo.ticket_types(ticket_type_id),
    CONSTRAINT CK_orders_quantity CHECK (quantity > 0),
    CONSTRAINT CK_orders_total CHECK (total_amount >= 0),
    CONSTRAINT CK_orders_status CHECK (payment_status IN ('PAID', 'CANCELLED'))
);
GO

-- Bang 5: tickets (Tung ve rieng biet co ma TK-XXXXXX)
CREATE TABLE dbo.tickets (
    ticket_id     INT IDENTITY(1,1) NOT NULL,
    order_id      INT               NOT NULL,
    ticket_code   VARCHAR(15)       NOT NULL,
    is_checked_in BIT               NOT NULL DEFAULT 0,
    check_in_time DATETIME2         NULL,

    CONSTRAINT PK_tickets PRIMARY KEY (ticket_id),
    CONSTRAINT UQ_tickets_code UNIQUE (ticket_code),
    CONSTRAINT FK_tickets_orders FOREIGN KEY (order_id)
        REFERENCES dbo.orders(order_id)
);
GO

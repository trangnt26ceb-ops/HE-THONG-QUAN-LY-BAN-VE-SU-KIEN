USE event_ticketing;
GO

-- Kiem tra nhanh 5 bang
SELECT * FROM dbo.users;
SELECT * FROM dbo.events;
SELECT * FROM dbo.ticket_types;
SELECT * FROM dbo.orders;
SELECT * FROM dbo.tickets;

-- Truy van thong tin ve phuc vu chuc nang Check-in
SELECT
    t.ticket_id,
    t.ticket_code,
    t.is_checked_in,
    t.check_in_time,
    o.customer_name,
    o.customer_phone,
    tt.ticket_name,
    e.event_name,
    e.start_time,
    e.end_time
FROM dbo.tickets t
JOIN dbo.orders o        ON t.order_id = o.order_id
JOIN dbo.ticket_types tt ON o.ticket_type_id = tt.ticket_type_id
JOIN dbo.events e        ON tt.event_id = e.event_id
WHERE t.ticket_code = 'TK-B20002';

-- Truy van thong ke doanh thu theo tung su kien va hang ve
SELECT
    e.event_name,
    tt.ticket_name,
    tt.total_quantity,
    tt.sold_quantity,
    (tt.total_quantity - tt.sold_quantity) AS remaining_quantity,
    ISNULL(SUM(CASE WHEN o.payment_status = 'PAID' THEN o.total_amount ELSE 0 END), 0) AS revenue
FROM dbo.events e
JOIN dbo.ticket_types tt ON e.event_id = tt.event_id
LEFT JOIN dbo.orders o   ON tt.ticket_type_id = o.ticket_type_id
GROUP BY e.event_name, tt.ticket_name, tt.total_quantity, tt.sold_quantity
ORDER BY e.event_name, tt.ticket_name;

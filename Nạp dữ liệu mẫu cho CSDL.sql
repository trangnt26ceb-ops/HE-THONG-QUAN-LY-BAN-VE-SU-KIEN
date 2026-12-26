USE event_ticketing;
GO

-- ============================================================
-- BUOC 1: XOA DU LIEU CU & DAT LAI BO DEM ID VE 1
-- ============================================================
DELETE FROM dbo.tickets;
DELETE FROM dbo.orders;
DELETE FROM dbo.ticket_types;
DELETE FROM dbo.events;
DELETE FROM dbo.users;
GO

DBCC CHECKIDENT ('dbo.tickets', RESEED, 0);
DBCC CHECKIDENT ('dbo.orders', RESEED, 0);
DBCC CHECKIDENT ('dbo.ticket_types', RESEED, 0);
DBCC CHECKIDENT ('dbo.events', RESEED, 0);
DBCC CHECKIDENT ('dbo.users', RESEED, 0);
GO

-- ============================================================
-- BUOC 2: NAP DU LIEU MAU
-- Tai khoan mac dinh:
--   admin  / admin123 (ADMIN)
--   staff1 / staff123 (STAFF)
--   staff2 / staff123 (STAFF)
-- ============================================================
INSERT INTO dbo.users (full_name, username, password_hash, role, is_active) VALUES
(N'Nguyễn Văn Quản Trị', 'admin',
 LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'admin123'), 2)), 'ADMIN', 1),
(N'Trần Thị Nhân Viên', 'staff1',
 LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'staff123'), 2)), 'STAFF', 1),
(N'Lê Minh Bán Vé', 'staff2',
 LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'staff123'), 2)), 'STAFF', 1);
GO

-- 4 su kien mau (du ca 3 trang thai: ENDED, ONGOING, UPCOMING)
INSERT INTO dbo.events (event_name, description, location, start_time, end_time) VALUES
(N'Workshop Lập trình Java Cơ bản',
 N'Buổi chia sẻ thực chiến về OOP và dự án phần mềm cho sinh viên.',
 N'Hội trường A - Khu Công nghệ',
 DATEADD(DAY, -10, SYSDATETIME()),
 DATEADD(DAY, -9,  SYSDATETIME())),

(N'Đêm nhạc Acoustic Mùa Đông',
 N'Chương trình âm nhạc giao lưu cùng các ban nhạc sinh viên.',
 N'Sân khấu Ngoài trời - Công viên Trung tâm',
 DATEADD(HOUR, -2, SYSDATETIME()),
 DATEADD(HOUR,  4, SYSDATETIME())),

(N'Triển lãm Sáng tạo Sinh viên 2027',
 N'Trưng bày đồ án công nghệ, robotics và thiết kế sáng tạo.',
 N'Trung tâm Triển lãm Thành phố',
 DATEADD(DAY, 10, SYSDATETIME()),
 DATEADD(DAY, 12, SYSDATETIME())),

(N'Concert Sóng Nhạc 2027',
 N'Đại nhạc hội quy mô lớn với sự góp mặt của nhiều nghệ sĩ trẻ.',
 N'Nhà thi đấu Đa năng',
 DATEADD(DAY, 25, SYSDATETIME()),
 DATEADD(DAY, 26, SYSDATETIME()));
GO

-- 8 hang ve mau
INSERT INTO dbo.ticket_types (event_id, ticket_name, price, total_quantity, sold_quantity, max_per_order) VALUES
(1, N'STANDARD',   50000,  50, 2, 5),
(2, N'STANDARD',  150000, 100, 2, 5),
(2, N'VIP',       350000,  30, 1, 4),
(3, N'EARLY BIRD', 80000,  50, 0, 5),
(3, N'STANDARD',  120000, 100, 0, 6),
(3, N'VIP',       250000,  20, 0, 3),
(4, N'STANDARD',  300000, 200, 0, 6),
(4, N'VIP',       750000,  50, 0, 4);
GO

-- 3 don hang mau
INSERT INTO dbo.orders (user_id, ticket_type_id, customer_name, customer_phone, customer_email, quantity, total_amount, payment_status) VALUES
(2, 1, N'Phạm Hoàng Nam', '0905123456', 'nam.pham@example.com', 2, 100000, 'PAID'),
(2, 2, N'Võ Thị Thu Hà',  '0912345678', 'ha.vo@example.com',    2, 300000, 'PAID'),
(3, 3, N'Đặng Quốc Bảo',  '0987654321', 'bao.dang@example.com', 1, 350000, 'PAID');
GO

-- 5 ve mau (TK-B20002 va TK-C30001 chua check-in de test su kien ONGOING)
INSERT INTO dbo.tickets (order_id, ticket_code, is_checked_in, check_in_time) VALUES
(1, 'TK-A10001', 1, DATEADD(DAY, -10, SYSDATETIME())),
(1, 'TK-A10002', 1, DATEADD(DAY, -10, SYSDATETIME())),
(2, 'TK-B20001', 1, DATEADD(HOUR, -1, SYSDATETIME())),
(2, 'TK-B20002', 0, NULL),
(3, 'TK-C30001', 0, NULL);
GO


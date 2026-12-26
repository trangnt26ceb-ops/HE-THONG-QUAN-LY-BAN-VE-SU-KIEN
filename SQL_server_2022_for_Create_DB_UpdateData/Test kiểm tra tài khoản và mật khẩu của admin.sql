-- 1. Kiem tra che do xac thuc hien tai
-- Neu ket qua la 1 = chi cho Windows Auth (CHUA bat Mixed Mode)
-- Neu ket qua la 0 = da bat ca SQL Server Auth (DUNG)
SELECT SERVERPROPERTY('IsIntegratedSecurityOnly') AS Chi_Dung_Windows_Auth;

-- 2. Bat tai khoan 'sa' va dat lai mat khau moi
ALTER LOGIN sa ENABLE;
GO
ALTER LOGIN sa WITH PASSWORD = '12345', CHECK_POLICY = OFF;
GO

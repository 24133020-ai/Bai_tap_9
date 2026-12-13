-- Chạy file này trong SSMS / Azure Data Studio / VS Code (extension SQL Server mssql).
-- Hibernate (ddl-auto=update) tự tạo BẢNG, nhưng KHÔNG tự tạo DATABASE nên cần tạo trước.
IF DB_ID(N'webst4') IS NULL CREATE DATABASE webst4;   -- Ví dụ 1: login bằng email
GO
IF DB_ID(N'webst9') IS NULL CREATE DATABASE webst9;   -- Ví dụ 2: custom login
GO
IF DB_ID(N'webst3') IS NULL CREATE DATABASE webst3;   -- Ví dụ 3: shop
GO
SELECT name FROM sys.databases WHERE name IN (N'webst3', N'webst4', N'webst9');

-- 1. TẠO VÀ CHỌN DATABASE
CREATE DATABASE IF NOT EXISTS securedocs CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE securedocs;

-- 2. TẮT RÀNG BUỘC ĐỂ XÓA SẠCH SẼ
SET FOREIGN_KEY_CHECKS = 0;

-- 3. XÓA BẢNG CŨ (Reset toàn bộ)
DROP TABLE IF EXISTS medical_records;
DROP TABLE IF EXISTS patients;
DROP TABLE IF EXISTS users;

-- 4. TẠO BẢNG USERS (Đã có is_active)
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(80) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    role VARCHAR(20) NOT NULL, -- ADMIN, DOCTOR, PATIENT
    is_active BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- 5. TẠO BẢNG PATIENTS (Có user_id để liên kết tài khoản)
CREATE TABLE patients (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNIQUE, -- Một User chỉ gắn với 1 hồ sơ bệnh nhân
    patient_code VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    cccd_encrypted TEXT NOT NULL,
    medical_history_encrypted TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_patients_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. TẠO BẢNG MEDICAL_RECORDS
CREATE TABLE medical_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    patient_id BIGINT NOT NULL,
    encrypted_content LONGTEXT NOT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_records_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. BẬT LẠI RÀNG BUỘC
SET FOREIGN_KEY_CHECKS = 1;

-- =======================================================
-- 8. NẠP DỮ LIỆU (SEEDING)
-- Mật khẩu chung cho tất cả là '123456' -> Hash: 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
-- =======================================================

-- A. TẠO USER CHO ADMIN VÀ BÁC SĨ
INSERT INTO users (id, username, password_hash, role, is_active) VALUES
(1, 'admin',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'ADMIN', TRUE),
(2, 'doctor1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'DOCTOR', TRUE);

-- B. TẠO USER CHO 15 BỆNH NHÂN (Từ ID 3 đến 17)
INSERT INTO users (id, username, password_hash, role, is_active) VALUES
(3,  'bn1001', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(4,  'bn1002', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(5,  'bn1003', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(6,  'bn1004', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(7,  'bn1005', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(8,  'bn1006', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(9,  'bn1007', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(10, 'bn1008', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(11, 'bn1009', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(12, 'bn1010', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(13, 'bn1011', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(14, 'bn1012', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(15, 'bn1013', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(16, 'bn1014', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE),
(17, 'bn1015', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'PATIENT', TRUE);

-- C. TẠO HỒ SƠ BỆNH NHÂN (Liên kết user_id tương ứng)
INSERT INTO patients (id, patient_code, full_name, cccd_encrypted, user_id) VALUES 
(1, 'BN1001', 'Nguyễn Văn Hùng', '001088000111', 3),  -- Link với user bn1001
(2, 'BN1002', 'Trần Thị Mai', '001089000222', 4),    -- Link với user bn1002
(3, 'BN1003', 'Lê Văn Tám', '001090000333', 5),
(4, 'BN1004', 'Phạm Thị Lan', '001091000444', 6),
(5, 'BN1005', 'Hoàng Văn Phúc', '001092000555', 7),
(6, 'BN1006', 'Vũ Thị Ngọc', '001093000666', 8),
(7, 'BN1007', 'Đặng Văn Minh', '001094000777', 9),
(8, 'BN1008', 'Bùi Thị Hoa', '001095000888', 10),
(9, 'BN1009', 'Đỗ Văn Long', '001096000999', 11),
(10, 'BN1010', 'Ngô Thị Tuyết', '001097000101', 12),
(11, 'BN1011', 'Dương Văn Khánh', '001098000102', 13),
(12, 'BN1012', 'Lý Thị Thu', '001099000103', 14),
(13, 'BN1013', 'Trương Văn Nam', '001100000104', 15),
(14, 'BN1014', 'Hà Thị Hương', '001101000105', 16),
(15, 'BN1015', 'Phan Văn Quý', '001102000106', 17);

-- D. NẠP HỒ SƠ BỆNH ÁN (Dữ liệu text thường để test hiển thị)
INSERT INTO medical_records (patient_id, encrypted_content, created_at) VALUES 
(1, 'Chẩn đoán: Tăng huyết áp độ 1 | Phác đồ: Uống Amlodipine 5mg', '2023-11-10 08:30:00'),
(1, 'Chẩn đoán: Tái khám huyết áp | Phác đồ: Duy trì đơn thuốc cũ', '2023-12-10 09:00:00'),
(2, 'Chẩn đoán: Cúm A | Phác đồ: Tamiflu, hạ sốt, nghỉ ngơi', '2024-01-05 14:15:00'),
(3, 'Chẩn đoán: Gãy kín xương cẳng tay trái | Phác đồ: Bó bột 4 tuần', '2023-12-20 10:45:00'),
(4, 'Chẩn đoán: Viêm loét dạ dày | Phác đồ: Nexium 40mg', '2023-09-15 11:20:00'),
(5, 'Chẩn đoán: Sức khỏe bình thường | Phác đồ: Không có', '2024-01-10 07:45:00'),
(6, 'Chẩn đoán: Viêm họng hạt | Phác đồ: Súc họng nước muối', '2023-11-25 15:30:00'),
(8, 'Chẩn đoán: Dị ứng thời tiết | Phác đồ: Uống Loratadin 10mg', '2023-12-01 13:00:00'),
(10, 'Chẩn đoán: Viêm lợi trùm | Phác đồ: Cắt lợi trùm', '2024-01-12 16:00:00'),
(12, 'Chẩn đoán: Sốt xuất huyết | Phác đồ: Truyền dịch, bù điện giải', '2023-10-30 08:00:00'),
(15, 'Chẩn đoán: Viêm kết mạc cấp | Phác đồ: Nhỏ Tobrex', '2023-09-05 09:30:00');


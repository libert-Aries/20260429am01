-- ============================================
-- 医院药品管理系统数据库初始化脚本
-- 执行方式：
-- 方式1: 在MySQL命令行执行: source d:/Data/qianshi/20260429am01/database/init.sql
-- 方式2: 使用Navicat/MySQL Workbench等工具直接导入
-- 方式3: 先手动创建数据库，再执行表创建语句
-- ============================================

-- 1. 创建数据库（如果没有权限创建，请手动创建后注释此段）
CREATE DATABASE IF NOT EXISTS hospital_drug_management 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE hospital_drug_management;

-- 2. 删除已存在的表（按依赖顺序反向删除）
DROP TABLE IF EXISTS drug_delivery;
DROP TABLE IF EXISTS drug_outbound;
DROP TABLE IF EXISTS drug_inbound;
DROP TABLE IF EXISTS drug_inventory;
DROP TABLE IF EXISTS drug_info;
DROP TABLE IF EXISTS drug_category;
DROP TABLE IF EXISTS supplier;
DROP TABLE IF EXISTS warehouse;

-- 3. 创建表

-- 药品分类表
CREATE TABLE drug_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(50) NOT NULL COMMENT '分类编码',
    description VARCHAR(500) COMMENT '分类描述',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_code (category_code),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品分类表';

-- 药品信息表
CREATE TABLE drug_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    drug_name VARCHAR(200) NOT NULL COMMENT '药品名称',
    drug_code VARCHAR(50) NOT NULL COMMENT '药品编码',
    generic_name VARCHAR(200) COMMENT '通用名',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    specification VARCHAR(100) COMMENT '规格',
    unit VARCHAR(20) COMMENT '单位',
    manufacturer VARCHAR(200) COMMENT '生产厂家',
    approval_number VARCHAR(100) COMMENT '批准文号',
    dosage_form VARCHAR(50) COMMENT '剂型',
    price DECIMAL(10,2) COMMENT '单价',
    description TEXT COMMENT '药品描述',
    drug_usage TEXT COMMENT '用法用量',
    contraindication TEXT COMMENT '禁忌',
    storage_condition VARCHAR(200) COMMENT '存储条件',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_drug_code (drug_code),
    INDEX idx_category_id (category_id),
    INDEX idx_drug_name (drug_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品信息表';

-- 供应商表
CREATE TABLE supplier (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_name VARCHAR(200) NOT NULL COMMENT '供应商名称',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(500) COMMENT '地址',
    license_number VARCHAR(100) COMMENT '经营许可证号',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_supplier_code (supplier_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 仓库信息表
CREATE TABLE warehouse (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    warehouse_name VARCHAR(100) NOT NULL COMMENT '仓库名称',
    warehouse_code VARCHAR(50) NOT NULL COMMENT '仓库编码',
    warehouse_type TINYINT COMMENT '仓库类型：1-药库，2-药房，3-冷藏库',
    manager VARCHAR(50) COMMENT '负责人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(500) COMMENT '地址',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_warehouse_code (warehouse_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库信息表';

-- 药品库存表
CREATE TABLE drug_inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    drug_id BIGINT NOT NULL COMMENT '药品ID',
    batch_number VARCHAR(100) COMMENT '批号',
    warehouse_id BIGINT COMMENT '仓库ID',
    location VARCHAR(100) COMMENT '存放位置',
    quantity INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    min_stock INT DEFAULT 0 COMMENT '最低库存',
    max_stock INT DEFAULT 0 COMMENT '最高库存',
    expiry_date DATE COMMENT '有效期',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-停用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_drug_id (drug_id),
    INDEX idx_expiry_date (expiry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品库存表';

-- 药品入库记录表
CREATE TABLE drug_inbound (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    inbound_no VARCHAR(50) NOT NULL COMMENT '入库单号',
    drug_id BIGINT NOT NULL COMMENT '药品ID',
    supplier_id BIGINT COMMENT '供应商ID',
    batch_number VARCHAR(100) COMMENT '批号',
    production_date DATE COMMENT '生产日期',
    expiry_date DATE COMMENT '有效期',
    quantity INT NOT NULL COMMENT '入库数量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    total_amount DECIMAL(12,2) COMMENT '总金额',
    warehouse_id BIGINT COMMENT '仓库ID',
    location VARCHAR(100) COMMENT '存放位置',
    operator VARCHAR(50) COMMENT '操作人',
    inbound_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    remark TEXT COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-作废',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_inbound_no (inbound_no),
    INDEX idx_drug_id (drug_id),
    INDEX idx_inbound_time (inbound_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品入库记录表';

-- 药品出库记录表
CREATE TABLE drug_outbound (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    outbound_no VARCHAR(50) NOT NULL COMMENT '出库单号',
    drug_id BIGINT NOT NULL COMMENT '药品ID',
    batch_number VARCHAR(100) COMMENT '批号',
    quantity INT NOT NULL COMMENT '出库数量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    total_amount DECIMAL(12,2) COMMENT '总金额',
    outbound_type TINYINT COMMENT '出库类型：1-领用，2-退货，3-报废',
    department VARCHAR(100) COMMENT '领用部门',
    receiver VARCHAR(50) COMMENT '领取人',
    operator VARCHAR(50) COMMENT '操作人',
    outbound_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '出库时间',
    remark TEXT COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-作废',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_outbound_no (outbound_no),
    INDEX idx_drug_id (drug_id),
    INDEX idx_outbound_time (outbound_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品出库记录表';

-- 药品配送记录表
CREATE TABLE drug_delivery (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    delivery_no VARCHAR(50) NOT NULL COMMENT '配送单号',
    order_no VARCHAR(50) COMMENT '订单号',
    drug_id BIGINT NOT NULL COMMENT '药品ID',
    batch_number VARCHAR(100) COMMENT '批号',
    quantity INT NOT NULL COMMENT '配送数量',
    source_warehouse_id BIGINT COMMENT '源仓库ID',
    target_warehouse_id BIGINT COMMENT '目标仓库ID',
    target_department VARCHAR(100) COMMENT '目标科室',
    receiver VARCHAR(50) COMMENT '接收人',
    delivery_person VARCHAR(50) COMMENT '配送人',
    delivery_time DATETIME COMMENT '配送时间',
    receive_time DATETIME COMMENT '接收时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待配送，1-配送中，2-已接收，3-已取消',
    operator VARCHAR(50) COMMENT '操作人',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_delivery_no (delivery_no),
    INDEX idx_drug_id (drug_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品配送记录表';

-- 4. 插入初始数据

-- 仓库数据
INSERT INTO warehouse (warehouse_name, warehouse_code, warehouse_type, manager, contact_phone, address) VALUES
('中心药库', 'WH001', 1, '张主任', '13800138001', '医院行政楼负一层'),
('门诊药房', 'WH002', 2, '李药师', '13800138002', '门诊楼一层'),
('住院药房', 'WH003', 2, '王药师', '13800138003', '住院楼一层'),
('冷藏库', 'WH004', 3, '赵主任', '13800138004', '药品楼一层');

-- 一级分类
INSERT INTO drug_category (category_name, category_code, description, parent_id, sort_order) VALUES
('抗生素', 'CAT001', '抗生素类药物', 0, 1),
('解热镇痛药', 'CAT002', '解热镇痛类药物', 0, 2),
('消化系统药物', 'CAT003', '消化系统用药', 0, 3),
('心血管系统药物', 'CAT004', '心血管系统用药', 0, 4),
('维生素类', 'CAT005', '维生素及营养补充剂', 0, 5);

-- 二级分类（parent_id 引用上面的一级分类ID）
INSERT INTO drug_category (category_name, category_code, description, parent_id, sort_order) VALUES
('青霉素类', 'CAT00101', '青霉素类抗生素', 1, 1),
('头孢菌素类', 'CAT00102', '头孢菌素类抗生素', 1, 2),
('大环内酯类', 'CAT00103', '大环内酯类抗生素', 1, 3);

-- 供应商数据
INSERT INTO supplier (supplier_name, supplier_code, contact_person, contact_phone, address, license_number) VALUES
('国药控股有限公司', 'SUP001', '陈经理', '13900139001', '北京市朝阳区建国路88号', '京BA20230001'),
('上药控股有限公司', 'SUP002', '刘经理', '13900139002', '上海市黄浦区福州路100号', '沪BA20230002'),
('华润医药集团', 'SUP003', '杨经理', '13900139003', '深圳市南山区科技园路100号', '粤BA20230003');

-- 示例药品数据
INSERT INTO drug_info (drug_name, drug_code, generic_name, category_id, specification, unit, manufacturer, approval_number, dosage_form, price, storage_condition, status) VALUES
('阿莫西林胶囊', 'DRUG001', '阿莫西林', 6, '0.25g*24粒', '盒', '华北制药股份有限公司', '国药准字H13020726', '胶囊剂', 15.80, '密封，在凉暗干燥处保存', 1),
('头孢拉定胶囊', 'DRUG002', '头孢拉定', 7, '0.25g*24粒', '盒', '山东鲁抗医药股份有限公司', '国药准字H37020553', '胶囊剂', 22.50, '密封，在凉暗处保存', 1),
('布洛芬缓释胶囊', 'DRUG003', '布洛芬', 2, '0.3g*20粒', '盒', '中美天津史克制药有限公司', '国药准字H10900089', '缓释胶囊剂', 28.00, '密封保存', 1),
('奥美拉唑肠溶胶囊', 'DRUG004', '奥美拉唑', 3, '20mg*14粒', '盒', '阿斯利康制药有限公司', '国药准字H20030412', '肠溶胶囊剂', 56.00, '密封，在凉暗处保存', 1),
('硝苯地平缓释片', 'DRUG005', '硝苯地平', 4, '10mg*30片', '盒', '拜耳医药保健有限公司', '国药准字J20180025', '缓释片剂', 38.00, '密封保存', 1),
('维生素C片', 'DRUG006', '维生素C', 5, '100mg*100片', '瓶', '东北制药集团股份有限公司', '国药准字H21020713', '片剂', 5.50, '遮光，密封保存', 1);

-- 创建数据库
CREATE DATABASE IF NOT EXISTS warehouse_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE warehouse_management;

-- ============================================
-- 基础数据模块
-- ============================================

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL UNIQUE COMMENT '商品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    product_type VARCHAR(50) COMMENT '商品类型',
    specification VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    barcode VARCHAR(100) COMMENT '条形码',
    rfid_tag VARCHAR(100) COMMENT 'RFID标签',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 仓库表
CREATE TABLE IF NOT EXISTS warehouse (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '仓库ID',
    warehouse_code VARCHAR(50) NOT NULL UNIQUE COMMENT '仓库编码',
    warehouse_name VARCHAR(100) NOT NULL COMMENT '仓库名称',
    warehouse_type VARCHAR(50) COMMENT '仓库类型(原料仓/成品仓/备件仓等)',
    address VARCHAR(255) COMMENT '仓库地址',
    manager VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    status TINYINT DEFAULT 1 COMMENT '状态(0:禁用,1:启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库表';

-- 库位表
CREATE TABLE IF NOT EXISTS location (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库位ID',
    location_code VARCHAR(50) NOT NULL UNIQUE COMMENT '库位编码',
    warehouse_id BIGINT NOT NULL COMMENT '所属仓库ID',
    warehouse_code VARCHAR(50) NOT NULL COMMENT '所属仓库编码',
    zone_code VARCHAR(50) COMMENT '库区编码',
    row_num INT COMMENT '行号',
    column_num INT COMMENT '列号',
    layer_num INT COMMENT '层号',
    x_coordinate INT COMMENT 'X坐标(用于路径规划)',
    y_coordinate INT COMMENT 'Y坐标(用于路径规划)',
    max_capacity INT DEFAULT 0 COMMENT '最大容量',
    current_quantity INT DEFAULT 0 COMMENT '当前数量',
    status TINYINT DEFAULT 1 COMMENT '状态(0:禁用,1:空闲,2:占用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_location_code (location_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库位表';

-- 供应商表
CREATE TABLE IF NOT EXISTS supplier (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '供应商ID',
    supplier_code VARCHAR(50) NOT NULL UNIQUE COMMENT '供应商编码',
    supplier_name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    contact_person VARCHAR(50) COMMENT '联系人',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(255) COMMENT '地址',
    status TINYINT DEFAULT 1 COMMENT '状态(0:禁用,1:启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 客户表
CREATE TABLE IF NOT EXISTS customer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '客户ID',
    customer_code VARCHAR(50) NOT NULL UNIQUE COMMENT '客户编码',
    customer_name VARCHAR(100) NOT NULL COMMENT '客户名称',
    contact_person VARCHAR(50) COMMENT '联系人',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(255) COMMENT '地址',
    status TINYINT DEFAULT 1 COMMENT '状态(0:禁用,1:启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- ============================================
-- 入库管理模块
-- ============================================

-- 入库单表
CREATE TABLE IF NOT EXISTS inbound_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '入库单ID',
    inbound_order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
    inbound_type VARCHAR(50) NOT NULL COMMENT '入库类型(采购入库/退货入库/生产入库等)',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    warehouse_code VARCHAR(50) NOT NULL COMMENT '仓库编码',
    supplier_id BIGINT COMMENT '供应商ID',
    supplier_code VARCHAR(50) COMMENT '供应商编码',
    order_no VARCHAR(50) COMMENT '来源单号',
    total_quantity INT DEFAULT 0 COMMENT '总数量',
    total_amount DECIMAL(18, 2) DEFAULT 0.00 COMMENT '总金额',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待确认,1:已确认,2:部分入库,3:全部入库,4:已取消)',
    operator VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(255) COMMENT '备注',
    receive_time DATETIME COMMENT '收货时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_inbound_order_no (inbound_order_no),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单表';

-- 入库单明细表
CREATE TABLE IF NOT EXISTS inbound_order_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    inbound_order_id BIGINT NOT NULL COMMENT '入库单ID',
    inbound_order_no VARCHAR(50) NOT NULL COMMENT '入库单号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '商品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    specification VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    barcode VARCHAR(100) COMMENT '条形码',
    rfid_tag VARCHAR(100) COMMENT 'RFID标签',
    plan_quantity INT NOT NULL COMMENT '计划数量',
    actual_quantity INT DEFAULT 0 COMMENT '实际数量',
    unit_price DECIMAL(18, 2) DEFAULT 0.00 COMMENT '单价',
    total_amount DECIMAL(18, 2) DEFAULT 0.00 COMMENT '金额',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待入库,1:部分入库,2:全部入库)',
    location_id BIGINT COMMENT '目标库位ID',
    location_code VARCHAR(50) COMMENT '目标库位编码',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_inbound_order_id (inbound_order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单明细表';

-- 入库上架记录表
CREATE TABLE IF NOT EXISTS inbound_putaway_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    inbound_order_id BIGINT NOT NULL COMMENT '入库单ID',
    inbound_order_no VARCHAR(50) NOT NULL COMMENT '入库单号',
    inbound_detail_id BIGINT NOT NULL COMMENT '入库明细ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '商品编码',
    barcode VARCHAR(100) COMMENT '条形码',
    rfid_tag VARCHAR(100) COMMENT 'RFID标签',
    location_id BIGINT NOT NULL COMMENT '库位ID',
    location_code VARCHAR(50) NOT NULL COMMENT '库位编码',
    quantity INT NOT NULL COMMENT '上架数量',
    operator VARCHAR(50) COMMENT '操作人',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_inbound_order_id (inbound_order_id),
    INDEX idx_product_id (product_id),
    INDEX idx_location_id (location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库上架记录表';

-- ============================================
-- 出库管理模块
-- ============================================

-- 出库单表
CREATE TABLE IF NOT EXISTS outbound_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '出库单ID',
    outbound_order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '出库单号',
    outbound_type VARCHAR(50) NOT NULL COMMENT '出库类型(销售出库/领料出库/退货出库等)',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    warehouse_code VARCHAR(50) NOT NULL COMMENT '仓库编码',
    customer_id BIGINT COMMENT '客户ID',
    customer_code VARCHAR(50) COMMENT '客户编码',
    order_no VARCHAR(50) COMMENT '来源单号',
    total_quantity INT DEFAULT 0 COMMENT '总数量',
    total_amount DECIMAL(18, 2) DEFAULT 0.00 COMMENT '总金额',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待确认,1:已确认,2:部分出库,3:全部出库,4:已取消)',
    operator VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(255) COMMENT '备注',
    outbound_time DATETIME COMMENT '出库时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_outbound_order_no (outbound_order_no),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单表';

-- 出库单明细表
CREATE TABLE IF NOT EXISTS outbound_order_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    outbound_order_id BIGINT NOT NULL COMMENT '出库单ID',
    outbound_order_no VARCHAR(50) NOT NULL COMMENT '出库单号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '商品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    specification VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    barcode VARCHAR(100) COMMENT '条形码',
    rfid_tag VARCHAR(100) COMMENT 'RFID标签',
    plan_quantity INT NOT NULL COMMENT '计划数量',
    actual_quantity INT DEFAULT 0 COMMENT '实际数量',
    unit_price DECIMAL(18, 2) DEFAULT 0.00 COMMENT '单价',
    total_amount DECIMAL(18, 2) DEFAULT 0.00 COMMENT '金额',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待出库,1:部分出库,2:全部出库)',
    location_id BIGINT COMMENT '来源库位ID',
    location_code VARCHAR(50) COMMENT '来源库位编码',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_outbound_order_id (outbound_order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单明细表';

-- 出库拣货记录表
CREATE TABLE IF NOT EXISTS outbound_picking_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    outbound_order_id BIGINT NOT NULL COMMENT '出库单ID',
    outbound_order_no VARCHAR(50) NOT NULL COMMENT '出库单号',
    outbound_detail_id BIGINT NOT NULL COMMENT '出库明细ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '商品编码',
    barcode VARCHAR(100) COMMENT '条形码',
    rfid_tag VARCHAR(100) COMMENT 'RFID标签',
    location_id BIGINT NOT NULL COMMENT '库位ID',
    location_code VARCHAR(50) NOT NULL COMMENT '库位编码',
    quantity INT NOT NULL COMMENT '拣货数量',
    operator VARCHAR(50) COMMENT '操作人',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_outbound_order_id (outbound_order_id),
    INDEX idx_product_id (product_id),
    INDEX idx_location_id (location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库拣货记录表';

-- ============================================
-- 库存管理模块
-- ============================================

-- 库存表
CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '商品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    specification VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    barcode VARCHAR(100) COMMENT '条形码',
    rfid_tag VARCHAR(100) COMMENT 'RFID标签',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    warehouse_code VARCHAR(50) NOT NULL COMMENT '仓库编码',
    location_id BIGINT NOT NULL COMMENT '库位ID',
    location_code VARCHAR(50) NOT NULL COMMENT '库位编码',
    quantity INT DEFAULT 0 COMMENT '库存数量',
    available_quantity INT DEFAULT 0 COMMENT '可用数量',
    locked_quantity INT DEFAULT 0 COMMENT '锁定数量',
    unit_price DECIMAL(18, 2) DEFAULT 0.00 COMMENT '单价',
    total_amount DECIMAL(18, 2) DEFAULT 0.00 COMMENT '库存金额',
    last_inbound_time DATETIME COMMENT '最后入库时间',
    last_outbound_time DATETIME COMMENT '最后出库时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    UNIQUE KEY uk_product_location (product_id, location_id),
    INDEX idx_product_id (product_id),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_location_id (location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 库存盘点表
CREATE TABLE IF NOT EXISTS inventory_check (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '盘点单ID',
    check_no VARCHAR(50) NOT NULL UNIQUE COMMENT '盘点单号',
    check_type VARCHAR(50) COMMENT '盘点类型(全盘/抽盘)',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    warehouse_code VARCHAR(50) NOT NULL COMMENT '仓库编码',
    check_date DATE COMMENT '盘点日期',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待开始,1:进行中,2:已完成,3:已取消)',
    operator VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_check_no (check_no),
    INDEX idx_warehouse_id (warehouse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点表';

-- 库存盘点明细表
CREATE TABLE IF NOT EXISTS inventory_check_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    check_id BIGINT NOT NULL COMMENT '盘点单ID',
    check_no VARCHAR(50) NOT NULL COMMENT '盘点单号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '商品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    specification VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    barcode VARCHAR(100) COMMENT '条形码',
    rfid_tag VARCHAR(100) COMMENT 'RFID标签',
    location_id BIGINT NOT NULL COMMENT '库位ID',
    location_code VARCHAR(50) NOT NULL COMMENT '库位编码',
    system_quantity INT DEFAULT 0 COMMENT '系统数量',
    actual_quantity INT DEFAULT 0 COMMENT '实际数量',
    difference_quantity INT DEFAULT 0 COMMENT '差异数量',
    unit_price DECIMAL(18, 2) DEFAULT 0.00 COMMENT '单价',
    difference_amount DECIMAL(18, 2) DEFAULT 0.00 COMMENT '差异金额',
    reason VARCHAR(255) COMMENT '差异原因',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待盘点,1:已盘点,2:已调整)',
    operator VARCHAR(50) COMMENT '操作人',
    operation_time DATETIME COMMENT '操作时间',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_check_id (check_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点明细表';

-- ============================================
-- 库存预警模块
-- ============================================

-- 库存预警设置表
CREATE TABLE IF NOT EXISTS inventory_alert_setting (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '设置ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '商品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    warehouse_code VARCHAR(50) NOT NULL COMMENT '仓库编码',
    min_stock INT DEFAULT 0 COMMENT '最低库存(安全库存)',
    max_stock INT DEFAULT 0 COMMENT '最高库存(上限库存)',
    alert_type VARCHAR(50) DEFAULT 'BOTH' COMMENT '预警类型(MIN:仅低于最低库存,MAX:仅高于最高库存,BOTH:两者)',
    is_enabled TINYINT DEFAULT 1 COMMENT '是否启用(0:禁用,1:启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    UNIQUE KEY uk_product_warehouse (product_id, warehouse_id),
    INDEX idx_product_id (product_id),
    INDEX idx_warehouse_id (warehouse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警设置表';

-- 库存预警记录表
CREATE TABLE IF NOT EXISTS inventory_alert_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    alert_code VARCHAR(50) NOT NULL UNIQUE COMMENT '预警编号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '商品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    specification VARCHAR(100) COMMENT '规格型号',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    warehouse_code VARCHAR(50) NOT NULL COMMENT '仓库编码',
    alert_type VARCHAR(20) NOT NULL COMMENT '预警类型(LOW:库存不足,HIGH:库存积压)',
    current_quantity INT NOT NULL COMMENT '当前库存',
    min_stock INT COMMENT '最低库存',
    max_stock INT COMMENT '最高库存',
    threshold INT COMMENT '预警阈值',
    status TINYINT DEFAULT 0 COMMENT '状态(0:未处理,1:已处理,2:已忽略)',
    handler VARCHAR(50) COMMENT '处理人',
    handle_time DATETIME COMMENT '处理时间',
    handle_remark VARCHAR(255) COMMENT '处理备注',
    alert_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '预警时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_alert_code (alert_code),
    INDEX idx_product_id (product_id),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警记录表';

-- ============================================
-- 路径优化模块
-- ============================================

-- 路径规划任务表
CREATE TABLE IF NOT EXISTS path_plan_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    task_no VARCHAR(50) NOT NULL UNIQUE COMMENT '任务编号',
    task_type VARCHAR(50) NOT NULL COMMENT '任务类型(PICKING:拣货,PICKUP:上架)',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    warehouse_code VARCHAR(50) NOT NULL COMMENT '仓库编码',
    order_id BIGINT COMMENT '关联订单ID(入库单或出库单)',
    order_no VARCHAR(50) COMMENT '关联订单号',
    start_location_id BIGINT COMMENT '起始位置ID',
    start_location_code VARCHAR(50) COMMENT '起始位置编码',
    target_locations TEXT COMMENT '目标位置列表(JSON格式)',
    path_result TEXT COMMENT '路径规划结果(JSON格式)',
    total_distance INT DEFAULT 0 COMMENT '总距离(单位:米)',
    estimated_time INT DEFAULT 0 COMMENT '预计时间(单位:分钟)',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待规划,1:规划中,2:已完成,3:已失败)',
    operator VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
    INDEX idx_task_no (task_no),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='路径规划任务表';

-- ============================================
-- 操作日志表
-- ============================================

CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    operation_no VARCHAR(50) NOT NULL UNIQUE COMMENT '操作编号',
    module_name VARCHAR(50) COMMENT '模块名称',
    operation_type VARCHAR(50) COMMENT '操作类型',
    operation_content VARCHAR(500) COMMENT '操作内容',
    operator VARCHAR(50) COMMENT '操作人',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    request_method VARCHAR(20) COMMENT '请求方式',
    request_url VARCHAR(255) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    status TINYINT DEFAULT 1 COMMENT '状态(0:失败,1:成功)',
    error_msg TEXT COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_operation_no (operation_no),
    INDEX idx_operator (operator),
    INDEX idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

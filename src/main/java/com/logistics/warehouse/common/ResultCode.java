package com.logistics.warehouse.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 结果状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    
    // 业务相关状态码
    PRODUCT_NOT_FOUND(1001, "商品不存在"),
    WAREHOUSE_NOT_FOUND(1002, "仓库不存在"),
    LOCATION_NOT_FOUND(1003, "库位不存在"),
    LOCATION_CAPACITY_NOT_ENOUGH(1004, "库位容量不足"),
    INVENTORY_NOT_ENOUGH(1005, "库存不足"),
    INBOUND_ORDER_NOT_FOUND(1006, "入库单不存在"),
    OUTBOUND_ORDER_NOT_FOUND(1007, "出库单不存在"),
    ORDER_STATUS_ERROR(1008, "订单状态错误"),
    BARCODE_NOT_FOUND(1009, "条码不存在"),
    RFID_TAG_NOT_FOUND(1010, "RFID标签不存在");

    private final int code;
    private final String message;
}

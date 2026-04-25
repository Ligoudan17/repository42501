package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存实体类
 */
@Data
@TableName("inventory")
public class Inventory implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;

    private String productCode;

    private String productName;

    private String specification;

    private String unit;

    private String barcode;

    private String rfidTag;

    private Long warehouseId;

    private String warehouseCode;

    private Long locationId;

    private String locationCode;

    private Integer quantity;

    private Integer availableQuantity;

    private Integer lockedQuantity;

    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    private LocalDateTime lastInboundTime;

    private LocalDateTime lastOutboundTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}

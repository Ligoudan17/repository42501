package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 库存预警记录实体类
 */
@Data
@TableName("inventory_alert_record")
public class InventoryAlertRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String alertCode;

    private Long productId;

    private String productCode;

    private String productName;

    private String specification;

    private Long warehouseId;

    private String warehouseCode;

    private String alertType;

    private Integer currentQuantity;

    private Integer minStock;

    private Integer maxStock;

    private Integer threshold;

    private Integer status;

    private String handler;

    private LocalDateTime handleTime;

    private String handleRemark;

    private LocalDateTime alertTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer isDeleted;
}

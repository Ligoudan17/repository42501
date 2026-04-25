package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存盘点明细实体类
 */
@Data
@TableName("inventory_check_detail")
public class InventoryCheckDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long checkId;

    private String checkNo;

    private Long productId;

    private String productCode;

    private String productName;

    private String specification;

    private String unit;

    private String barcode;

    private String rfidTag;

    private Long locationId;

    private String locationCode;

    private Integer systemQuantity;

    private Integer actualQuantity;

    private Integer differenceQuantity;

    private BigDecimal unitPrice;

    private BigDecimal differenceAmount;

    private String reason;

    private Integer status;

    private String operator;

    private LocalDateTime operationTime;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}

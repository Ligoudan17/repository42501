package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 入库单明细实体类
 */
@Data
@TableName("inbound_order_detail")
public class InboundOrderDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long inboundOrderId;

    private String inboundOrderNo;

    private Long productId;

    private String productCode;

    private String productName;

    private String specification;

    private String unit;

    private String barcode;

    private String rfidTag;

    private Integer planQuantity;

    private Integer actualQuantity;

    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    private Integer status;

    private Long locationId;

    private String locationCode;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}

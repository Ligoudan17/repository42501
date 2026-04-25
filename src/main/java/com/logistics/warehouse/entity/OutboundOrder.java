package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 出库单实体类
 */
@Data
@TableName("outbound_order")
public class OutboundOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String outboundOrderNo;

    private String outboundType;

    private Long warehouseId;

    private String warehouseCode;

    private Long customerId;

    private String customerCode;

    private String orderNo;

    private Integer totalQuantity;

    private BigDecimal totalAmount;

    private Integer status;

    private String operator;

    private String remark;

    private LocalDateTime outboundTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}

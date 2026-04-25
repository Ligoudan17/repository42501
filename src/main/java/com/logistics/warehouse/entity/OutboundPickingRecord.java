package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 出库拣货记录表实体类
 */
@Data
@TableName("outbound_picking_record")
public class OutboundPickingRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long outboundOrderId;

    private String outboundOrderNo;

    private Long outboundDetailId;

    private Long productId;

    private String productCode;

    private String barcode;

    private String rfidTag;

    private Long locationId;

    private String locationCode;

    private Integer quantity;

    private String operator;

    private LocalDateTime operationTime;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer isDeleted;
}

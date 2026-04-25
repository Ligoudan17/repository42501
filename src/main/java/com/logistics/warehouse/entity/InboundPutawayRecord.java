package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 入库上架记录表实体类
 */
@Data
@TableName("inbound_putaway_record")
public class InboundPutawayRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long inboundOrderId;

    private String inboundOrderNo;

    private Long inboundDetailId;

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

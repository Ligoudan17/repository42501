package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 库位实体类
 */
@Data
@TableName("location")
public class Location implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String locationCode;

    private Long warehouseId;

    private String warehouseCode;

    private String zoneCode;

    private Integer rowNum;

    private Integer columnNum;

    private Integer layerNum;

    private Integer xCoordinate;

    private Integer yCoordinate;

    private Integer maxCapacity;

    private Integer currentQuantity;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}

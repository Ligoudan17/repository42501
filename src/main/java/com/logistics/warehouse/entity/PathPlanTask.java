package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 路径规划任务实体类
 */
@Data
@TableName("path_plan_task")
public class PathPlanTask implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String taskNo;

    private String taskType;

    private Long warehouseId;

    private String warehouseCode;

    private Long orderId;

    private String orderNo;

    private Long startLocationId;

    private String startLocationCode;

    private String targetLocations;

    private String pathResult;

    private Integer totalDistance;

    private Integer estimatedTime;

    private Integer status;

    private String operator;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}

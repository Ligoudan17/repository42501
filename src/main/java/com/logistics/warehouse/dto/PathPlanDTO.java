package com.logistics.warehouse.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 路径规划DTO
 */
@Data
@ApiModel(description = "路径规划DTO")
public class PathPlanDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "任务类型(PICKING:拣货,PICKUP:上架)", required = true)
    @NotNull(message = "任务类型不能为空")
    private String taskType;

    @ApiModelProperty(value = "仓库ID", required = true)
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    @ApiModelProperty(value = "关联订单ID")
    private Long orderId;

    @ApiModelProperty(value = "关联订单号")
    private String orderNo;

    @ApiModelProperty(value = "起始位置ID")
    private Long startLocationId;

    @ApiModelProperty(value = "目标库位ID列表", required = true)
    @NotEmpty(message = "目标库位列表不能为空")
    private List<Long> targetLocationIds;

    @ApiModelProperty(value = "操作人")
    private String operator;

    @ApiModelProperty(value = "备注")
    private String remark;
}

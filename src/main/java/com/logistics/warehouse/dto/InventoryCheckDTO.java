package com.logistics.warehouse.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 库存盘点DTO
 */
@Data
@ApiModel(description = "库存盘点DTO")
public class InventoryCheckDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "盘点单ID")
    private Long id;

    @ApiModelProperty(value = "盘点类型", required = true)
    @NotNull(message = "盘点类型不能为空")
    private String checkType;

    @ApiModelProperty(value = "仓库ID", required = true)
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    @ApiModelProperty(value = "仓库编码")
    private String warehouseCode;

    @ApiModelProperty(value = "盘点日期")
    private LocalDate checkDate;

    @ApiModelProperty(value = "状态")
    private Integer status;

    @ApiModelProperty(value = "操作人")
    private String operator;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "盘点明细列表")
    private List<InventoryCheckDetailDTO> details;
}

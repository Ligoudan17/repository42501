package com.logistics.warehouse.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 库存预警设置DTO
 */
@Data
@ApiModel(description = "库存预警设置DTO")
public class InventoryAlertSettingDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "设置ID")
    private Long id;

    @ApiModelProperty(value = "商品ID", required = true)
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @ApiModelProperty(value = "商品编码")
    private String productCode;

    @ApiModelProperty(value = "商品名称")
    private String productName;

    @ApiModelProperty(value = "仓库ID", required = true)
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    @ApiModelProperty(value = "仓库编码")
    private String warehouseCode;

    @ApiModelProperty(value = "最低库存(安全库存)")
    private Integer minStock;

    @ApiModelProperty(value = "最高库存(上限库存)")
    private Integer maxStock;

    @ApiModelProperty(value = "预警类型(MIN:仅低于最低库存,MAX:仅高于最高库存,BOTH:两者)")
    private String alertType;

    @ApiModelProperty(value = "是否启用(0:禁用,1:启用)")
    private Integer isEnabled;
}

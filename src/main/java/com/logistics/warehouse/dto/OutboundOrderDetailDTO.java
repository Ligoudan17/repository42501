package com.logistics.warehouse.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 出库单明细DTO
 */
@Data
@ApiModel(description = "出库单明细DTO")
public class OutboundOrderDetailDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "明细ID")
    private Long id;

    @ApiModelProperty(value = "出库单ID")
    private Long outboundOrderId;

    @ApiModelProperty(value = "出库单号")
    private String outboundOrderNo;

    @ApiModelProperty(value = "商品ID", required = true)
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @ApiModelProperty(value = "商品编码")
    private String productCode;

    @ApiModelProperty(value = "商品名称")
    private String productName;

    @ApiModelProperty(value = "规格型号")
    private String specification;

    @ApiModelProperty(value = "单位")
    private String unit;

    @ApiModelProperty(value = "条形码")
    private String barcode;

    @ApiModelProperty(value = "RFID标签")
    private String rfidTag;

    @ApiModelProperty(value = "计划数量", required = true)
    @NotNull(message = "计划数量不能为空")
    private Integer planQuantity;

    @ApiModelProperty(value = "实际数量")
    private Integer actualQuantity;

    @ApiModelProperty(value = "单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "状态")
    private Integer status;

    @ApiModelProperty(value = "来源库位ID")
    private Long locationId;

    @ApiModelProperty(value = "来源库位编码")
    private String locationCode;

    @ApiModelProperty(value = "备注")
    private String remark;
}

package com.logistics.warehouse.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 条码/RFID识别DTO
 */
@Data
@ApiModel(description = "条码/RFID识别DTO")
public class BarcodeRfidDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "条码", required = true)
    @NotBlank(message = "条码不能为空")
    private String barcode;

    @ApiModelProperty(value = "RFID标签")
    private String rfidTag;

    @ApiModelProperty(value = "关联订单ID")
    private Long orderId;

    @ApiModelProperty(value = "库位ID")
    private Long locationId;

    @ApiModelProperty(value = "数量")
    private Integer quantity;

    @ApiModelProperty(value = "操作人")
    private String operator;
}

package com.logistics.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.warehouse.common.Result;
import com.logistics.warehouse.dto.BarcodeRfidDTO;
import com.logistics.warehouse.dto.OutboundOrderDTO;
import com.logistics.warehouse.entity.OutboundOrder;
import com.logistics.warehouse.entity.OutboundOrderDetail;
import com.logistics.warehouse.service.OutboundOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 出库单控制器
 */
@Api(tags = "出库管理接口")
@RestController
@RequestMapping("/outbound")
public class OutboundOrderController {

    @Resource
    private OutboundOrderService outboundOrderService;

    /**
     * 创建出库单
     */
    @ApiOperation("创建出库单")
    @PostMapping("/create")
    public Result<OutboundOrder> createOutboundOrder(@Validated @RequestBody OutboundOrderDTO dto) {
        OutboundOrder outboundOrder = outboundOrderService.createOutboundOrder(dto);
        return Result.success(outboundOrder);
    }

    /**
     * 更新出库单
     */
    @ApiOperation("更新出库单")
    @PutMapping("/update")
    public Result<OutboundOrder> updateOutboundOrder(@Validated @RequestBody OutboundOrderDTO dto) {
        OutboundOrder outboundOrder = outboundOrderService.updateOutboundOrder(dto);
        return Result.success(outboundOrder);
    }

    /**
     * 确认出库单（锁定库存）
     */
    @ApiOperation("确认出库单（锁定库存）")
    @PostMapping("/confirm/{id}")
    public Result<OutboundOrder> confirmOutboundOrder(
            @ApiParam(value = "出库单ID", required = true) @PathVariable Long id) {
        OutboundOrder outboundOrder = outboundOrderService.confirmOutboundOrder(id);
        return Result.success(outboundOrder);
    }

    /**
     * 取消出库单
     */
    @ApiOperation("取消出库单")
    @PostMapping("/cancel/{id}")
    public Result<OutboundOrder> cancelOutboundOrder(
            @ApiParam(value = "出库单ID", required = true) @PathVariable Long id) {
        OutboundOrder outboundOrder = outboundOrderService.cancelOutboundOrder(id);
        return Result.success(outboundOrder);
    }

    /**
     * 分页查询出库单
     */
    @ApiOperation("分页查询出库单")
    @GetMapping("/page")
    public Result<Page<OutboundOrder>> queryPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("出库单号") @RequestParam(required = false) String outboundOrderNo,
            @ApiParam("出库类型") @RequestParam(required = false) String outboundType,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<OutboundOrder> page = new Page<>(current, size);
        Page<OutboundOrder> result = outboundOrderService.queryPage(page, outboundOrderNo, outboundType, status);
        return Result.success(result);
    }

    /**
     * 获取出库单详情
     */
    @ApiOperation("获取出库单详情")
    @GetMapping("/detail/{id}")
    public Result<OutboundOrderDTO> getDetailById(
            @ApiParam(value = "出库单ID", required = true) @PathVariable Long id) {
        OutboundOrderDTO dto = outboundOrderService.getDetailById(id);
        return Result.success(dto);
    }

    /**
     * 获取出库单明细列表
     */
    @ApiOperation("获取出库单明细列表")
    @GetMapping("/details/{orderId}")
    public Result<List<OutboundOrderDetail>> getDetailsByOrderId(
            @ApiParam(value = "出库单ID", required = true) @PathVariable Long orderId) {
        List<OutboundOrderDetail> details = outboundOrderService.getDetailsByOrderId(orderId);
        return Result.success(details);
    }

    /**
     * 条码/RFID识别出库
     */
    @ApiOperation("条码/RFID识别出库")
    @PostMapping("/scan")
    public Result<OutboundOrderDetail> scanOutbound(@Validated @RequestBody BarcodeRfidDTO dto) {
        OutboundOrderDetail detail = outboundOrderService.scanOutbound(dto);
        return Result.success(detail);
    }

    /**
     * 拣货操作
     */
    @ApiOperation("拣货操作")
    @PostMapping("/picking")
    public Result<Void> picking(
            @ApiParam(value = "出库明细ID", required = true) @RequestParam Long detailId,
            @ApiParam(value = "库位ID", required = true) @RequestParam Long locationId,
            @ApiParam("数量") @RequestParam(required = false) Integer quantity,
            @ApiParam("操作人") @RequestParam(required = false) String operator) {
        outboundOrderService.picking(detailId, locationId, quantity, operator);
        return Result.success();
    }

    /**
     * 复核出库
     */
    @ApiOperation("复核出库")
    @PostMapping("/review")
    public Result<Void> review(
            @ApiParam(value = "出库单ID", required = true) @RequestParam Long orderId,
            @ApiParam("操作人") @RequestParam(required = false) String operator) {
        outboundOrderService.review(orderId, operator);
        return Result.success();
    }
}

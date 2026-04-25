package com.logistics.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.warehouse.common.Result;
import com.logistics.warehouse.dto.BarcodeRfidDTO;
import com.logistics.warehouse.dto.InboundOrderDTO;
import com.logistics.warehouse.entity.InboundOrder;
import com.logistics.warehouse.entity.InboundOrderDetail;
import com.logistics.warehouse.service.InboundOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 入库单控制器
 */
@Api(tags = "入库管理接口")
@RestController
@RequestMapping("/inbound")
public class InboundOrderController {

    @Resource
    private InboundOrderService inboundOrderService;

    /**
     * 创建入库单
     */
    @ApiOperation("创建入库单")
    @PostMapping("/create")
    public Result<InboundOrder> createInboundOrder(@Validated @RequestBody InboundOrderDTO dto) {
        InboundOrder inboundOrder = inboundOrderService.createInboundOrder(dto);
        return Result.success(inboundOrder);
    }

    /**
     * 更新入库单
     */
    @ApiOperation("更新入库单")
    @PutMapping("/update")
    public Result<InboundOrder> updateInboundOrder(@Validated @RequestBody InboundOrderDTO dto) {
        InboundOrder inboundOrder = inboundOrderService.updateInboundOrder(dto);
        return Result.success(inboundOrder);
    }

    /**
     * 确认入库单
     */
    @ApiOperation("确认入库单")
    @PostMapping("/confirm/{id}")
    public Result<InboundOrder> confirmInboundOrder(
            @ApiParam(value = "入库单ID", required = true) @PathVariable Long id) {
        InboundOrder inboundOrder = inboundOrderService.confirmInboundOrder(id);
        return Result.success(inboundOrder);
    }

    /**
     * 取消入库单
     */
    @ApiOperation("取消入库单")
    @PostMapping("/cancel/{id}")
    public Result<InboundOrder> cancelInboundOrder(
            @ApiParam(value = "入库单ID", required = true) @PathVariable Long id) {
        InboundOrder inboundOrder = inboundOrderService.cancelInboundOrder(id);
        return Result.success(inboundOrder);
    }

    /**
     * 分页查询入库单
     */
    @ApiOperation("分页查询入库单")
    @GetMapping("/page")
    public Result<Page<InboundOrder>> queryPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("入库单号") @RequestParam(required = false) String inboundOrderNo,
            @ApiParam("入库类型") @RequestParam(required = false) String inboundType,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<InboundOrder> page = new Page<>(current, size);
        Page<InboundOrder> result = inboundOrderService.queryPage(page, inboundOrderNo, inboundType, status);
        return Result.success(result);
    }

    /**
     * 获取入库单详情
     */
    @ApiOperation("获取入库单详情")
    @GetMapping("/detail/{id}")
    public Result<InboundOrderDTO> getDetailById(
            @ApiParam(value = "入库单ID", required = true) @PathVariable Long id) {
        InboundOrderDTO dto = inboundOrderService.getDetailById(id);
        return Result.success(dto);
    }

    /**
     * 获取入库单明细列表
     */
    @ApiOperation("获取入库单明细列表")
    @GetMapping("/details/{orderId}")
    public Result<List<InboundOrderDetail>> getDetailsByOrderId(
            @ApiParam(value = "入库单ID", required = true) @PathVariable Long orderId) {
        List<InboundOrderDetail> details = inboundOrderService.getDetailsByOrderId(orderId);
        return Result.success(details);
    }

    /**
     * 条码/RFID识别入库
     */
    @ApiOperation("条码/RFID识别入库")
    @PostMapping("/scan")
    public Result<InboundOrderDetail> scanInbound(@Validated @RequestBody BarcodeRfidDTO dto) {
        InboundOrderDetail detail = inboundOrderService.scanInbound(dto);
        return Result.success(detail);
    }

    /**
     * 上架操作
     */
    @ApiOperation("上架操作")
    @PostMapping("/putaway")
    public Result<Void> putaway(
            @ApiParam(value = "入库明细ID", required = true) @RequestParam Long detailId,
            @ApiParam(value = "库位ID", required = true) @RequestParam Long locationId,
            @ApiParam("数量") @RequestParam(required = false) Integer quantity,
            @ApiParam("操作人") @RequestParam(required = false) String operator) {
        inboundOrderService.putaway(detailId, locationId, quantity, operator);
        return Result.success();
    }
}

package com.logistics.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.warehouse.common.Result;
import com.logistics.warehouse.dto.InventoryAlertSettingDTO;
import com.logistics.warehouse.dto.InventoryCheckDTO;
import com.logistics.warehouse.entity.Inventory;
import com.logistics.warehouse.entity.InventoryAlertRecord;
import com.logistics.warehouse.entity.InventoryAlertSetting;
import com.logistics.warehouse.entity.InventoryCheck;
import com.logistics.warehouse.service.InventoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 库存控制器
 */
@Api(tags = "库存管理接口")
@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Resource
    private InventoryService inventoryService;

    // ==================== 库存查询 ====================

    /**
     * 分页查询库存
     */
    @ApiOperation("分页查询库存")
    @GetMapping("/page")
    public Result<Page<Inventory>> queryPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId,
            @ApiParam("商品ID") @RequestParam(required = false) Long productId,
            @ApiParam("商品编码") @RequestParam(required = false) String productCode,
            @ApiParam("商品名称") @RequestParam(required = false) String productName) {
        Page<Inventory> page = new Page<>(current, size);
        Page<Inventory> result = inventoryService.queryPage(page, warehouseId, productId, productCode, productName);
        return Result.success(result);
    }

    /**
     * 查询商品库存列表
     */
    @ApiOperation("查询商品库存列表")
    @GetMapping("/product/{productId}")
    public Result<List<Inventory>> queryByProduct(
            @ApiParam(value = "商品ID", required = true) @PathVariable Long productId) {
        List<Inventory> inventories = inventoryService.queryByProduct(productId);
        return Result.success(inventories);
    }

    /**
     * 查询仓库商品库存
     */
    @ApiOperation("查询仓库商品库存")
    @GetMapping("/warehouse/{warehouseId}")
    public Result<List<Inventory>> queryByWarehouse(
            @ApiParam(value = "仓库ID", required = true) @PathVariable Long warehouseId) {
        List<Inventory> inventories = inventoryService.queryByWarehouse(warehouseId);
        return Result.success(inventories);
    }

    // ==================== 库存盘点 ====================

    /**
     * 创建盘点单
     */
    @ApiOperation("创建盘点单")
    @PostMapping("/check/create")
    public Result<InventoryCheck> createInventoryCheck(@Validated @RequestBody InventoryCheckDTO dto) {
        InventoryCheck check = inventoryService.createInventoryCheck(dto);
        return Result.success(check);
    }

    /**
     * 开始盘点
     */
    @ApiOperation("开始盘点")
    @PostMapping("/check/start/{checkId}")
    public Result<InventoryCheck> startCheck(
            @ApiParam(value = "盘点单ID", required = true) @PathVariable Long checkId) {
        InventoryCheck check = inventoryService.startCheck(checkId);
        return Result.success(check);
    }

    /**
     * 完成盘点
     */
    @ApiOperation("完成盘点")
    @PostMapping("/check/complete/{checkId}")
    public Result<InventoryCheck> completeCheck(
            @ApiParam(value = "盘点单ID", required = true) @PathVariable Long checkId) {
        InventoryCheck check = inventoryService.completeCheck(checkId);
        return Result.success(check);
    }

    /**
     * 分页查询盘点单
     */
    @ApiOperation("分页查询盘点单")
    @GetMapping("/check/page")
    public Result<Page<InventoryCheck>> queryCheckPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<InventoryCheck> page = new Page<>(current, size);
        Page<InventoryCheck> result = inventoryService.queryCheckPage(page, warehouseId, status);
        return Result.success(result);
    }

    /**
     * 获取盘点单详情
     */
    @ApiOperation("获取盘点单详情")
    @GetMapping("/check/detail/{checkId}")
    public Result<InventoryCheckDTO> getCheckDetail(
            @ApiParam(value = "盘点单ID", required = true) @PathVariable Long checkId) {
        InventoryCheckDTO dto = inventoryService.getCheckDetail(checkId);
        return Result.success(dto);
    }

    // ==================== 库存预警 ====================

    /**
     * 设置库存预警
     */
    @ApiOperation("设置库存预警")
    @PostMapping("/alert/set")
    public Result<InventoryAlertSetting> setAlert(@Validated @RequestBody InventoryAlertSettingDTO dto) {
        InventoryAlertSetting setting = inventoryService.setAlert(dto);
        return Result.success(setting);
    }

    /**
     * 查询预警设置列表
     */
    @ApiOperation("查询预警设置列表")
    @GetMapping("/alert/setting/list")
    public Result<List<InventoryAlertSetting>> queryAlertSettings(
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId,
            @ApiParam("商品ID") @RequestParam(required = false) Long productId) {
        List<InventoryAlertSetting> settings = inventoryService.queryAlertSettings(warehouseId, productId);
        return Result.success(settings);
    }

    /**
     * 手动触发库存预警检查
     */
    @ApiOperation("手动触发库存预警检查")
    @PostMapping("/alert/check")
    public Result<Void> checkInventoryAlert() {
        inventoryService.checkInventoryAlert();
        return Result.success();
    }

    /**
     * 分页查询预警记录
     */
    @ApiOperation("分页查询预警记录")
    @GetMapping("/alert/record/page")
    public Result<Page<InventoryAlertRecord>> queryAlertRecords(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId,
            @ApiParam("商品ID") @RequestParam(required = false) Long productId,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<InventoryAlertRecord> page = new Page<>(current, size);
        Page<InventoryAlertRecord> result = inventoryService.queryAlertRecords(page, warehouseId, productId, status);
        return Result.success(result);
    }

    /**
     * 处理预警记录
     */
    @ApiOperation("处理预警记录")
    @PostMapping("/alert/handle")
    public Result<Void> handleAlert(
            @ApiParam(value = "预警记录ID", required = true) @RequestParam Long alertId,
            @ApiParam(value = "状态(1:已处理,2:已忽略)", required = true) @RequestParam Integer status,
            @ApiParam("处理人") @RequestParam(required = false) String handler,
            @ApiParam("处理备注") @RequestParam(required = false) String remark) {
        inventoryService.handleAlert(alertId, status, handler, remark);
        return Result.success();
    }
}

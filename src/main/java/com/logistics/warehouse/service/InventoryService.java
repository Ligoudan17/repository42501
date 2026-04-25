package com.logistics.warehouse.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.logistics.warehouse.dto.InventoryAlertSettingDTO;
import com.logistics.warehouse.dto.InventoryCheckDTO;
import com.logistics.warehouse.entity.Inventory;
import com.logistics.warehouse.entity.InventoryAlertRecord;
import com.logistics.warehouse.entity.InventoryAlertSetting;
import com.logistics.warehouse.entity.InventoryCheck;

import java.util.List;

/**
 * 库存服务接口
 */
public interface InventoryService extends IService<Inventory> {

    /**
     * 分页查询库存
     */
    Page<Inventory> queryPage(Page<Inventory> page, Long warehouseId, Long productId, String productCode, String productName);

    /**
     * 查询商品库存列表
     */
    List<Inventory> queryByProduct(Long productId);

    /**
     * 查询仓库商品库存
     */
    List<Inventory> queryByWarehouse(Long warehouseId);

    /**
     * 创建盘点单
     */
    InventoryCheck createInventoryCheck(InventoryCheckDTO dto);

    /**
     * 开始盘点
     */
    InventoryCheck startCheck(Long checkId);

    /**
     * 完成盘点
     */
    InventoryCheck completeCheck(Long checkId);

    /**
     * 分页查询盘点单
     */
    Page<InventoryCheck> queryCheckPage(Page<InventoryCheck> page, Long warehouseId, Integer status);

    /**
     * 获取盘点单详情
     */
    InventoryCheckDTO getCheckDetail(Long checkId);

    /**
     * 设置库存预警
     */
    InventoryAlertSetting setAlert(InventoryAlertSettingDTO dto);

    /**
     * 查询预警设置列表
     */
    List<InventoryAlertSetting> queryAlertSettings(Long warehouseId, Long productId);

    /**
     * 检查库存预警
     */
    void checkInventoryAlert();

    /**
     * 分页查询预警记录
     */
    Page<InventoryAlertRecord> queryAlertRecords(Page<InventoryAlertRecord> page, Long warehouseId, Long productId, Integer status);

    /**
     * 处理预警记录
     */
    void handleAlert(Long alertId, Integer status, String handler, String remark);
}

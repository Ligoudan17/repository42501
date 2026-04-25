package com.logistics.warehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.logistics.warehouse.common.ResultCode;
import com.logistics.warehouse.dto.InventoryAlertSettingDTO;
import com.logistics.warehouse.dto.InventoryCheckDTO;
import com.logistics.warehouse.dto.InventoryCheckDetailDTO;
import com.logistics.warehouse.entity.*;
import com.logistics.warehouse.exception.BusinessException;
import com.logistics.warehouse.mapper.*;
import com.logistics.warehouse.service.InventoryService;
import com.logistics.warehouse.util.SnowflakeIdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 库存服务实现类
 */
@Slf4j
@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    @Resource
    private InventoryCheckMapper inventoryCheckMapper;

    @Resource
    private InventoryCheckDetailMapper inventoryCheckDetailMapper;

    @Resource
    private InventoryAlertSettingMapper inventoryAlertSettingMapper;

    @Resource
    private InventoryAlertRecordMapper inventoryAlertRecordMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private LocationMapper locationMapper;

    /**
     * 生成盘点单号（使用雪花算法，确保并发安全）
     */
    private String generateCheckNo() {
        return "CK" + SnowflakeIdGenerator.getInstance().nextIdStr();
    }

    /**
     * 生成预警编号（使用雪花算法，确保并发安全）
     */
    private String generateAlertCode() {
        return "AL" + SnowflakeIdGenerator.getInstance().nextIdStr();
    }

    @Override
    public Page<Inventory> queryPage(Page<Inventory> page, Long warehouseId, Long productId, String productCode, String productName) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(warehouseId != null, Inventory::getWarehouseId, warehouseId);
        wrapper.eq(productId != null, Inventory::getProductId, productId);
        wrapper.like(StringUtils.hasText(productCode), Inventory::getProductCode, productCode);
        wrapper.like(StringUtils.hasText(productName), Inventory::getProductName, productName);
        wrapper.orderByDesc(Inventory::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public List<Inventory> queryByProduct(Long productId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getProductId, productId);
        wrapper.orderByDesc(Inventory::getLastInboundTime);
        return this.list(wrapper);
    }

    @Override
    public List<Inventory> queryByWarehouse(Long warehouseId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getWarehouseId, warehouseId);
        wrapper.orderByDesc(Inventory::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryCheck createInventoryCheck(InventoryCheckDTO dto) {
        // 校验仓库
        Warehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException(ResultCode.WAREHOUSE_NOT_FOUND);
        }

        // 检查仓库是否有库存，如果没有库存则不允许创建盘点单
        int inventoryCount = inventoryMapper.selectCountByWarehouse(dto.getWarehouseId());
        if (inventoryCount == 0) {
            throw new BusinessException("该仓库无库存，无需创建盘点单");
        }

        // 生成盘点明细
        LambdaQueryWrapper<Inventory> inventoryWrapper = new LambdaQueryWrapper<>();
        inventoryWrapper.eq(Inventory::getWarehouseId, dto.getWarehouseId());
        List<Inventory> inventoryList = this.list(inventoryWrapper);

        // 创建盘点单
        InventoryCheck check = new InventoryCheck();
        BeanUtils.copyProperties(dto, check);
        check.setCheckNo(generateCheckNo());
        check.setWarehouseCode(warehouse.getWarehouseCode());
        check.setCheckDate(LocalDate.now());
        check.setStatus(0); // 待开始
        inventoryCheckMapper.insert(check);

        for (Inventory inventory : inventoryList) {
            InventoryCheckDetail detail = new InventoryCheckDetail();
            detail.setCheckId(check.getId());
            detail.setCheckNo(check.getCheckNo());
            detail.setProductId(inventory.getProductId());
            detail.setProductCode(inventory.getProductCode());
            detail.setProductName(inventory.getProductName());
            detail.setSpecification(inventory.getSpecification());
            detail.setUnit(inventory.getUnit());
            detail.setBarcode(inventory.getBarcode());
            detail.setRfidTag(inventory.getRfidTag());
            detail.setLocationId(inventory.getLocationId());
            detail.setLocationCode(inventory.getLocationCode());
            // 使用 Optional 处理可能为 null 的 quantity，避免空指针异常
            detail.setSystemQuantity(inventory.getQuantity() != null ? inventory.getQuantity() : 0);
            detail.setActualQuantity(0);
            detail.setDifferenceQuantity(0);
            detail.setUnitPrice(inventory.getUnitPrice());
            detail.setDifferenceAmount(BigDecimal.ZERO);
            detail.setStatus(0); // 待盘点
            inventoryCheckDetailMapper.insert(detail);
        }

        log.info("创建盘点单成功，盘点单号：{}", check.getCheckNo());
        return check;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryCheck startCheck(Long checkId) {
        InventoryCheck check = inventoryCheckMapper.selectById(checkId);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }

        if (check.getStatus() != 0) {
            throw new BusinessException("只有待开始状态的盘点单可以开始盘点");
        }

        check.setStatus(1); // 进行中
        inventoryCheckMapper.updateById(check);

        log.info("开始盘点，盘点单号：{}", check.getCheckNo());
        return check;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryCheck completeCheck(Long checkId) {
        InventoryCheck check = inventoryCheckMapper.selectById(checkId);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }

        if (check.getStatus() != 1) {
            throw new BusinessException("只有进行中状态的盘点单可以完成");
        }

        // 检查所有明细是否已盘点
        LambdaQueryWrapper<InventoryCheckDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(InventoryCheckDetail::getCheckId, checkId);
        detailWrapper.eq(InventoryCheckDetail::getStatus, 0); // 待盘点
        Long pendingCount = inventoryCheckDetailMapper.selectCount(detailWrapper);
        if (pendingCount > 0) {
            throw new BusinessException("存在未盘点的明细，请先完成所有盘点");
        }

        check.setStatus(2); // 已完成
        inventoryCheckMapper.updateById(check);

        log.info("完成盘点，盘点单号：{}", check.getCheckNo());
        return check;
    }

    @Override
    public Page<InventoryCheck> queryCheckPage(Page<InventoryCheck> page, Long warehouseId, Integer status) {
        LambdaQueryWrapper<InventoryCheck> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(warehouseId != null, InventoryCheck::getWarehouseId, warehouseId);
        wrapper.eq(status != null, InventoryCheck::getStatus, status);
        wrapper.orderByDesc(InventoryCheck::getCreateTime);
        return inventoryCheckMapper.selectPage(page, wrapper);
    }

    @Override
    public InventoryCheckDTO getCheckDetail(Long checkId) {
        InventoryCheck check = inventoryCheckMapper.selectById(checkId);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }

        InventoryCheckDTO dto = new InventoryCheckDTO();
        BeanUtils.copyProperties(check, dto);

        // 获取明细
        LambdaQueryWrapper<InventoryCheckDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(InventoryCheckDetail::getCheckId, checkId);
        List<InventoryCheckDetail> details = inventoryCheckDetailMapper.selectList(detailWrapper);

        List<InventoryCheckDetailDTO> detailDTOList = new ArrayList<>();
        for (InventoryCheckDetail detail : details) {
            InventoryCheckDetailDTO detailDTO = new InventoryCheckDetailDTO();
            BeanUtils.copyProperties(detail, detailDTO);
            detailDTOList.add(detailDTO);
        }
        dto.setDetails(detailDTOList);

        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryAlertSetting setAlert(InventoryAlertSettingDTO dto) {
        // 校验商品和仓库
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }

        Warehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException(ResultCode.WAREHOUSE_NOT_FOUND);
        }

        // 检查是否已存在设置
        LambdaQueryWrapper<InventoryAlertSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryAlertSetting::getProductId, dto.getProductId());
        wrapper.eq(InventoryAlertSetting::getWarehouseId, dto.getWarehouseId());
        InventoryAlertSetting existing = inventoryAlertSettingMapper.selectOne(wrapper);

        InventoryAlertSetting setting;
        if (existing != null) {
            // 更新现有设置
            setting = existing;
            setting.setMinStock(dto.getMinStock());
            setting.setMaxStock(dto.getMaxStock());
            setting.setAlertType(dto.getAlertType() != null ? dto.getAlertType() : "BOTH");
            setting.setIsEnabled(dto.getIsEnabled() != null ? dto.getIsEnabled() : 1);
            inventoryAlertSettingMapper.updateById(setting);
        } else {
            // 创建新设置
            setting = new InventoryAlertSetting();
            BeanUtils.copyProperties(dto, setting);
            setting.setProductCode(product.getProductCode());
            setting.setProductName(product.getProductName());
            setting.setWarehouseCode(warehouse.getWarehouseCode());
            setting.setAlertType(dto.getAlertType() != null ? dto.getAlertType() : "BOTH");
            setting.setIsEnabled(dto.getIsEnabled() != null ? dto.getIsEnabled() : 1);
            inventoryAlertSettingMapper.insert(setting);
        }

        log.info("设置库存预警成功，商品编码：{}，仓库编码：{}", setting.getProductCode(), setting.getWarehouseCode());
        return setting;
    }

    @Override
    public List<InventoryAlertSetting> queryAlertSettings(Long warehouseId, Long productId) {
        LambdaQueryWrapper<InventoryAlertSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(warehouseId != null, InventoryAlertSetting::getWarehouseId, warehouseId);
        wrapper.eq(productId != null, InventoryAlertSetting::getProductId, productId);
        wrapper.orderByDesc(InventoryAlertSetting::getCreateTime);
        return inventoryAlertSettingMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkInventoryAlert() {
        log.info("开始检查库存预警...");

        // 查询所有启用的预警设置
        LambdaQueryWrapper<InventoryAlertSetting> settingWrapper = new LambdaQueryWrapper<>();
        settingWrapper.eq(InventoryAlertSetting::getIsEnabled, 1);
        List<InventoryAlertSetting> settings = inventoryAlertSettingMapper.selectList(settingWrapper);

        for (InventoryAlertSetting setting : settings) {
            // 使用数据库聚合查询计算总库存，确保数据一致性
            // 避免循环累加过程中库存变化导致的并发问题
            int totalQuantity = inventoryMapper.selectTotalQuantityByProductAndWarehouse(
                    setting.getProductId(), setting.getWarehouseId());

            // 检查是否触发预警
            String alertType = setting.getAlertType();
            boolean needAlert = false;
            String alertTypeStr = "";
            int threshold = 0;

            // 检查库存不足
            if ("MIN".equals(alertType) || "BOTH".equals(alertType)) {
                if (setting.getMinStock() != null && setting.getMinStock() > 0) {
                    if (totalQuantity < setting.getMinStock()) {
                        needAlert = true;
                        alertTypeStr = "LOW";
                        threshold = setting.getMinStock();
                    }
                }
            }

            // 检查库存积压
            if (!needAlert && ("MAX".equals(alertType) || "BOTH".equals(alertType))) {
                if (setting.getMaxStock() != null && setting.getMaxStock() > 0) {
                    if (totalQuantity > setting.getMaxStock()) {
                        needAlert = true;
                        alertTypeStr = "HIGH";
                        threshold = setting.getMaxStock();
                    }
                }
            }

            if (needAlert) {
                // 检查是否已有未处理的相同预警（status=0）
                // 注意：已处理的预警（status=1）如果库存仍未改善，应该重新创建预警
                LambdaQueryWrapper<InventoryAlertRecord> recordWrapper = new LambdaQueryWrapper<>();
                recordWrapper.eq(InventoryAlertRecord::getProductId, setting.getProductId());
                recordWrapper.eq(InventoryAlertRecord::getWarehouseId, setting.getWarehouseId());
                recordWrapper.eq(InventoryAlertRecord::getAlertType, alertTypeStr);
                recordWrapper.eq(InventoryAlertRecord::getStatus, 0); // 只检查未处理的预警
                List<InventoryAlertRecord> existingRecords = inventoryAlertRecordMapper.selectList(recordWrapper);

                if (CollectionUtils.isEmpty(existingRecords)) {
                    // 创建新的预警记录
                    Product product = productMapper.selectById(setting.getProductId());
                    InventoryAlertRecord record = new InventoryAlertRecord();
                    record.setAlertCode(generateAlertCode());
                    record.setProductId(setting.getProductId());
                    record.setProductCode(setting.getProductCode());
                    record.setProductName(setting.getProductName());
                    record.setSpecification(product != null ? product.getSpecification() : null);
                    record.setWarehouseId(setting.getWarehouseId());
                    record.setWarehouseCode(setting.getWarehouseCode());
                    record.setAlertType(alertTypeStr);
                    record.setCurrentQuantity(totalQuantity);
                    record.setMinStock(setting.getMinStock());
                    record.setMaxStock(setting.getMaxStock());
                    record.setThreshold(threshold);
                    record.setStatus(0); // 未处理
                    record.setAlertTime(LocalDateTime.now());
                    inventoryAlertRecordMapper.insert(record);

                    log.info("库存预警触发，商品：{}，预警类型：{}，当前库存：{}",
                            record.getProductName(), alertTypeStr, totalQuantity);
                }
            }
        }

        log.info("库存预警检查完成");
    }

    @Override
    public Page<InventoryAlertRecord> queryAlertRecords(Page<InventoryAlertRecord> page, Long warehouseId, Long productId, Integer status) {
        LambdaQueryWrapper<InventoryAlertRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(warehouseId != null, InventoryAlertRecord::getWarehouseId, warehouseId);
        wrapper.eq(productId != null, InventoryAlertRecord::getProductId, productId);
        wrapper.eq(status != null, InventoryAlertRecord::getStatus, status);
        wrapper.orderByDesc(InventoryAlertRecord::getAlertTime);
        return inventoryAlertRecordMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAlert(Long alertId, Integer status, String handler, String remark) {
        InventoryAlertRecord record = inventoryAlertRecordMapper.selectById(alertId);
        if (record == null) {
            throw new BusinessException("预警记录不存在");
        }

        record.setStatus(status);
        record.setHandler(handler);
        record.setHandleTime(LocalDateTime.now());
        record.setHandleRemark(remark);
        inventoryAlertRecordMapper.updateById(record);

        log.info("处理预警记录，预警编号：{}，状态：{}", record.getAlertCode(), status);
    }
}

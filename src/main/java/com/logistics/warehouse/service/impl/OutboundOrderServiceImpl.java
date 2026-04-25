package com.logistics.warehouse.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.logistics.warehouse.common.ResultCode;
import com.logistics.warehouse.dto.BarcodeRfidDTO;
import com.logistics.warehouse.dto.OutboundOrderDTO;
import com.logistics.warehouse.dto.OutboundOrderDetailDTO;
import com.logistics.warehouse.entity.*;
import com.logistics.warehouse.exception.BusinessException;
import com.logistics.warehouse.mapper.*;
import com.logistics.warehouse.service.OutboundOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 出库单服务实现类
 */
@Slf4j
@Service
public class OutboundOrderServiceImpl extends ServiceImpl<OutboundOrderMapper, OutboundOrder> implements OutboundOrderService {

    @Resource
    private OutboundOrderDetailMapper outboundOrderDetailMapper;

    @Resource
    private OutboundPickingRecordMapper outboundPickingRecordMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private LocationMapper locationMapper;

    @Resource
    private InventoryMapper inventoryMapper;

    /**
     * 生成出库单号
     */
    private String generateOutboundOrderNo() {
        return "OUT" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_MS_PATTERN) + IdUtil.randomUUID().substring(0, 4).toUpperCase();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrder createOutboundOrder(OutboundOrderDTO dto) {
        // 校验仓库是否存在
        Warehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException(ResultCode.WAREHOUSE_NOT_FOUND);
        }

        // 校验库存是否充足
        for (OutboundOrderDetailDTO detailDTO : dto.getDetails()) {
            int totalAvailable = getTotalAvailableQuantity(detailDTO.getProductId(), dto.getWarehouseId());
            if (totalAvailable < detailDTO.getPlanQuantity()) {
                throw new BusinessException(ResultCode.INVENTORY_NOT_ENOUGH);
            }
        }

        // 创建出库单
        OutboundOrder outboundOrder = new OutboundOrder();
        BeanUtils.copyProperties(dto, outboundOrder);
        outboundOrder.setOutboundOrderNo(generateOutboundOrderNo());
        outboundOrder.setWarehouseCode(warehouse.getWarehouseCode());
        outboundOrder.setStatus(0); // 待确认

        // 计算总数量和总金额
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OutboundOrderDetailDTO detailDTO : dto.getDetails()) {
            totalQuantity += detailDTO.getPlanQuantity();
            if (detailDTO.getUnitPrice() != null && detailDTO.getPlanQuantity() != null) {
                totalAmount = totalAmount.add(detailDTO.getUnitPrice().multiply(new BigDecimal(detailDTO.getPlanQuantity())));
            }
        }
        outboundOrder.setTotalQuantity(totalQuantity);
        outboundOrder.setTotalAmount(totalAmount);

        // 保存出库单
        this.save(outboundOrder);

        // 保存出库单明细
        saveOrderDetails(outboundOrder, dto.getDetails());

        log.info("创建出库单成功，出库单号：{}", outboundOrder.getOutboundOrderNo());
        return outboundOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrder updateOutboundOrder(OutboundOrderDTO dto) {
        // 校验出库单是否存在
        OutboundOrder existingOrder = this.getById(dto.getId());
        if (existingOrder == null) {
            throw new BusinessException(ResultCode.OUTBOUND_ORDER_NOT_FOUND);
        }

        // 只有待确认状态可以修改
        if (existingOrder.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 校验库存是否充足
        for (OutboundOrderDetailDTO detailDTO : dto.getDetails()) {
            int totalAvailable = getTotalAvailableQuantity(detailDTO.getProductId(), dto.getWarehouseId());
            if (totalAvailable < detailDTO.getPlanQuantity()) {
                throw new BusinessException(ResultCode.INVENTORY_NOT_ENOUGH);
            }
        }

        // 更新出库单信息
        BeanUtils.copyProperties(dto, existingOrder);

        // 重新计算总数量和总金额
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OutboundOrderDetailDTO detailDTO : dto.getDetails()) {
            totalQuantity += detailDTO.getPlanQuantity();
            if (detailDTO.getUnitPrice() != null && detailDTO.getPlanQuantity() != null) {
                totalAmount = totalAmount.add(detailDTO.getUnitPrice().multiply(new BigDecimal(detailDTO.getPlanQuantity())));
            }
        }
        existingOrder.setTotalQuantity(totalQuantity);
        existingOrder.setTotalAmount(totalAmount);

        // 更新出库单
        this.updateById(existingOrder);

        // 删除原有明细，重新保存
        LambdaQueryWrapper<OutboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderDetail::getOutboundOrderId, existingOrder.getId());
        outboundOrderDetailMapper.delete(wrapper);

        // 保存新的明细
        saveOrderDetails(existingOrder, dto.getDetails());

        log.info("更新出库单成功，出库单号：{}", existingOrder.getOutboundOrderNo());
        return existingOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrder confirmOutboundOrder(Long id) {
        OutboundOrder outboundOrder = this.getById(id);
        if (outboundOrder == null) {
            throw new BusinessException(ResultCode.OUTBOUND_ORDER_NOT_FOUND);
        }

        // 只有待确认状态可以确认
        if (outboundOrder.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 锁定库存
        List<OutboundOrderDetail> details = getDetailsByOrderId(id);
        for (OutboundOrderDetail detail : details) {
            // 获取该商品在该仓库的所有库存
            LambdaQueryWrapper<Inventory> inventoryWrapper = new LambdaQueryWrapper<>();
            inventoryWrapper.eq(Inventory::getProductId, detail.getProductId());
            inventoryWrapper.eq(Inventory::getWarehouseId, outboundOrder.getWarehouseId());
            inventoryWrapper.gt(Inventory::getAvailableQuantity, 0);
            inventoryWrapper.orderByAsc(Inventory::getLastInboundTime); // 先进先出
            List<Inventory> inventoryList = inventoryMapper.selectList(inventoryWrapper);

            int needLock = detail.getPlanQuantity();
            for (Inventory inventory : inventoryList) {
                if (needLock <= 0) break;

                int lockQuantity = Math.min(needLock, inventory.getAvailableQuantity());
                inventory.setAvailableQuantity(inventory.getAvailableQuantity() - lockQuantity);
                inventory.setLockedQuantity(inventory.getLockedQuantity() + lockQuantity);
                inventoryMapper.updateById(inventory);

                needLock -= lockQuantity;
            }

            if (needLock > 0) {
                throw new BusinessException(ResultCode.INVENTORY_NOT_ENOUGH);
            }
        }

        // 更新状态为已确认
        outboundOrder.setStatus(1);
        this.updateById(outboundOrder);

        log.info("确认出库单成功，出库单号：{}", outboundOrder.getOutboundOrderNo());
        return outboundOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrder cancelOutboundOrder(Long id) {
        OutboundOrder outboundOrder = this.getById(id);
        if (outboundOrder == null) {
            throw new BusinessException(ResultCode.OUTBOUND_ORDER_NOT_FOUND);
        }

        // 只有待确认或已确认状态可以取消
        if (outboundOrder.getStatus() != 0 && outboundOrder.getStatus() != 1) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 如果是已确认状态，需要解锁库存
        if (outboundOrder.getStatus() == 1) {
            List<OutboundOrderDetail> details = getDetailsByOrderId(id);
            for (OutboundOrderDetail detail : details) {
                // 解锁锁定的数量
                LambdaQueryWrapper<Inventory> inventoryWrapper = new LambdaQueryWrapper<>();
                inventoryWrapper.eq(Inventory::getProductId, detail.getProductId());
                inventoryWrapper.eq(Inventory::getWarehouseId, outboundOrder.getWarehouseId());
                inventoryWrapper.gt(Inventory::getLockedQuantity, 0);
                List<Inventory> inventoryList = inventoryMapper.selectList(inventoryWrapper);

                int needUnlock = detail.getActualQuantity() > 0 ? detail.getActualQuantity() : detail.getPlanQuantity();
                for (Inventory inventory : inventoryList) {
                    if (needUnlock <= 0) break;

                    int unlockQuantity = Math.min(needUnlock, inventory.getLockedQuantity());
                    inventory.setAvailableQuantity(inventory.getAvailableQuantity() + unlockQuantity);
                    inventory.setLockedQuantity(inventory.getLockedQuantity() - unlockQuantity);
                    inventoryMapper.updateById(inventory);

                    needUnlock -= unlockQuantity;
                }
            }
        }

        // 更新状态为已取消
        outboundOrder.setStatus(4);
        this.updateById(outboundOrder);

        log.info("取消出库单成功，出库单号：{}", outboundOrder.getOutboundOrderNo());
        return outboundOrder;
    }

    @Override
    public Page<OutboundOrder> queryPage(Page<OutboundOrder> page, String outboundOrderNo, String outboundType, Integer status) {
        LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(outboundOrderNo), OutboundOrder::getOutboundOrderNo, outboundOrderNo);
        wrapper.eq(StringUtils.hasText(outboundType), OutboundOrder::getOutboundType, outboundType);
        wrapper.eq(status != null, OutboundOrder::getStatus, status);
        wrapper.orderByDesc(OutboundOrder::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public OutboundOrderDTO getDetailById(Long id) {
        OutboundOrder outboundOrder = this.getById(id);
        if (outboundOrder == null) {
            throw new BusinessException(ResultCode.OUTBOUND_ORDER_NOT_FOUND);
        }

        OutboundOrderDTO dto = new OutboundOrderDTO();
        BeanUtils.copyProperties(outboundOrder, dto);

        // 获取明细
        List<OutboundOrderDetail> details = getDetailsByOrderId(id);
        List<OutboundOrderDetailDTO> detailDTOList = new ArrayList<>();
        for (OutboundOrderDetail detail : details) {
            OutboundOrderDetailDTO detailDTO = new OutboundOrderDetailDTO();
            BeanUtils.copyProperties(detail, detailDTO);
            detailDTOList.add(detailDTO);
        }
        dto.setDetails(detailDTOList);

        return dto;
    }

    @Override
    public List<OutboundOrderDetail> getDetailsByOrderId(Long orderId) {
        LambdaQueryWrapper<OutboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderDetail::getOutboundOrderId, orderId);
        return outboundOrderDetailMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrderDetail scanOutbound(BarcodeRfidDTO dto) {
        // 根据条码或RFID查找商品
        Product product = null;
        if (StringUtils.hasText(dto.getBarcode())) {
            LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Product::getBarcode, dto.getBarcode());
            product = productMapper.selectOne(wrapper);
        }
        if (product == null && StringUtils.hasText(dto.getRfidTag())) {
            LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Product::getRfidTag, dto.getRfidTag());
            product = productMapper.selectOne(wrapper);
        }

        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }

        // 如果指定了出库单，查找对应的明细
        OutboundOrderDetail detail = null;
        if (dto.getOrderId() != null) {
            LambdaQueryWrapper<OutboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OutboundOrderDetail::getOutboundOrderId, dto.getOrderId());
            wrapper.eq(OutboundOrderDetail::getProductId, product.getId());
            detail = outboundOrderDetailMapper.selectOne(wrapper);
        }

        if (detail == null) {
            // 查找该商品的待出库明细
            LambdaQueryWrapper<OutboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OutboundOrderDetail::getProductId, product.getId());
            wrapper.in(OutboundOrderDetail::getStatus, 0, 1); // 待出库或部分出库
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectList(wrapper);
            if (!CollectionUtils.isEmpty(details)) {
                detail = details.get(0);
            }
        }

        if (detail == null) {
            throw new BusinessException("该商品无待出库的出库明细");
        }

        // 更新实际数量
        int newActualQuantity = detail.getActualQuantity() + (dto.getQuantity() != null ? dto.getQuantity() : 1);
        if (newActualQuantity > detail.getPlanQuantity()) {
            throw new BusinessException("实际出库数量不能超过计划数量");
        }

        detail.setActualQuantity(newActualQuantity);
        if (newActualQuantity >= detail.getPlanQuantity()) {
            detail.setStatus(2); // 全部出库
        } else {
            detail.setStatus(1); // 部分出库
        }

        outboundOrderDetailMapper.updateById(detail);

        // 更新出库单状态
        updateOutboundOrderStatus(detail.getOutboundOrderId());

        log.info("条码识别出库成功，商品编码：{}，实际数量：{}", product.getProductCode(), detail.getActualQuantity());
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void picking(Long detailId, Long locationId, Integer quantity, String operator) {
        // 校验出库明细
        OutboundOrderDetail detail = outboundOrderDetailMapper.selectById(detailId);
        if (detail == null) {
            throw new BusinessException("出库明细不存在");
        }

        // 校验库位
        Location location = locationMapper.selectById(locationId);
        if (location == null) {
            throw new BusinessException(ResultCode.LOCATION_NOT_FOUND);
        }

        // 校验数量
        int pickingQuantity = quantity != null ? quantity : (detail.getActualQuantity() > 0 ? detail.getActualQuantity() : detail.getPlanQuantity());
        if (pickingQuantity <= 0) {
            pickingQuantity = detail.getPlanQuantity();
        }

        // 检查库位库存
        LambdaQueryWrapper<Inventory> inventoryWrapper = new LambdaQueryWrapper<>();
        inventoryWrapper.eq(Inventory::getProductId, detail.getProductId());
        inventoryWrapper.eq(Inventory::getLocationId, locationId);
        Inventory inventory = inventoryMapper.selectOne(inventoryWrapper);

        if (inventory == null || inventory.getQuantity() < pickingQuantity) {
            throw new BusinessException(ResultCode.INVENTORY_NOT_ENOUGH);
        }

        // 创建拣货记录
        OutboundPickingRecord record = new OutboundPickingRecord();
        record.setOutboundOrderId(detail.getOutboundOrderId());
        record.setOutboundOrderNo(detail.getOutboundOrderNo());
        record.setOutboundDetailId(detailId);
        record.setProductId(detail.getProductId());
        record.setProductCode(detail.getProductCode());
        record.setBarcode(detail.getBarcode());
        record.setRfidTag(detail.getRfidTag());
        record.setLocationId(locationId);
        record.setLocationCode(location.getLocationCode());
        record.setQuantity(pickingQuantity);
        record.setOperator(operator);
        record.setOperationTime(LocalDateTime.now());
        outboundPickingRecordMapper.insert(record);

        // 更新库存（从锁定数量中扣除）
        inventory.setQuantity(inventory.getQuantity() - pickingQuantity);
        inventory.setLockedQuantity(inventory.getLockedQuantity() - pickingQuantity);
        inventory.setLastOutboundTime(LocalDateTime.now());
        if (inventory.getQuantity() <= 0) {
            inventoryMapper.deleteById(inventory.getId());
        } else {
            inventoryMapper.updateById(inventory);
        }

        // 更新库位当前数量
        location.setCurrentQuantity(location.getCurrentQuantity() - pickingQuantity);
        location.setStatus(location.getCurrentQuantity() > 0 ? 2 : 1); // 2:占用, 1:空闲
        locationMapper.updateById(location);

        log.info("拣货成功，库位编码：{}，数量：{}", location.getLocationCode(), pickingQuantity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(Long orderId, String operator) {
        OutboundOrder outboundOrder = this.getById(orderId);
        if (outboundOrder == null) {
            throw new BusinessException(ResultCode.OUTBOUND_ORDER_NOT_FOUND);
        }

        // 检查所有明细是否都已出库
        List<OutboundOrderDetail> details = getDetailsByOrderId(orderId);
        for (OutboundOrderDetail detail : details) {
            if (detail.getActualQuantity() < detail.getPlanQuantity()) {
                throw new BusinessException("存在未完成出库的明细，请先完成所有出库操作");
            }
        }

        // 更新出库单状态为全部出库
        outboundOrder.setStatus(3);
        outboundOrder.setOutboundTime(LocalDateTime.now());
        this.updateById(outboundOrder);

        log.info("出库复核完成，出库单号：{}", outboundOrder.getOutboundOrderNo());
    }

    /**
     * 保存出库单明细
     */
    private void saveOrderDetails(OutboundOrder outboundOrder, List<OutboundOrderDetailDTO> detailDTOList) {
        for (OutboundOrderDetailDTO detailDTO : detailDTOList) {
            // 校验商品
            Product product = productMapper.selectById(detailDTO.getProductId());
            if (product == null) {
                throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
            }

            OutboundOrderDetail detail = new OutboundOrderDetail();
            BeanUtils.copyProperties(detailDTO, detail);
            detail.setOutboundOrderId(outboundOrder.getId());
            detail.setOutboundOrderNo(outboundOrder.getOutboundOrderNo());
            detail.setProductCode(product.getProductCode());
            detail.setProductName(product.getProductName());
            detail.setSpecification(product.getSpecification());
            detail.setUnit(product.getUnit());
            detail.setBarcode(product.getBarcode());
            detail.setRfidTag(product.getRfidTag());
            detail.setActualQuantity(0);
            detail.setStatus(0); // 待出库

            // 计算金额
            if (detail.getUnitPrice() != null && detail.getPlanQuantity() != null) {
                detail.setTotalAmount(detail.getUnitPrice().multiply(new BigDecimal(detail.getPlanQuantity())));
            }

            outboundOrderDetailMapper.insert(detail);
        }
    }

    /**
     * 获取商品在指定仓库的可用库存总量
     */
    private int getTotalAvailableQuantity(Long productId, Long warehouseId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getProductId, productId);
        wrapper.eq(Inventory::getWarehouseId, warehouseId);
        List<Inventory> inventoryList = inventoryMapper.selectList(wrapper);

        int total = 0;
        for (Inventory inventory : inventoryList) {
            total += inventory.getAvailableQuantity();
        }
        return total;
    }

    /**
     * 更新出库单状态
     */
    private void updateOutboundOrderStatus(Long orderId) {
        List<OutboundOrderDetail> details = getDetailsByOrderId(orderId);
        if (CollectionUtils.isEmpty(details)) {
            return;
        }

        boolean allComplete = true;
        boolean anyComplete = false;
        for (OutboundOrderDetail detail : details) {
            if (detail.getStatus() == 0) {
                allComplete = false;
            } else {
                anyComplete = true;
            }
            if (detail.getStatus() != 2) {
                allComplete = false;
            }
        }

        OutboundOrder order = this.getById(orderId);
        if (allComplete) {
            order.setStatus(2); // 部分出库（已扫描完成，待拣货复核）
        } else if (anyComplete) {
            order.setStatus(2); // 部分出库
        }

        this.updateById(order);
    }
}

package com.logistics.warehouse.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.logistics.warehouse.common.ResultCode;
import com.logistics.warehouse.dto.BarcodeRfidDTO;
import com.logistics.warehouse.dto.InboundOrderDTO;
import com.logistics.warehouse.dto.InboundOrderDetailDTO;
import com.logistics.warehouse.entity.*;
import com.logistics.warehouse.exception.BusinessException;
import com.logistics.warehouse.mapper.*;
import com.logistics.warehouse.service.InboundOrderService;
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
 * 入库单服务实现类
 */
@Slf4j
@Service
public class InboundOrderServiceImpl extends ServiceImpl<InboundOrderMapper, InboundOrder> implements InboundOrderService {

    @Resource
    private InboundOrderDetailMapper inboundOrderDetailMapper;

    @Resource
    private InboundPutawayRecordMapper inboundPutawayRecordMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private LocationMapper locationMapper;

    @Resource
    private InventoryMapper inventoryMapper;

    /**
     * 生成入库单号
     */
    private String generateInboundOrderNo() {
        return "IN" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_MS_PATTERN) + IdUtil.randomUUID().substring(0, 4).toUpperCase();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InboundOrder createInboundOrder(InboundOrderDTO dto) {
        // 校验仓库是否存在
        Warehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException(ResultCode.WAREHOUSE_NOT_FOUND);
        }

        // 创建入库单
        InboundOrder inboundOrder = new InboundOrder();
        BeanUtils.copyProperties(dto, inboundOrder);
        inboundOrder.setInboundOrderNo(generateInboundOrderNo());
        inboundOrder.setWarehouseCode(warehouse.getWarehouseCode());
        inboundOrder.setStatus(0); // 待确认

        // 计算总数量和总金额
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (InboundOrderDetailDTO detailDTO : dto.getDetails()) {
            totalQuantity += detailDTO.getPlanQuantity();
            if (detailDTO.getUnitPrice() != null && detailDTO.getPlanQuantity() != null) {
                totalAmount = totalAmount.add(detailDTO.getUnitPrice().multiply(new BigDecimal(detailDTO.getPlanQuantity())));
            }
        }
        inboundOrder.setTotalQuantity(totalQuantity);
        inboundOrder.setTotalAmount(totalAmount);

        // 保存入库单
        this.save(inboundOrder);

        // 保存入库单明细
        saveOrderDetails(inboundOrder, dto.getDetails());

        log.info("创建入库单成功，入库单号：{}", inboundOrder.getInboundOrderNo());
        return inboundOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InboundOrder updateInboundOrder(InboundOrderDTO dto) {
        // 校验入库单是否存在
        InboundOrder existingOrder = this.getById(dto.getId());
        if (existingOrder == null) {
            throw new BusinessException(ResultCode.INBOUND_ORDER_NOT_FOUND);
        }

        // 只有待确认状态可以修改
        if (existingOrder.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 更新入库单信息
        BeanUtils.copyProperties(dto, existingOrder);

        // 重新计算总数量和总金额
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (InboundOrderDetailDTO detailDTO : dto.getDetails()) {
            totalQuantity += detailDTO.getPlanQuantity();
            if (detailDTO.getUnitPrice() != null && detailDTO.getPlanQuantity() != null) {
                totalAmount = totalAmount.add(detailDTO.getUnitPrice().multiply(new BigDecimal(detailDTO.getPlanQuantity())));
            }
        }
        existingOrder.setTotalQuantity(totalQuantity);
        existingOrder.setTotalAmount(totalAmount);

        // 更新入库单
        this.updateById(existingOrder);

        // 删除原有明细，重新保存
        LambdaQueryWrapper<InboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderDetail::getInboundOrderId, existingOrder.getId());
        inboundOrderDetailMapper.delete(wrapper);

        // 保存新的明细
        saveOrderDetails(existingOrder, dto.getDetails());

        log.info("更新入库单成功，入库单号：{}", existingOrder.getInboundOrderNo());
        return existingOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InboundOrder confirmInboundOrder(Long id) {
        InboundOrder inboundOrder = this.getById(id);
        if (inboundOrder == null) {
            throw new BusinessException(ResultCode.INBOUND_ORDER_NOT_FOUND);
        }

        // 只有待确认状态可以确认
        if (inboundOrder.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 更新状态为已确认
        inboundOrder.setStatus(1);
        inboundOrder.setReceiveTime(LocalDateTime.now());
        this.updateById(inboundOrder);

        log.info("确认入库单成功，入库单号：{}", inboundOrder.getInboundOrderNo());
        return inboundOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InboundOrder cancelInboundOrder(Long id) {
        InboundOrder inboundOrder = this.getById(id);
        if (inboundOrder == null) {
            throw new BusinessException(ResultCode.INBOUND_ORDER_NOT_FOUND);
        }

        // 只有待确认或已确认状态可以取消
        if (inboundOrder.getStatus() != 0 && inboundOrder.getStatus() != 1) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 更新状态为已取消
        inboundOrder.setStatus(4);
        this.updateById(inboundOrder);

        log.info("取消入库单成功，入库单号：{}", inboundOrder.getInboundOrderNo());
        return inboundOrder;
    }

    @Override
    public Page<InboundOrder> queryPage(Page<InboundOrder> page, String inboundOrderNo, String inboundType, Integer status) {
        LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(inboundOrderNo), InboundOrder::getInboundOrderNo, inboundOrderNo);
        wrapper.eq(StringUtils.hasText(inboundType), InboundOrder::getInboundType, inboundType);
        wrapper.eq(status != null, InboundOrder::getStatus, status);
        wrapper.orderByDesc(InboundOrder::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public InboundOrderDTO getDetailById(Long id) {
        InboundOrder inboundOrder = this.getById(id);
        if (inboundOrder == null) {
            throw new BusinessException(ResultCode.INBOUND_ORDER_NOT_FOUND);
        }

        InboundOrderDTO dto = new InboundOrderDTO();
        BeanUtils.copyProperties(inboundOrder, dto);

        // 获取明细
        List<InboundOrderDetail> details = getDetailsByOrderId(id);
        List<InboundOrderDetailDTO> detailDTOList = new ArrayList<>();
        for (InboundOrderDetail detail : details) {
            InboundOrderDetailDTO detailDTO = new InboundOrderDetailDTO();
            BeanUtils.copyProperties(detail, detailDTO);
            detailDTOList.add(detailDTO);
        }
        dto.setDetails(detailDTOList);

        return dto;
    }

    @Override
    public List<InboundOrderDetail> getDetailsByOrderId(Long orderId) {
        LambdaQueryWrapper<InboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderDetail::getInboundOrderId, orderId);
        return inboundOrderDetailMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InboundOrderDetail scanInbound(BarcodeRfidDTO dto) {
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

        // 如果指定了入库单，查找对应的明细
        InboundOrderDetail detail = null;
        if (dto.getOrderId() != null) {
            LambdaQueryWrapper<InboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(InboundOrderDetail::getInboundOrderId, dto.getOrderId());
            wrapper.eq(InboundOrderDetail::getProductId, product.getId());
            detail = inboundOrderDetailMapper.selectOne(wrapper);
        }

        if (detail == null) {
            // 查找该商品的待入库明细
            LambdaQueryWrapper<InboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(InboundOrderDetail::getProductId, product.getId());
            wrapper.in(InboundOrderDetail::getStatus, 0, 1); // 待入库或部分入库
            List<InboundOrderDetail> details = inboundOrderDetailMapper.selectList(wrapper);
            if (!CollectionUtils.isEmpty(details)) {
                detail = details.get(0);
            }
        }

        if (detail == null) {
            throw new BusinessException("该商品无待入库的入库明细");
        }

        // 更新实际数量
        int newActualQuantity = detail.getActualQuantity() + (dto.getQuantity() != null ? dto.getQuantity() : 1);
        if (newActualQuantity > detail.getPlanQuantity()) {
            throw new BusinessException("实际入库数量不能超过计划数量");
        }

        detail.setActualQuantity(newActualQuantity);
        if (newActualQuantity >= detail.getPlanQuantity()) {
            detail.setStatus(2); // 全部入库
        } else {
            detail.setStatus(1); // 部分入库
        }

        inboundOrderDetailMapper.updateById(detail);

        // 更新入库单状态
        updateInboundOrderStatus(detail.getInboundOrderId());

        log.info("条码识别入库成功，商品编码：{}，实际数量：{}", product.getProductCode(), detail.getActualQuantity());
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putaway(Long detailId, Long locationId, Integer quantity, String operator) {
        // 校验入库明细
        InboundOrderDetail detail = inboundOrderDetailMapper.selectById(detailId);
        if (detail == null) {
            throw new BusinessException("入库明细不存在");
        }

        // 校验库位
        Location location = locationMapper.selectById(locationId);
        if (location == null) {
            throw new BusinessException(ResultCode.LOCATION_NOT_FOUND);
        }

        // 校验数量
        int putawayQuantity = quantity != null ? quantity : (detail.getActualQuantity() - detail.getQuantity() != null ? detail.getQuantity() : 0);
        if (putawayQuantity <= 0) {
            putawayQuantity = detail.getActualQuantity();
        }

        // 检查库位容量
        if (location.getCurrentQuantity() + putawayQuantity > location.getMaxCapacity()) {
            throw new BusinessException(ResultCode.LOCATION_CAPACITY_NOT_ENOUGH);
        }

        // 创建上架记录
        InboundPutawayRecord record = new InboundPutawayRecord();
        record.setInboundOrderId(detail.getInboundOrderId());
        record.setInboundOrderNo(detail.getInboundOrderNo());
        record.setInboundDetailId(detailId);
        record.setProductId(detail.getProductId());
        record.setProductCode(detail.getProductCode());
        record.setBarcode(detail.getBarcode());
        record.setRfidTag(detail.getRfidTag());
        record.setLocationId(locationId);
        record.setLocationCode(location.getLocationCode());
        record.setQuantity(putawayQuantity);
        record.setOperator(operator);
        record.setOperationTime(LocalDateTime.now());
        inboundPutawayRecordMapper.insert(record);

        // 更新库存
        LambdaQueryWrapper<Inventory> inventoryWrapper = new LambdaQueryWrapper<>();
        inventoryWrapper.eq(Inventory::getProductId, detail.getProductId());
        inventoryWrapper.eq(Inventory::getLocationId, locationId);
        Inventory existingInventory = inventoryMapper.selectOne(inventoryWrapper);

        if (existingInventory != null) {
            // 更新现有库存
            existingInventory.setQuantity(existingInventory.getQuantity() + putawayQuantity);
            existingInventory.setAvailableQuantity(existingInventory.getAvailableQuantity() + putawayQuantity);
            existingInventory.setLastInboundTime(LocalDateTime.now());
            if (detail.getUnitPrice() != null) {
                existingInventory.setTotalAmount(existingInventory.getTotalAmount().add(
                        detail.getUnitPrice().multiply(new BigDecimal(putawayQuantity))
                ));
            }
            inventoryMapper.updateById(existingInventory);
        } else {
            // 创建新库存
            Inventory newInventory = new Inventory();
            newInventory.setProductId(detail.getProductId());
            newInventory.setProductCode(detail.getProductCode());
            newInventory.setProductName(detail.getProductName());
            newInventory.setSpecification(detail.getSpecification());
            newInventory.setUnit(detail.getUnit());
            newInventory.setBarcode(detail.getBarcode());
            newInventory.setRfidTag(detail.getRfidTag());
            newInventory.setWarehouseId(location.getWarehouseId());
            newInventory.setWarehouseCode(location.getWarehouseCode());
            newInventory.setLocationId(locationId);
            newInventory.setLocationCode(location.getLocationCode());
            newInventory.setQuantity(putawayQuantity);
            newInventory.setAvailableQuantity(putawayQuantity);
            newInventory.setLockedQuantity(0);
            newInventory.setUnitPrice(detail.getUnitPrice() != null ? detail.getUnitPrice() : BigDecimal.ZERO);
            newInventory.setTotalAmount(detail.getUnitPrice() != null ?
                    detail.getUnitPrice().multiply(new BigDecimal(putawayQuantity)) : BigDecimal.ZERO);
            newInventory.setLastInboundTime(LocalDateTime.now());
            inventoryMapper.insert(newInventory);
        }

        // 更新库位当前数量
        location.setCurrentQuantity(location.getCurrentQuantity() + putawayQuantity);
        location.setStatus(location.getCurrentQuantity() > 0 ? 2 : 1); // 2:占用, 1:空闲
        locationMapper.updateById(location);

        log.info("上架成功，库位编码：{}，数量：{}", location.getLocationCode(), putawayQuantity);
    }

    /**
     * 保存入库单明细
     */
    private void saveOrderDetails(InboundOrder inboundOrder, List<InboundOrderDetailDTO> detailDTOList) {
        for (InboundOrderDetailDTO detailDTO : detailDTOList) {
            // 校验商品
            Product product = productMapper.selectById(detailDTO.getProductId());
            if (product == null) {
                throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
            }

            InboundOrderDetail detail = new InboundOrderDetail();
            BeanUtils.copyProperties(detailDTO, detail);
            detail.setInboundOrderId(inboundOrder.getId());
            detail.setInboundOrderNo(inboundOrder.getInboundOrderNo());
            detail.setProductCode(product.getProductCode());
            detail.setProductName(product.getProductName());
            detail.setSpecification(product.getSpecification());
            detail.setUnit(product.getUnit());
            detail.setBarcode(product.getBarcode());
            detail.setRfidTag(product.getRfidTag());
            detail.setActualQuantity(0);
            detail.setStatus(0); // 待入库

            // 计算金额
            if (detail.getUnitPrice() != null && detail.getPlanQuantity() != null) {
                detail.setTotalAmount(detail.getUnitPrice().multiply(new BigDecimal(detail.getPlanQuantity())));
            }

            inboundOrderDetailMapper.insert(detail);
        }
    }

    /**
     * 更新入库单状态
     */
    private void updateInboundOrderStatus(Long orderId) {
        List<InboundOrderDetail> details = getDetailsByOrderId(orderId);
        if (CollectionUtils.isEmpty(details)) {
            return;
        }

        boolean allComplete = true;
        boolean anyComplete = false;
        for (InboundOrderDetail detail : details) {
            if (detail.getStatus() == 0) {
                allComplete = false;
            } else {
                anyComplete = true;
            }
            if (detail.getStatus() != 2) {
                allComplete = false;
            }
        }

        InboundOrder order = this.getById(orderId);
        if (allComplete) {
            order.setStatus(3); // 全部入库
        } else if (anyComplete) {
            order.setStatus(2); // 部分入库
        }

        // 重新计算实际总数量和总金额
        int totalActualQuantity = 0;
        BigDecimal totalActualAmount = BigDecimal.ZERO;
        for (InboundOrderDetail detail : details) {
            totalActualQuantity += detail.getActualQuantity();
            if (detail.getUnitPrice() != null && detail.getActualQuantity() != null) {
                totalActualAmount = totalActualAmount.add(detail.getUnitPrice().multiply(new BigDecimal(detail.getActualQuantity())));
            }
        }
        // 这里可以根据实际需求更新总数量和总金额

        this.updateById(order);
    }
}

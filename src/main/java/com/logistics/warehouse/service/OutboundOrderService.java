package com.logistics.warehouse.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.logistics.warehouse.dto.BarcodeRfidDTO;
import com.logistics.warehouse.dto.OutboundOrderDTO;
import com.logistics.warehouse.entity.OutboundOrder;
import com.logistics.warehouse.entity.OutboundOrderDetail;

import java.util.List;

/**
 * 出库单服务接口
 */
public interface OutboundOrderService extends IService<OutboundOrder> {

    /**
     * 创建出库单
     */
    OutboundOrder createOutboundOrder(OutboundOrderDTO dto);

    /**
     * 更新出库单
     */
    OutboundOrder updateOutboundOrder(OutboundOrderDTO dto);

    /**
     * 确认出库单（锁定库存）
     */
    OutboundOrder confirmOutboundOrder(Long id);

    /**
     * 取消出库单
     */
    OutboundOrder cancelOutboundOrder(Long id);

    /**
     * 分页查询出库单
     */
    Page<OutboundOrder> queryPage(Page<OutboundOrder> page, String outboundOrderNo, String outboundType, Integer status);

    /**
     * 获取出库单详情
     */
    OutboundOrderDTO getDetailById(Long id);

    /**
     * 根据出库单ID获取明细
     */
    List<OutboundOrderDetail> getDetailsByOrderId(Long orderId);

    /**
     * 条码/RFID识别出库
     */
    OutboundOrderDetail scanOutbound(BarcodeRfidDTO dto);

    /**
     * 拣货操作
     */
    void picking(Long detailId, Long locationId, Integer quantity, String operator);

    /**
     * 复核出库
     */
    void review(Long orderId, String operator);
}

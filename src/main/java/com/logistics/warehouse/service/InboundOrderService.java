package com.logistics.warehouse.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.logistics.warehouse.dto.BarcodeRfidDTO;
import com.logistics.warehouse.dto.InboundOrderDTO;
import com.logistics.warehouse.entity.InboundOrder;
import com.logistics.warehouse.entity.InboundOrderDetail;

import java.util.List;

/**
 * 入库单服务接口
 */
public interface InboundOrderService extends IService<InboundOrder> {

    /**
     * 创建入库单
     */
    InboundOrder createInboundOrder(InboundOrderDTO dto);

    /**
     * 更新入库单
     */
    InboundOrder updateInboundOrder(InboundOrderDTO dto);

    /**
     * 确认入库单
     */
    InboundOrder confirmInboundOrder(Long id);

    /**
     * 取消入库单
     */
    InboundOrder cancelInboundOrder(Long id);

    /**
     * 分页查询入库单
     */
    Page<InboundOrder> queryPage(Page<InboundOrder> page, String inboundOrderNo, String inboundType, Integer status);

    /**
     * 获取入库单详情
     */
    InboundOrderDTO getDetailById(Long id);

    /**
     * 根据入库单ID获取明细
     */
    List<InboundOrderDetail> getDetailsByOrderId(Long orderId);

    /**
     * 条码/RFID识别入库
     */
    InboundOrderDetail scanInbound(BarcodeRfidDTO dto);

    /**
     * 上架操作
     */
    void putaway(Long detailId, Long locationId, Integer quantity, String operator);
}

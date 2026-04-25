package com.logistics.warehouse.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.logistics.warehouse.dto.PathPlanDTO;
import com.logistics.warehouse.entity.PathPlanTask;
import com.logistics.warehouse.util.PathResult;

import java.util.List;

/**
 * 路径规划服务接口
 */
public interface PathPlanService extends IService<PathPlanTask> {

    /**
     * 执行路径规划
     */
    PathResult planPath(PathPlanDTO dto);

    /**
     * 创建并执行路径规划任务
     */
    PathPlanTask createAndPlan(PathPlanDTO dto);

    /**
     * 根据出库单规划拣货路径
     */
    PathResult planPickingPathByOutboundOrder(Long outboundOrderId);

    /**
     * 根据入库单规划上架路径
     */
    PathResult planPutawayPathByInboundOrder(Long inboundOrderId);

    /**
     * 分页查询路径规划任务
     */
    Page<PathPlanTask> queryPage(Page<PathPlanTask> page, Long warehouseId, String taskType, Integer status);

    /**
     * 获取任务详情
     */
    PathPlanTask getDetailById(Long id);

    /**
     * 解析路径结果
     */
    PathResult parsePathResult(PathPlanTask task);

    /**
     * 获取库位节点列表
     */
    List<com.logistics.warehouse.util.PathNode> getLocationNodes(Long warehouseId, List<Long> locationIds);
}

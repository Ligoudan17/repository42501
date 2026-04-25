package com.logistics.warehouse.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.logistics.warehouse.common.ResultCode;
import com.logistics.warehouse.dto.PathPlanDTO;
import com.logistics.warehouse.entity.*;
import com.logistics.warehouse.exception.BusinessException;
import com.logistics.warehouse.mapper.*;
import com.logistics.warehouse.service.PathPlanService;
import com.logistics.warehouse.util.PathNode;
import com.logistics.warehouse.util.PathPlanningUtil;
import com.logistics.warehouse.util.PathResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 路径规划服务实现类
 */
@Slf4j
@Service
public class PathPlanServiceImpl extends ServiceImpl<PathPlanTaskMapper, PathPlanTask> implements PathPlanService {

    @Resource
    private LocationMapper locationMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private InboundOrderMapper inboundOrderMapper;

    @Resource
    private InboundOrderDetailMapper inboundOrderDetailMapper;

    @Resource
    private OutboundOrderMapper outboundOrderMapper;

    @Resource
    private OutboundOrderDetailMapper outboundOrderDetailMapper;

    /**
     * 生成任务编号
     */
    private String generateTaskNo() {
        return "PP" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_MS_PATTERN) + IdUtil.randomUUID().substring(0, 4).toUpperCase();
    }

    @Override
    public PathResult planPath(PathPlanDTO dto) {
        // 校验仓库
        Warehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException(ResultCode.WAREHOUSE_NOT_FOUND);
        }

        // 获取库位节点
        List<PathNode> nodes = getLocationNodes(dto.getWarehouseId(), dto.getTargetLocationIds());
        if (CollectionUtils.isEmpty(nodes)) {
            throw new BusinessException("未找到有效的库位信息");
        }

        // 获取起始位置
        PathNode startNode = null;
        if (dto.getStartLocationId() != null) {
            Location startLocation = locationMapper.selectById(dto.getStartLocationId());
            if (startLocation != null) {
                startNode = new PathNode(
                        startLocation.getId(),
                        startLocation.getLocationCode(),
                        startLocation.getXCoordinate() != null ? startLocation.getXCoordinate() : 0,
                        startLocation.getYCoordinate() != null ? startLocation.getYCoordinate() : 0
                );
            }
        }

        // 执行路径规划
        PathResult result = PathPlanningUtil.planPickingPath(nodes, startNode);

        log.info("路径规划完成，总距离：{}米，预计时间：{}分钟", 
                result.getTotalDistance(), result.getEstimatedTime());

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PathPlanTask createAndPlan(PathPlanDTO dto) {
        // 执行路径规划
        PathResult pathResult = planPath(dto);

        // 创建任务记录
        PathPlanTask task = new PathPlanTask();
        task.setTaskNo(generateTaskNo());
        task.setTaskType(dto.getTaskType());
        task.setWarehouseId(dto.getWarehouseId());
        
        // 获取仓库编码
        Warehouse warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse != null) {
            task.setWarehouseCode(warehouse.getWarehouseCode());
        }

        task.setOrderId(dto.getOrderId());
        task.setOrderNo(dto.getOrderNo());
        task.setStartLocationId(dto.getStartLocationId());
        
        if (dto.getStartLocationId() != null) {
            Location startLocation = locationMapper.selectById(dto.getStartLocationId());
            if (startLocation != null) {
                task.setStartLocationCode(startLocation.getLocationCode());
            }
        }

        // 保存目标库位列表
        task.setTargetLocations(JSON.toJSONString(dto.getTargetLocationIds()));
        
        // 保存路径结果
        task.setPathResult(JSON.toJSONString(pathResult));
        task.setTotalDistance((int) pathResult.getTotalDistance());
        task.setEstimatedTime(pathResult.getEstimatedTime());
        task.setStatus(2); // 已完成
        task.setOperator(dto.getOperator());
        task.setRemark(dto.getRemark());

        this.save(task);

        log.info("创建路径规划任务成功，任务编号：{}", task.getTaskNo());
        return task;
    }

    @Override
    public PathResult planPickingPathByOutboundOrder(Long outboundOrderId) {
        // 校验出库单
        OutboundOrder outboundOrder = outboundOrderMapper.selectById(outboundOrderId);
        if (outboundOrder == null) {
            throw new BusinessException(ResultCode.OUTBOUND_ORDER_NOT_FOUND);
        }

        // 获取出库单明细
        LambdaQueryWrapper<OutboundOrderDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(OutboundOrderDetail::getOutboundOrderId, outboundOrderId);
        detailWrapper.ne(OutboundOrderDetail::getStatus, 2); // 排除已完成的
        List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectList(detailWrapper);

        if (CollectionUtils.isEmpty(details)) {
            throw new BusinessException("该出库单无待拣货明细");
        }

        // 收集需要访问的库位ID
        List<Long> locationIds = new ArrayList<>();
        for (OutboundOrderDetail detail : details) {
            if (detail.getLocationId() != null && !locationIds.contains(detail.getLocationId())) {
                locationIds.add(detail.getLocationId());
            }
        }

        // 如果明细中没有指定库位，根据商品查询库存所在库位
        if (CollectionUtils.isEmpty(locationIds)) {
            // 这里可以根据商品查询库存，找到合适的库位
            // 简化处理，抛出异常
            throw new BusinessException("出库单明细未指定库位，无法规划路径");
        }

        // 构建路径规划DTO
        PathPlanDTO dto = new PathPlanDTO();
        dto.setTaskType("PICKING");
        dto.setWarehouseId(outboundOrder.getWarehouseId());
        dto.setOrderId(outboundOrderId);
        dto.setOrderNo(outboundOrder.getOutboundOrderNo());
        dto.setTargetLocationIds(locationIds);

        // 执行路径规划
        return planPath(dto);
    }

    @Override
    public PathResult planPutawayPathByInboundOrder(Long inboundOrderId) {
        // 校验入库单
        InboundOrder inboundOrder = inboundOrderMapper.selectById(inboundOrderId);
        if (inboundOrder == null) {
            throw new BusinessException(ResultCode.INBOUND_ORDER_NOT_FOUND);
        }

        // 获取入库单明细
        LambdaQueryWrapper<InboundOrderDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(InboundOrderDetail::getInboundOrderId, inboundOrderId);
        detailWrapper.ne(InboundOrderDetail::getStatus, 2); // 排除已完成的
        List<InboundOrderDetail> details = inboundOrderDetailMapper.selectList(detailWrapper);

        if (CollectionUtils.isEmpty(details)) {
            throw new BusinessException("该入库单无待上架明细");
        }

        // 收集需要访问的库位ID
        List<Long> locationIds = new ArrayList<>();
        for (InboundOrderDetail detail : details) {
            if (detail.getLocationId() != null && !locationIds.contains(detail.getLocationId())) {
                locationIds.add(detail.getLocationId());
            }
        }

        // 如果明细中没有指定库位，查询可用库位
        if (CollectionUtils.isEmpty(locationIds)) {
            // 查询该仓库的空闲库位
            LambdaQueryWrapper<Location> locationWrapper = new LambdaQueryWrapper<>();
            locationWrapper.eq(Location::getWarehouseId, inboundOrder.getWarehouseId());
            locationWrapper.eq(Location::getStatus, 1); // 空闲
            locationWrapper.orderByAsc(Location::getXCoordinate, Location::getYCoordinate);
            List<Location> availableLocations = locationMapper.selectList(locationWrapper);

            if (CollectionUtils.isEmpty(availableLocations)) {
                throw new BusinessException("仓库无可用库位");
            }

            // 取前N个库位，N等于明细数量
            int count = Math.min(details.size(), availableLocations.size());
            for (int i = 0; i < count; i++) {
                locationIds.add(availableLocations.get(i).getId());
            }
        }

        // 构建路径规划DTO
        PathPlanDTO dto = new PathPlanDTO();
        dto.setTaskType("PICKUP");
        dto.setWarehouseId(inboundOrder.getWarehouseId());
        dto.setOrderId(inboundOrderId);
        dto.setOrderNo(inboundOrder.getInboundOrderNo());
        dto.setTargetLocationIds(locationIds);

        // 执行路径规划
        return planPath(dto);
    }

    @Override
    public Page<PathPlanTask> queryPage(Page<PathPlanTask> page, Long warehouseId, String taskType, Integer status) {
        LambdaQueryWrapper<PathPlanTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(warehouseId != null, PathPlanTask::getWarehouseId, warehouseId);
        wrapper.eq(StringUtils.hasText(taskType), PathPlanTask::getTaskType, taskType);
        wrapper.eq(status != null, PathPlanTask::getStatus, status);
        wrapper.orderByDesc(PathPlanTask::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public PathPlanTask getDetailById(Long id) {
        PathPlanTask task = this.getById(id);
        if (task == null) {
            throw new BusinessException("路径规划任务不存在");
        }
        return task;
    }

    @Override
    public PathResult parsePathResult(PathPlanTask task) {
        if (task == null || !StringUtils.hasText(task.getPathResult())) {
            return new PathResult();
        }
        try {
            return JSON.parseObject(task.getPathResult(), PathResult.class);
        } catch (Exception e) {
            log.error("解析路径结果失败", e);
            return new PathResult();
        }
    }

    @Override
    public List<PathNode> getLocationNodes(Long warehouseId, List<Long> locationIds) {
        if (CollectionUtils.isEmpty(locationIds)) {
            return new ArrayList<>();
        }

        // 查询库位信息
        LambdaQueryWrapper<Location> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Location::getWarehouseId, warehouseId);
        wrapper.in(Location::getId, locationIds);
        List<Location> locations = locationMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(locations)) {
            return new ArrayList<>();
        }

        // 转换为路径节点
        return locations.stream().map(loc -> new PathNode(
                loc.getId(),
                loc.getLocationCode(),
                loc.getXCoordinate() != null ? loc.getXCoordinate() : 0,
                loc.getYCoordinate() != null ? loc.getYCoordinate() : 0
        )).collect(Collectors.toList());
    }
}

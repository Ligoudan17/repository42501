package com.logistics.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.warehouse.common.Result;
import com.logistics.warehouse.dto.PathPlanDTO;
import com.logistics.warehouse.entity.PathPlanTask;
import com.logistics.warehouse.service.PathPlanService;
import com.logistics.warehouse.util.PathResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 路径规划控制器
 */
@Api(tags = "路径优化接口")
@RestController
@RequestMapping("/path-plan")
public class PathPlanController {

    @Resource
    private PathPlanService pathPlanService;

    /**
     * 执行路径规划
     */
    @ApiOperation("执行路径规划")
    @PostMapping("/plan")
    public Result<PathResult> planPath(@Validated @RequestBody PathPlanDTO dto) {
        PathResult result = pathPlanService.planPath(dto);
        return Result.success(result);
    }

    /**
     * 创建并执行路径规划任务
     */
    @ApiOperation("创建并执行路径规划任务")
    @PostMapping("/create")
    public Result<PathPlanTask> createAndPlan(@Validated @RequestBody PathPlanDTO dto) {
        PathPlanTask task = pathPlanService.createAndPlan(dto);
        return Result.success(task);
    }

    /**
     * 根据出库单规划拣货路径
     */
    @ApiOperation("根据出库单规划拣货路径")
    @PostMapping("/picking/{outboundOrderId}")
    public Result<PathResult> planPickingPathByOutboundOrder(
            @ApiParam(value = "出库单ID", required = true) @PathVariable Long outboundOrderId) {
        PathResult result = pathPlanService.planPickingPathByOutboundOrder(outboundOrderId);
        return Result.success(result);
    }

    /**
     * 根据入库单规划上架路径
     */
    @ApiOperation("根据入库单规划上架路径")
    @PostMapping("/putaway/{inboundOrderId}")
    public Result<PathResult> planPutawayPathByInboundOrder(
            @ApiParam(value = "入库单ID", required = true) @PathVariable Long inboundOrderId) {
        PathResult result = pathPlanService.planPutawayPathByInboundOrder(inboundOrderId);
        return Result.success(result);
    }

    /**
     * 分页查询路径规划任务
     */
    @ApiOperation("分页查询路径规划任务")
    @GetMapping("/page")
    public Result<Page<PathPlanTask>> queryPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId,
            @ApiParam("任务类型(PICKING:拣货,PICKUP:上架)") @RequestParam(required = false) String taskType,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<PathPlanTask> page = new Page<>(current, size);
        Page<PathPlanTask> result = pathPlanService.queryPage(page, warehouseId, taskType, status);
        return Result.success(result);
    }

    /**
     * 获取任务详情
     */
    @ApiOperation("获取路径规划任务详情")
    @GetMapping("/detail/{id}")
    public Result<PathPlanTask> getDetailById(
            @ApiParam(value = "任务ID", required = true) @PathVariable Long id) {
        PathPlanTask task = pathPlanService.getDetailById(id);
        return Result.success(task);
    }

    /**
     * 解析任务路径结果
     */
    @ApiOperation("解析任务路径结果")
    @GetMapping("/parse/{id}")
    public Result<PathResult> parsePathResult(
            @ApiParam(value = "任务ID", required = true) @PathVariable Long id) {
        PathPlanTask task = pathPlanService.getDetailById(id);
        PathResult result = pathPlanService.parsePathResult(task);
        return Result.success(result);
    }
}

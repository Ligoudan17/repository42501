package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.PathPlanTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 路径规划任务Mapper接口
 */
@Mapper
public interface PathPlanTaskMapper extends BaseMapper<PathPlanTask> {
}

package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.Location;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库位Mapper接口
 */
@Mapper
public interface LocationMapper extends BaseMapper<Location> {
}

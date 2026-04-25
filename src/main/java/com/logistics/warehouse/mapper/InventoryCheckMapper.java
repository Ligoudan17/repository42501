package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.InventoryCheck;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存盘点Mapper接口
 */
@Mapper
public interface InventoryCheckMapper extends BaseMapper<InventoryCheck> {
}

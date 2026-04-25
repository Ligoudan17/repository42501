package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.InventoryCheckDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存盘点明细Mapper接口
 */
@Mapper
public interface InventoryCheckDetailMapper extends BaseMapper<InventoryCheckDetail> {
}

package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.InventoryAlertRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存预警记录Mapper接口
 */
@Mapper
public interface InventoryAlertRecordMapper extends BaseMapper<InventoryAlertRecord> {
}

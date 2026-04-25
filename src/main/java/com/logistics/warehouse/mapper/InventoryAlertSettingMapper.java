package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.InventoryAlertSetting;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存预警设置Mapper接口
 */
@Mapper
public interface InventoryAlertSettingMapper extends BaseMapper<InventoryAlertSetting> {
}

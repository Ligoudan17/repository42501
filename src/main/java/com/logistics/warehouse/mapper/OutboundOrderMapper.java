package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.OutboundOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 出库单Mapper接口
 */
@Mapper
public interface OutboundOrderMapper extends BaseMapper<OutboundOrder> {
}

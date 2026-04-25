package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.InboundOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 入库单Mapper接口
 */
@Mapper
public interface InboundOrderMapper extends BaseMapper<InboundOrder> {
}

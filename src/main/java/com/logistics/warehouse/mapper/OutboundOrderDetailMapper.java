package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.OutboundOrderDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 出库单明细Mapper接口
 */
@Mapper
public interface OutboundOrderDetailMapper extends BaseMapper<OutboundOrderDetail> {
}

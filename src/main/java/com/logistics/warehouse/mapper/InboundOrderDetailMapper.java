package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.InboundOrderDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 入库单明细Mapper接口
 */
@Mapper
public interface InboundOrderDetailMapper extends BaseMapper<InboundOrderDetail> {
}

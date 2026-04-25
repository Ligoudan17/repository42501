package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.OutboundPickingRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 出库拣货记录Mapper接口
 */
@Mapper
public interface OutboundPickingRecordMapper extends BaseMapper<OutboundPickingRecord> {
}

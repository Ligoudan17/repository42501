package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.InboundPutawayRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 入库上架记录Mapper接口
 */
@Mapper
public interface InboundPutawayRecordMapper extends BaseMapper<InboundPutawayRecord> {
}

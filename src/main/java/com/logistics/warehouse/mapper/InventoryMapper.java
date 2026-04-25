package com.logistics.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.warehouse.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 库存Mapper接口
 */
@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    /**
     * 使用数据库聚合查询计算商品在指定仓库的总库存数量
     * 使用数据库聚合查询可以确保数据一致性，避免并发问题
     *
     * @param productId 商品ID
     * @param warehouseId 仓库ID
     * @return 总库存数量
     */
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM inventory " +
            "WHERE product_id = #{productId} AND warehouse_id = #{warehouseId} AND is_deleted = 0")
    int selectTotalQuantityByProductAndWarehouse(
            @Param("productId") Long productId,
            @Param("warehouseId") Long warehouseId);

    /**
     * 使用数据库聚合查询计算商品在指定仓库的可用库存数量
     *
     * @param productId 商品ID
     * @param warehouseId 仓库ID
     * @return 可用库存数量
     */
    @Select("SELECT COALESCE(SUM(available_quantity), 0) FROM inventory " +
            "WHERE product_id = #{productId} AND warehouse_id = #{warehouseId} AND is_deleted = 0")
    int selectAvailableQuantityByProductAndWarehouse(
            @Param("productId") Long productId,
            @Param("warehouseId") Long warehouseId);

    /**
     * 统计指定仓库的库存记录数量
     *
     * @param warehouseId 仓库ID
     * @return 库存记录数量
     */
    @Select("SELECT COUNT(*) FROM inventory WHERE warehouse_id = #{warehouseId} AND is_deleted = 0")
    int selectCountByWarehouse(@Param("warehouseId") Long warehouseId);
}

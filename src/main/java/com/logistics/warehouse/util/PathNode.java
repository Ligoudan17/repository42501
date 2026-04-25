package com.logistics.warehouse.util;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 路径节点类
 */
@Data
@EqualsAndHashCode(of = {"id"})
public class PathNode {

    private Long id;
    private String code;
    private int x;
    private int y;

    // 用于Dijkstra算法
    private double distance = Double.MAX_VALUE;
    private boolean visited = false;
    private PathNode previous = null;

    public PathNode() {
    }

    public PathNode(Long id, String code, int x, int y) {
        this.id = id;
        this.code = code;
        this.x = x;
        this.y = y;
    }

    /**
     * 计算到另一个节点的曼哈顿距离
     */
    public double distanceTo(PathNode other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }

    /**
     * 计算到另一个节点的欧几里得距离
     */
    public double euclideanDistanceTo(PathNode other) {
        return Math.sqrt(Math.pow(this.x - other.x, 2) + Math.pow(this.y - other.y, 2));
    }
}

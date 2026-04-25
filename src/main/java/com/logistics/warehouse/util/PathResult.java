package com.logistics.warehouse.util;

import lombok.Data;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 路径规划结果类
 */
@Data
public class PathResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<PathNode> path;
    private double totalDistance;
    private int estimatedTime; // 预估时间（分钟）
    private List<String> locationCodes; // 路径上的库位编码列表

    public PathResult() {
        this.path = new ArrayList<>();
        this.locationCodes = new ArrayList<>();
    }

    public PathResult(List<PathNode> path, double totalDistance) {
        this.path = path;
        this.totalDistance = totalDistance;
        this.locationCodes = new ArrayList<>();
        for (PathNode node : path) {
            this.locationCodes.add(node.getCode());
        }
        // 预估时间：假设每米需要1秒，加上每个库位停留10秒
        this.estimatedTime = (int) (totalDistance / 60.0 + path.size() * 10.0 / 60.0) + 1;
    }

    /**
     * 获取路径上的库位ID列表
     */
    public List<Long> getLocationIds() {
        List<Long> ids = new ArrayList<>();
        for (PathNode node : path) {
            ids.add(node.getId());
        }
        return ids;
    }
}

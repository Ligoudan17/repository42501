package com.logistics.warehouse.util;

import java.util.*;

/**
 * 路径规划工具类
 * 实现Dijkstra算法和TSP贪心算法
 */
public class PathPlanningUtil {

    /**
     * Dijkstra算法：计算从起点到所有其他点的最短路径
     * @param nodes 所有节点
     * @param start 起点
     * @return 起点到各节点的最短路径
     */
    public static Map<PathNode, List<PathNode>> dijkstra(List<PathNode> nodes, PathNode start) {
        // 重置所有节点
        for (PathNode node : nodes) {
            node.setDistance(Double.MAX_VALUE);
            node.setVisited(false);
            node.setPrevious(null);
        }

        start.setDistance(0);
        PriorityQueue<PathNode> queue = new PriorityQueue<>(
                Comparator.comparingDouble(PathNode::getDistance));
        queue.offer(start);

        while (!queue.isEmpty()) {
            PathNode current = queue.poll();
            if (current.isVisited()) continue;
            current.setVisited(true);

            // 遍历所有其他节点
            for (PathNode neighbor : nodes) {
                if (neighbor.isVisited() || neighbor.equals(current)) continue;

                double newDistance = current.getDistance() + current.distanceTo(neighbor);
                if (newDistance < neighbor.getDistance()) {
                    neighbor.setDistance(newDistance);
                    neighbor.setPrevious(current);
                    queue.offer(neighbor);
                }
            }
        }

        // 构建路径
        Map<PathNode, List<PathNode>> paths = new HashMap<>();
        for (PathNode node : nodes) {
            if (node.equals(start)) continue;
            List<PathNode> path = new ArrayList<>();
            PathNode current = node;
            while (current != null) {
                path.add(0, current);
                current = current.getPrevious();
            }
            paths.put(node, path);
        }

        return paths;
    }

    /**
     * TSP贪心算法：求解多目标点的最短路径
     * 从起点出发，依次访问最近的未访问点
     * @param nodes 所有节点（包括起点）
     * @param startIndex 起点索引
     * @return 路径结果
     */
    public static PathResult tspGreedy(List<PathNode> nodes, int startIndex) {
        if (nodes == null || nodes.isEmpty()) {
            return new PathResult();
        }
        if (startIndex < 0 || startIndex >= nodes.size()) {
            startIndex = 0;
        }

        List<PathNode> path = new ArrayList<>();
        Set<PathNode> visited = new HashSet<>();
        double totalDistance = 0;

        PathNode current = nodes.get(startIndex);
        path.add(current);
        visited.add(current);

        while (visited.size() < nodes.size()) {
            PathNode nearest = null;
            double minDistance = Double.MAX_VALUE;

            // 找到最近的未访问节点
            for (PathNode node : nodes) {
                if (visited.contains(node)) continue;
                double distance = current.distanceTo(node);
                if (distance < minDistance) {
                    minDistance = distance;
                    nearest = node;
                }
            }

            if (nearest != null) {
                path.add(nearest);
                visited.add(nearest);
                totalDistance += minDistance;
                current = nearest;
            }
        }

        return new PathResult(path, totalDistance);
    }

    /**
     * TSP贪心算法（带路径优化）
     * 使用2-opt算法优化贪心算法的结果
     * @param nodes 所有节点
     * @param startIndex 起点索引
     * @return 路径结果
     */
    public static PathResult tspGreedyWith2Opt(List<PathNode> nodes, int startIndex) {
        // 先使用贪心算法得到初始路径
        PathResult initialResult = tspGreedy(nodes, startIndex);
        if (initialResult.getPath().size() <= 2) {
            return initialResult;
        }

        List<PathNode> path = new ArrayList<>(initialResult.getPath());
        double bestDistance = initialResult.getTotalDistance();
        boolean improved = true;

        // 2-opt优化
        while (improved) {
            improved = false;
            for (int i = 1; i < path.size() - 2; i++) {
                for (int j = i + 1; j < path.size() - 1; j++) {
                    // 计算交换后的距离变化
                    double currentDistance = path.get(i - 1).distanceTo(path.get(i)) 
                            + path.get(j).distanceTo(path.get(j + 1));
                    double newDistance = path.get(i - 1).distanceTo(path.get(j)) 
                            + path.get(i).distanceTo(path.get(j + 1));

                    if (newDistance < currentDistance) {
                        // 交换路径段
                        reversePath(path, i, j);
                        bestDistance -= (currentDistance - newDistance);
                        improved = true;
                    }
                }
            }
        }

        return new PathResult(path, bestDistance);
    }

    /**
     * 反转路径中的一段
     */
    private static void reversePath(List<PathNode> path, int start, int end) {
        while (start < end) {
            PathNode temp = path.get(start);
            path.set(start, path.get(end));
            path.set(end, temp);
            start++;
            end--;
        }
    }

    /**
     * 计算路径总距离
     */
    public static double calculateTotalDistance(List<PathNode> path) {
        if (path == null || path.size() < 2) {
            return 0;
        }
        double total = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            total += path.get(i).distanceTo(path.get(i + 1));
        }
        return total;
    }

    /**
     * 规划拣货路径
     * @param locations 需要访问的库位节点列表
     * @param startLocation 起始位置（可以是null，表示从列表中的第一个开始）
     * @return 路径结果
     */
    public static PathResult planPickingPath(List<PathNode> locations, PathNode startLocation) {
        if (locations == null || locations.isEmpty()) {
            return new PathResult();
        }

        List<PathNode> nodes = new ArrayList<>(locations);
        int startIndex = 0;

        // 如果指定了起始位置，找到其索引
        if (startLocation != null) {
            for (int i = 0; i < nodes.size(); i++) {
                if (nodes.get(i).getId().equals(startLocation.getId())) {
                    startIndex = i;
                    break;
                }
            }
            // 如果起始位置不在列表中，添加到列表开头
            if (startIndex == 0 && !nodes.contains(startLocation)) {
                nodes.add(0, startLocation);
                startIndex = 0;
            }
        }

        // 使用TSP贪心算法规划路径
        return tspGreedyWith2Opt(nodes, startIndex);
    }
}

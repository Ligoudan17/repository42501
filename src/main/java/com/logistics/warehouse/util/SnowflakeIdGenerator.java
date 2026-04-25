package com.logistics.warehouse.util;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.NetworkInterface;

/**
 * 雪花算法ID生成器
 * 基于Twitter的Snowflake算法实现
 * 优点：
 * 1. 分布式环境下唯一
 * 2. 有序递增，适合数据库索引
 * 3. 不依赖数据库，性能高
 * 4. 带时间戳，可反解析生成时间
 *
 * ID结构（64位）：
 * 1位符号位（始终为0）
 * 41位时间戳（毫秒级，可使用约69年）
 * 10位工作机器ID（最多支持1024个节点）
 * 12位序列号（每毫秒最多生成4096个ID）
 */
public class SnowflakeIdGenerator {

    // ==============================常量==============================
    /** 起始时间戳 (2020-01-01 00:00:00) */
    private static final long START_TIMESTAMP = 1577808000000L;

    /** 工作机器ID所占的位数 */
    private static final long WORKER_ID_BITS = 5L;

    /** 数据标识ID所占的位数 */
    private static final long DATACENTER_ID_BITS = 5L;

    /** 支持的最大工作机器ID，结果是31 */
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);

    /** 支持的最大数据标识ID，结果是31 */
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);

    /** 序列号在ID中所占的位数 */
    private static final long SEQUENCE_BITS = 12L;

    /** 工作机器ID向左移12位 */
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;

    /** 数据标识ID向左移17位(12+5) */
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;

    /** 时间截向左移22位(5+5+12) */
    private static final long TIMESTAMP_LEFT_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;

    /** 生成序列号的掩码，这里为4095 (0b111111111111=0xfff=4095) */
    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

    // ==============================字段==============================
    /** 工作机器ID(0~31) */
    private final long workerId;

    /** 数据标识ID(0~31) */
    private final long datacenterId;

    /** 毫秒内序列号(0~4095) */
    private long sequence = 0L;

    /** 上次生成ID的时间戳 */
    private long lastTimestamp = -1L;

    // ==============================单例==============================
    private static volatile SnowflakeIdGenerator INSTANCE;

    public static SnowflakeIdGenerator getInstance() {
        if (INSTANCE == null) {
            synchronized (SnowflakeIdGenerator.class) {
                if (INSTANCE == null) {
                    INSTANCE = new SnowflakeIdGenerator();
                }
            }
        }
        return INSTANCE;
    }

    // ==============================构造方法==============================
    /**
     * 默认构造方法，自动获取workerId和datacenterId
     */
    private SnowflakeIdGenerator() {
        this.datacenterId = getDatacenterId(MAX_DATACENTER_ID);
        this.workerId = getMaxWorkerId(datacenterId, MAX_WORKER_ID);
    }

    /**
     * 构造方法
     * @param workerId 工作ID (0~31)
     * @param datacenterId 数据中心ID (0~31)
     */
    public SnowflakeIdGenerator(long workerId, long datacenterId) {
        if (workerId > MAX_WORKER_ID || workerId < 0) {
            throw new IllegalArgumentException(
                    String.format("Worker ID不能大于 %d 或小于 0", MAX_WORKER_ID));
        }
        if (datacenterId > MAX_DATACENTER_ID || datacenterId < 0) {
            throw new IllegalArgumentException(
                    String.format("Datacenter ID不能大于 %d 或小于 0", MAX_DATACENTER_ID));
        }
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    // ==============================公共方法==============================
    /**
     * 获取下一个ID（线程安全）
     * @return 雪花ID
     */
    public synchronized long nextId() {
        long timestamp = timeGen();

        // 如果当前时间小于上一次ID生成的时间戳，说明系统时钟回退过，抛出异常
        if (timestamp < lastTimestamp) {
            throw new RuntimeException(
                    String.format("时钟回退，拒绝生成ID。回退 %d 毫秒", lastTimestamp - timestamp));
        }

        // 如果是同一时间生成的，则进行毫秒内序列
        if (lastTimestamp == timestamp) {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            // 毫秒内序列溢出
            if (sequence == 0) {
                // 阻塞到下一个毫秒，获得新的时间戳
                timestamp = tilNextMillis(lastTimestamp);
            }
        }
        // 时间戳改变，毫秒内序列重置
        else {
            sequence = 0L;
        }

        // 上次生成ID的时间戳
        lastTimestamp = timestamp;

        // 移位并通过或运算拼到一起组成64位的ID
        return ((timestamp - START_TIMESTAMP) << TIMESTAMP_LEFT_SHIFT)
                | (datacenterId << DATACENTER_ID_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
    }

    /**
     * 生成字符串类型的ID
     * @return 字符串ID
     */
    public String nextIdStr() {
        return String.valueOf(nextId());
    }

    /**
     * 解析ID获取生成时间戳
     * @param id 雪花ID
     * @return 时间戳（毫秒）
     */
    public static long getTimestamp(long id) {
        return (id >> TIMESTAMP_LEFT_SHIFT) + START_TIMESTAMP;
    }

    /**
     * 解析ID获取工作机器ID
     * @param id 雪花ID
     * @return 工作机器ID
     */
    public static long getWorkerId(long id) {
        return (id >> WORKER_ID_SHIFT) & ~(-1L << WORKER_ID_BITS);
    }

    /**
     * 解析ID获取数据中心ID
     * @param id 雪花ID
     * @return 数据中心ID
     */
    public static long getDatacenterId(long id) {
        return (id >> DATACENTER_ID_SHIFT) & ~(-1L << DATACENTER_ID_BITS);
    }

    // ==============================私有方法==============================
    /**
     * 阻塞到下一个毫秒，直到获得新的时间戳
     * @param lastTimestamp 上次生成ID的时间戳
     * @return 当前时间戳
     */
    private long tilNextMillis(long lastTimestamp) {
        long timestamp = timeGen();
        while (timestamp <= lastTimestamp) {
            timestamp = timeGen();
        }
        return timestamp;
    }

    /**
     * 返回以毫秒为单位的当前时间
     * @return 当前时间(毫秒)
     */
    private long timeGen() {
        return System.currentTimeMillis();
    }

    /**
     * 获取数据中心ID
     */
    private static long getDatacenterId(long maxDatacenterId) {
        long id = 0L;
        try {
            InetAddress ip = InetAddress.getLocalHost();
            NetworkInterface network = NetworkInterface.getByInetAddress(ip);
            if (network == null) {
                id = 1L;
            } else {
                byte[] mac = network.getHardwareAddress();
                if (null != mac) {
                    id = ((0x000000FF & (long) mac[mac.length - 1])
                            | (0x0000FF00 & (((long) mac[mac.length - 2]) << 8))) >> 6;
                    id = id % (maxDatacenterId + 1);
                }
            }
        } catch (Exception e) {
            id = 1L;
        }
        return id;
    }

    /**
     * 获取最大工作机器ID
     */
    private static long getMaxWorkerId(long datacenterId, long maxWorkerId) {
        StringBuilder mpid = new StringBuilder();
        mpid.append(datacenterId);
        String name = ManagementFactory.getRuntimeMXBean().getName();
        if (!name.isEmpty()) {
            // 获取jvm PID
            mpid.append(name.split("@")[0]);
        }
        // MAC + PID 的 hashcode 获取16个低位
        return (mpid.toString().hashCode() & 0xffff) % (maxWorkerId + 1);
    }
}

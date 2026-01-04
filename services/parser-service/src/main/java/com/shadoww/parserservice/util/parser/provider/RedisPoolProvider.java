package com.shadoww.parserservice.util.parser.provider;

import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class RedisPoolProvider {
    private static volatile JedisPool pool;
    private static final Object lock = new Object();


    public static JedisPool getPool() {
        if (pool == null) {
            synchronized (lock) {
                if (pool == null) {
                    try {
                        JedisPoolConfig config = createPoolConfig(50, 10, 5);
                        pool = new JedisPool(config, "localhost", 6379, 2000, null);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to initialize htmlPool", e);
                    }
                }
            }
        }
        return pool;
    }


    /**
     * Closes both Jedis connection pools.
     */
    public static void closePools() {
        if (pool != null) {
            pool.close();
        }
    }

    private static JedisPoolConfig createPoolConfig(int maxTotal, int maxIdle, int minIdle) {
        JedisPoolConfig config = new JedisPoolConfig();
        config.setMaxTotal(maxTotal);
        config.setMaxIdle(maxIdle);
        config.setMinIdle(minIdle);
        config.setTestOnBorrow(true);
        return config;
    }
}
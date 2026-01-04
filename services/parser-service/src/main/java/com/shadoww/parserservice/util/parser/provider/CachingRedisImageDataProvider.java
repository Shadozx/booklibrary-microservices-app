package com.shadoww.parserservice.util.parser.provider;


import com.shadoww.parserservice.util.instances.ImageInstance;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class CachingRedisImageDataProvider implements ImageDataProvider {

    private final ImageDataProvider imageDataProvider;
    private final JedisPool jedisPool;
    private final Duration ttl;

    public CachingRedisImageDataProvider() {
        this(new DefaultImageDataProvider(), RedisPoolProvider.getPool(), Duration.ofDays(5));
    }

    public CachingRedisImageDataProvider(ImageDataProvider imageDataProvider, JedisPool jedisPool, Duration ttl) {
        this.imageDataProvider = imageDataProvider;
        this.jedisPool = jedisPool;
        this.ttl = ttl;
    }

    @Override
    public ImageInstance parseImage(String url) throws IOException {
        String key = "image:" + url;

        try (Jedis jedis = jedisPool.getResource()) {
            byte[] cached = jedis.get(key.getBytes(StandardCharsets.UTF_8));
            if (cached != null) {
                byte[] decompressed = decompress(cached);

                ImageInstance instance = new ImageInstance();
                instance.setFileName(generateFileNameFromUrl(url));
                instance.setContentType("image/jpeg");
                instance.setData(decompressed);
                return instance;
            }
        }

        // Якщо немає в кеші
        ImageInstance instance = imageDataProvider.parseImage(url);
        byte[] data = instance.getData();

        byte[] compressed = compress(data);

        try (Jedis jedis = jedisPool.getResource()) {
            jedis.setex(key.getBytes(StandardCharsets.UTF_8), ttl.getSeconds(), compressed);
        }

        return instance;
    }

    private String generateFileNameFromUrl(String url) {
        return Integer.toHexString(url.hashCode()) + ".jpeg";
    }

    private byte[] compress(byte[] data) throws IOException {
        try (ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
             GZIPOutputStream gzip = new GZIPOutputStream(byteStream)) {
            gzip.write(data);
            gzip.finish();
            return byteStream.toByteArray();
        }
    }

    private byte[] decompress(byte[] compressed) throws IOException {
        try (ByteArrayInputStream byteStream = new ByteArrayInputStream(compressed);
             GZIPInputStream gzip = new GZIPInputStream(byteStream);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[4096];
            int len;
            while ((len = gzip.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }
            return out.toByteArray();
        }
    }
}


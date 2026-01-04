package com.shadoww.parserservice.util.parser.provider;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Base64;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class CachingRedisDocumentProvider implements DocumentProvider {

    private final JedisPool jedisPool;
    private final Duration ttl;
    private final DocumentProvider delegate;

    public CachingRedisDocumentProvider() {
        this(new DefaultDocumentProvider());
    }

    // Конструктор за замовчуванням
    public CachingRedisDocumentProvider(DocumentProvider documentProvider) {
        this(RedisPoolProvider.getPool(), Duration.ofDays(5), documentProvider);
    }

    public CachingRedisDocumentProvider(JedisPool jedisPool,
                                        Duration ttl,
                                        DocumentProvider delegate) {
        this.jedisPool = jedisPool;
        this.ttl = ttl;
        this.delegate = delegate;
    }

    @Override
    public Document getDocument(String url) throws IOException {
        String redisKey ="html:" + url;

        try(Jedis jedis = jedisPool.getResource()) {
            String cached = jedis.get(redisKey);
            if (cached != null) {
                try {
                    byte[] compressedBytes = Base64.getDecoder().decode(cached);
                    byte[] decompressedBytes = decompress(compressedBytes);
                    String html = new String(decompressedBytes);
                    return Jsoup.parse(html, url);
                } catch (Exception e) {
                    System.err.println("Помилка під час декомпресії: " + e.getMessage());
                }
            }

            Document document = delegate.getDocument(url);
            String html = document.html();

            byte[] compressed = compress(html.getBytes());
            String encoded = Base64.getEncoder().encodeToString(compressed);

            jedis.setex(redisKey, (int) ttl.getSeconds(), encoded);
            return document;
        }
    }

    private String getCacheKey(String url) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(url.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return "html:" + sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }

    private byte[] compress(byte[] data) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             GZIPOutputStream gzip = new GZIPOutputStream(bos)) {
            gzip.write(data);
            gzip.finish();
            return bos.toByteArray();
        }
    }

    private byte[] decompress(byte[] compressedData) throws IOException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(compressedData);
             GZIPInputStream gzip = new GZIPInputStream(bis);
             ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {

            byte[] tmp = new byte[1024];
            int len;
            while ((len = gzip.read(tmp)) != -1) {
                buffer.write(tmp, 0, len);
            }
            return buffer.toByteArray();
        }
    }

}

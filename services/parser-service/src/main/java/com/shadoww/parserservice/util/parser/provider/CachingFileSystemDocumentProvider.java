package com.shadoww.parserservice.util.parser.provider;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;

public class CachingFileSystemDocumentProvider implements DocumentProvider {

    private final DocumentProvider delegate;
    private final Path cacheDir;
    private final Duration ttl;

    public CachingFileSystemDocumentProvider() {
        this(new DefaultDocumentProvider());
    }

    public CachingFileSystemDocumentProvider(DocumentProvider delegate) {
        this(delegate, "./cache", Duration.ofHours(3));
    }

    public CachingFileSystemDocumentProvider(DocumentProvider delegate, String cacheDirPath, Duration ttl) {
        this.delegate = delegate;
        this.cacheDir = Paths.get(cacheDirPath);
        this.ttl = ttl;

        try {
            if (!Files.exists(this.cacheDir)) {
                Files.createDirectories(this.cacheDir);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not create cache directory", e);
        }
    }

    @Override
    public Document getDocument(String url) throws IOException {
        String filename = sha256Hex(url) + ".html";
        Path filePath = cacheDir.resolve(filename);

        boolean shouldReload = true;

        if (Files.exists(filePath)) {
            // Перевіряємо час останньої модифікації файлу
            FileTime lastModifiedTime = Files.getLastModifiedTime(filePath);
            Instant lastModified = lastModifiedTime.toInstant();
            Instant now = Instant.now();

            if (now.isBefore(lastModified.plus(ttl))) {
                shouldReload = false;
            }
        }

        if (!shouldReload) {
            String html = Files.readString(filePath, StandardCharsets.UTF_8);
            return Jsoup.parse(html, url);
        }

        // Якщо TTL минув або файлу немає — завантажуємо заново
        Document doc = delegate.getDocument(url);
        Files.writeString(filePath, doc.outerHtml(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return doc;
    }

    private String sha256Hex(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashbytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * hashbytes.length);
            for (byte b : hashbytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found");
        }
    }
}

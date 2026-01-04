package com.shadoww.parserservice.util.parser.provider;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.time.Duration;

public class CachingInMemoryDocumentProvider implements DocumentProvider {

    private final DocumentProvider delegate;
    private final Cache<String, Document> cache;

    public CachingInMemoryDocumentProvider() {
        this(new DefaultDocumentProvider());
    }

    public CachingInMemoryDocumentProvider(DocumentProvider delegate) {
        this(delegate, Duration.ofMinutes(30), 200);
    }

    public CachingInMemoryDocumentProvider(DocumentProvider delegate, Duration ttl, long maxSize) {
        this.delegate = delegate;
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(ttl)
                .maximumSize(maxSize)
                .recordStats() // опційно: дає змогу переглядати статистику
                .build();
    }


    @Override
    public Document getDocument(String url) throws IOException {
        try {
            return cache.get(url, key -> {
                try {
                    return delegate.getDocument(key);
                } catch (IOException e) {
                    throw new RuntimeException("Failed to fetch document from: " + key, e);
                }
            });
        } catch (RuntimeException e) {
            if (e.getCause() instanceof IOException io) throw io;
            throw e;
        }
    }

    public void printStats() {
        System.out.println("Cache stats: " + cache.stats());
    }
}

package com.shadoww.parserservice.util.parser.builders;

import com.shadoww.parserservice.util.parser.parsers.BookSeriesParser;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;

import java.util.Arrays;
import java.util.List;

public class BookSeriesParserBuilder {
    private final ParserBuilder parserBuilder;
    private DocumentProvider documentProvider;
    private String name;
    private String authorName;
    private List<String> urlPatterns;
    private List<String> excludedElements;

    public BookSeriesParserBuilder(ParserBuilder parserBuilder) {
        this.parserBuilder = parserBuilder;
        this.documentProvider = new DefaultDocumentProvider();
        this.excludedElements = List.of();
    }

    public BookSeriesParserBuilder name(String selector) {
        if (selector == null || selector.trim().isEmpty()) {
            throw new IllegalArgumentException("Series name selector cannot be null or empty");
        }
        this.name = selector;
        return this;
    }

    public BookSeriesParserBuilder authorName(String selector) {
        this.authorName = selector;
        return this;
    }

    public BookSeriesParserBuilder urlPatterns(String... patterns) {
        if (patterns == null || Arrays.stream(patterns).anyMatch(p -> p == null || p.trim().isEmpty())) {
            throw new IllegalArgumentException("URL patterns cannot be null or empty");
        }
        this.urlPatterns = Arrays.asList(patterns);
        return this;
    }

    public BookSeriesParserBuilder excludedElements(String... elements) {
        if (elements == null) {
            throw new IllegalArgumentException("Excluded elements cannot be null");
        }
        this.excludedElements = Arrays.asList(elements);
        return this;
    }

    public BookSeriesParserBuilder withDocumentProvider(DocumentProvider provider) {
        this.documentProvider = provider;
        return this;
    }

    public BookSeriesParser build() {
        BookSeriesParser.SeriesSelector selector = new BookSeriesParser.SeriesSelector();
        selector.setName(name);
        selector.setAuthorName(authorName);
        BookSeriesParser parser = new BookSeriesParser(documentProvider);
        parser.setSeriesSelector(selector);
        parser.setUrlPatterns(urlPatterns);
        parser.setExcludedElements(excludedElements);
        return parser;
    }

    public ParserBuilder and() {
        return parserBuilder;
    }
}
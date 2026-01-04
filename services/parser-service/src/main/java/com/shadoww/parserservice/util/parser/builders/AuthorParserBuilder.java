package com.shadoww.parserservice.util.parser.builders;

import com.shadoww.parserservice.util.parser.helper.ContentCleaner;
import com.shadoww.parserservice.util.parser.parsers.AuthorParser;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;

import java.util.Arrays;
import java.util.List;

public class AuthorParserBuilder {

    private final ParserBuilder parserBuilder;
    private DocumentProvider htmlDocumentProvider;
    private String nameSelector;
    private String biographySelector;
    private List<String> urlPatters;
    private ContentCleaner contentCleaner;

    public AuthorParserBuilder(ParserBuilder parserBuilder, DocumentProvider htmlDocumentProvider) {
        this.parserBuilder = parserBuilder;
        this.htmlDocumentProvider = htmlDocumentProvider;
        this.contentCleaner = new ContentCleaner();
    }

    public AuthorParserBuilder(ParserBuilder parserBuilder) {
        this(parserBuilder, new DefaultDocumentProvider());
    }

    public AuthorParserBuilder withDocumentProvider(DocumentProvider provider) {
        this.htmlDocumentProvider = provider;
        return this;
    }

    public AuthorParserBuilder name(String selector) {
        if (selector == null || selector.trim().isEmpty()) {
            throw new IllegalArgumentException("Name selector cannot be null or empty");
        }

        this.nameSelector = selector;

        return this;
    }

    public AuthorParserBuilder biography(String selector) {
        this.biographySelector = selector;

        return this;
    }

    public AuthorParserBuilder urlPatterns(List<String> urlPatterns) {
        if (urlPatterns == null || urlPatterns.isEmpty()) {
            throw new IllegalArgumentException("Url patterns cannot be null or empty");
        }

        this.urlPatters = urlPatterns;

        return this;
    }

    public AuthorParserBuilder excludedElements(List<String> elements) {
        if (elements == null) {
            throw new IllegalArgumentException("Delete elements cannot be null");
        }

        this.contentCleaner.setExcludedElements(elements);

        return this;
    }

    public AuthorParser build() {
        AuthorParser authorParser = new AuthorParser();

        authorParser.setNameSelector(nameSelector);
        authorParser.setBiographySelector(biographySelector);
        authorParser.setUrlPatterns(urlPatters);
        authorParser.setDocumentProvider(htmlDocumentProvider);

        return authorParser;
    }

    public ParserBuilder and() {
        return parserBuilder;
    }
}
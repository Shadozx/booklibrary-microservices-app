package com.shadoww.parserservice.util.parser.builders;

import com.shadoww.parserservice.util.parser.parsers.BooksParser;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;

import java.util.Arrays;
import java.util.List;

public class BooksParserBuilder {
    private final ParserBuilder parentBuilder;
    private final BooksParser booksParser;
    private DocumentProvider documentProvider;

    public BooksParserBuilder(ParserBuilder parentBuilder) {
        this.parentBuilder = parentBuilder;
        this.booksParser = new BooksParser();
        this.documentProvider = new DefaultDocumentProvider();
    }

    public BooksParserBuilder withDocumentProvider(DocumentProvider provider) {
        this.documentProvider = provider;
        booksParser.setDocumentProvider(provider);
        return this;
    }

    public AuthorBooksBuilder authorBooks() {
        return new AuthorBooksBuilder(this);
    }

    public SeriesBooksBuilder seriesBooks() {
        return new SeriesBooksBuilder(this);
    }

    public ParserBuilder and() {
        return parentBuilder;
    }

    public BooksParser getBooksParser() {
        booksParser.setDocumentProvider(documentProvider);
        return booksParser;
    }

    public static class AuthorBooksBuilder {
        private final BooksParserBuilder parentBuilder;
        private String booksSelector;
        private List<String> urlPatterns;
        private List<String> excludedElements;

        public AuthorBooksBuilder(BooksParserBuilder parentBuilder) {
            this.parentBuilder = parentBuilder;
            this.excludedElements = List.of();
        }

        public AuthorBooksBuilder selector(String selector) {
            if (selector == null || selector.trim().isEmpty()) {
                throw new IllegalArgumentException("Books selector cannot be null or empty");
            }
            this.booksSelector = selector;
            return this;
        }

        public AuthorBooksBuilder urlPatterns(String... patterns) {
            if (patterns == null || Arrays.stream(patterns).anyMatch(p -> p == null || p.trim().isEmpty())) {
                throw new IllegalArgumentException("URL patterns cannot be null or empty");
            }
            this.urlPatterns = Arrays.asList(patterns);
            return this;
        }

        public AuthorBooksBuilder excludedElements(String... elements) {
            if (elements == null) {
                throw new IllegalArgumentException("Excluded elements cannot be null");
            }
            this.excludedElements = Arrays.asList(elements);
            return this;
        }

        public BooksParserBuilder back() {
            parentBuilder.booksParser.setAuthorBooksSelector(booksSelector);
            parentBuilder.booksParser.setAuthorBooksUrlPatterns(urlPatterns != null ? urlPatterns.toArray(new String[0]) : new String[]{});
            parentBuilder.booksParser.setAuthorBooksExcludedElements(excludedElements);
            return parentBuilder;
        }
    }

    public static class SeriesBooksBuilder {
        private final BooksParserBuilder parentBuilder;
        private String booksSelector;
        private List<String> urlPatterns;
        private List<String> excludedElements;

        public SeriesBooksBuilder(BooksParserBuilder parentBuilder) {
            this.parentBuilder = parentBuilder;
            this.excludedElements = List.of();
        }

        public SeriesBooksBuilder selector(String selector) {
            if (selector == null || selector.trim().isEmpty()) {
                throw new IllegalArgumentException("Books selector cannot be null or empty");
            }
            this.booksSelector = selector;
            return this;
        }

        public SeriesBooksBuilder urlPatterns(String... patterns) {
            if (patterns == null || Arrays.stream(patterns).anyMatch(p -> p == null || p.trim().isEmpty())) {
                throw new IllegalArgumentException("URL patterns cannot be null or empty");
            }
            this.urlPatterns = Arrays.asList(patterns);
            return this;
        }

        public SeriesBooksBuilder excludedElements(String... elements) {
            if (elements == null) {
                throw new IllegalArgumentException("Excluded elements cannot be null");
            }
            this.excludedElements = Arrays.asList(elements);
            return this;
        }

        public BooksParserBuilder back() {
            parentBuilder.booksParser.setSeriesBooksSelector(booksSelector);
            parentBuilder.booksParser.setSeriesBooksUrlPatterns(urlPatterns != null ? urlPatterns.toArray(new String[0]) : new String[]{});
            parentBuilder.booksParser.setSeriesBooksExcludedElements(excludedElements);
            return parentBuilder;
        }
    }
}
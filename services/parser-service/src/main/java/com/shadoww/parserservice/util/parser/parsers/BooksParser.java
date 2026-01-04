package com.shadoww.parserservice.util.parser.parsers;


import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import lombok.Getter;
import lombok.Setter;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class BooksParser {

    @Setter
    private DocumentProvider documentProvider;

    @Setter
    private AuthorBooksSelector authorSelector;

    @Setter
    private SeriesBooksSelector seriesSelector;

    public BooksParser() {
        this.documentProvider = new DefaultDocumentProvider();
        this.authorSelector = new AuthorBooksSelector();
        this.seriesSelector = new SeriesBooksSelector();
    }

    public BooksParser(DocumentProvider documentProvider) {
        this.documentProvider = documentProvider != null ? documentProvider : new DefaultDocumentProvider();
        this.authorSelector = new AuthorBooksSelector();
        this.seriesSelector = new SeriesBooksSelector();
    }

    public boolean canParseAuthor(String authorUrl) {
        validateAuthorSelector();
        if (authorSelector.getUrlPatterns().isEmpty()) {
            throw new IllegalStateException("URL patterns for author books are not configured");
        }
        return authorSelector.getUrlPatterns().stream().anyMatch(pattern -> authorUrl.matches(".+" + pattern));
    }

    public List<String> parseByAuthor(String authorUrl) throws IOException {
        validateUrl(authorUrl, "author");
        Document document = fetchDocument(authorUrl);
        cleanDocument(document, authorSelector.getExcludedElements());
        return extractBookUrls(document, authorSelector.getBooksSelector());
    }

    public boolean canParseBookSeries(String bookSeriesUrl) {
        validateSeriesSelector();
        if (seriesSelector.getUrlPatterns().isEmpty()) {
            throw new IllegalStateException("URL patterns for series books are not configured");
        }
        return seriesSelector.getUrlPatterns().stream().anyMatch(pattern -> bookSeriesUrl.matches(".+" + pattern));
    }

    public List<String> parseBySeries(String seriesUrl) throws IOException {
        validateUrl(seriesUrl, "series");
        Document document = fetchDocument(seriesUrl);
        cleanDocument(document, seriesSelector.getExcludedElements());
        return extractBookUrls(document, seriesSelector.getBooksSelector());
    }

    private void validateUrl(String url, String context) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException(context + " URL cannot be null or empty");
        }
    }

    private Document fetchDocument(String url) throws IOException {
        if (documentProvider == null) {
            throw new IllegalStateException("DocumentProvider is not configured");
        }
        return documentProvider.getDocument(url);
    }

    private void cleanDocument(Document document, List<String> excludedElements) {
        if (excludedElements != null && !excludedElements.isEmpty()) {
            for (String selector : excludedElements) {
                document.select(selector).remove();
            }
        }
    }

    private List<String> extractBookUrls(Document document, String booksSelector) {
        if (booksSelector == null || booksSelector.trim().isEmpty()) {
            throw new IllegalStateException("Books selector is not configured");
        }
        Elements books = document.select(booksSelector);
        if (books.isEmpty()) {
            throw new IllegalArgumentException("No book elements found using selector: " + booksSelector);
        }
        for (Element e : books) {
            if (!e.tagName().equals("a")) {
                throw new IllegalArgumentException("Element must be an <a> tag, found: " + e.tagName());
            }
        }
        return books.stream()
                .map(e -> e.absUrl("href"))
                .filter(url -> !url.trim().isEmpty())
                .toList();
    }

    private void validateAuthorSelector() {
        if (authorSelector == null) {
            throw new IllegalStateException("Author books selector is not configured");
        }
    }

    private void validateSeriesSelector() {
        if (seriesSelector == null) {
            throw new IllegalStateException("Series books selector is not configured");
        }
    }

    public void setAuthorBooksSelector(String booksSelector) {
        if (authorSelector == null) {
            authorSelector = new AuthorBooksSelector();
        }
        authorSelector.setBooksSelector(booksSelector);
    }

    public void setSeriesBooksSelector(String booksSelector) {
        if (seriesSelector == null) {
            seriesSelector = new SeriesBooksSelector();
        }
        seriesSelector.setBooksSelector(booksSelector);
    }

    public void setAuthorBooksUrlPatterns(String... patterns) {
        if (authorSelector == null) {
            authorSelector = new AuthorBooksSelector();
        }
        authorSelector.setUrlPatterns(Arrays.asList(patterns));
    }

    public void setSeriesBooksUrlPatterns(String... patterns) {
        if (seriesSelector == null) {
            seriesSelector = new SeriesBooksSelector();
        }
        seriesSelector.setUrlPatterns(Arrays.asList(patterns));
    }

    public void setAuthorBooksExcludedElements(List<String> excludedElements) {
        if (authorSelector == null) {
            authorSelector = new AuthorBooksSelector();
        }
        authorSelector.setExcludedElements(excludedElements);
    }

    public void setSeriesBooksExcludedElements(List<String> excludedElements) {
        if (seriesSelector == null) {
            seriesSelector = new SeriesBooksSelector();
        }
        seriesSelector.setExcludedElements(excludedElements);
    }

    @Getter
    @Setter
    public static class AuthorBooksSelector {
        private String booksSelector;
        private List<String> urlPatterns;
        private List<String> excludedElements;
    }

    @Getter
    @Setter
    public static class SeriesBooksSelector {
        private String booksSelector;
        private List<String> urlPatterns;
        private List<String> excludedElements;
    }
}
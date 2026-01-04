package com.shadoww.parserservice.util.parser.parsers;

import com.shadoww.parserservice.util.instances.BookSeriesInstance;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import lombok.Getter;
import lombok.Setter;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.List;

public class BookSeriesParser {

    @Setter
    private DocumentProvider documentProvider;

    @Setter
    private SeriesSelector seriesSelector;

    @Getter
    @Setter
    private List<String> urlPatterns;

    @Setter
    private List<String> excludedElements;

    public BookSeriesParser() {
        this.documentProvider = new DefaultDocumentProvider();
        this.seriesSelector = new SeriesSelector();
    }

    public BookSeriesParser(DocumentProvider documentProvider) {
        this.documentProvider = documentProvider != null ? documentProvider : new DefaultDocumentProvider();
        this.seriesSelector = new SeriesSelector();
    }

    public boolean canParseBookSeries(String bookSeriesUrl) {
        if (urlPatterns == null || urlPatterns.isEmpty()) {
            throw new IllegalStateException("URL patterns are not configured for BookSeriesParser");
        }
        return urlPatterns.stream().anyMatch(pattern -> bookSeriesUrl.matches(".+" + pattern));
    }

    public BookSeriesInstance parseSeries(String seriesUrl) throws IOException {
        validateUrl(seriesUrl);
        Document document = fetchDocument(seriesUrl);
        cleanDocument(document);
        return extractSeries(document);
    }

    private void validateUrl(String seriesUrl) {
        if (seriesUrl == null || seriesUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Series URL cannot be null or empty");
        }
        if (!canParseBookSeries(seriesUrl)) {
            throw new IllegalArgumentException("URL does not match any expected pattern: " + seriesUrl);
        }
    }

    private Document fetchDocument(String seriesUrl) throws IOException {
        if (documentProvider == null) {
            throw new IllegalStateException("DocumentProvider is not configured");
        }
        return documentProvider.getDocument(seriesUrl);
    }

    private void cleanDocument(Document document) {
        if (excludedElements != null && !excludedElements.isEmpty()) {
            for (String selector : excludedElements) {
                document.select(selector).remove();
            }
        }
    }

    private BookSeriesInstance extractSeries(Document document) {
        validateSelectors();
        Element nameElement = document.select(seriesSelector.getName()).first();
        if (nameElement == null) {
            throw new IllegalArgumentException("Series title not found using selector: " + seriesSelector.getName());
        }

        BookSeriesInstance series = new BookSeriesInstance();
        series.setTitle(nameElement.text());


        return series;
    }

    private void validateSelectors() {
        if (seriesSelector == null || seriesSelector.getName() == null || seriesSelector.getName().trim().isEmpty()) {
            throw new IllegalStateException("Series name selector is not configured");
        }
    }

    public void setNameSelector(String nameSelector) {
        if (seriesSelector == null) {
            seriesSelector = new SeriesSelector();
        }
        seriesSelector.setName(nameSelector);
    }

    public void setAuthorNameSelector(String authorNameSelector) {
        if (seriesSelector == null) {
            seriesSelector = new SeriesSelector();
        }
        seriesSelector.setAuthorName(authorNameSelector);
    }

    @Getter
    @Setter
    public static class SeriesSelector {
        private String name;
        private String authorName;
    }
}
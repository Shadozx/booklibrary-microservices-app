package com.shadoww.parserservice.util.parser.parsers;

import com.shadoww.parserservice.util.instances.AuthorInstance;
import com.shadoww.parserservice.util.parser.helper.ContentCleaner;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import lombok.Getter;
import lombok.Setter;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class AuthorParser {

    private final AuthorInformationSelector authorInformationSelector;
    @Setter
    private DocumentProvider documentProvider;
    private List<String> urlPatterns;
    @Setter
    private ContentCleaner contentCleaner;

    /**
     * Constructs a new AuthorParser with the default DocumentProvider.
     * Initializes the AuthorInformationSelector and an empty list of URL patterns.
     */
    public AuthorParser() {
        this(new DefaultDocumentProvider());
    }

    /**
     * Constructs a new AuthorParser with the specified DocumentProvider.
     * Initializes the AuthorInformationSelector and an empty list of URL patterns.
     *
     * @param documentProvider the provider for fetching HTML documents
     */
    public AuthorParser(DocumentProvider documentProvider) {
        this.documentProvider = documentProvider;
        this.authorInformationSelector = new AuthorInformationSelector();
        this.urlPatterns = List.of();
    }

    /**
     * Checks if the given URL matches any of the configured patterns for parsing.
     *
     * @param authorUrl the URL to check
     * @return true if the URL matches any pattern, false otherwise
     * @throws IllegalStateException if URL patterns are not configured
     */
    public boolean canParseAuthor(String authorUrl) {
        if (Objects.isNull(urlPatterns) || urlPatterns.isEmpty()) {
            throw new IllegalStateException("Matchers are not configured for AuthorParser");
        }
        return urlPatterns.stream().anyMatch(m -> authorUrl.matches(".+" + m));
    }

    /**
     * Parses an author from the given URL by fetching the HTML document and extracting the author data.
     *
     * @param authorUrl the URL of the author page to parse
     * @return an {@link AuthorInstance} containing the parsed author data
     * @throws IllegalArgumentException if the URL is invalid or does not match expected patterns
     * @throws IOException if an error occurs while fetching the document
     */
    public AuthorInstance parse(String authorUrl) throws IOException {
        validateUrl(authorUrl);
        Document document = fetchDocument(authorUrl);
        return parse(document);
    }

    /**
     * Parses an author from the given HTML document.
     *
     * @param document the HTML document to parse
     * @return an {@link AuthorInstance} containing the parsed author data
     * @throws IllegalArgumentException if the document is null or required elements are not found
     */
    public AuthorInstance parse(Document document) {
        if (Objects.isNull(document)) {
            throw new IllegalArgumentException("Document cannot be null");
        }
        cleanDocument(document);
        unwrapElements(document);
        Elements scope = getScope(document);
        if (Objects.isNull(scope) || scope.isEmpty()) {
            throw new IllegalArgumentException("Scope element not found");
        }
        scope = formatElements(scope);
        return extractAuthor(scope);
    }

    private Elements getScope(Document document) {
        String scopeSelector = authorInformationSelector.getScope();
        String selector = (Objects.isNull(scopeSelector) || scopeSelector.trim().isEmpty()) ? "body" : scopeSelector;
        return document.select(selector);
    }

    private void cleanDocument(Document document) {
        if (Objects.isNull(document) || Objects.isNull(contentCleaner)) {
            return;
        }
        contentCleaner.removeExcludedElements(document);
    }

    private void unwrapElements(Document document) {
        if (Objects.isNull(document) || Objects.isNull(contentCleaner)) {
            return;
        }
        contentCleaner.unwrapElements(document);
    }

    private Elements formatElements(Elements elements) {
        if (Objects.isNull(elements) || Objects.isNull(contentCleaner)) {
            return elements;
        }
        return contentCleaner.formatElements(elements);
    }

    private void validateUrl(String authorUrl) {
        if (Objects.isNull(authorUrl) || authorUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Author URL cannot be null or empty");
        }
        if (!canParseAuthor(authorUrl)) {
            throw new IllegalArgumentException("URL does not match any expected pattern: " + authorUrl);
        }
    }

    private Document fetchDocument(String authorUrl) throws IOException {
        if (Objects.isNull(documentProvider)) {
            throw new IllegalStateException("DocumentProvider is not configured");
        }
        Document document = documentProvider.getDocument(authorUrl);
        if (document == null) {
            throw new IllegalStateException("Cannot parse author from empty document");
        }
        return document;
    }

    private AuthorInstance extractAuthor(Elements scope) {
        validateNameSelector();

        Elements nameElements = scope.select(authorInformationSelector.getNameSelector());
        if (nameElements.isEmpty()) {
            throw new IllegalArgumentException("Author name not found using selector: " + authorInformationSelector.getNameSelector());
        }
        if (nameElements.size() > 1) {
            System.out.println("Warning: Multiple name elements found, selecting the first one");
        }
        Element nameElement = nameElements.first();

        AuthorInstance author = new AuthorInstance();
        author.setName(nameElement.text());

        String biographySelector = authorInformationSelector.getBiographySelector();
        if (Objects.isNull(biographySelector) || biographySelector.isEmpty()) {
            return author;
        }

        Elements biographyElements = scope.select(biographySelector);
        if (biographyElements.size() > 1) {
            System.out.println("Warning: Multiple biography elements found, selecting the first one");
        }
        Element biographyElement = biographyElements.first();
        if (Objects.nonNull(biographyElement)) {
            author.setBiography(biographyElement.text());
        }

        return author;
    }

    private void validateNameSelector() {
        if (Objects.isNull(authorInformationSelector.getNameSelector()) || authorInformationSelector.getNameSelector().trim().isEmpty()) {
            throw new IllegalStateException("Name selector is not configured");
        }
    }

    /**
     * Sets the CSS selector for the author name.
     *
     * @param nameSelector the CSS selector to locate the author name
     * @throws IllegalArgumentException if the name selector is null
     */
    public void setNameSelector(String nameSelector) {
        if (Objects.isNull(nameSelector)) {
            throw new IllegalArgumentException("Name selector cannot be null");
        }
        authorInformationSelector.setNameSelector(nameSelector);
    }

    /**
     * Sets the CSS selector for the author biography.
     *
     * @param biographySelector the CSS selector to locate the author biography
     */
    public void setBiographySelector(String biographySelector) {
        authorInformationSelector.setBiographySelector(biographySelector);
    }

    /**
     * Sets the CSS selector for the scope element containing author data. If not set, the entire document body is used.
     *
     * @param scopeSelector the CSS selector to locate the scope element
     */
    public void setScopeSelector(String scopeSelector) {
        authorInformationSelector.setScope(scopeSelector);
    }

    /**
     * Sets the list of URL patterns to match valid author URLs.
     *
     * @param urlPatterns the list of regex patterns for URLs
     * @throws IllegalArgumentException if the URL patterns are null
     */
    public void setUrlPatterns(List<String> urlPatterns) {
        if (Objects.isNull(urlPatterns)) {
            throw new IllegalArgumentException("URL patterns cannot be null");
        }
        this.urlPatterns = List.copyOf(urlPatterns);
    }

    @Setter
    @Getter
    private static class AuthorInformationSelector {
        private String nameSelector;
        private String biographySelector;
        private String scope;
    }
}
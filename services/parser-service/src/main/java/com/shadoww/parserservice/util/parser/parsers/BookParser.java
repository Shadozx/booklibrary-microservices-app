package com.shadoww.parserservice.util.parser.parsers;

import com.shadoww.parserservice.util.instances.BookInstance;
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


public class BookParser {


    private final BookDataSelector bookDataSelector;
    @Setter
    private DocumentProvider documentProvider;


    private List<String> urlPatterns;

    @Setter
    private ContentCleaner contentCleaner;

    /**
     * Constructs a new BookParser with the default DocumentProvider.
     * Initializes the BookDataSelector for storing title, description, and scope selectors.
     */
    public BookParser() {
        this(new DefaultDocumentProvider());
    }

    /**
     * Constructs a new BookParser with the specified DocumentProvider.
     * Initializes the BookDataSelector for storing title, description, and scope selectors.
     *
     * @param documentProvider the provider for fetching HTML documents
     */
    public BookParser(DocumentProvider documentProvider) {
        this.documentProvider = documentProvider;
        this.bookDataSelector = new BookDataSelector();
        this.urlPatterns = List.of();
    }

    /**
     * Checks if the given URL matches any of the configured patterns for parsing.
     *
     * @param bookUrl the URL to check
     * @return true if the URL matches any pattern, false otherwise
     * @throws IllegalStateException if URL patterns are not configured
     */
    public boolean canParseBook(String bookUrl) {
        if (Objects.isNull(urlPatterns) || urlPatterns.isEmpty()) {
            throw new IllegalStateException("Matchers are not configured for BookParser");
        }

        return urlPatterns.stream().anyMatch(m -> bookUrl.matches(".+" + m));
    }

    /**
     * Parses a book from the given URL by fetching the HTML document and extracting the book data.
     *
     * @param bookUrl the URL of the book page to parse
     * @return a {@link BookInstance} containing the parsed book data
     * @throws IllegalArgumentException if the URL is invalid or does not match expected patterns
     * @throws IOException              if an error occurs while fetching the document
     */
    public BookInstance parse(String bookUrl) throws IOException {
        validateUrl(bookUrl);
        Document document = fetchDocument(bookUrl);

        return parse(document);
    }

    public BookInstance parse(Document document) {
        cleanDocument(document);

        unwrapElements(document);

        Elements scope = getScope(document);

        if (Objects.isNull(scope) || scope.isEmpty()) {
            throw new IllegalArgumentException("Scope element not found");
        }

        scope = formatElements(scope);

        return extractBook(scope);
    }

    private Elements getScope(Document document) {
        String scopeSelector = bookDataSelector.getScope();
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

    private void validateUrl(String bookUrl) {
        if (Objects.isNull(bookUrl) || bookUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Book URL cannot be null or empty");
        }
        if (!canParseBook(bookUrl)) {
            throw new IllegalArgumentException("URL does not match any expected pattern: " + bookUrl);
        }
    }

    private Document fetchDocument(String bookUrl) throws IOException {
        if (Objects.isNull(documentProvider)) {
            throw new IllegalStateException("DocumentProvider is not configured");
        }
        Document document = documentProvider.getDocument(bookUrl);

        if (document == null) {
            throw new IllegalStateException("Cannot parse book from empty document");
        }

        return document;
    }


    private BookInstance extractBook(Elements scope) {
        validateTitleSelector();

        Elements titleElements = scope.select(bookDataSelector.getTitle());
        if (titleElements.isEmpty()) {
            throw new IllegalArgumentException("Book title not found using selector: " + bookDataSelector.getTitle());
        }
        if (titleElements.size() > 1) {
            System.out.println("Warning: Multiple title elements found, selecting the first one");
            // Або: throw new IllegalStateException("Multiple title elements found");
        }
        Element titleElement = titleElements.first();

        BookInstance book = new BookInstance();
        book.setTitle(titleElement.text());

        String descriptionSelector = bookDataSelector.getDescription();

        if (Objects.isNull(descriptionSelector) || descriptionSelector.isEmpty()) {
            return book;
        }

        Elements descriptionElements = scope.select(descriptionSelector);
        if (descriptionElements.size() > 1) {
            System.out.println("Warning: Multiple description elements found, selecting the first one");
        }
        Element descriptionElement = descriptionElements.first();
        if (Objects.nonNull(descriptionElement)) {
            book.setDescription(descriptionElement.text());
        }

        return book;
    }

    private void validateTitleSelector() {
        if (Objects.isNull(bookDataSelector.getTitle()) || bookDataSelector.getTitle().trim().isEmpty()) {
            throw new IllegalStateException("Title selector is not configured");
        }
    }

    /**
     * Sets the CSS selector for the book title.
     *
     * @param titleSelector the CSS selector to locate the book title
     */
    public void setTitleSelector(String titleSelector) {
        if (Objects.isNull(titleSelector)) {
            throw new IllegalArgumentException("Title selector cannot be null");
        }

        bookDataSelector.setTitle(titleSelector);
    }

    /**
     * Sets the CSS selector for the book description.
     *
     * @param descriptionSelector the CSS selector to locate the book description
     */
    public void setDescriptionSelector(String descriptionSelector) {

        if (Objects.isNull(descriptionSelector)) {
            throw new IllegalArgumentException("Description selector cannot be null");
        }
        bookDataSelector.setDescription(descriptionSelector);
    }

    /**
     * Sets the CSS selector for the scope element containing book data.
     *
     * @param scopeSelector the CSS selector to locate the scope element
     */
    public void setScopeSelector(String scopeSelector) {
        this.bookDataSelector.setScope(scopeSelector);
    }

    /**
     * Sets the list of URL patterns to match valid book URLs.
     *
     * @param urlPatterns the list of regex patterns for URLs
     */
    public void setUrlPatterns(List<String> urlPatterns) {
        if (Objects.isNull(urlPatterns)) {
            throw new IllegalArgumentException("URL patterns cannot be null");
        }
        this.urlPatterns = List.copyOf(urlPatterns);
    }

    @Setter
    @Getter
    private static class BookDataSelector {

        private String title;

        private String description;

        private String scope;
    }
}

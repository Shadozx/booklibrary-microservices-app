package com.shadoww.parserservice.util.parser.parsers;


import com.shadoww.parserservice.util.instances.BookInstance;
import com.shadoww.parserservice.util.parser.helper.ContentCleaner;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BookParserTests {

    private BookParser parser;
    private DocumentProvider documentProvider;

    @BeforeEach
    void setUp() {
        documentProvider = mock(DocumentProvider.class);
        parser = new BookParser(documentProvider);

        parser.setTitleSelector("h1.title");
        parser.setDescriptionSelector("div.description");
        parser.setUrlPatterns(List.of("test\\.com\\/book\\/.+"));
    }

    @Test
    void testParse_validDocumentWithAllFields() throws IOException {
        Document doc = Jsoup.parse("""
                    <html><body>
                        <h1 class="title">My Book</h1>
                        <div class="description">Great story</div>
                    </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        BookInstance book = parser.parse("https://test.com/book/1");

        assertEquals("My Book", book.getTitle());
        assertEquals("Great story", book.getDescription());
    }

    @Test
    void testParse_validDocument_withoutDescription() throws IOException {
        Document doc = Jsoup.parse("""
                    <html><body>
                        <h1 class="title">Title only</h1>
                    </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/book/2")).thenReturn(doc);

        BookInstance book = parser.parse("https://test.com/book/2");

        assertEquals("Title only", book.getTitle());
        assertNull(book.getDescription());
    }

    @Test
    void testParse_invalidURLPattern_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse("https://invalid.com/book/1"));
    }

    @Test
    void testParse_missingTitle_throwsException() throws IOException {
        Document doc = Jsoup.parse("<html><body><div class='description'>desc</div></body></html>");
        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        assertThrows(IllegalArgumentException.class, () -> parser.parse("https://test.com/book/1"));
    }

    @Test
    void testParse_documentProviderIsNull_throwsException() {

        parser.setDocumentProvider(null);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            parser.parse("https://test.com/book/1");
        });

        assertTrue(ex.getMessage().contains("DocumentProvider is not configured"));
    }
    @Test
    void testParse_documentProviderReturnsNull_throwsException() throws IOException {
        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(null);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            parser.parse("https://test.com/book/1");
        });

        assertTrue(ex.getMessage().contains("Cannot parse book from empty document"));
    }

    @Test
    void testParse_scopeElementNotFound_throwsException() throws IOException {
        parser.setScopeSelector("div.book-scope");

        Document doc = Jsoup.parse("""
                    <html><body>
                        <h1 class="title">No scope div</h1>
                    </body></html>
                """);

        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> parser.parse("https://test.com/book/1"));

        assertTrue(ex.getMessage().contains("Scope element not found"));
    }

    @Test
    void testParse_documentProviderThrowsIOException_throwsException() throws IOException {
        when(documentProvider.getDocument("https://test.com/book/1"))
                .thenThrow(new IOException("Connection failed"));

        IOException ex = assertThrows(IOException.class, () -> {
            parser.parse("https://test.com/book/1");
        });

        assertEquals("Connection failed", ex.getMessage());
    }

    @Test
    void testParse_withContentCleaner_appliesAllCleaningSteps() throws IOException {
        // Arrange: Налаштування HTML із вкладеним заголовком, зайвими елементами та пробілами
        String html = """
                <html><body>
                    <div class="remove">junk</div>
                    <h1 class="title"><span>  Wrapped Title  </span></h1>
                    <div class="description">   Description with   extra spaces </div>
                </body></html>
                """;
        Document doc = Jsoup.parse(html);

        ContentCleaner cleaner = spy(new ContentCleaner());
        cleaner.setExcludedElements(List.of(".remove"));
        parser.setContentCleaner(cleaner);
        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        // Act: Парсинг документа
        BookInstance book = parser.parse("https://test.com/book/1");

        // Assert: Перевірка результатів і викликів методів ContentCleaner
        assertEquals("Wrapped Title", book.getTitle(), "Title should be unwrapped and formatted");
        assertEquals("Description with extra spaces", book.getDescription(), "Description should be formatted");
        assertEquals(0, doc.select(".remove").size(), "Excluded elements should be removed");
        verify(cleaner).removeExcludedElements(any());
        verify(cleaner).unwrapElements(any());
        verify(cleaner).formatElements(any());
    }

    @Test
    void testCanParseBook_validAndInvalidPatterns() {
        assertTrue(parser.canParseBook("https://test.com/book/abc"));
        assertFalse(parser.canParseBook("https://example.org/book/abc"));
    }

    @Test
    void testParse_nullOrEmptyUrl_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> parser.parse((String) null));
    }

    @Test
    void testParse_withScopeSelector() throws IOException {
        parser.setScopeSelector("div.book-content");

        Document doc = Jsoup.parse("""
                    <html><body>
                        <div class="book-content">
                            <h1 class="title">Scoped Book</h1>
                            <div class="description">Scoped description</div>
                        </div>
                    </body></html>
                """);

        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        BookInstance book = parser.parse("https://test.com/book/1");

        assertEquals("Scoped Book", book.getTitle());
        assertEquals("Scoped description", book.getDescription());
    }

    @Test
    void testParse_withoutContentCleaner_skipsCleaning() throws IOException {
        // Arrange: Налаштування HTML із вкладеним заголовком і зайвими елементами
        String html = """
                <html><body>
                    <div class="remove">junk</div>
                    <h1 class="title"><span>Wrapped Title</span></h1>
                    <div class="description">Description</div>
                </body></html>
                """;
        Document doc = Jsoup.parse(html);
        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        // Act: Парсинг без ContentCleaner
        parser.setContentCleaner(null);
        BookInstance book = parser.parse("https://test.com/book/1");

        // Assert: Перевірка, що заголовок не розгорнуто, але парсинг успішний
        assertEquals("Wrapped Title", book.getTitle(), "Title should remain as is without cleaner");
        assertEquals("Description", book.getDescription(), "Description should remain as is");
        assertEquals(1, doc.select(".remove").size(), "Excluded elements should not be removed");
    }

    @Test
    void testParse_uninitializedTitleSelector_throwsException() throws IOException {

        // Arrange: Парсер без селектора заголовка
        parser = new BookParser(documentProvider); // Селектор заголовка не встановлено
        parser.setUrlPatterns(List.of("test\\.com\\/book\\/.+"));
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="title">My Book</h1>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        // Act & Assert: Перевірка винятку
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            parser.parse("https://test.com/book/1");
        });
        assertTrue(ex.getMessage().contains("Title selector is not configured"),
                "Exception message should indicate missing title selector");
    }

    @Test
    void testParse_multipleTitles_selectsFirst() throws IOException {
        // Arrange: HTML із кількома заголовками
        String html = """
                <html><body>
                    <h1 class="title">First Title</h1>
                    <h1 class="title">Second Title</h1>
                    <div class="description">Description</div>
                </body></html>
                """;
        Document doc = Jsoup.parse(html);
        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        // Act: Парсинг документа
        BookInstance book = parser.parse("https://test.com/book/1");

        // Assert: Перевірка, що вибирається перший заголовок
        assertEquals("First Title", book.getTitle(), "Should select the first title");
        assertEquals("Description", book.getDescription(), "Description should match");
    }

    @Test
    void testCanParseBook_multipleUrlPatterns() {
        // Arrange: Налаштування кількох URL-патернів
        parser.setUrlPatterns(List.of("test\\.com\\/book\\/.+", "example\\.com\\/novel\\/.+"));

        // Act & Assert: Перевірка валідності різних URL
        assertTrue(parser.canParseBook("https://test.com/book/abc"), "Should match test.com pattern");
        assertTrue(parser.canParseBook("https://example.com/novel/123"), "Should match example.com pattern");
        assertFalse(parser.canParseBook("https://other.com/book/abc"), "Should not match invalid pattern");
    }

    @Test
    void testCanParseBook_emptyUrlPatterns_throwsException() {
        // Arrange: Порожній список URL-патернів
        parser.setUrlPatterns(List.of());

        // Act & Assert: Перевірка винятку
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            parser.canParseBook("https://test.com/book/abc");
        });
        assertTrue(ex.getMessage().contains("Matchers are not configured"),
                "Exception message should indicate unconfigured matchers");
    }

    @Test
    void testParse_complexDescriptionWithContentCleaner() throws IOException {
        // Arrange: HTML із вкладеним описом
        String html = """
                <html><body>
                    <h1 class="title">My Book</h1>
                    <div class="description"><p>  <span>Nested description</span> with spaces  </p></div>
                </body></html>
                """;
        Document doc = Jsoup.parse(html);
        ContentCleaner cleaner = spy(new ContentCleaner());
        parser.setContentCleaner(cleaner);
        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        // Act: Парсинг документа
        BookInstance book = parser.parse("https://test.com/book/1");

        // Assert: Перевірка, що опис розгорнуто і відформатовано
        assertEquals("My Book", book.getTitle(), "Title should match");
        assertEquals("Nested description with spaces", book.getDescription(),
                "Description should be unwrapped and formatted");
        verify(cleaner).unwrapElements(any());
        verify(cleaner).formatElements(any());
    }

    @Test
    void testParse_emptyScopeSelector_usesBody() throws IOException {
        // Arrange: Налаштування порожнього scope-селектора
        parser.setScopeSelector("");
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="title">My Book</h1>
                    <div class="description">Description</div>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/book/1")).thenReturn(doc);

        // Act: Парсинг документа
        BookInstance book = parser.parse("https://test.com/book/1");

        // Assert: Перевірка, що використовується body
        assertEquals("My Book", book.getTitle(), "Title should match");
        assertEquals("Description", book.getDescription(), "Description should match");
    }

    @Test
    void testSetTitleSelector_null_throwsException() {
        // Act & Assert: Перевірка, що null у setTitleSelector викликає виняток
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            parser.setTitleSelector(null);
        });
        assertEquals("Title selector cannot be null", ex.getMessage(),
                "Exception message should indicate null title selector");
    }

    @Test
    void testSetDescriptionSelector_null_throwsException() throws IOException {
        // Act & Assert: Перевірка, що null у setDescriptionSelector викликає виняток
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            parser.setDescriptionSelector(null);
        });
        assertEquals("Description selector cannot be null", ex.getMessage(),
                "Exception message should indicate null description selector");
    }

    @Test
    void testSetUrlPatterns_null_throwsException() {
        // Act & Assert: Перевірка, що null у setUrlPatterns викликає виняток
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            parser.setUrlPatterns(null);
        });
        assertEquals("URL patterns cannot be null", ex.getMessage(),
                "Exception message should indicate null URL patterns");
    }
}

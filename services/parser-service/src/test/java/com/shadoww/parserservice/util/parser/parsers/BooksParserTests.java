//package com.shadoww.parserservice.util.parser.parsers;
//
//import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Document;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.io.IOException;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//@ExtendWith(MockitoExtension.class)
//public class BooksParserTests {
//
//    @Mock
//    private DocumentProvider documentProvider;
//
//    @InjectMocks
//    private BooksParser booksParser;
//
//    private BooksParser.AuthorBooksSelector authorSelector;
//    private BooksParser.SeriesBooksSelector seriesSelector;
//
//    @BeforeEach
//    void setUp() {
//        authorSelector = new BooksParser.AuthorBooksSelector();
//        seriesSelector = new BooksParser.SeriesBooksSelector();
//        booksParser.setAuthorSelector(authorSelector);
//        booksParser.setSeriesSelector(seriesSelector);
//    }
//
//    @Test
//    void testParseByAuthor_Success() throws IOException {
//        // Arrange
//        String authorUrl = "https://example.com/author/john-doe";
//        authorSelector.setBooksSelector(".book-link");
//        authorSelector.setUrlPatterns(List.of("example\\.com/author/.+"));
//        authorSelector.setExcludedElements(List.of(".ads"));
//
//        String html = "<html><body>" +
//                "<div class='ads'>Ad content</div>" +
//                "<a class='book-link' href='https://example.com/book/1'>Book 1</a>" +
//                "<a class='book-link' href='https://example.com/book/2'>Book 2</a>" +
//                "</body></html>";
//        Document document = Jsoup.parse(html);
//        when(documentProvider.getDocument(authorUrl)).thenReturn(document);
//
//        // Act
//        List<String> bookUrls = booksParser.parseByAuthor(authorUrl);
//
//        // Assert
//        assertEquals(2, bookUrls.size());
//        assertTrue(bookUrls.contains("https://example.com/book/1"));
//        assertTrue(bookUrls.contains("https://example.com/book/2"));
//        verify(documentProvider).getDocument(authorUrl);
//    }
//
//    @Test
//    void testParseBySeries_Success() throws IOException {
//        // Arrange
//        String seriesUrl = "https://example.com/series/fantasy";
//        seriesSelector.setBooksSelector(".series-book");
//        seriesSelector.setUrlPatterns(List.of("example\\.com/series/.+"));
//        seriesSelector.setExcludedElements(List.of(".footer"));
//
//        String html = "<html><body>" +
//                "<div class='footer'>Footer content</div>" +
//                "<a class='series-book' href='https://example.com/book/3'>Book 3</a>" +
//                "</body></html>";
//        Document document = Jsoup.parse(html);
//        when(documentProvider.getDocument(seriesUrl)).thenReturn(document);
//
//        // Act
//        List<String> bookUrls = booksParser.parseBySeries(seriesUrl);
//
//        // Assert
//        assertEquals(1, bookUrls.size());
//        assertEquals("https://example.com/book/3", bookUrls.get(0));
//        verify(documentProvider).getDocument(seriesUrl);
//    }
//
//    @Test
//    void testCanParseAuthor_ValidUrl() {
//        // Arrange
//        authorSelector.setUrlPatterns(List.of("example\\.com/author/.+"));
//
//        // Act
//        boolean canParse = booksParser.canParseAuthor("https://example.com/author/john-doe");
//
//        // Assert
//        assertTrue(canParse);
//    }
//
//    @Test
//    void testCanParseAuthor_InvalidUrl() {
//        // Arrange
//        authorSelector.setUrlPatterns(List.of("example\\.com/author/.+"));
//
//        // Act
//        boolean canParse = booksParser.canParseAuthor("https://example.com/series/fantasy");
//
//        // Assert
//        assertFalse(canParse);
//    }
//
//    @Test
//    void testCanParseAuthor_EmptyPatterns() {
//        // Arrange
//        authorSelector.setUrlPatterns(List.of());
//
//        // Act & Assert
//        assertThrows(IllegalStateException.class, () ->
//                        booksParser.canParseAuthor("https://example.com/author/john-doe"),
//                "URL patterns for author books are not configured");
//    }
//
//    @Test
//    void testParseByAuthor_NullUrl() {
//        // Arrange
//        authorSelector.setUrlPatterns(List.of("example\\.com/author/.+"));
//
//        // Act & Assert
//        assertThrows(IllegalArgumentException.class, () ->
//                        booksParser.parseByAuthor(null),
//                "author URL cannot be null or empty");
//    }
//
//    @Test
//    void testParseByAuthor_EmptySelector() {
//        // Arrange
//        String authorUrl = "https://example.com/author/john-doe";
//        authorSelector.setUrlPatterns(List.of("example\\.com/author/.+"));
//        authorSelector.setBooksSelector("");
//
//        // Act & Assert
//        assertThrows(IllegalStateException.class, () ->
//                        booksParser.parseByAuthor(authorUrl),
//                "Books selector is not configured");
//    }
//
//    @Test
//    void testParseByAuthor_NoBooksFound() throws IOException {
//        // Arrange
//        String authorUrl = "https://example.com/author/john-doe";
//        authorSelector.setBooksSelector(".book-link");
//        authorSelector.setUrlPatterns(List.of("example\\.com/author/.+"));
//
//        String html = "<html><body></body></html>";
//        Document document = Jsoup.parse(html);
//        when(documentProvider.getDocument(authorUrl)).thenReturn(document);
//
//        // Act & Assert
//        assertThrows(IllegalArgumentException.class, () ->
//                        booksParser.parseByAuthor(authorUrl),
//                "No book elements found using selector: .book-link");
//    }
//
//    @Test
//    void testParseByAuthor_NonAnchorElement() throws IOException {
//        // Arrange
//        String authorUrl = "https://example.com/author/john-doe";
//        authorSelector.setBooksSelector(".book-link");
//        authorSelector.setUrlPatterns(List.of("example\\.com/author/.+"));
//
//        String html = "<html><body><div class='book-link'>Book 1</div></body></html>";
//        Document document = Jsoup.parse(html);
//        when(documentProvider.getDocument(authorUrl)).thenReturn(document);
//
//        // Act & Assert
//        assertThrows(IllegalArgumentException.class, () ->
//                        booksParser.parseByAuthor(authorUrl),
//                "Element must be an <a> tag, found: div");
//    }
//
//    @Test
//    void testParseByAuthor_EmptyExcludedElements() throws IOException {
//        // Arrange
//        String authorUrl = "https://example.com/author/john-doe";
//        authorSelector.setBooksSelector(".book-link");
//        authorSelector.setUrlPatterns(List.of("example\\.com/author/.+"));
//        authorSelector.setExcludedElements(List.of());
//
//        String html = "<html><body>" +
//                "<a class='book-link' href='https://example.com/book/1'>Book 1</a>" +
//                "</body></html>";
//        Document document = Jsoup.parse(html);
//        when(documentProvider.getDocument(authorUrl)).thenReturn(document);
//
//        // Act
//        List<String> bookUrls = booksParser.parseByAuthor(authorUrl);
//
//        // Assert
//        assertEquals(1, bookUrls.size());
//        assertEquals("https://example.com/book/1", bookUrls.get(0));
//    }
//
//    @Test
//    void testParseByAuthor_NullDocumentProvider() {
//        // Arrange
//        String authorUrl = "https://example.com/author/john-doe";
//        authorSelector.setBooksSelector(".book-link");
//        authorSelector.setUrlPatterns(List.of("example\\.com/author/.+"));
//        booksParser.setDocumentProvider(null);
//
//        // Act & Assert
//        assertThrows(IllegalStateException.class, () ->
//                        booksParser.parseByAuthor(authorUrl),
//                "DocumentProvider is not configured");
//    }
//}

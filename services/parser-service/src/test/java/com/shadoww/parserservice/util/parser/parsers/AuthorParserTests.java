package com.shadoww.parserservice.util.parser.parsers;

import com.shadoww.parserservice.util.instances.AuthorInstance;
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

public class AuthorParserTests {

    private AuthorParser parser;
    private DocumentProvider documentProvider;

    @BeforeEach
    void setUp() {
        documentProvider = mock(DocumentProvider.class);
        parser = new AuthorParser(documentProvider);
        parser.setNameSelector("h1.author-name");
        parser.setBiographySelector("div.bio");
        parser.setUrlPatterns(List.of("test\\.com\\/author\\/.+"));
    }

    @Test
    void testParse_validDocumentWithAllFields() throws IOException {
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                    <div class="bio">Author biography</div>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName());
        assertEquals("Author biography", author.getBiography());
    }

    @Test
    void testParse_validDocument_withoutBiography() throws IOException {
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName());
        assertNull(author.getBiography());
    }

    @Test
    void testParse_invalidURLPattern_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse("https://invalid.com/author/1"));
    }

    @Test
    void testParse_missingName_throwsException() throws IOException {
        Document doc = Jsoup.parse("<html><body><div class='bio'>bio</div></body></html>");
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        assertThrows(IllegalArgumentException.class, () -> parser.parse("https://test.com/author/1"));
    }

    @Test
    void testParse_documentProviderIsNull_throwsException() throws IOException {
        parser.setDocumentProvider(null);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            parser.parse("https://test.com/author/1");
        });
        assertTrue(ex.getMessage().contains("DocumentProvider is not configured"));
    }

    @Test
    void testParse_documentProviderReturnsNull_throwsException() throws IOException {
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(null);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            parser.parse("https://test.com/author/1");
        });
        assertTrue(ex.getMessage().contains("Cannot parse author from empty document"));
    }

    @Test
    void testParse_scopeElementNotFound_throwsException() throws IOException {
        parser.setScopeSelector("div.author-scope");
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">No scope div</h1>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> parser.parse("https://test.com/author/1"));
        assertTrue(ex.getMessage().contains("Scope element not found"));
    }

    @Test
    void testParse_documentProviderThrowsIOException_throwsException() throws IOException {
        when(documentProvider.getDocument("https://test.com/author/1"))
                .thenThrow(new IOException("Connection failed"));
        IOException ex = assertThrows(IOException.class, () -> {
            parser.parse("https://test.com/author/1");
        });
        assertEquals("Connection failed", ex.getMessage());
    }

    @Test
    void testParse_withContentCleaner_appliesAllCleaningSteps() throws IOException {
        String html = """
                <html><body>
                    <div class="remove">junk</div>
                    <h1 class="author-name"><span>  John Doe  </span></h1>
                    <div class="bio">   Biography with   extra spaces </div>
                </body></html>
                """;
        Document doc = Jsoup.parse(html);
        ContentCleaner cleaner = spy(new ContentCleaner());
        cleaner.setExcludedElements(List.of(".remove"));
        parser.setContentCleaner(cleaner);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName(), "Name should be unwrapped and formatted");
        assertEquals("Biography with extra spaces", author.getBiography(), "Biography should be formatted");
        assertEquals(0, doc.select(".remove").size(), "Excluded elements should be removed");
        verify(cleaner).removeExcludedElements(any());
        verify(cleaner).unwrapElements(any());
        verify(cleaner).formatElements(any());
    }

    @Test
    void testCanParseAuthor_validAndInvalidPatterns() {
        assertTrue(parser.canParseAuthor("https://test.com/author/abc"));
        assertFalse(parser.canParseAuthor("https://example.org/author/abc"));
    }

    @Test
    void testParse_nullOrEmptyUrl_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> parser.parse((String) null));
    }

    @Test
    void testParse_withScopeSelector() throws IOException {
        parser.setScopeSelector("div.author-content");
        Document doc = Jsoup.parse("""
                <html><body>
                    <div class="author-content">
                        <h1 class="author-name">John Doe</h1>
                        <div class="bio">Scoped biography</div>
                    </div>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName());
        assertEquals("Scoped biography", author.getBiography());
    }

    @Test
    void testParse_withoutContentCleaner_skipsCleaning() throws IOException {
        String html = """
                <html><body>
                    <div class="remove">junk</div>
                    <h1 class="author-name"><span>John Doe</span></h1>
                    <div class="bio">Biography</div>
                </body></html>
                """;
        Document doc = Jsoup.parse(html);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        parser.setContentCleaner(null);
        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName(), "Name should remain as is without cleaner");
        assertEquals("Biography", author.getBiography(), "Biography should remain as is");
        assertEquals(1, doc.select(".remove").size(), "Excluded elements should not be removed");
    }

    @Test
    void testParse_uninitializedNameSelector_throwsException() throws IOException {
        parser = new AuthorParser(documentProvider);
        parser.setUrlPatterns(List.of("test\\.com\\/author\\/.+"));
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            parser.parse("https://test.com/author/1");
        });
        assertTrue(ex.getMessage().contains("Name selector is not configured"));
    }

    @Test
    void testParse_multipleNames_selectsFirst() throws IOException {
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                    <h1 class="author-name">Jane Smith</h1>
                    <div class="bio">Biography</div>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName());
        assertEquals("Biography", author.getBiography());
    }

    @Test
    void testParse_multipleBiographies_selectsFirst() throws IOException {
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                    <div class="bio">First Biography</div>
                    <div class="bio">Second Biography</div>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName());
        assertEquals("First Biography", author.getBiography());
    }

    @Test
    void testCanParseAuthor_multipleUrlPatterns() {
        parser.setUrlPatterns(List.of("test\\.com\\/author\\/.+", "example\\.com\\/profile\\/.+"));
        assertTrue(parser.canParseAuthor("https://test.com/author/abc"));
        assertTrue(parser.canParseAuthor("https://example.com/profile/123"));
        assertFalse(parser.canParseAuthor("https://other.com/author/abc"));
    }

    @Test
    void testCanParseAuthor_emptyUrlPatterns_throwsException() {
        parser.setUrlPatterns(List.of());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            parser.canParseAuthor("https://test.com/author/abc");
        });
        assertTrue(ex.getMessage().contains("Matchers are not configured"));
    }

    @Test
    void testParse_complexBiographyWithContentCleaner() throws IOException {
        String html = """
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                    <div class="bio"><p>  <span>Nested biography</span> with spaces  </p></div>
                </body></html>
                """;
        Document doc = Jsoup.parse(html);
        ContentCleaner cleaner = spy(new ContentCleaner());
        parser.setContentCleaner(cleaner);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName());
        assertEquals("Nested biography with spaces", author.getBiography());
        verify(cleaner).unwrapElements(any());
        verify(cleaner).formatElements(any());
    }

    @Test
    void testParse_emptyScopeSelector_usesBody() throws IOException {
        parser.setScopeSelector("");
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                    <div class="bio">Biography</div>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName());
        assertEquals("Biography", author.getBiography());
    }

    @Test
    void testSetNameSelector_null_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            parser.setNameSelector(null);
        });
        assertEquals("Name selector cannot be null", ex.getMessage());
    }

    @Test
    void testSetBiographySelector_null_allowsNull() throws IOException {
        parser.setBiographySelector(null);
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                    <div class="bio">Biography</div>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName());
        assertNull(author.getBiography());
    }

    @Test
    void testSetUrlPatterns_null_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            parser.setUrlPatterns(null);
        });
        assertEquals("URL patterns cannot be null", ex.getMessage());
    }

    @Test
    void testSetBiographySelector_empty_skipsBiography() throws IOException {
        parser.setBiographySelector("");
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                    <div class="bio">Biography</div>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        AuthorInstance author = parser.parse("https://test.com/author/1");

        assertEquals("John Doe", author.getName());
        assertNull(author.getBiography());
    }

    @Test
    void testParse_nullDocument_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            parser.parse((Document) null);
        });
        assertTrue(ex.getMessage().contains("Document cannot be null"));
    }

    @Test
    void testSetNameSelector_empty_throwsException() throws IOException {
        parser.setNameSelector("");
        Document doc = Jsoup.parse("""
                <html><body>
                    <h1 class="author-name">John Doe</h1>
                </body></html>
                """);
        when(documentProvider.getDocument("https://test.com/author/1")).thenReturn(doc);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            parser.parse("https://test.com/author/1");
        });
        assertTrue(ex.getMessage().contains("Name selector is not configured"));
    }
}
//package com.shadoww.parserservice.util.parser.parsers;
//
//import com.shadoww.parserservice.util.instances.AuthorInstance;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Document;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.MockedStatic;
//
//import java.io.IOException;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.mockStatic;
//
//public class AuthorParserTests {
//
//    private AuthorParser authorParser;
//
//    @BeforeEach
//    void setUp() {
//        authorParser = new AuthorParser();
//        authorParser.setMatcher("test\\.com\\/author\\/.+");
//        authorParser.setNameSelector("h1.author-name");
//        authorParser.setBiographySelector("div.biography");
//        authorParser.setDeleteElements(List.of("script", "style"));
//    }
//
//    @Test
//    void testCanParseAuthor_ValidUrl() {
//        String url = "https://test.com/author/123";
//        assertTrue(authorParser.canParseAuthor(url));
//    }
//
//    @Test
//    void testCanParseAuthor_InvalidUrl() {
//        String url = "https://other.com/author/123";
//        assertFalse(authorParser.canParseAuthor(url));
//    }
//
//    @Test
//    void testParseAuthor_SuccessWithBiography() throws IOException {
//        String html = """
//            <html>
//                <body>
//                    <script>console.log('remove me')</script>
//                    <style>body {background: red;}</style>
//                    <h1 class="author-name">Іван Франко</h1>
//                    <div class="biography">Великий український письменник.</div>
//                </body>
//            </html>
//            """;
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.getDocument(anyString()))
//                    .thenReturn(Jsoup.parse(html));
//
//            AuthorInstance author = authorParser.parseAuthor("https://test.com/author/123");
//
//            assertNotNull(author);
//            assertEquals("Іван Франко", author.getName());
//            assertEquals("Великий український письменник.", author.getBiography());
//        }
//    }
//
//    @Test
//    void testParseAuthor_SuccessWithoutBiography() throws IOException {
//        String html = """
//            <html>
//                <body>
//                    <h1 class="author-name">Леся Українка</h1>
//                </body>
//            </html>
//            """;
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.getDocument(anyString()))
//                    .thenReturn(Jsoup.parse(html));
//
//            authorParser.setBiographySelector(null); // щоб не шукати біографію
//            AuthorInstance author = authorParser.parseAuthor("https://test.com/author/456");
//
//            assertNotNull(author);
//            assertEquals("Леся Українка", author.getName());
//            assertNull(author.getBiography());
//        }
//    }
//
//    @Test
//    void testParseAuthor_ThrowsIfNameMissing() {
//        String html = """
//            <html>
//                <body>
//                    <div class="biography">Текст біографії без імені</div>
//                </body>
//            </html>
//            """;
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.getDocument(anyString()))
//                    .thenReturn(Jsoup.parse(html));
//
//            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
//                authorParser.parseAuthor("https://test.com/author/789");
//            });
//
//            assertEquals("Автор не може бути без імені!", ex.getMessage());
//        }
//    }
//}
//

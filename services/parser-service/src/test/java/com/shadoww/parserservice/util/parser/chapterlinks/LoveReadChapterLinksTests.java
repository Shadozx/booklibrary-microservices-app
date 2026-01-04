package com.shadoww.parserservice.util.parser.chapterlinks;

import com.shadoww.parserservice.util.parser.config.LoveReadConfig;
import com.shadoww.parserservice.util.parser.exepction.ParsingException;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LoveReadChapterLinksTests {

    private DocumentProvider documentProvider;
    private LoveReadChapterLinks chapterLinks;

    @BeforeEach
    void setup() {
        documentProvider = mock(DocumentProvider.class);
        chapterLinks = new LoveReadChapterLinks(documentProvider);
    }

    @Test
    void testGetChapterLinks_success() throws IOException {
        Document main = mock(Document.class);
        Element linkElement = mock(Element.class);
        when(main.select("div.readBook > a")).thenReturn(new Elements(linkElement));
        when(linkElement.attr("href")).thenReturn("http://example.com/book?p=1");

        Document firstPage = mock(Document.class);
        Element chapter1 = mock(Element.class);
        Element chapter2 = mock(Element.class);
        Element chapter3 = mock(Element.class);

        // Елементи з числами 1, 2, 3
        when(firstPage.select(LoveReadConfig.CHAPTERS_LINKS_SELECTOR))
                .thenReturn(new Elements(chapter1, chapter2, chapter3));

        when(chapter1.text()).thenReturn("1");
        when(chapter2.text()).thenReturn("2");
        when(chapter3.text()).thenReturn("3");

        when(documentProvider.getDocument("http://example.com/book?p=1")).thenReturn(firstPage);

        List<String> links = chapterLinks.getChapterLinks("someUrl", main);

        assertEquals(3, links.size());
        assertEquals("http://example.com/book?p=1", links.get(0));
        assertEquals("http://example.com/book?p=2", links.get(1));
        assertEquals("http://example.com/book?p=3", links.get(2));
    }

    @Test
    void testGetChapterLinks_noDivReadBookA_throwsParsingException() {
        Document main = mock(Document.class);
        when(main.select("div.readBook > a")).thenReturn(new Elements()); // порожній список

        ParsingException ex = assertThrows(ParsingException.class, () -> {
            chapterLinks.getChapterLinks("url", main);
        });

        assertEquals("No chapter link found in main document", ex.getMessage());
    }

    @Test
    void testGetChapterLinks_documentProviderReturnsNull_throwsParsingException() throws IOException {
        Document main = mock(Document.class);
        Element linkElement = mock(Element.class);
        when(main.select("div.readBook > a")).thenReturn(new Elements(linkElement));
        when(linkElement.attr("href")).thenReturn("http://example.com/book?p=1");

        when(documentProvider.getDocument("http://example.com/book?p=1")).thenReturn(null);

        ParsingException ex = assertThrows(ParsingException.class, () -> {
            chapterLinks.getChapterLinks("url", main);
        });
        assertEquals("Failed to fetch first page for chapters", ex.getMessage());
    }

    @Test
    void testGetChapterLinks_noChapterLinks_throwsParsingException() throws IOException {
        Document main = mock(Document.class);
        Element linkElement = mock(Element.class);
        when(main.select("div.readBook > a")).thenReturn(new Elements(linkElement));
        when(linkElement.attr("href")).thenReturn("http://example.com/book?p=1");

        Document firstPage = mock(Document.class);
        when(firstPage.select(LoveReadConfig.CHAPTERS_LINKS_SELECTOR)).thenReturn(new Elements());

        when(documentProvider.getDocument("http://example.com/book?p=1")).thenReturn(firstPage);

        ParsingException ex = assertThrows(ParsingException.class, () -> {
            chapterLinks.getChapterLinks("url", main);
        });
        assertTrue(ex.getMessage().contains("Page is not valid to parse"));
    }

    @Test
    void testGetChapterLinks_chapterTextNotANumber_throwsNumberFormatException() throws IOException {
        Document main = mock(Document.class);
        Element linkElement = mock(Element.class);
        when(main.select("div.readBook > a")).thenReturn(new Elements(linkElement));
        when(linkElement.attr("href")).thenReturn("http://example.com/book?p=1");

        Document firstPage = mock(Document.class);
        Element chapter = mock(Element.class);
        when(firstPage.select(LoveReadConfig.CHAPTERS_LINKS_SELECTOR)).thenReturn(new Elements(chapter));
        when(chapter.text()).thenReturn("abc"); // Некоректне число

        when(documentProvider.getDocument("http://example.com/book?p=1")).thenReturn(firstPage);

        assertThrows(NumberFormatException.class, () -> {
            chapterLinks.getChapterLinks("url", main);
        });
    }

    @Test
    void testGetChapterLinks_documentProviderThrowsIOException() throws IOException {
        Document main = mock(Document.class);
        Element linkElement = mock(Element.class);
        when(main.select("div.readBook > a")).thenReturn(new Elements(linkElement));
        when(linkElement.attr("href")).thenReturn("http://example.com/book?p=1");

        when(documentProvider.getDocument("http://example.com/book?p=1")).thenThrow(new IOException("IO error"));

        IOException ex = assertThrows(IOException.class, () -> {
            chapterLinks.getChapterLinks("url", main);
        });
        assertEquals("IO error", ex.getMessage());
    }

    @Test
    void testGetChapterLinks_linkWithoutPParam_replacementDoesNotChange() throws IOException {
        Document main = mock(Document.class);
        Element linkElement = mock(Element.class);
        when(main.select("div.readBook > a")).thenReturn(new Elements(linkElement));
        when(linkElement.attr("href")).thenReturn("http://example.com/book");

        Document firstPage = mock(Document.class);
        Element chapter1 = mock(Element.class);
        when(firstPage.select(LoveReadConfig.CHAPTERS_LINKS_SELECTOR)).thenReturn(new Elements(chapter1));
        when(chapter1.text()).thenReturn("1");

        when(documentProvider.getDocument("http://example.com/book")).thenReturn(firstPage);

        List<String> links = chapterLinks.getChapterLinks("url", main);

        // оскільки немає параметра p=, заміна не відбудеться, і посилання залишиться як є
        assertEquals(1, links.size());
        assertEquals("http://example.com/book", links.get(0));
    }
}
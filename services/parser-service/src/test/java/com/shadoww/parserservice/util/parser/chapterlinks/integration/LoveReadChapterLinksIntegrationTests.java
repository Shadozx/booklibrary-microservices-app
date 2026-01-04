package com.shadoww.parserservice.util.parser.chapterlinks.integration;

import com.shadoww.parserservice.util.parser.chapterlinks.LoveReadChapterLinks;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class LoveReadChapterLinksIntegrationTests {


    private static Stream<Arguments> booksLinks() {
        return Stream.of(
                Arguments.of("https://loveread.ec/book-comments.php?book=25173", 67)
                ,
                // одна з перших книг сайту 2012 року
                Arguments.of("https://loveread.ec/book-comments.php?book=335", 124)
                ,
                // одна з нових книг сайту 2024 року
                Arguments.of("https://loveread.ec/book-comments.php?book=110671", 69)
        );
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("booksLinks")
    public void testGetChapterLinks_realPage(String bookUrl, int expectedChapterLinksCount) throws IOException {
        LoveReadChapterLinks chapterLinks = new LoveReadChapterLinks(new DefaultDocumentProvider());


        // Завантажуємо сторінку через Jsoup (можна також через documentProvider, але тут явно)
        Document mainDoc = Jsoup.connect(bookUrl).get();

        List<String> links = chapterLinks.getChapterLinks(bookUrl, mainDoc);

        // Перевіряємо, що ми отримали очікувану кількість сторінок
        assertEquals(expectedChapterLinksCount, links.size());

        // Перевіряємо, що посилання мають коректний формат (наприклад, що кожне посилання містить параметр p= і номер)
        for (int i = 1; i <= links.size(); i++) {
            assertTrue(links.get(i - 1).contains("p=" + i), "Link " + i + " не містить правильного параметра p=");
        }
    }
}

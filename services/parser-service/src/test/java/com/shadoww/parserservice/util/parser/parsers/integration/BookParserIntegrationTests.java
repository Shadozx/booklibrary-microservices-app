package com.shadoww.parserservice.util.parser.parsers.integration;

import com.shadoww.parserservice.util.instances.BookInstance;
import com.shadoww.parserservice.util.parser.factories.ParserFactory;
import com.shadoww.parserservice.util.parser.parsers.BookParser;
import com.shadoww.parserservice.util.parser.provider.CachingRedisDocumentProvider;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.net.URL;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class BookParserIntegrationTests {

    private static Stream<Arguments> booksProvider() {
        return Stream.of(
                Arguments.of("http://loveread.ec/view_global.php?id=6972", "Приключения Шерлока Холмса")
                ,
                Arguments.of("https://1.librebook.me/the_prince/", "Государь")
                ,
//                Arguments.of("https://4italka.su/nauka_obrazovanie/delovaya_literatura/3533/fulltext.htm", "«Менеджер Мафии. Руководство для корпоративного Макиавелли»"),
//                Arguments.of("https://4italka.su/nauka_obrazovanie/delovaya_literatura/3533.htm", "«Менеджер Мафии. Руководство для корпоративного Макиавелли»"),
                Arguments.of("https://coollib.net/b/450181-adrian-goldsuorsi-yuliy-tsezar-polkovodets-imperator-legenda", "Юлий Цезарь. Полководец, император, легенда [Адриан Голдсуорси] (fb2)")
                ,
                Arguments.of("https://coollib.in/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya", "Моральні листи до Луцілія [Луцій Анней Сенека] (fb2)")
                ,
                Arguments.of("https://coollib.xyz/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya", "Моральні листи до Луцілія [Луцій Анней Сенека] (fb2)")
//                ,
//                Arguments.of("http://flibusta.site/b/648733", "История Французской революции. Том 1 (fb2)")
//                ,
//                Arguments.of("https://www.rulit.me/author/grin-robert/master-igry-download-399293.html", "Мастер Игры [Mastery - ru][calibre 2.45.0]")
//                ,
//                Arguments.of("https://www.rulit.me/books/master-igry-download-399293.html", "Мастер Игры [Mastery - ru][calibre 2.45.0]")
        );
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("booksProvider")
    void testParseRealBooks(String url, String expectedTitle) throws IOException {
        BookParser parser = ParserFactory.createParserForHost(new URL(url).getHost(), new CachingRedisDocumentProvider()).getBookParser();
        assertNotNull(parser, "Парсер не створено для URL: " + url);

        assertTrue(parser.canParseBook(url), "Парсер не підтримує URL: " + url);

        BookInstance book = parser.parse(url);

        assertNotNull(book, "Результат парсингу null для " + url);
        assertNotNull(book.getTitle(), "Назва книги відсутня для " + url);
        assertFalse(book.getTitle().isEmpty(), "Назва книги порожня для " + url);

        // Перевіряємо, що очікувана назва є в заголовку (регістр неважливий)
        assertTrue(book.getTitle().toLowerCase().contains(expectedTitle.toLowerCase()),
                String.format("Для URL %s очікувалась назва '%s', але отримано '%s'", url, expectedTitle, book.getTitle()));
    }
}

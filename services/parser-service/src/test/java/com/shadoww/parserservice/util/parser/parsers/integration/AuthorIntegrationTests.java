package com.shadoww.parserservice.util.parser.parsers.integration;

import com.shadoww.parserservice.util.instances.AuthorInstance;
import com.shadoww.parserservice.util.parser.factories.ParserFactory;
import com.shadoww.parserservice.util.parser.parsers.AuthorParser;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class AuthorIntegrationTests {

    private static Stream<Arguments> authorUrlsProvider() {
        return Stream.of(
                Arguments.of("http://loveread.ec/biography-author.php?author=Mark-Avreliy-Antonin", "Марк Аврелий Антонин")
//                ,
//                Arguments.of("https://coollib.net/a/112937-lutsiy-anney-seneka", "Луцій Анней Сенека")
//                ,
//                Arguments.of("https://coollib.net/a/188490-adrian-goldsuorsi", "Адриан Голдсуорси")
//                ,
//                Arguments.of("https://1.librebook.me/list/person/nikolo_makiavelli", "Николо Макиавелли")
//                ,
//                Arguments.of("http://flibusta.site/a/235892", "Дональд Робертсон")
//                ,
//                Arguments.of("https://www.rulit.me/authors/grin-robert", "Грин Роберт")
        );
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("authorUrlsProvider")
    void testAuthorParsingIntegration(String url, String expectedAuthorName) throws IOException {
        String host = extractHostFromUrl(url);
        Parser parser = ParserFactory.createParserForHost(host);
        assertNotNull(parser, "Parser не створено для хоста: " + host);

        AuthorParser authorParser = parser.getAuthorParser();

        assertNotNull(authorParser, "AuthorParser відсутній для хоста: " + host);
        assertTrue(authorParser.canParseAuthor(url), "AuthorParser не підтримує URL: " + url);

        AuthorInstance author = authorParser.parse(url);

        assertNotNull(author);
        System.out.println(author);
        assertEquals(expectedAuthorName, author.getName());
    }


    // Допоміжний метод для отримання хосту
    private String extractHostFromUrl(String url) {
        try {
            return new URI(url).getHost();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Некоректний URL: " + url);
        }
    }
}

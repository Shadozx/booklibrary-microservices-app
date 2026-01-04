package com.shadoww.parserservice.util.parser.parsers.integration;

import com.shadoww.parserservice.util.parser.factories.ParserFactory;
import com.shadoww.parserservice.util.parser.parsers.BooksParser;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class BooksParserIntegrationTests {

    private static Stream<Arguments> authorBooksUrlsProvider() {
        return Stream.of(
                Arguments.of("http://loveread.ec/biography-author.php?author=Mark-Avreliy-Antonin", 2)
                ,
                Arguments.of("https://coollib.net/a/112937-lutsiy-anney-seneka", 4)
                ,
                Arguments.of("https://coollib.net/a/188490-adrian-goldsuorsi", 4)
//                ,
//                Arguments.of("https://1.librebook.me/list/person/nikolo_makiavelli", 10)
//                ,
//                Arguments.of("https://flibusta.site/a/168916", 16)

        );
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("authorBooksUrlsProvider")
    public void testParsingAuthorBooks(String url, int expectedBooksCount) throws IOException {


        String host = extractHostFromUrl(url);

        Parser parser = ParserFactory.createParserForHost(host);

        assertNotNull(parser, "Parser не створено для хоста: " + host);

        BooksParser booksParser = parser.getBooksParser();


        assertNotNull(booksParser, "BooksParser відсутній для хоста: " + host);
        assertTrue(booksParser.canParseAuthor(url), "BooksParser не підтримує URL: " + url);

        // Act
        List<String> actualBookUrls = booksParser.parseByAuthor(url);

        System.out.println(actualBookUrls);

        // Assert
        assertFalse(actualBookUrls.isEmpty(), "No book URLs parsed from: " + url);
        assertEquals(expectedBooksCount, actualBookUrls.size(), String.format("Кількість книг автора не збігаються! Має бути %s, а є - %s", expectedBooksCount, actualBookUrls.size()));
    }

    private static Stream<Arguments> seriesBooksUrlsProvider() {
        return Stream.of(
                Arguments.of("http://loveread.ec/series-books.php?id=814", 10)
                ,
                Arguments.of("https://coollib.net/s/54885", 6)
//                ,
//                Arguments.of("https://flibusta.site/s/14225", 18)
        );
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("seriesBooksUrlsProvider")
    void testParsingBookSeriesBooks(String url, int expectedBooksCount) throws IOException {
        String host = extractHostFromUrl(url);

        Parser parser = ParserFactory.createParserForHost(host);

        assertNotNull(parser, "Parser не створено для хоста: " + host);

        BooksParser booksParser = parser.getBooksParser();


        assertNotNull(booksParser, "BooksParser відсутній для хоста: " + host);
        assertTrue(booksParser.canParseBookSeries(url), "BooksParser не підтримує URL: " + url);

        // Act
        List<String> actualBookUrls = booksParser.parseBySeries(url);

        System.out.println(actualBookUrls);

        // Assert
        assertFalse(actualBookUrls.isEmpty(), "No book URLs parsed from: " + url);
        assertEquals(expectedBooksCount, actualBookUrls.size(), String.format("Кількість книг серії не збігаються! Має бути %s, а є - %s", expectedBooksCount, actualBookUrls.size()));
    }


    // Допоміжний метод для отримання хосту
    private String extractHostFromUrl(String url) {
        try {
            return new URI(url).getHost();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Некоректний URL: " + url);
        }
    }


//    private Stream g() {
//
//        return Stream.of(
//                //                Arguments.of("http://loveread.ec/biography-author.php?author=Mark-Avreliy-Antonin", List.of(
////                        "http://loveread.ec/book-comments.php?book=78370" //Наедине с собой"
////                        ,
////                        "http://loveread.ec/book-comments.php?book=95039" //""Размышления. В чем наше благо? Готовому перейти Рубикон (сборник)"
////                ))
////                ,
////                Arguments.of("https://coollib.net/a/112937-lutsiy-anney-seneka", List.of(
////                        "https://coollib.net/b/289339-solon-vidlunnya-zolotogo-viku-antologiya-piznoyi-latinskoyi-poeziyi-v-perekladah-andriya-sodomori",
////                        "https://coollib.net/b/411624-lutsiy-anney-seneka-dialogi",
////                        "https://coollib.net/b/152358-lutsiy-anney-seneka-moralni-listi-do-lutsiliya",
////                        "https://coollib.net/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya"
////                ))
////                ,
////                Arguments.of("https://coollib.net/a/188490-adrian-goldsuorsi", List.of(
////                        "https://coollib.net/b/745135-adrian-goldsuorsi-vindolanda-vindolanda",
////                        "https://coollib.net/b/745134-adrian-goldsuorsi-vindolanda-vindolanda",
////                        "https://coollib.net/b/473000-adrian-goldsuorsi-oktavian-avgust-revolyutsioner-stavshiy-imperatorom",
////                        "https://coollib.net/b/450181-adrian-goldsuorsi-yuliy-tsezar-polkovodets-imperator-legenda"
////                ))
////                ,
//                Arguments.of("https://1.librebook.me/list/person/nikolo_makiavelli", List.of(
//                        "https://1.librebook.me/gosudar__po_tu_storonu_dobra_i_zla",
//                        "https://1.librebook.me/opisanie_togo__kak_izbavilsia_gercog_valentino_ot_vitellocco_vitelli",
//                        "https://1.librebook.me/zolotoi_osel",
//                        "https://1.librebook.me/rassujdeniia_o_pervoi_dekade_tita_liviia",
//                        "https://1.librebook.me/jizn_kastruchcho_kastrakani_iz_lukki",
//                        "https://1.librebook.me/o_tom__kak_nadlejit_postupat_s_vosstavshimi_jiteliami_valdikiany",
//                        "https://1.librebook.me/iskusstvo_voiny_nikolo_makiavelli",
//                        "https://1.librebook.me/sochineniia_5",
//                        "https://1.librebook.me/the_prince",
//                        "https://1.librebook.me/evropeiskaia_novella_vozrojdeniia"
//                ))
//        );
//    }
}

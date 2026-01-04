package com.shadoww.parserservice.util.parser.parsers;

import com.shadoww.parserservice.util.parser.factories.ParserFactory;
import com.shadoww.parserservice.util.parser.provider.CachingRedisDocumentProvider;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

public class LibreBookParserTests {

    @Disabled
    @Test
    public void testParseBook() throws IOException {
        String url = "https://1.librebook.me/joseph_fouch_";
        Parser parser = ParserFactory.createParserForHost(new URL(url).getHost(), new CachingRedisDocumentProvider());

        BookParser bookParser = parser.getBookParser();

        System.out.println(bookParser.parse(url));

        String firstChapterUrl = "https://1.librebook.me/joseph_fouch_/vol1/2";

        ChapterParser chapterParser = parser.getChapterParser();


        System.out.println(chapterParser.parse(new CachingRedisDocumentProvider().getDocument(firstChapterUrl)));

        System.out.println(chapterParser.getStatistics());
    }
}

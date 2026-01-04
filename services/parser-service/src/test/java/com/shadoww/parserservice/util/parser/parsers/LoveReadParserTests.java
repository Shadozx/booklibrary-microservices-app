//package com.shadoww.parserservice.util.parser.parsers;
//
//import com.shadoww.parserservice.util.instances.BookInstance;
//import com.shadoww.parserservice.util.parser.chapterlinks.LoveReadChapterLinks;
//import com.shadoww.parserservice.util.parser.factories.ParserFactory;
//import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Document;
//import org.junit.jupiter.api.Test;
//
//import java.io.IOException;
//import java.net.URL;
//import java.nio.file.Files;
//import java.nio.file.Path;
//
//public class LoveReadParserTests {
//
//    private static final String BASE_PATH = "src/test/resources/pages/";
//
//    @Test
//    public void testBookPage() throws IOException {
//        String url = "https://loveread.ec/book-comments.php?book=25173";
//
//
////        Files.write(Path.of(BASE_PATH, "loveread_sherlock.html"), new DefaultDocumentProvider().getDocument(url).html().getBytes());
//
//        Parser parser = ParserFactory.createParserForHost(new URL(url).getHost());
//
//        Document document = Jsoup.parse(Path.of(BASE_PATH, "loveread_sherlock.html").toFile(), "UTF-8");
//        BookParser bookParser = parser.getBookParser();
//
//        String chapterUrl = "https://loveread.ec/read_book.php?id=76991&p=15";
//
////        System.out.println(new LoveReadChapterLinks().getChapterLinks(url, new DefaultDocumentProvider().getDocument(url)));
//        var chapters = parser.parseParallelChapters(url, new BookInstance());
////        var chapters =parser.parseDocument(new DefaultDocumentProvider().getDocument(chapterUrl));
//
//
//        for(var c : chapters) {
//            System.out.println(c.getTitle());
//            System.out.println(c.getTextElements());
//            System.out.println("-".repeat(20));
//        }
////        System.out.println(bookParser.parse(url).getDescription().equals(bookParser.parse(document).getDescription()));
//
////        parser.parseBook(url);
//    }
//}

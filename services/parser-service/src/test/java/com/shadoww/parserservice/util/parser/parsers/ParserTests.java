//package com.shadoww.parserservice.util.parser.parsers;
//
//import com.shadoww.api.util.texformatters.elements.TextElement;
//import com.shadoww.api.util.texformatters.elements.TextElements;
//import com.shadoww.api.util.texformatters.types.ElementType;
//import com.shadoww.parserservice.helper.BookUtils;
//import com.shadoww.parserservice.util.instances.BookInstance;
//import com.shadoww.parserservice.util.instances.ChapterInstance;
//import com.shadoww.parserservice.util.parser.factories.LoveReadParserFactory;
//import com.shadoww.parserservice.util.parser.factories.ParserFactory;
//import com.shadoww.parserservice.util.parser.provider.ProxyDocumentProvider;
//import com.shadoww.parserservice.util.parser.statistics.ChapterParserStatistics;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.*;
//import org.jsoup.select.Elements;
//import org.junit.jupiter.api.*;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.junit.jupiter.params.ParameterizedTest;
//import org.junit.jupiter.params.provider.Arguments;
//import org.junit.jupiter.params.provider.MethodSource;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.io.*;
//import java.net.URL;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.*;
//import java.util.concurrent.atomic.AtomicInteger;
//import java.util.stream.Collectors;
//import java.util.stream.IntStream;
//import java.util.stream.Stream;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//@ExtendWith(MockitoExtension.class)
////@TestInstance(TestInstance.Lifecycle.PER_CLASS)
//public class ParserTests {
//
////    private MockedStatic<ParserHelper> parserHelperMock;
////    @BeforeAll
////    public void setUp() {
////        parserHelperMock = mockStatic(ParserHelper.class);
////
////
////        parserHelperMock.when(()->ParserHelper.parseImage(anyString())).thenAnswer(invocation->{
////            System.out.println("fake method");
////            System.out.println("Mocked parser helper");
////            String url = invocation.getArgument(0);
////            ImageInstance fake = new ImageInstance();
////            fake.setFileName("mocked");
////            fake.setContentType("image/jpeg");
////            fake.setData(new byte[5]);
////            return fake;
////        });
////
////        parserHelperMock.when(() -> ParserHelper.addChapterImage(any()))
////                .thenAnswer(invocation -> {
////                    System.out.println("fake method");
////                    ImageInstance instance = new ImageInstance();
////
////                    instance.setFileName("mock photo");
////                    instance.setData(new byte[5]);
////                    return instance;
////                });
//////                .thenCallRealMethod();
////
////        parserHelperMock.when(()->ParserHelper.getDocument(anyString())).thenCallRealMethod();
////    }
////
////
////    @Test
////    public void testMockedParseImage() throws Exception {
////        ImageInstance img = ParserHelper.parseImage("http://example.com");
////        assertEquals("mocked", img.getFileName());
////    }
////    @AfterAll
////    public void tearDown() {
////        parserHelperMock.close(); // обов’язково закриваємо мок після завершення
////    }
//
//    @Test
//    public void parseBook() throws IOException {
//
////        String url = "https://coollib.net/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya";
////        url = "https://librebook.me/joseph_fouch_";
////
////        String host = new URL(url).getHost();
////
////        Parser parser = ParserFactory.createParserForHost(host);
////
////        BookInstance book = new BookInstance();//parser.parseBook(url);
////        parser.parseChapters(url, book);
////        System.out.println(parser.getChapterParser().getStatistics());
//
//        Elements elements = Jsoup.parse("<div class=\"name qwerty\">djdjd</div><div id=\"name\">id name</div>").select("div");
//        for (var e : elements) {
//            String id = e.id();
//            String className = e.className();
//            String tagName = e.tagName();
//            String src = e.attr("href");
//            System.out.println(src);
//            System.out.printf("Id - %s, class - %s, tag - %s\n", getExistingValueOrNone(id), getExistingValueOrNone(className), getExistingValueOrNone(tagName));
//        }
//    }
//
//    private String getExistingValueOrNone(String value) {
//        return (Objects.nonNull(value) && !value.isEmpty()) ? value : "none";
//    }
//
//    private static Stream<Arguments> chaptersProvider() {
//        return Stream.of(
////                Arguments.of("https://coollib.net/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya", 131),
////                Arguments.of("https://coollib.xyz/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya", 131),
////                Arguments.of("https://coollib.in/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya", 131),
////                Arguments.of("https://coollib.cc/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya", 131),
////                Arguments.of("http://loveread.ec/view_global.php?id=67498", 34)//,
////                Arguments.of("http://loveread.ec/view_global.php?id=6971", 13),
//                Arguments.of("http://loveread.ec/view_global.php?id=44143")
////                Arguments.of("https://librebook.me/the_prince/", 27)//,
////                Arguments.of("https://4italka.su/nauka_obrazovanie/delovaya_literatura/3533/fulltext.htm", 53),
////                Arguments.of("http://flibusta.site/b/671697", 2)
////                Arguments.of("https://rulit.me/books/dolina-uzhasa-download-101113.html", 16)
//        );
//    }
//
//    @ParameterizedTest
//    @MethodSource("chaptersProvider")
//    public void testChapters(String url, int expectedAmountChapters) throws IOException {
//
//        long start = System.currentTimeMillis();
//        System.out.println(start);
//
//        Parser parser = ParserFactory.createParserForHost(new URL(url).getHost());
//
//        BookInstance book = createTestBook();
//        List<ChapterInstance> chapters = parser.parseParallelChapters(url, book);
//
//        System.out.println(parser.getChapterParser().getStatistics());
//        System.out.println("Len chapters: " + chapters.size());
//
////        System.out.println("Chapters:");
////        chapters.forEach(c->{
////            System.out.println("Title:" + c.getTitle());
////            System.out.println("---------");
////
////        });
//
//        long end = System.currentTimeMillis();
//        System.out.println(end);
//        System.out.printf("Time spent %d seconds\n", (end - start) / 1000);
//
//        assertEquals(expectedAmountChapters, chapters.size(), String.format("Кількість розділів книги не збігаються! Має бути '%s' а є - '%s'", expectedAmountChapters, chapters.size()));
//    }
//
//    private static Stream<Arguments> booksFileProvider() {
//        return Stream.of(
////                coollib
////                Arguments.of("https://coollib.net/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya", "coollib.net_Моральні_листи_до_Луцілія_[Луцій_Анней_Сенека]_(fb2)")
////                ,
////                Arguments.of("https://coollib.xyz/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya", "coollib.net_Моральні_листи_до_Луцілія_[Луцій_Анней_Сенека]_(fb2)")
////                ,
////                Arguments.of("https://coollib.net/b/397236-dzhon-edvard-uilyams-avgust", "coollib.net_Август_[Джон_Эдвард_Уильямс]_(fb2)")
////                ,
////                flibusta
////                Arguments.of("http://flibusta.site/b/605766", "flibusta.site_Думай_как_римский_император_(fb2)")
////                ,
////                Arguments.of("http://flibusta.site/b/671697", 2)
////                ,
////                librebook
////                Arguments.of("https://librebook.me/the_prince/", 27)
////                ,
////                4italka
////                Arguments.of("https://4italka.su/nauka_obrazovanie/delovaya_literatura/3533/fulltext.htm", 53)
//
////                ,
////                Arguments.of("https://rulit.me/books/dolina-uzhasa-download-101113.html", 16)
////                ,
//                Arguments.of("http://loveread.ec/view_global.php?id=6972", "loveread.ec_Приключения_Шерлока_Холмса")
////                ,
////                Arguments.of("http://loveread.ec/view_global.php?id=25173", "loveread.ec_Записки_о_Шерлоке_Холмсе")
////                ,
////                Arguments.of("http://loveread.ec/view_global.php?id=76991", "loveread.ec_48_законов_власти")
////                ,
////                Arguments.of("http://loveread.ec/view_global.php?id=44143", "loveread.ec_Великий_Наполеон._Моя_любовница_-_власть")
//        );
//    }
//
//    @ParameterizedTest
//    @MethodSource("booksFileProvider")
//    public void testCheckParsedBook(String url, String fileName) throws IOException {
//
//        BookInstance expectedInstance = BookUtils.loadBookInstanceFromJson(fileName);
//
//        var chapters = new ArrayList<>(expectedInstance.getChapters());
//        chapters.forEach(c -> c.setTextElements(c.getTextElements().stream().filter(e -> !e.hasType(ElementType.Image)).collect(Collectors.toCollection(TextElements::new))));
//        chapters.remove(0);
//        AtomicInteger counter = new AtomicInteger(1);
//
//        chapters.forEach(c -> c.setChapterNumber(counter.getAndIncrement()));
//        expectedInstance.setChapters(chapters);
//        BookInstance instance = getBookInstance(url);
//
//        Assertions.assertTrue(compareBookInstance(expectedInstance, instance), "Books are not equal!");
//    }
//
//    @ParameterizedTest
//    @MethodSource("booksFileProvider")
//    public void testPrePrepareBooks(String url, String fileName) throws IOException {
//        BookInstance expectedInstance = BookUtils.loadBookInstanceFromJson(fileName);
//
//        fileName = "loveread.ec_Приключения_Шерлока_Холмса_test";
//
////        BookInstance instance = BookUtils.loadBookInstanceFromJson(fileName);
//        BookInstance instance = getBookInstance(url);
//
//        System.out.println("Expected amount: " + expectedInstance.getChapters().size());
//        System.out.println("Current amount: " + instance.getChapters().size());
//
//        if (expectedInstance.getChapters().size() > instance.getChapters().size()) {
//            throw new RuntimeException("Expected instance has more chapters than parsed book");
//        }
//
//        if (!compareBookInstance(expectedInstance, instance)) {
////            BookUtils.saveBookInstanceToJson(fileName, instance);
//        }
//    }
//
//
//    private static Stream<Arguments> booksProvider() {
//
//        return Stream.of(
////                Arguments.of("https://coollib.net/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya")
////                ,
////                Arguments.of("https://coollib.net/b/397236-dzhon-edvard-uilyams-avgust")
////                ,
////                Arguments.of("http://flibusta.site/b/605766")
////                ,
////                Arguments.of("http://loveread.ec/view_global.php?id=6972")
////                Arguments.of("http://loveread.ec/contents.php?id=6972")
//        );
//    }
//
//    //    @ParameterizedTest
////    @MethodSource("booksProvider")
//    @Test
//    public void testPrepare() throws IOException {
////        String url = "http://loveread.ec/view_global.php?id=76991";
//        String url = "http://loveread.ec/view_global.php?id=44143";
//
//        String host = new URL(url).getHost();
//
//        BookInstance bookInstance = getBookInstance(url);
//
////        BookUtils.saveBookInstanceToJson(host + "_" + bookInstance.getTitle().replaceAll(" ", "_") + "_" + TestHelper.getCurrentDateString(),  bookInstance);
////        BookUtils.saveBookInstanceToJson(fileName,  bookInstance);
//        System.out.println(host + "_" + bookInstance.getTitle());
////        BookUtils.saveBookInstanceToJson(host + "_" + bookInstance.getTitle().replaceAll("\\s+", "_").replaceAll("[\"\']",""), bookInstance);
//
//    }
//
//   /* @Test
//    public void testStatistics() throws IOException {
//        Document page = ParserHelper.getDocument("https://coollib.net/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya/read");
//
//        page.select("sup").remove();
//        page.select("a").remove();
//
//        Element frd = page.select("#frd").first();
//
//        removeComments(frd);
//
//        ChapterParserStatistics statistics = new ChapterParserStatistics();
//
//        statistics.addNode(frd);
//
//        System.out.println(statistics);
//
//    }
//*/
//    private void removeComments(Node node) {
//        // If the node is a comment, remove it
//        if (node instanceof Comment) {
//            node.remove();
//        }
//
//        // Recursively process child nodes (if any)
//        for (Node child : node.childNodes()) {
//            removeComments(child);
//        }
//    }
//
//    /*private BookInstance getTestFileDocumentBookInstance(String host, String fileName) throws IOException {
//        Parser parser = ParserFactory.createParserForHost(host);
//
//
//        Path path = Path.of(BookUtils.BASE_PATH.replace("books", "pages"), "coolib.net_book.txt");
////        Files.write(path, document.html().getBytes());
//
//        Document document = Jsoup.parse(new String(Files.readAllBytes(path)));
//
//        BookInstance bookInstance = new BookInstance();
//        bookInstance.setTitle("test_book");
//
//        List<ChapterInstance> chapterInstanceList = parser.getChapterParser().parse(document);
//        bookInstance.setChapters(chapterInstanceList);
//
//        return bookInstance;
//    }
//*/
//    private BookInstance getBookInstance(String url) throws IOException {
//        long start = System.currentTimeMillis();
//
//        Parser parser = new LoveReadParserFactory().createParser();//ParserFactory.createParserForHost(new URL(url).getHost());
//
//        BookInstance instance = parser.parseBook(url);
//        List<ChapterInstance> chapterInstanceList = parser.parseParallelChapters(url, instance);
//        instance.setChapters(chapterInstanceList);
//
//        System.out.println("Chapter images count: " + instance.getChapters().stream().filter(c -> Objects.nonNull(c.getImages())).mapToLong(c -> c.getImages().size()).sum());
//        System.out.println(parser.getChapterParser().getStatistics());
//
////        AtomicInteger imageCounter = new AtomicInteger(1);
////        chapterInstanceList.stream().flatMap(c -> c.getTextElements().stream()).filter(e -> e.hasType(ElementType.Image)).forEach(e -> e.addAttribute("filename", imageCounter.getAndIncrement() + ".jpg"));
//        chapterInstanceList.forEach(c -> c.setTextElements(c.getTextElements().stream().filter(e -> !e.hasType(ElementType.Image)).collect(Collectors.toCollection(TextElements::new))));
//
//
//        System.out.printf("Time spent: %s seconds %n", (System.currentTimeMillis() - start) / 1000);
//
//        return instance;
//    }
//
//    private boolean compareBookInstance(BookInstance first, BookInstance second) {
//        // Ensure both books have the same number of chapters
//        if (first.getChapters().size() != second.getChapters().size()) {
//            System.out.println("The books have a different number of chapters.");
//            System.out.println("First has " + first.getChapters().size());
//            System.out.println("Second has " + second.getChapters().size());
//            return false;
//        } else {
//            // Compare each chapter
//            boolean areBooksIdentical = true;
//            for (int i = 0; i < first.getChapters().size(); i++) {
//                ChapterInstance firstChapter = first.getChapters().get(i);
//                ChapterInstance secondChapter = second.getChapters().get(i);
//
//                if (firstChapter.getChapterNumber() != secondChapter.getChapterNumber()) {
//                    System.out.println("Chapter number is different!");
//                    System.out.println("First chapter number is " + firstChapter.getChapterNumber());
//                    System.out.println("Second chapter number is " + secondChapter.getChapterNumber());
//
//                    areBooksIdentical = false;
//
//                    break;
//                }
//
//                // Check if the titles match (optional, but helps to catch structural differences)
//                if (!firstChapter.getTitle().equals(secondChapter.getTitle())) {
//                    System.out.println("Chapter titles do not match at index " + i);
//                    areBooksIdentical = false;
//
//                    break;
//                }
//
////                if (firstChapter.getTextElements().stream().filter(e->!e.hasType(ElementType.Image)).toList().size() != secondChapter.getTextElements().stream().filter(e->!e.hasType(ElementType.Image)).toList().size()) {
//                if (firstChapter.getTextElements().size() != secondChapter.getTextElements().size()) {
//                    System.out.println("Text elements differs in first book's chapter: \"" + firstChapter.getTitle() + "\" and second books' chapter: \"" + secondChapter.getTitle() + "\"");
//                    System.out.println("First book's chapter text element size:" + firstChapter.getTextElements().size());
//
//                    System.out.println("Second book's chapter text element size:" + secondChapter.getTextElements().size());
//
//                    areBooksIdentical = false;
//
////                    break;
//                }
//
//                // Compare the chapter text content
//                String firstChapterText = firstChapter.getTextElements().toPatternText();//convect(firstChapter.getTextElements());
//                String secondChapterText = secondChapter.getTextElements().toPatternText();//convect(secondChapter.getTextElements());
//
//
//                if (!firstChapterText.equals(secondChapterText)) {
//                    System.out.println("Text content differs in first book's chapter: \"" + firstChapter.getTitle() + "\" and second books' chapter: \"" + secondChapter.getTitle() + "\"");
//
//                    System.out.println("Difference:");
//
//                    for (int j = 0; j < firstChapter.getTextElements().size(); j++) {
//                        TextElement firstTextElement = firstChapter.getTextElements().get(j);
//
//                        if (secondChapter.getTextElements().size() <= j) {
//                            System.out.printf("Number %s. %n", j);
//                            System.out.println("First chapter:" + firstTextElement);
//
////                            break;
//                        }
//
//                        TextElement secondTextElement = secondChapter.getTextElements().get(j);
//
//
//                        if (!Objects.equals(firstTextElement, secondTextElement)) {
//                            System.out.printf("Number %s. %n", j);
//                            System.out.println("First chapter:" + firstTextElement);
//                            System.out.println("Second chapter:" + secondTextElement);
//                            System.out.println("-----------------------");
//                        }
//
//                    }
//
//                    System.out.println("===================================");
//                    areBooksIdentical = false;
//
//                    break;
//                }
//            }
//
//            if (areBooksIdentical) {
//                System.out.println("The books are identical.");
//            } else {
//                System.out.println("The books are not identical.");
//
//            }
//
//            return areBooksIdentical;
//        }
//
//    }
//
//    private static String convect(TextElements elements) {
//        return elements.stream().filter(t -> !t.hasType(ElementType.Image)).map(TextElement::toPatternText).collect(Collectors.joining("\n")).trim();
//    }
//
//
//    private void writeBookInstance(String fileName, BookInstance instance) {
//
//        List<ChapterInstance> chapterInstanceList = instance.getChapters();
//
//        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/test/resources/books/" + fileName + ".txt", true))) {
//
//            writeText(writer, "Book title:" + instance.getTitle());
//
//            writeText(writer, "Description:" + instance.getDescription());
//            writeText(writer, "Chapter amount: " + instance.getChapters().size());
//            writeText(writer, "Book images:" + instance.getChapters().stream().mapToLong(c -> c.getImages().size()).sum());
//
//            for (var c : chapterInstanceList) {
//                writer.newLine();
//                writeText(writer, "Chapter title: " + c.getTitle());
//
//                writeText(writer, c.getTextElements().toPatternText());
//
//                writer.write("============");
//            }
//
//            writer.newLine();
//            System.out.println("Текст успішно додано до файлу: " + fileName);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    private void writeText(BufferedWriter writer, String text) throws IOException {
//        writer.write(text);
//        writer.newLine();
//        writer.newLine();
//    }
//
//    @Test
//    public void testPage() throws IOException {
//        String bookUrl = "http://loveread.ec/view_global.php?id=91648";
//
//
//        String urlForChapters = bookUrl.replace("view_global", "read_book") + "&p=";
//
//        Document firstPage = ParserHelper.getDocument(urlForChapters + 1);
//
//        int amount = firstPage.select("body > table > tbody > tr:nth-child(2) > td > table > tbody > tr > td.tb_read_book div.navigation a")
//                .stream()
//                .filter(a -> a.text().matches("-?\\d+(\\.\\d+)?"))
//                .map(a -> Integer.parseInt(a.text()))
//                .max(Integer::compareTo)
//                .orElse(0);
//        IntStream.range(1, amount + 1)
//                .mapToObj(n -> urlForChapters + n)
//                .forEach(System.out::println);
//
//        System.out.println(amount);
////        List<String> links = new ArrayList<>();
////
////        if (!numbers.isEmpty()) {
////
////            for (int n = 1; n <= numbers.get(numbers.size() - 1); n++) {
////                links.add(urlForChapters + n);
////            }
////
////        }
//
////        System.out.println(links);
//    }
//
//
//    private BookInstance createTestBook() {
//
//        return new BookInstance(
//                "test book",
//                "test description"
//        );
//    }
//
//
//}

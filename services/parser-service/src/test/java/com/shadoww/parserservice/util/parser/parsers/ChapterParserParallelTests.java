//package com.shadoww.parserservice.util.parser.parsers;
//
//import com.shadoww.api.util.texformatters.TextFormatter;
//import com.shadoww.api.util.texformatters.elements.TextElement;
//import com.shadoww.api.util.texformatters.elements.TextElements;
//import com.shadoww.api.util.texformatters.types.ElementType;
//import com.shadoww.parserservice.util.instances.BookInstance;
//import com.shadoww.parserservice.util.instances.ChapterInstance;
//import com.shadoww.parserservice.util.instances.ImageInstance;
//import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
//import com.shadoww.parserservice.util.parser.selectors.ChapterSelector;
//import com.shadoww.parserservice.util.parser.selectors.ChapterSelectors;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Document;
//import org.jsoup.nodes.Element;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.MockedStatic;
//
//import java.io.IOException;
//import java.util.List;
//import java.util.Stack;
//import java.util.concurrent.*;
//import java.util.concurrent.atomic.AtomicReference;
//import java.util.stream.IntStream;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//public class ChapterParserParallelTests {
//    private ChapterParser chapterParser;
//    private ChapterSelectors chapterSelectors;
//
//    @BeforeEach
//    public void setUp() {
//        chapterParser = new ChapterParser(processor);
//        chapterSelectors = new ChapterSelectors();
//
//        // Налаштування селекторів, як у createLoveReadParser
//        ChapterSelector selector = new ChapterSelector();
//        selector.setSelector("div.tb_read_book");
//        selector.setTitles(List.of("div.take_h1"));
//        selector.setTextSelector(">div, >p, img");
//
//        AtomicReference<ParagraphProcessor> paragraphAtomicReference = new AtomicReference<>();
//        paragraphAtomicReference.set((el, current, chapterImages, book) -> {
//            if (el.tagName().equals("p") && el.hasClass("strong")) {
//                TextElement element = ParserHelper.formatText(el.tagName("b").removeAttr("class"), ElementType.Other);
//                return new TextElements(List.of(element));
//            } else if (el.tagName().equals("p")) {
//                TextElement element = ParserHelper.formatText(el, ElementType.ParagraphProcessor);
//                return new TextElements(List.of(element));
//            } else if (el.tagName().equals("img")) {
//                ImageInstance image = ParserHelper.addChapterImage(el);
//                current.addChapterImage(image);
//                chapterImages.add(image);
//                TextElement element = ParserHelper.formatText(el.attr("src", image.getFileName()), ElementType.Image);
//                return new TextElements(List.of(element));
//            } else if (el.hasClass("em")) {
//                TextElement element = ParserHelper.formatText(el.tagName("i").removeAttr("class"), ElementType.Other);
//                return new TextElements(List.of(element));
//            } else if (el.tagName().equals("div")) {
//                TextElements elements = new TextElements();
//                el.children().forEach(c -> elements.addAll(paragraphAtomicReference.get().getParagraphProcessor(c, current, chapterImages, book)));
//                return elements;
//            }
//            return new TextElements();
//        });
//
//        selector.setParagraphProcessor(paragraphAtomicReference.get());
//        chapterSelectors.add(selector);
//        chapterSelectors.setChapterLinks((url, main) -> List.of("page1", "page2"));
//        chapterParser.setChapterSelectors(chapterSelectors);
//    }
//
//
//    @Test
//    public void testMocking() throws IOException {
//        class Mocked {
//
//            public List<Document> getParallelDocument() {
//                ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
//
//                List<String> urls = List.of("page1", "page2");
//
//                List<Callable<Document>> tasks = urls.stream().map(u -> (Callable<Document>) () -> processPage(u)).toList();
//
//                List<Document> results = new Stack<>();
//
//                int pagesProcessedCount = 0;
//
//                try {
//                    List<Future<Document>> futures = executorService.invokeAll(tasks);
//
//                    try {
//
//                        for (var future : futures) {
//                            var document = future.get();
//
//                            if (document != null) {
//                                results.add(document);
//                                pagesProcessedCount++;
//                            }
//                        }
//                    } catch (RuntimeException | ExecutionException e) {
//                        System.out.println(e.getMessage());
//                        System.out.println("Stopped processing chapter instances");
//
//
//                        futures.forEach(f -> f.cancel(true));
//                    }
//
//                } catch (InterruptedException e) {
//                    System.out.println(e.getMessage());
//                    System.out.println("All processed interepted. Stop processing parsing chapter instances!");
//
//                    Thread.currentThread().interrupt();
//                } finally {
//                    executorService.shutdownNow();
//                }
//
//                System.out.println("Processed pages are " + pagesProcessedCount);
//                return results;
//            }
//
//            public void getDocument() {
//                try {
//                    ParserHelper.getDocument("page1");
//                } catch (IOException e) {
//                    throw new RuntimeException(e);
//                }
//            }
//
//            public Document processPage(String url) throws IOException {
//                return ParserHelper.getDocument(url);
//            }
//        }
//
////        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
////
////            mocked.when(() -> ParserHelper.getDocument(anyString())).thenAnswer(i -> {
////                System.out.println("Working mocked method!");
////                return Jsoup.parse("Test");
////            });
////
////            var m = new Mocked();
////
////            m.getParallelDocument();
////
////        }
//
////        var m = new Mocked();
////        when(m.processPage(any())).thenAnswer(i -> {
////            System.out.println("Working mocked method!");
////            return Jsoup.parse("Test");
////        });
////
////        m.getParallelDocument();
//        Mocked m = spy(new Mocked());
//
//        doAnswer(i -> {
//            System.out.println("Working mocked method!");
//            return Jsoup.parse("Test");
//        }).when(m).processPage(any());
//
//        m.getParallelDocument();
//    }
//
//    @Test
//    void testParseParallelTwoPages() throws IOException {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Chapter %d</div>
//                        <p>Text of chapter %d</p>
//                        <img src="img%d.jpg"/>
//                    </div>
//                </body>
//                </html>
//                """;
//
//        Document doc1 = Jsoup.parse(String.format(html, 1, 1, 1));
//        Document doc2 = Jsoup.parse(String.format(html, 2, 2, 2));
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
////            mocked.when(() -> ParserHelper.getDocument("page1")).thenReturn(doc1);
////            mocked.when(() -> ParserHelper.getDocument("page2")).thenReturn(doc2);
//
//            mocked.when(() -> ParserHelper.getDocument(anyString()))
//                    .thenAnswer(inv -> {
//                        synchronized (ParserHelper.class) {
//                            String url = inv.getArgument(0);
//                            System.out.println("Thread: " + Thread.currentThread().getName() + " -> getDocument(" + url + ")");
//                            if (url.contains("page1")) return doc1;
//                            if (url.contains("page2")) return doc2;
//                            if (url.contains("dummy")) return doc1;
//                            throw new IllegalArgumentException("Unexpected URL: " + url);
//                        }
//                    });
//
//            mocked.when(() -> ParserHelper.addChapterImage(any()))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(), any()))
//                    .thenAnswer(i -> TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1]));
//            BookInstance book = new BookInstance();
//
//            List<ChapterInstance> chapters = chapterParser.parseParallel("dummy_url", book);
//
//            assertEquals(2, chapters.size(), "Expected two chapters");
//            assertEquals("Chapter 1", chapters.get(0).getTitle(), "Chapter 1 title mismatch");
//            assertEquals("Chapter 2", chapters.get(1).getTitle(), "Chapter 2 title mismatch");
//            assertEquals(2, chapters.get(0).getTextElements().size(), "Expected two text elements in Chapter 1");
//            assertEquals(2, chapters.get(1).getTextElements().size(), "Expected two text elements in Chapter 2");
//            assertEquals(2, chapterParser.getChapterImages().size(), "Expected two images");
//            assertEquals(1, chapters.get(0).getChapterNumber(), "Expected chapter number 1");
//            assertEquals(2, chapters.get(1).getChapterNumber(), "Expected chapter number 2");
//            assertEquals(2, chapterParser.getStatistics().getPagesParsed(), "Expected two pages parsed");
//        }
//    }
//
//    @Test
//    void testParseParallelWithErrorInOneThread() throws IOException {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Chapter 1</div>
//                        <p>Text</p>
//                    </div>
//                </body>
//                </html>
//                """;
//        Document doc = Jsoup.parse(html);
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.getDocument("page1")).thenReturn(doc);
//            mocked.when(() -> ParserHelper.getDocument("page2")).thenThrow(new IOException("Failed to load page"));
//            mocked.when(() -> ParserHelper.addChapterImage(any()))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(), any()))
//                    .thenAnswer(i -> TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1]));
//
//            assertThrows(RuntimeException.class, () -> chapterParser.parseParallel("dummy_url", new BookInstance()),
//                    "Expected RuntimeException due to IOException in one thread");
//        }
//    }
//
//    @Test
//    void testParseParallelEmptyLinks() throws IOException {
//        chapterParser.setChapterSelectors(null);
//        chapterSelectors.setChapterLinks(null);
//        chapterSelectors.setChapterLinks((url, main) -> List.of());
//
//        chapterParser.setChapterSelectors(chapterSelectors);
//
//        List<ChapterInstance> chapters = chapterParser.parseParallel("http://loveread.ec", new BookInstance());
//
//        assertTrue(chapters.isEmpty(), "Expected empty chapters list for empty links");
//        assertEquals(0, chapterParser.getStatistics().getPagesParsed(), "Expected zero pages parsed");
//    }
//
//    @Test
//    void testParseParallelImageSynchronization() throws IOException {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Chapter %d</div>
//                        <img src="img%d.jpg"/>
//                    </div>
//                </body>
//                </html>
//                """;
//        Document doc1 = Jsoup.parse(String.format(html, 1, 1));
//        Document doc2 = Jsoup.parse(String.format(html, 2, 2));
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.getDocument("page1")).thenReturn(doc1);
//            mocked.when(() -> ParserHelper.getDocument("page2")).thenReturn(doc2);
//            mocked.when(() -> ParserHelper.addChapterImage(any()))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(), any()))
//                    .thenAnswer(i -> TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1]));
//
//            List<ChapterInstance> chapters = chapterParser.parseParallel("dummy_url", new BookInstance());
//
//            assertEquals(2, chapters.size(), "Expected two chapters");
//            assertEquals(2, chapterParser.getChapterImages().size(), "Expected two images");
//            assertTrue(chapterParser.getChapterImages().stream().anyMatch(img -> img.getFileName().equals("img1.jpg")));
//            assertTrue(chapterParser.getChapterImages().stream().anyMatch(img -> img.getFileName().equals("img2.jpg")));
//        }
//    }
//
//    @Test
//    void testParseParallelWithSwitcher() throws IOException {
//        chapterSelectors.setSwitcher(elements -> elements.first() != null && elements.first().hasClass("invalid"));
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="invalid">Invalid</div>
//                    </div>
//                </body>
//                </html>
//                """;
//        Document doc = Jsoup.parse(html);
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.getDocument(any())).thenReturn(doc);
//            mocked.when(() -> ParserHelper.addChapterImage(any()))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(), any()))
//                    .thenAnswer(i -> TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1]));
//
//            List<ChapterInstance> chapters = chapterParser.parseParallel("dummy_url", new BookInstance());
//
//            assertTrue(chapters.isEmpty(), "Expected empty chapters due to switcher");
//        }
//    }
//
//    @Test
//    void testParseParallelLargeNumberOfPages() throws IOException {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Chapter %d</div>
//                        <p>Text</p>
//                    </div>
//                </body>
//                </html>
//                """;
//        List<String> links = IntStream.range(1, 51)
//                .mapToObj(i -> "page" + i)
//                .toList();
//        chapterSelectors.setChapterLinks((url, main) -> links);
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.getDocument(any()))
//                    .thenAnswer(a -> Jsoup.parse(String.format(html, links.indexOf(a.getArguments()[0]) + 1)));
//            mocked.when(() -> ParserHelper.addChapterImage(any()))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(), any()))
//                    .thenAnswer(i -> TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1]));
//
//            List<ChapterInstance> chapters = chapterParser.parseParallel("dummy_url", new BookInstance());
//
//            assertEquals(50, chapters.size(), "Expected 50 chapters");
//            assertEquals("Chapter 50", chapters.get(49).getTitle());
//            assertEquals(50, chapterParser.getStatistics().getPagesParsed());
//        }
//    }
//}
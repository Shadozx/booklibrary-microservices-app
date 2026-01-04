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
//import java.util.concurrent.atomic.AtomicReference;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.mockStatic;
//
//public class ChapterParserTests {
//    private ChapterParser chapterParser;
//    private ChapterSelectors chapterSelectors;
//
//    @BeforeEach
//    public void setUp() {
//        chapterParser = new ChapterParser(processor);
//        chapterSelectors = new ChapterSelectors();
//
//        // Налаштування селекторів, подібних до createLoveReadParser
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
//            } else if (el.hasClass("div")) {
//                TextElements elements = new TextElements();
//
//                el.children().forEach(c -> elements.addAll(paragraphAtomicReference.get().getParagraphProcessor(c, current, chapterImages, book)));
//
//                return elements;
//            }
//            return new TextElements();
//        });
//
//        selector.setParagraphProcessor(paragraphAtomicReference.get());
//        chapterSelectors.add(selector);
//        chapterParser.setChapterSelectors(chapterSelectors);
//
//    }
//
//    @Test
//    public void testParseChapterWithImage() {
//
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Chapter with Image</div>
//                        <img src="https://example.com/image.jpg" />
//                    </div>
//                </body>
//                </html>
//                """;
//        Document doc = Jsoup.parse(html);
//        BookInstance book = new BookInstance();
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.addChapterImage(any(Element.class)))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        System.out.println(element);
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(Element.class), any(ElementType.class)))
//                    .thenAnswer(i ->
//                            TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1])
//                    );
//
//
//            List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//            assertEquals(1, chapters.size(), "Expected one chapter");
//            ChapterInstance chapter = chapters.get(0);
//            assertEquals(1, chapter.getTextElements().size(), "Expected one text element (image)");
//            assertTrue(chapter.getTextElements().get(0).hasType(ElementType.Image), "Expected image element");
//            assertEquals("https://example.com/image.jpg", chapter.getImages().get(0).getFileName(), "Expected correct image filename");
//        }
//    }
//
//
//    @Test
//    public void testParseSingleChapterWithTitleAndText() {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Chapter 1: Introduction</div>
//                            <p>This is the first paragraph.</p>
//                            <p class="strong">Bold text</p>
//                    </div>
//                </body>
//                </html>
//                """;
//        Document doc = Jsoup.parse(html);
//        BookInstance book = new BookInstance();
//
//        List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//        assertEquals(1, chapters.size(), "Expected one chapter");
//        ChapterInstance chapter = chapters.get(0);
//        assertEquals("Chapter 1: Introduction", chapter.getTitle(), "Chapter title mismatch");
//        assertEquals(2, chapter.getTextElements().size(), "Expected two text elements");
//        assertEquals("This is the first paragraph.", chapter.getTextElements().get(0).attr("text"), "ParagraphProcessor text mismatch");
//        assertTrue(chapter.getTextElements().get(0).hasType(ElementType.ParagraphProcessor), "ParagraphProcessor type mismatch");
//        assertEquals("<b>Bold text</b>", chapter.getTextElements().get(1).attr("text"), "Bold text mismatch");
//        assertTrue(chapter.getTextElements().get(1).hasType(ElementType.Other), "Bold text type mismatch");
//
//        assertEquals(1, chapter.getChapterNumber(), "Expected chapter number 1");
//        assertEquals(1, chapterParser.getStatistics().getPagesParsed(), "Expected one page parsed");
//    }
//
//    @Test
//    public void testParseMultipleChapters() {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Chapter 1</div>
//                            <p>ParagraphProcessor 1</p>
//                        <div class="take_h1">Chapter 2</div>
//                            <p>ParagraphProcessor 2</p>
//                            <p class="em">Italic text</p>
//                    </div>
//                </body>
//                </html>
//                """;
//        Document doc = Jsoup.parse(html);
//        BookInstance book = new BookInstance();
//
//        List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//        assertEquals(2, chapters.size(), "Expected two chapters");
//        assertEquals("Chapter 1", chapters.get(0).getTitle(), "Chapter 1 title mismatch");
//        assertEquals(1, chapters.get(0).getTextElements().size(), "Expected one text elements in Chapter 1");
//        assertEquals("Chapter 2", chapters.get(1).getTitle(), "Chapter 2 title mismatch");
//        assertEquals(2, chapters.get(1).getTextElements().size(), "Expected two text elements in Chapter 2");
//
//        assertEquals(1, chapters.get(0).getChapterNumber(), "Expected chapter number 1");
//        assertEquals(2, chapters.get(1).getChapterNumber(), "Expected chapter number 2");
//    }
//
//    @Test
//    public void testParseEmptyDocument() {
//        String html = "<html><body></body></html>";
//        Document doc = Jsoup.parse(html);
//        BookInstance book = new BookInstance();
//
//        List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//        assertTrue(chapters.isEmpty(), "Expected empty chapters list for empty document");
//        assertEquals(1, chapterParser.getStatistics().getPagesParsed(), "Expected one page parsed");
//    }
//
//    @Test
//    public void testParseChapterWithoutTitle() {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div>
//                            <p>ParagraphProcessor without title</p>
//                        </div>
//                    </div>
//                </body>
//                </html>
//                """;
//        Document doc = Jsoup.parse(html);
//        BookInstance book = new BookInstance();
//
//        List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//        assertEquals(1, chapters.size(), "Expected one chapter");
//        assertEquals("* * *", chapters.get(0).getTitle(), "Expected default title");
//        assertEquals(1, chapters.get(0).getTextElements().size(), "Expected one text element");
//        assertEquals("ParagraphProcessor without title", chapters.get(0).getTextElements().get(0).attr("text"), "ParagraphProcessor text mismatch");
//    }
//
//    @Test
//    public void testParseWithInvalidSelector() {
//        ChapterSelectors invalidSelectors = new ChapterSelectors();
//        ChapterSelector selector = new ChapterSelector();
//        selector.setSelector("div.invalid");
//        selector.setTextSelector("p");
//        invalidSelectors.add(selector);
//
//        chapterParser.setChapterSelectors(invalidSelectors);
//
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
//        BookInstance book = new BookInstance();
//
//        List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//        assertTrue(chapters.isEmpty(), "Expected empty chapters list for invalid selector");
//    }
//
//    @Test
//    public void testMixedElementsOutOfOrder() {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Mixed Chapter</div>
//                        <img src="img1.jpg"/>
//                        <p>ParagraphProcessor 1</p>
//                        <div>Some <b>inline</b> text</div>
//                        <p>ParagraphProcessor 2</p>
//                        <img src="img2.jpg"/>
//                    </div>
//                </body>
//                </html>
//                """;
//        Document doc = Jsoup.parse(html);
//        BookInstance book = new BookInstance();
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.addChapterImage(any(Element.class)))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        System.out.println(element);
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(Element.class), any(ElementType.class)))
//                    .thenAnswer(i ->
//                            TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1])
//                    );
//
//            List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//            assertEquals(1, chapters.size());
//            ChapterInstance chapter = chapters.get(0);
//
//            assertEquals("Mixed Chapter", chapter.getTitle());
//            assertTrue(chapter.getTextElements().stream().anyMatch(e -> e.hasType(ElementType.ParagraphProcessor)));
//            assertTrue(chapter.getTextElements().stream().anyMatch(e -> e.hasType(ElementType.Image)));
//
//        }
//    }
//
//    @Test
//    void testNestedElements() {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Nested Chapter</div>
//                        <div>
//                            <img src="nested.jpg"/>
//                            <p>
//                                Nested image paragraph
//                            </p>
//                        </div>
//                    </div>
//                </body>
//                </html>
//                """;
//
//        Document doc = Jsoup.parse(html);
//        BookInstance book = new BookInstance();
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.addChapterImage(any(Element.class)))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        System.out.println(element);
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(Element.class), any(ElementType.class)))
//                    .thenAnswer(i ->
//                            TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1])
//                    );
//
////            mocked.when(() -> ParserHelper.formatText(any(), eq(ElementType.Other))).thenAnswer(i -> i.getArguments()[0]);
////            mocked.when(() -> ParserHelper.formatText(any(), eq(ElementType.Image))).thenReturn(new TextElement(ElementType.Image, Map.of("filename", instance.getFileName())));
//
//
//            List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//            assertEquals(1, chapters.size());
//            ChapterInstance chapter = chapters.get(0);
//
//            assertEquals("Nested Chapter", chapter.getTitle());
//            assertEquals(2, chapter.getTextElements().size());
//            assertTrue(chapter.getTextElements().stream().anyMatch(e -> e.hasType(ElementType.Image)));
//            assertTrue(chapter.getTextElements().stream().anyMatch(e -> e.hasType(ElementType.ParagraphProcessor)));
//            assertEquals("Nested image paragraph", chapter.getTextElements().stream().filter(e -> e.hasType(ElementType.ParagraphProcessor)).findAny().get().attr("text"));
//            assertEquals("nested.jpg", chapter.getTextElements().stream().filter(e -> e.hasType(ElementType.Image)).findAny().get().attr("filename"));
//        }
//    }
//
//    @Test
//    void testMultipleImagesAndElementsInChapter() {
//        String html = """
//                <html>
//                <body>
//                    <div class="tb_read_book">
//                        <div class="take_h1">Chapter with media</div>
//                        <p>ParagraphProcessor 1</p>
//                        <img src="img1.jpg"/>
//                        <p>ParagraphProcessor 2</p>
//                        <img src="img2.jpg"/>
//                        <p>ParagraphProcessor 3</p>
//                        <img src="img3.jpg"/>
//                    </div>
//                </body>
//                </html>
//                """;
//        Document doc = Jsoup.parse(html);
//        BookInstance book = new BookInstance();
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.addChapterImage(any(Element.class)))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        System.out.println(element);
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(Element.class), any(ElementType.class)))
//                    .thenAnswer(i ->
//                            TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1])
//                    );
//
//            List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//            assertEquals(1, chapters.size());
//            ChapterInstance chapter = chapters.get(0);
//
//            long imgCount = chapter.getTextElements().stream().filter(e -> e.hasType(ElementType.Image)).count();
//            long textCount = chapter.getTextElements().stream().filter(e -> e.hasType(ElementType.ParagraphProcessor)).count();
//
//            assertEquals(3, imgCount);
//            assertEquals(3, textCount);
//        }
//    }
//
//    @Test
//    void testLargeNumberOfChaptersPerformance() {
//        StringBuilder html = new StringBuilder("<html><body>");
//        html.append("<div class=\"tb_read_book\">");
//        for (int i = 1; i <= 120; i++) {
//            html
//                    .append("<div class=\"take_h1\">Chapter ").append(i).append("</div>")
//                    .append("<p>Text of chapter ").append(i).append("</p>");
//        }
//        html.append("</div>");
//        html.append("</body></html>");
//
//        Document doc = Jsoup.parse(html.toString());
//        BookInstance book = new BookInstance();
//
//        List<ChapterInstance> chapters = chapterParser.parse(doc, book);
//
//        assertEquals(120, chapters.size());
//        assertEquals("Chapter 1", chapters.get(0).getTitle());
//        assertEquals("Chapter 120", chapters.get(119).getTitle());
//    }
//
//    @Test
//    public void testUsingMockedGetDocument() throws IOException {
//        chapterSelectors.setChapterLinks((url, main) -> List.of("page1", "page2"));
//
//        String html = """
//            <html>
//            <body>
//                <div class="tb_read_book">
//                    <div class="take_h1">Chapter %d</div>
//                    <p>Text of chapter %d</p>
//                    <img src="img%d.jpg"/>
//                </div>
//            </body>
//            </html>
//            """;
//
//        Document doc1 = Jsoup.parse(String.format(html, 1, 1, 1));
//        Document doc2 = Jsoup.parse(String.format(html, 2, 2, 2));
//
//        try (MockedStatic<ParserHelper> mocked = mockStatic(ParserHelper.class)) {
//            mocked.when(() -> ParserHelper.getDocument("page1")).thenReturn(doc1);
//            mocked.when(() -> ParserHelper.getDocument("page2")).thenReturn(doc1);
//            mocked.when(() -> ParserHelper.addChapterImage(any(Element.class)))
//                    .thenAnswer(a -> {
//                        Element element = (Element) a.getArguments()[0];
//                        System.out.println(element);
//                        ImageInstance instance = new ImageInstance();
//                        instance.setFileName(element.attr("src"));
//                        return instance;
//
//                    });
//            mocked.when(() -> ParserHelper.formatText(any(Element.class), any(ElementType.class)))
//                    .thenAnswer(i ->
//                            TextFormatter.parseToPattern((Element) i.getArguments()[0], (ElementType) i.getArguments()[1])
//                    );
//
//            chapterParser.parse("bookUrl", new BookInstance());
//
//        }
//    }
//
//}
//package com.shadoww.parserservice.util.parser.paragraphprocessor.integration;
//
//import com.shadoww.api.util.texformatters.elements.TextElement;
//import com.shadoww.api.util.texformatters.elements.TextElementImage;
//import com.shadoww.api.util.texformatters.elements.TextElements;
//import com.shadoww.api.util.texformatters.types.ElementType;
//import com.shadoww.parserservice.util.instances.ChapterInstance;
//import com.shadoww.parserservice.util.instances.ImageInstance;
//import com.shadoww.parserservice.util.parser.paragraphprocessor.LoveReadParagraphProcessor;
//import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
//import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
//import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Element;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//public class LoveReadParagraphProcessorIntegrationTests {
//
//    private final LoveReadParagraphProcessor processor = new LoveReadParagraphProcessor();
//    private final ChapterInstance dummyChapter = new ChapterInstance();
//
//    @Test
//    void shouldProcessStrongTag() {
//        String html = "<p class=\"strong\">Strong paragraph</p>";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        TextElements result = processor.getParagraph(element, dummyChapter, List.of());
//
//        assertThat(result).isNotEmpty();
//        assertThat(result.get(0).attr("text")).contains("Strong paragraph");
//    }
//
//    @Test
//    void shouldProcessDivTag() {
//        String html = "<div>Text in div</div>";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        TextElements result = processor.getParagraph(element, dummyChapter, List.of());
//
//        assertThat(result).isNotEmpty();
//        assertThat(result.get(0).attr("text")).contains("Text in div");
//    }
//
//    @Test
//    void shouldProcessDivWithOwnTextAndChildren() {
//        String html = "<div>Intro <p>Child paragraph</p></div>";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        TextElements result = processor.getParagraph(element, dummyChapter, List.of());
//
//        assertThat(result).hasSize(2);
//        assertThat(result.get(0).attr("text")).contains("Intro"); // ownText
//        assertThat(result.get(1).attr("text")).contains("Child paragraph"); // child
//    }
//
//    @Test
//    void shouldProcessDivWithOnlyChildren() {
//        String html = "<div><p>Child paragraph</p></div>";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        TextElements result = processor.getParagraph(element, dummyChapter, List.of());
//
//        assertThat(result).hasSize(1);
//        assertThat(result.get(0).attr("text")).contains("Child paragraph");
//    }
//
//
//    @Test
//    void shouldProcessItalicTag_em() {
//        String html = "<em>Italic text</em>";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        TextElements result = processor.getParagraph(element, dummyChapter, List.of());
//
//        assertThat(result).isNotEmpty();
//        assertThat(result.get(0).attr("text")).contains("Italic text");
//    }
//
//    @Test
//    void shouldProcessItalicTag_i() {
//        String html = "<i>Italic using i tag</i>";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        TextElements result = processor.getParagraph(element, dummyChapter, List.of());
//
//        assertThat(result).isNotEmpty();
//        assertThat(result.get(0).attr("text")).contains("Italic using i tag");
//    }
//
//    @Test
//    void shouldProcessParagraphTag() {
//        String html = "<p>This is a paragraph</p>";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        TextElements result = processor.getParagraph(element, dummyChapter, List.of());
//
//        assertThat(result).isNotEmpty();
//        assertThat(result.get(0).attr("text")).contains("This is a paragraph");
//    }
//
//    @Test
//    void shouldProcessImageTagWithFakeImageProcessor() {
//        ImageProcessor fakeImageProcessor = new FakeImageProcessor();
//        TextFormatterProvider textFormatterProvider = new DefaultTextFormatterProvider(); // або замінник
//
//        LoveReadParagraphProcessor processor = new LoveReadParagraphProcessor(fakeImageProcessor, textFormatterProvider);
//
//        String html = "<img src=\"some-image.jpg\" />";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        ChapterInstance chapter = new ChapterInstance();
//        List<ImageInstance> images = new ArrayList<>();
//
//        TextElements result = processor.getParagraph(element, chapter, images);
//
//        assertThat(result).isNotEmpty();
//        assertThat(result.get(0).hasType(ElementType.Image));
//        assertThat(result.get(0).attr("filename")).isEqualTo("fake-image.jpg");
//    }
//
//
//    @Test
//    void shouldProcessDefaultTag() {
//        String html = "<span>Some span text</span>";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        TextElements result = processor.getParagraph(element, dummyChapter, List.of());
//
//        assertThat(result).isNotEmpty();
//        assertThat(result.get(0).attr("text")).contains("Some span text");
//    }
//
//    @Test
//    void shouldFallbackToDefaultProcessorForUnknownTag() {
//        String html = "<unknown>No processor</unknown>";
//        Element element = Jsoup.parseBodyFragment(html).body().child(0);
//
//        TextElements result = processor.getParagraph(element, dummyChapter, List.of());
//
//        assertThat(result).hasSize(1);
//        assertThat(result.get(0).attr("text")).contains("<unknown>No processor</unknown>");
//        assertThat(result.get(0).hasType(ElementType.Other));
//    }
//
//
//    public class FakeImageProcessor implements ImageProcessor {
//        @Override
//        public TextElements processImage(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
//            return new TextElements(List.of(new TextElementImage("fake-image.jpg")));
//        }
//    }
//}

package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.*;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import jakarta.ws.rs.NotSupportedException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DivTagProcessorTests {

    private ParagraphProcessor paragraphProcessor;
    private TextFormatterProvider textFormatterProvider;
    private DivTagProcessor processor;
    private final ChapterInstance chapter = new ChapterInstance();

    @BeforeEach
    public void setup() {
        paragraphProcessor = mock(ParagraphProcessor.class);
        textFormatterProvider = mock(TextFormatterProvider.class);
        processor = new DivTagProcessor(paragraphProcessor, textFormatterProvider);

        when(paragraphProcessor.getParagraph(
                any(), any(), any())).thenAnswer(i -> {
            Element element = (Element) i.getArguments()[0];
            System.out.println(element);
            return new TextElements(List.of(new TextElementParagraph(element.text())));
        });

    }

    @Test
    public void shouldSupportDivWithClass() {
        Element element = new Element("div").addClass("div");
        assertTrue(processor.supports(element));
    }

    @Test
    public void shouldSupportEpigraph() {
        Element element = new Element("div").addClass("epigraph");
        assertTrue(processor.supports(element));
    }

    @Test
    public void shouldNotSupportOtherElement() {
        Element element = new Element("span").addClass("note");
        assertFalse(processor.supports(element));
    }

    @Test
    public void shouldUseCustomConditionFromConstructor() {
        // Пишемо кастомну умову — тільки <section>
        Predicate<Element> onlySection = el -> el.tagName().equals("section");

        DivTagProcessor customProcessor = new DivTagProcessor(paragraphProcessor, textFormatterProvider, onlySection);

        Element section = new Element("section");
        Element div = new Element("div");

        assertTrue(customProcessor.supports(section));
        assertFalse(customProcessor.supports(div));
    }

    @Test
    public void shouldProcessDivWithOwnTextAndChildren() {
        Element div = new Element("div").text("Own text");
        Element child = new Element("p").text("Child paragraph");
        div.appendChild(child);

        TextElement ownTextElement = new TextElementParagraph("Own text");

        when(textFormatterProvider.formatText(any(), eq(ElementType.Paragraph)))
                .thenReturn(ownTextElement);

        System.out.println(div);
        TextElements result = processor.process(div, chapter, List.of());

        assertEquals(2, result.size());
        assertTrue(result.getFirst() instanceof TextElementParagraph);
        assertTrue(result.get(1) instanceof TextElementParagraph);
        TextElementParagraph paragraph1 = (TextElementParagraph) result.getFirst();
        TextElementParagraph paragraph2 = (TextElementParagraph) result.get(1);


        assertEquals("Own text", paragraph1.getChildren().get(0).attr("text"));
        assertEquals("Child paragraph", paragraph2.getChildren().get(0).attr("text"));
    }

    @Test
    public void shouldProcessDivWithOnlyChildren() {
        Element div = new Element("div");

        Element child1 = new Element("p").text("First");
        Element child2 = new Element("p").text("Second");

        div.appendChild(child1);
        div.appendChild(child2);

        TextElements result = processor.process(div, chapter, List.of());

        assertEquals(2, result.size());
        assertTrue(result.get(0) instanceof TextElementParagraph);
        TextElementParagraph first = (TextElementParagraph) result.get(0);
        assertEquals(1, first.getChildren().size());
        assertEquals("First", first.getChildren().get(0).attr("text"));

        assertTrue(result.get(1) instanceof TextElementParagraph);
        TextElementParagraph second = (TextElementParagraph) result.get(1);
        assertEquals(1, second.getChildren().size());
        assertEquals("Second", second.getChildren().get(0).attr("text"));
    }

    @Test
    public void shouldProcessDivWithOnlyOwnText() {
        Element div = new Element("div").text("Text only");

        when(textFormatterProvider.formatText(
                any(Element.class), eq(ElementType.Paragraph))
        ).thenAnswer(i -> {
            Element element = (Element) i.getArguments()[0];
            System.out.println(element);
            return new TextElementParagraph(element.text());
        });

        TextElements result = processor.process(div, chapter, List.of());

        System.out.println(result);

        assertEquals(1, result.size());
        assertTrue(result.getFirst() instanceof TextElementParagraph);
        TextElementParagraph paragraph = (TextElementParagraph) result.getFirst();
        assertEquals("Text only", paragraph.getChildren().get(0).attr("text"));
    }

    @Test
    public void shouldProcessWithEmptyChild() {
        Element div = new Element("div");
        Element paragraph = new Element("p");

        div.appendChild(paragraph);

        TextElements result = processor.process(div, new ChapterInstance(), List.of());

        assertEquals(1, result.size());
        assertTrue(result.getFirst() instanceof TextElementParagraph);
        TextElementParagraph textElementParagraph = (TextElementParagraph) result.getFirst();

        System.out.println(textElementParagraph);

        assertEquals(1, textElementParagraph.getChildren().size());
    }

    @Test
    public void shouldNotProcessEmptyDiv() {
        Element div = new Element("div");

        TextElements result = processor.process(div, chapter, List.of());

        System.out.println(result);
        assertEquals(0, result.size());
    }

    @Test
    public void shouldContainTextElementTextInsideParagraph() {
        Element div = Jsoup.parse("<div>Hello <i>italic</i> and <b>bold</b> text.</div>").selectFirst("div");

        when(textFormatterProvider.formatText(any(), eq(ElementType.Paragraph)))
                .thenAnswer(invocation -> {
                    Element el = (Element) invocation.getArguments()[0];
                    // Симуляція параграфа з текстом і стилями
                    return new TextElementParagraph(el.text());
                });

        TextElements result = processor.process(div, chapter, List.of());

        assertEquals(1, result.size());
        assertTrue(result.getFirst() instanceof TextElementParagraph);

        TextElementParagraph paragraph = (TextElementParagraph) result.getFirst();

        List<TextElement> children = paragraph.getChildren();
        assertEquals(1, children.size());

        TextElementText textElement = (TextElementText) children.get(0);
        assertEquals("Hello italic and bold text.", textElement.text());
    }


    @Test
    public void shouldIncludeStyledTextElementInParagraph() {
        Element div = Jsoup.parse("<div>This is <i>italic</i> and <b>bold</b>.</div>").selectFirst("div");

        when(textFormatterProvider.formatText(any(), eq(ElementType.Paragraph)))
                .thenAnswer(invocation -> {
                    Element el = (Element) invocation.getArguments()[0];

                    // Симулюємо параграф з children:
                    TextElementText plain = new TextElementText("This is ");
                    TextElementStyled italic = new TextElementStyled("italic", TextElementStyled.Style.ITALIC);
                    TextElementText middle = new TextElementText(" and ");
                    TextElementStyled bold = new TextElementStyled("bold", TextElementStyled.Style.ITALIC);

                    TextElementParagraph paragraph = new TextElementParagraph();

                    paragraph.addChild(plain);
                    paragraph.addChild(italic);
                    paragraph.addChild(middle);
                    paragraph.addChild(bold);
                    paragraph.addText(".");

                    return paragraph;
                });

        TextElements result = processor.process(div, chapter, List.of());

        assertEquals(1, result.size());
        assertTrue(result.getFirst() instanceof TextElementParagraph);

        TextElementParagraph paragraph = (TextElementParagraph) result.getFirst();
        List<TextElement> children = paragraph.getChildren();

        assertEquals(5, children.size());

        assertTrue(children.get(0) instanceof TextElementText);
        assertEquals("This is ", ((TextElementText) children.get(0)).text());

        assertTrue(children.get(1) instanceof TextElementStyled);
        TextElementStyled italic = (TextElementStyled) children.get(1);
        assertEquals("italic", ((TextElementText) italic.getChildren().get(0)).text());

        assertTrue(children.get(2) instanceof TextElementText);
        assertEquals(" and ", ((TextElementText) children.get(2)).text());

        assertTrue(children.get(3) instanceof TextElementStyled);
        TextElementStyled bold = (TextElementStyled) children.get(3);
        assertEquals("bold", ((TextElementText) bold.getChildren().get(0)).text());

        assertTrue(children.get(4) instanceof TextElementText);
        assertEquals(".", ((TextElementText) children.get(4)).text());
    }


    @Disabled
    @Test
    public void test() {
        ParagraphProcessor mockedParagraphProcessor = mock(ParagraphProcessor.class);
        processor = new DivTagProcessor(mockedParagraphProcessor, new DefaultTextFormatterProvider());

        Element div = Jsoup.parse("""
                <div>
                  Some intro <i>italic</i> and <b>bold</b> parts.
                  <p>First paragraph.</p>
                  <p>Second paragraph with <i>emphasis</i>.</p>
                </div>
                """).selectFirst("div");
//        Element div = new Element("div");
//
//        div.appendText("div inner text");
//        div.appendChild(new Element("p").text("paragraph"));
//        div.appendChild(new Element("p").text("text"));

        when(mockedParagraphProcessor.getParagraph(any(Element.class), any(), any())).thenAnswer(i -> {
            Element element = (Element) i.getArguments()[0];

            String tagName = element.tagName();

            return switch (tagName) {
                case "i" ->
                        new ItalicTagProcessor(new DefaultTextFormatterProvider()).process(element, new ChapterInstance(), List.of());
                case "b" ->
                        new StrongTagProcessor(new DefaultTextFormatterProvider()).process(element, new ChapterInstance(), List.of());
                case "p" ->
                        new ParagraphTagProcessor(new DefaultTextFormatterProvider()).process(element, new ChapterInstance(), List.of());
                default -> throw new NotSupportedException("Для інших тегів тут не було продумано логіку");
            };
        });

        System.out.println(div);
        TextElements textElements = processor.process(div, new ChapterInstance(), List.of());

        System.out.println(textElements);
        System.out.println(textElements.toHtml());
    }
}
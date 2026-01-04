package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.*;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ParagraphTagProcessorTests {

    private final TextFormatterProvider formatterProvider = new DefaultTextFormatterProvider();
    private ParagraphTagProcessor processor = new ParagraphTagProcessor(formatterProvider, TagProcessorPredicates.tag("p"));
    private final ChapterInstance chapterInstance = new ChapterInstance();

    @Test
    public void shouldSupportElementByDefaultConstructor() {
        Element element = new Element("p").text("Test");
        assertTrue(processor.supports(element));
    }

    @Test
    public void shouldNotSupportElementByDefaultConstructor() {
        Element element = new Element("div");
        assertFalse(processor.supports(element));
    }

    @Test
    public void shouldSupportElementByCustomCondition() {
        Predicate<Element> condition = (e) -> e.tagName().equals("p") && e.className().equals("note");
        processor = new ParagraphTagProcessor(formatterProvider, condition);

        Element element = new Element("p").addClass("note");

        assertTrue(processor.supports(element));
    }

    @Test
    public void shouldNotSupportElementByCustomCondition() {
        Predicate<Element> condition = (e) -> e.tagName().equals("p") && e.className().equals("note");
        processor = new ParagraphTagProcessor(formatterProvider, condition);

        Element element = new Element("div").addClass("note");

        assertFalse(processor.supports(element));
    }

    @Test
    public void shouldProcessElementWithOwnText() {
        Element paragraph = new Element("p").text("own text");

        TextElementParagraph expected = new TextElementParagraph();
        expected.addChild(new TextElementText("own text"));

        TextElements result = processor.process(paragraph,  chapterInstance, List.of());
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        TextElement firstElement = result.getFirst();
        assertNotNull(firstElement);
        assertTrue(firstElement instanceof TextElementParagraph);

        TextElementParagraph actual = (TextElementParagraph) firstElement;
        assertEquals(expected, actual);
    }

    @Test
    public void shouldProcessElementWithItalicChildElement() {
        Element paragraph  = new Element("p");
        paragraph.appendChild(new Element("i").text("italic text"));

        TextElementParagraph expected = new TextElementParagraph();

        TextElementStyled italicElement = new TextElementStyled(TextElementStyled.Style.ITALIC);
        italicElement.addText("italic text");

        expected.addChild(italicElement);

        TextElements result = processor.process(paragraph,  chapterInstance, List.of());
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        TextElement firstElement = result.getFirst();
        assertNotNull(firstElement);
        assertTrue(firstElement instanceof TextElementParagraph);

        TextElementParagraph actual = (TextElementParagraph) firstElement;
        assertEquals(expected, actual);
    }

    @Test
    public void shouldProcessElementWithNestedItalicElement() {
        Element paragraph  = new Element("p");
        paragraph.appendChild(new Element("i").appendChild(new Element("b").text("bold text")));

        TextElementParagraph expected = new TextElementParagraph();

        TextElementStyled italicElement = new TextElementStyled(TextElementStyled.Style.ITALIC);

        TextElementStyled boldElement = new TextElementStyled(TextElementStyled.Style.BOLD);
        boldElement.addText("bold text");

        italicElement.addChild(boldElement);

        expected.addChild(italicElement);

        TextElements result = processor.process(paragraph,  chapterInstance, List.of());
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        TextElement firstElement = result.getFirst();
        assertNotNull(firstElement);
        assertTrue(firstElement instanceof TextElementParagraph);

        TextElementParagraph actual = (TextElementParagraph) firstElement;
        assertEquals(expected, actual);
    }

    @Test
    public void shouldProcessParagraphTag() {
        String innerText = "Paragraph text";
        Element element = new Element("p").text(innerText);

        when(formatterProvider.formatText(any(Element.class), eq(ElementType.Paragraph))).thenReturn(new TextElementParagraph(innerText));

        TextElements result = processor.process(element, chapterInstance, List.of());

        assertNotNull(result);
        assertEquals(1, result.size());
        TextElement textElement = result.getFirst();
        assertTrue(textElement instanceof TextElementParagraph);
        TextElementParagraph paragraph = (TextElementParagraph) textElement;
        assertEquals(1, paragraph.getChildren().size());
        assertTrue(paragraph.getChildren().get(0) instanceof TextElementText);
        assertEquals(innerText, paragraph.getChildren().get(0).attr("text"));
    }

    @Test
    public void shouldProcessParagraphElementWithoutAttributesAndKeepText() {
        Element element = new Element("p").text("Paragraph text").addClass("strong");

        when(formatterProvider.formatText(any(Element.class),eq(ElementType.Paragraph))).thenReturn(new TextElementParagraph("Paragraph text"));

        ArgumentCaptor<Element> captor = ArgumentCaptor.forClass(Element.class);

        TextElements result = processor.process(element, chapterInstance, List.of());

        assertNotNull(result);
        assertEquals(1, result.size());
        TextElement textElement = result.getFirst();
        assertTrue(textElement instanceof TextElementParagraph);
        TextElementParagraph paragraph = (TextElementParagraph) textElement;
        assertEquals(1, paragraph.getChildren().size());

        assertEquals("Paragraph text", paragraph.getChildren().get(0).attr("text"));
        verify(formatterProvider).formatText(captor.capture(), eq(ElementType.Paragraph));

        Element cleaned = captor.getValue();

        System.out.println(cleaned);

        assertEquals("p", cleaned.tagName());
        assertEquals(0, cleaned.attributes().size());
        assertEquals("Paragraph text", cleaned.text());
    }


    @Test
    public void shouldReturnEmptyTextElementsWhenFormatterReturnsNull() {
        Element element = new Element("p");

        when(formatterProvider.formatText(any(Element.class), eq(ElementType.Paragraph))).thenReturn(null);

        TextElements result = processor.process(element, new ChapterInstance(), List.of());

        assertNotNull(result, "Result should not be null");
        assertTrue(result.getElements().isEmpty(), "TextElements should be empty when formatter returns null");
    }
}
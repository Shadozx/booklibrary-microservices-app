package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.*;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class QuoteTagProcessorTests {

    private QuoteTagProcessor processor;
    private TextFormatterProvider textFormatterProvider = new DefaultTextFormatterProvider();

    @BeforeEach
    void setUp() {
//        textFormatterProvider = mock(TextFormatterProvider.class);
        processor = new QuoteTagProcessor(textFormatterProvider);

//        when(textFormatterProvider.formatText(any(), eq(ElementType.Quote)))
//                .thenAnswer(invocation -> {
//                    Element el = invocation.getArgument(0);
//                    System.out.println(el);
//                    System.out.println(el.toString());
//
//                    TextElementQuote quote = new TextElementQuote();
//                    Elements children = el.children();
//                    for(var e : children) {
//                        var paragraph = new TextElementParagraph();
//                        paragraph.addText(e.text());
//                        quote.addChild(paragraph);
//                    }
//
//                    return quote;
//                });
    }

    @Test
    public void shouldSupportBlockquoteWithBookClassByDefault() {
        Element supported = new Element("blockquote").addClass("book");

        assertTrue(processor.supports(supported));
    }

    @Test
    public void shouldNotSupportOtherElementByDefault() {
        Element unsupported = new Element("blockquote").addClass("note");

        assertFalse(processor.supports(unsupported));
    }

    @Test
    public void shouldSupportCustomCondition() {
        Predicate<Element> predicate = e -> "quote".equals(e.id());
        processor = new QuoteTagProcessor(textFormatterProvider, predicate);

        Element matching = new Element("div").attr("id", "quote");

        assertTrue(processor.supports(matching));
    }

    @Test
    public void shouldNotSupportCustomCondition() {
        Predicate<Element> predicate = e -> "blockquote".equals(e.tagName());
        processor = new QuoteTagProcessor(textFormatterProvider, predicate);

        Element nonMatching = new Element("div");

        assertFalse(processor.supports(nonMatching));
    }

    @Test
    public void shouldProcessOwnTextElement() {
        Element blockquote = new Element("div").addClass("quote").text("own text");

        TextElementQuote expected = new TextElementQuote();
        expected.addChild(new TextElementParagraph("own text"));

        TextElements result = processor.process(blockquote, new ChapterInstance(), List.of());

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertTrue(result.getFirst() instanceof TextElementQuote);
        TextElementQuote quote = (TextElementQuote) result.getFirst();

        System.out.println(expected.equals(quote));
        assertEquals(expected, quote);
    }

    @Test
    public void shouldProcessElementWithOwnTextAndParagraph() {
        Element quote = new Element("div").text("own text");
        quote.appendChild(new Element("p").text("paragraph text"));

        TextElementQuote expected = new TextElementQuote();
        expected.addChild(new TextElementParagraph("own text"));
        expected.addChild(new TextElementParagraph("paragraph text"));

        TextElements result = processor.process(quote, new ChapterInstance(), List.of());

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertTrue(result.getFirst() instanceof TextElementQuote);
        TextElementQuote actual = (TextElementQuote) result.getFirst();

        System.out.println(expected.equals(actual));
        assertEquals(expected, actual);
    }

    @Test
    public void shouldProcessElementWithOwnTextAndItalic() {
        Element quote = new Element("div").text("own text");
        quote.appendChild(new Element("i").text("italic text"));
        System.out.println(quote);

        TextElementQuote expected = new TextElementQuote();

        TextElementStyled italicElement = new TextElementStyled(TextElementStyled.Style.ITALIC);
        italicElement.addText("italic text");

        TextElementParagraph paragraph = new TextElementParagraph();
        paragraph.addChild(new TextElementText("own text"));
        paragraph.addChild(italicElement);
        expected.addChild(paragraph);

        TextElements result = processor.process(quote, new ChapterInstance(), List.of());

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertTrue(result.getFirst() instanceof TextElementQuote);
        TextElementQuote actual = (TextElementQuote) result.getFirst();

        assertEquals(expected, actual);
    }

    @Test
    public void shouldProcessElementWithOwnTextAndNestedChildrenElements() {
        Element quote = new Element("div");
        Element firstSection = new Element("div");
        firstSection.appendChild(new Element("i").text("italic text"));
        quote.appendChild(firstSection);

        Element secondSection = new Element("div");
        secondSection.appendChild(new Element("p").text("paragraph text"));
        quote.appendChild(secondSection);

        TextElementQuote expected = new TextElementQuote();
        TextElementParagraph paragraph1 = new TextElementParagraph();
        TextElementStyled italicElement = new TextElementStyled(TextElementStyled.Style.ITALIC);
        italicElement.addText("italic text");
        paragraph1.addChild(italicElement);
        expected.addChild(paragraph1);

        TextElementParagraph paragraph2 = new TextElementParagraph();
        paragraph2.addChild(new TextElementText("paragraph text"));
        expected.addChild(paragraph2);

        TextElements result = processor.process(quote, new ChapterInstance(), List.of());

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertTrue(result.getFirst() instanceof TextElementQuote);
        TextElementQuote actual = (TextElementQuote) result.getFirst();

        System.out.println(expected.equals(actual));
        assertEquals(expected, actual);
    }

    @Test
    public void shouldProcessElementWithOwnTextAndMoreNestedChildrenElements() {
        Element quote = new Element("div");
        Element firstSection = new Element("div");
        firstSection.appendChild(new Element("i").text("italic text"));
        quote.appendChild(firstSection);

        Element secondSection = new Element("div");
        Element innerSection = new Element("div");

        innerSection.appendChild(new Element("p").text("paragraph text"));
        secondSection.appendChild(innerSection);
        quote.appendChild(secondSection);

        System.out.println(quote);

        TextElementQuote expected = new TextElementQuote();
        TextElementParagraph paragraph1 = new TextElementParagraph();
        TextElementStyled italicElement = new TextElementStyled(TextElementStyled.Style.ITALIC);
        italicElement.addText("italic text");
        paragraph1.addChild(italicElement);
        expected.addChild(paragraph1);

        TextElementParagraph paragraph2 = new TextElementParagraph();
        paragraph2.addChild(new TextElementText("paragraph text"));
        expected.addChild(paragraph2);

        TextElements result = processor.process(quote, new ChapterInstance(), List.of());

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertTrue(result.getFirst() instanceof TextElementQuote);
        TextElementQuote actual = (TextElementQuote) result.getFirst();

        System.out.println(expected.equals(actual));
        assertEquals(expected, actual);
    }

    @Test
    public void shouldProcessEmptyElement() {
        Element quote = new Element("div");

        TextElementQuote expected = new TextElementQuote();

        TextElements result = processor.process(quote, new ChapterInstance(), List.of());

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertTrue(result.getFirst() instanceof TextElementQuote);
        TextElementQuote actual = (TextElementQuote) result.getFirst();

        assertEquals(expected, actual);
    }

    @Test
    public void shouldProcessElementWithEmptyChildrenElements() {
        Element quote = new Element("div");
        Element paragraph = new Element("p");
        quote.appendChild(paragraph);

        TextElementQuote expected = new TextElementQuote();

        TextElements result = processor.process(quote, new ChapterInstance(), List.of());

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertTrue(result.getFirst() instanceof TextElementQuote);
        TextElementQuote actual = (TextElementQuote) result.getFirst();

        assertEquals(expected, actual);
    }

    @Test
    public void shouldProcessElementWithEmptyInlineChildrenElements() {
        Element quote = new Element("div");
        Element italicElement = new Element("i");
        quote.appendChild(italicElement);

        TextElementQuote expected = new TextElementQuote();
        TextElementParagraph paragraph = new TextElementParagraph();
        paragraph.addChild(new TextElementStyled(TextElementStyled.Style.ITALIC));
        expected.addChild(paragraph);
        TextElements result = processor.process(quote, new ChapterInstance(), List.of());

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        assertTrue(result.getFirst() instanceof TextElementQuote);
        TextElementQuote actual = (TextElementQuote) result.getFirst();

        assertEquals(expected, actual);
    }

//    @Test
//    public void shouldProcessElementWithOnlyOwnText() {
//        QuoteTagProcessor processor = new QuoteTagProcessor(textFormatterProvider);
//
//
//        Element element = new Element("blockquote").addClass("book").text("text").attr("style", "color:red");
//
//        TextElements result = processor.process(element, new ChapterInstance(), List.of());
//
//        // if result is only one
//        assertEquals(1, result.size());
//
//        // if result has same text
//        assertEquals("<i>text</i>", result.first().attr("text"));
//
//        // to check if html element styles are saved
//        assertFalse(result.first().hasFlags());
//
//        verify(textFormatterProvider).formatText(any(Element.class), eq(ElementType.Other));
//    }
//
//    @Test
//    public void shouldPassWithoutOwnTextAndChildren() {
//        Element element = new Element("blockquote").addClass("book");
//
//        if (element.ownText().isEmpty()) {
//            System.out.println("Element doesn't have own text");
//        }
//
//        TextElements result = processor.process(element, new ChapterInstance(), List.of());
//
//        assertTrue(result.isEmpty());
//    }
//
//    @Test
//    public void shouldProcessElementWithChildrenIndividually() {
//        QuoteTagProcessor processor = new QuoteTagProcessor(textFormatterProvider);
//
//        Element element = new Element("blockquote").addClass("book");
//        element.appendChild(new Element("p").text("Child 1").attr("style", "s"));
//        element.appendChild(new Element("p").text("Child 2"));
//
//        when(textFormatterProvider.formatText(any(), eq(ElementType.Other)))
//                .thenAnswer(invocation -> {
//                    Element el = invocation.getArgument(0);
//                    System.out.println(el);
//                    System.out.println(el.toString());
//                    return new TextElement(ElementType.Other, Map.of("text", el.toString()));
//                });
//
//        TextElements result = processor.process(element, new ChapterInstance(), List.of());
//
//        System.out.println(result);
//        assertEquals(2, result.size());
//        assertEquals("<i>Child 1</i>", result.get(0).attr("text"));
//        assertEquals("<i>Child 2</i>", result.get(1).attr("text"));
//        verify(textFormatterProvider, times(2)).formatText(any(Element.class), eq(ElementType.Other));
//    }
//
//    @Test
//    public void shouldPassOnlyTextAndClearAttributesFromChildren() {
//        QuoteTagProcessor processor = new QuoteTagProcessor(textFormatterProvider);
//
//        Element element = new Element("blockquote").addClass("book");
//        element.appendChild(new Element("span").text("Trim this").attr("style", "margin:10px"));
//
//        TextElements result = processor.process(element, new ChapterInstance(), List.of());
//
//        assertFalse(result.isEmpty());
//        assertEquals(1, result.size());
//        assertEquals("<i>Trim this</i>", result.first().attr("text"));
//        assertFalse(result.first().hasFlags());
//
////        verify(textFormatterProvider).formatText(argThat(e ->
////                e.tagName().equals("i") &&
////                        e.text().equals("Trim this") &&
////                        e.attributes().size() == 0
////        ), eq(ElementType.Other));
//    }
}
package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class StrongTagProcessorTests {

    private TextFormatterProvider formatter;
    private StrongTagProcessor processor;

    @BeforeEach
    void setUp() {
        formatter = mock(TextFormatterProvider.class);
        processor = new StrongTagProcessor(formatter); // default predicate
    }

    // === ТЕСТИ supports() ===

    @Test
    void shouldSupportElementWithTagPAndClassStrong() {
        Element element = Jsoup.parse("<p class=\"strong\">Bold text</p>").selectFirst("p");
        assertTrue(processor.supports(element));
    }

    @Test
    void shouldNotSupportElementWithDifferentClass() {
        Element element = Jsoup.parse("<p class=\"note\">Note text</p>").selectFirst("p");
        assertFalse(processor.supports(element));
    }

    @Test
    void shouldSupportElementWhenCustomPredicateMatches() {
        Predicate<Element> customPredicate = el -> el.tagName().equals("h2");
        processor = new StrongTagProcessor(formatter, customPredicate);
        Element element = Jsoup.parse("<h2>Title</h2>").selectFirst("h2");

        assertTrue(processor.supports(element));
    }

    @Test
    void shouldNotSupportElementWhenCustomPredicateReturnsFalse() {
        Predicate<Element> customPredicate = el -> false;
        processor = new StrongTagProcessor(formatter, customPredicate);
        Element element = Jsoup.parse("<p class=\"strong\">Text</p>").selectFirst("p");

        assertFalse(processor.supports(element));
    }

    // === ТЕСТИ process() ===

    @Test
    void shouldProcessElementWithoutAttributesAndKeepText() {
        Element input = Jsoup.parse("<p class=\"strong\" style=\"color:red\">Some bold text</p>").selectFirst("p");
        TextElement mockText = mock(TextElement.class);
        when(formatter.formatText(any(Element.class), eq(ElementType.Styled))).thenReturn(mockText);

        TextElements result = processor.process(input, new ChapterInstance(), List.of());

        assertNotNull(result);
        assertEquals(1, result.getElements().size());
        assertSame(mockText, result.getElements().get(0));

        ArgumentCaptor<Element> captor = ArgumentCaptor.forClass(Element.class);
        verify(formatter).formatText(captor.capture(), eq(ElementType.Styled));

        Element cleaned = captor.getValue();
        assertEquals("b", cleaned.tagName());
        assertEquals(0, cleaned.attributes().size());
        assertEquals("Some bold text", cleaned.text());
    }

    @Test
    void shouldReturnEmptyTextElementsWhenFormatterReturnsNull() {
        Element input = Jsoup.parse("<p class=\"strong\">Some text</p>").selectFirst("p");

        // Мок, який повертає null
        when(formatter.formatText(any(Element.class), eq(ElementType.Styled))).thenReturn(null);

        TextElements result = processor.process(input, new ChapterInstance(), List.of());

        assertNotNull(result, "Result should not be null");
        assertTrue(result.getElements().isEmpty(), "TextElements should be empty when formatter returns null");
    }
}
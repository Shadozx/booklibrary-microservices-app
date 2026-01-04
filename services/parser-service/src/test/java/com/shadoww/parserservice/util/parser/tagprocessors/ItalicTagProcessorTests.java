package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElementStyled;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ItalicTagProcessorTests {

    private TextFormatterProvider textFormatterProvider;
    private ItalicTagProcessor processor;
    private final ChapterInstance chapter = new ChapterInstance();

    @BeforeEach
    public void setup() {
        textFormatterProvider = mock(TextFormatterProvider.class);
        processor = new ItalicTagProcessor(textFormatterProvider);
    }

    @Test
    public void shouldSupportITag() {
        Element element = new Element("i");
        assertTrue(processor.supports(element));
    }

    @Test
    public void shouldSupportEmTag() {
        Element element = new Element("em");
        assertTrue(processor.supports(element));
    }

    @Test
    public void shouldNotSupportOtherTag() {
        Element element = new Element("b").text("bold");
        assertFalse(processor.supports(element));
    }

    @Test
    public void shouldSupportWithCustomCondition() {
        Predicate<Element> condition = (e)->e.tagName().equals("p");

        processor = new ItalicTagProcessor(textFormatterProvider, condition);
        Element element = new Element("p");

        assertTrue(processor.supports(element));
    }

    @Test
    public void shouldNotSupportOtherWithCustomCondition() {
        Predicate<Element> condition = (e)->e.tagName().equals("p");

        processor = new ItalicTagProcessor(textFormatterProvider, condition);
        Element element = new Element("i");

        assertFalse(processor.supports(element));
    }

    @Test
    public void shouldProcessItalicElementWithoutAttributes() {
        String innerText = "italic text";
        Element element = new Element("i").text(innerText);

        TextElement formatted = new TextElementStyled(innerText, TextElementStyled.Style.ITALIC);
        when(textFormatterProvider.formatText(any(Element.class), eq(ElementType.Styled)))
                .thenReturn(formatted);
        TextElements result = processor.process(element, chapter, List.of());

        assertNotNull(result);
        assertEquals(1, result.getElements().size());

        ArgumentCaptor<Element> captor = ArgumentCaptor.forClass(Element.class);

        verify(textFormatterProvider).formatText(captor.capture(), eq(ElementType.Styled));

        Element cleaned = captor.getValue();
        assertEquals("i", cleaned.tagName());
        assertEquals(0, cleaned.attributes().size());
        assertEquals(innerText, cleaned.text());
    }
}

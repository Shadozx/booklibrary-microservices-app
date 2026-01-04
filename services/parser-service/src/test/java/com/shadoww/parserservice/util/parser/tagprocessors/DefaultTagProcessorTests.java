package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElementOther;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DefaultTagProcessorTests {

    private TextFormatterProvider mockFormatter;
    private DefaultTagProcessor processor;

    @BeforeEach
    public void setUp() {
        mockFormatter = mock(TextFormatterProvider.class);
        processor = new DefaultTagProcessor(mockFormatter);
    }

    @Test
    public void shouldAlwaysSupportAnyElement() {
        Element el = new Element("div");
        assertTrue(processor.supports(el));

        Element el2 = new Element("anything");
        assertTrue(processor.supports(el2));
    }

    @Test
    public void shouldProcessElementByCallingFormatTextWithClearedAttributes() {
        Element el = spy(new Element("div"));
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = new ArrayList<>();

        TextElement expected = new TextElementOther("");
        when(mockFormatter.formatText(any(Element.class), eq(ElementType.Other))).thenReturn(expected);

        TextElements result = processor.process(el, chapter, images);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertSame(expected, result.getFirst());

        // Перевірка що clearAttributes викликалось
        verify(el, times(1)).clearAttributes();

        // Перевірка, що виклик formatText був з елементом після clearAttributes та типом Other
        verify(mockFormatter, times(1)).formatText(any(Element.class), eq(ElementType.Other));
    }
}
package com.shadoww.parserservice.util.parser.paragraphprocessor;

import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.tagprocessors.TagProcessor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LibreBookParagraphProcessorTests {

    @Test
    void shouldReturnProcessedTextElementsWhenSupportedProcessorFound() {
        Element element = Jsoup.parse("<p>Test</p>").body().child(0);
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = List.of();

        TagProcessor processor = mock(TagProcessor.class);
        when(processor.supports(element)).thenReturn(true);

        TextElements expected = new TextElements();
        when(processor.process(element, chapter, images)).thenReturn(expected);

        LibreBookParagraphProcessor paragraphProcessor = new LibreBookParagraphProcessor(List.of(processor));

        TextElements result = paragraphProcessor.getParagraph(element, chapter, images);

        assertSame(expected, result);
        verify(processor).supports(element);
        verify(processor).process(element, chapter, images);
    }

    @Test
    void shouldReturnEmptyTextElementsWhenNoProcessorSupportsElement() {
        Element element = Jsoup.parse("<div>Unsupported</div>").body().child(0);
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = List.of();

        TagProcessor unsupported = mock(TagProcessor.class);
        when(unsupported.supports(element)).thenReturn(false);

        LibreBookParagraphProcessor paragraphProcessor = new LibreBookParagraphProcessor(List.of(unsupported));

        TextElements result = paragraphProcessor.getParagraph(element, chapter, images);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(unsupported).supports(element);
        verify(unsupported, never()).process(any(), any(), any());
    }

    @Test
    void shouldReturnEmptyTextElementsWhenNoProcessorsProvided() {
        Element element = Jsoup.parse("<p>No processors</p>").body().child(0);
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = List.of();

        LibreBookParagraphProcessor paragraphProcessor = new LibreBookParagraphProcessor(Collections.emptyList());

        TextElements result = paragraphProcessor.getParagraph(element, chapter, images);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldHandleNullElementGracefully() {
        Element element = null;
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = List.of();

        TagProcessor processor = mock(TagProcessor.class);
        when(processor.supports(null)).thenReturn(false);

        LibreBookParagraphProcessor paragraphProcessor = new LibreBookParagraphProcessor(List.of(processor));

        TextElements result = paragraphProcessor.getParagraph(element, chapter, images);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(processor).supports(null);
        verify(processor, never()).process(any(), any(), any());
    }

    @Test
    void shouldUseFirstSupportingProcessor() {
        TagProcessor firstProcessor = mock(TagProcessor.class);
        TagProcessor secondProcessor = mock(TagProcessor.class);
        Element element = mock(Element.class);
        ChapterInstance chapter = mock(ChapterInstance.class);
        List<ImageInstance> images = List.of();

        when(firstProcessor.supports(element)).thenReturn(true);
        when(secondProcessor.supports(element)).thenReturn(true);
        TextElements result = new TextElements();
        when(firstProcessor.process(element, chapter, images)).thenReturn(result);

        LibreBookParagraphProcessor processor = new LibreBookParagraphProcessor(List.of(firstProcessor, secondProcessor));

        TextElements actual = processor.getParagraph(element, chapter, images);

        assertThat(actual).isSameAs(result);
        verify(firstProcessor).process(element, chapter, images);
        verify(secondProcessor, never()).process(any(), any(), any());
    }

    @Test
    void shouldHandleNullChapterAndImagesGracefully() {
        TagProcessor processorMock = mock(TagProcessor.class);
        Element element = mock(Element.class);

        when(processorMock.supports(element)).thenReturn(true);
        when(processorMock.process(eq(element), isNull(), isNull()))
                .thenReturn(new TextElements());

        LibreBookParagraphProcessor processor = new LibreBookParagraphProcessor(List.of(processorMock));

        TextElements result = processor.getParagraph(element, null, null);

        assertThat(result).isNotNull();
        verify(processorMock).process(eq(element), isNull(), isNull());
    }

    @Test
    void testGetParagraph_withSupportedProcessor_returnsProcessedTextElements() {
        TagProcessor mockProcessor = mock(TagProcessor.class);
        Element mockElement = mock(Element.class);
        ChapterInstance chapterInstance = mock(ChapterInstance.class);
        List<ImageInstance> images = new ArrayList<>();
        TextElements expectedTextElements = new TextElements();

        when(mockProcessor.supports(mockElement)).thenReturn(true);
        when(mockProcessor.process(mockElement, chapterInstance, images)).thenReturn(expectedTextElements);

        LibreBookParagraphProcessor processor = new LibreBookParagraphProcessor(List.of(mockProcessor));

        TextElements actual = processor.getParagraph(mockElement, chapterInstance, images);

        assertSame(expectedTextElements, actual);
    }

    @Test
    void testGetParagraph_withNoSupportedProcessor_returnsEmptyTextElements() {
        TagProcessor mockProcessor = mock(TagProcessor.class);
        Element mockElement = mock(Element.class);
        ChapterInstance chapterInstance = mock(ChapterInstance.class);
        List<ImageInstance> images = new ArrayList<>();

        when(mockProcessor.supports(mockElement)).thenReturn(false);

        LibreBookParagraphProcessor processor = new LibreBookParagraphProcessor(List.of(mockProcessor));

        TextElements actual = processor.getParagraph(mockElement, chapterInstance, images);

        assertNotNull(actual);
        assertTrue(actual.isEmpty());
    }
}

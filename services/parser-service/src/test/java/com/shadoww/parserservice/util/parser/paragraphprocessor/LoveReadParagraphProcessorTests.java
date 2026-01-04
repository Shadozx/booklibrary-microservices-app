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

public class LoveReadParagraphProcessorTests {
    @Test
    void shouldReturnProcessedTextElementsWhenSupportedProcessorFound() {
        // given
        Element element = Jsoup.parse("<p>Test</p>").body().child(0);
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = List.of();

        TagProcessor processor = mock(TagProcessor.class);
        when(processor.supports(element)).thenReturn(true);

        TextElements expected = new TextElements();
        when(processor.process(element, chapter, images)).thenReturn(expected);

        LoveReadParagraphProcessor paragraphProcessor = new LoveReadParagraphProcessor(List.of(processor));

        // when
        TextElements result = paragraphProcessor.getParagraph(element, chapter, images);

        // then
        assertSame(expected, result);
        verify(processor).supports(element);
        verify(processor).process(element, chapter, images);
    }

    @Test
    void shouldReturnEmptyTextElementsWhenNoProcessorSupportsElement() {
        // given
        Element element = Jsoup.parse("<div>Unsupported</div>").body().child(0);
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = List.of();

        TagProcessor unsupported = mock(TagProcessor.class);
        when(unsupported.supports(element)).thenReturn(false);

        LoveReadParagraphProcessor paragraphProcessor = new LoveReadParagraphProcessor(List.of(unsupported));

        // when
        TextElements result = paragraphProcessor.getParagraph(element, chapter, images);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(unsupported).supports(element);
        verify(unsupported, never()).process(any(), any(), any());
    }

    @Test
    void shouldReturnEmptyTextElementsWhenNoProcessorsProvided() {
        // given
        Element element = Jsoup.parse("<p>No processors</p>").body().child(0);
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = List.of();

        LoveReadParagraphProcessor paragraphProcessor = new LoveReadParagraphProcessor(Collections.emptyList());

        // when
        TextElements result = paragraphProcessor.getParagraph(element, chapter, images);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldHandleNullElementGracefully() {
        // given
        Element element = null;
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = List.of();

        TagProcessor processor = mock(TagProcessor.class);
        when(processor.supports(null)).thenReturn(false);

        LoveReadParagraphProcessor paragraphProcessor = new LoveReadParagraphProcessor(List.of(processor));

        // when
        TextElements result = paragraphProcessor.getParagraph(element, chapter, images);

        // then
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

        LoveReadParagraphProcessor processor = new LoveReadParagraphProcessor(List.of(firstProcessor, secondProcessor));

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

        LoveReadParagraphProcessor processor = new LoveReadParagraphProcessor(List.of(processorMock));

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

        LoveReadParagraphProcessor processor = new LoveReadParagraphProcessor(List.of(mockProcessor));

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

        LoveReadParagraphProcessor processor = new LoveReadParagraphProcessor(List.of(mockProcessor));

        TextElements actual = processor.getParagraph(mockElement, chapterInstance, images);

        assertNotNull(actual);
        assertTrue(actual.isEmpty()); // assuming TextElements has isEmpty()
    }

}

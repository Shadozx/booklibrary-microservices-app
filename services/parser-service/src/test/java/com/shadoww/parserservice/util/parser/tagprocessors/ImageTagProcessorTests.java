package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class ImageTagProcessorTests {

    private ImageProcessor mockImageProcessor;
    private ImageTagProcessor imageTagProcessor;

    @BeforeEach
    public void setUp() {
        mockImageProcessor = mock(ImageProcessor.class);
        imageTagProcessor = new ImageTagProcessor(mockImageProcessor);
    }

    // === ТЕСТИ ДЛЯ КОНСТРУКТОРІВ ===

    @Test
    public void shouldSupportImgTagUsingDefaultConstructor() {
        Element img = new Element("img");
        Element div = new Element("div");

        assertTrue(imageTagProcessor.supports(img));
        assertFalse(imageTagProcessor.supports(div));
    }

    @Test
    public void shouldRespectCustomPredicateInConstructor() {
        Predicate<Element> customPredicate = el -> "custom".equals(el.tagName());
        ImageTagProcessor processor = new ImageTagProcessor(mockImageProcessor, customPredicate);

        Element custom = new Element("custom");
        Element img = new Element("img");

        assertTrue(processor.supports(custom));
        assertFalse(processor.supports(img));
    }

    // === ТЕСТИ ДЛЯ МЕТОДУ supports(...) ===

    @Test
    public void shouldReturnTrueForImgTag() {
        Element img = new Element("img");
        assertTrue(imageTagProcessor.supports(img));
    }

    @Test
    public void shouldReturnFalseForNonImgTag() {
        Element span = new Element("span");
        assertFalse(imageTagProcessor.supports(span));
    }

    // === ТЕСТИ ДЛЯ МЕТОДУ process(...) ===

    @Test
    public void shouldReturnTextElementsFromImageProcessor() {
        Element img = new Element("img");
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = new ArrayList<>();

        TextElements expected = new TextElements();
        when(mockImageProcessor.processImage(img, chapter, images)).thenReturn(expected);


        TextElements result = imageTagProcessor.process(img, chapter, images);

        assertNotNull(result);
        assertSame(expected, result);
        verify(mockImageProcessor, times(1)).processImage(img, chapter, images);
    }

    @Test
    public void shouldReturnEmptyTextElementsOnProcessingException() {
        Element img = new Element("img");
        ChapterInstance chapter = new ChapterInstance();
        List<ImageInstance> images = new ArrayList<>();

        when(mockImageProcessor.processImage(img, chapter, images)).thenThrow(new RuntimeException("Test exception"));

        TextElements result = imageTagProcessor.process(img, chapter, images);

        assertNotNull(result);
        assertTrue(result.isEmpty()); // або перевірка через isEmpty(), якщо є
        verify(mockImageProcessor, times(1)).processImage(img, chapter, images);
    }
}
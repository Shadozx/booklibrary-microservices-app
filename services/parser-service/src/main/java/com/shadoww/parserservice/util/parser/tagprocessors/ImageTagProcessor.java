package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import org.jsoup.nodes.Element;

import java.util.List;
import java.util.function.Predicate;
import java.util.logging.Logger;

public class ImageTagProcessor implements TagProcessor {
    private final ImageProcessor imageProcessor;
    private final Predicate<Element> condition;

    public ImageTagProcessor(ImageProcessor imageProcessor) {
        this(imageProcessor, TagProcessorPredicates.tag("img"));
    }

    public ImageTagProcessor(ImageProcessor imageProcessor, Predicate<Element> condition) {
        this.imageProcessor = imageProcessor;
        this.condition = condition;
    }

    @Override
    public boolean supports(Element element) {
        return condition.test(element);
    }

    @Override
    public TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        try {
            return imageProcessor.processImage(element, current, chapterImages);
        } catch (Exception e) {
            System.out.println("Failed to process image: " + e.getMessage());
            return new TextElements();
        }
    }
}
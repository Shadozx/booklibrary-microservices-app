package com.shadoww.parserservice.util.parser.tagprocessors;


import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.List;
import java.util.function.Predicate;

public class ImageParagraphTagProcessor implements TagProcessor {

    private final ParagraphProcessor paragraphProcessor;

    private final Predicate<Element> condition;

    public ImageParagraphTagProcessor(ParagraphProcessor paragraphProcessor) {
        this(paragraphProcessor, TagProcessorPredicates.tag("p").and(e -> !e.select("img").isEmpty()));
    }


    public ImageParagraphTagProcessor(ParagraphProcessor paragraphProcessor, Predicate<Element> condition) {
        this.paragraphProcessor = paragraphProcessor;
        this.condition = condition;
    }

    @Override
    public boolean supports(Element element) {
        return condition.test(element);
    }

    @Override
    public TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        Elements images = element.select("img");

        TextElements textElements = new TextElements();
        for (Element img : images) {
            img.removeAttr("class");
            textElements.addAll(paragraphProcessor.getParagraph(img, current, chapterImages));
        }
        return textElements;


    }
}
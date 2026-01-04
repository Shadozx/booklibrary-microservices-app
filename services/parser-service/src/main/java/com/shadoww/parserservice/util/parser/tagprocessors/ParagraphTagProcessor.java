package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;

import java.util.List;
import java.util.function.Predicate;

public class ParagraphTagProcessor implements TagProcessor {
    private final TextFormatterProvider textFormatterProvider;
    private final Predicate<Element> condition;

    public ParagraphTagProcessor(TextFormatterProvider textFormatterProvider) {
        this(textFormatterProvider, TagProcessorPredicates.tag("p"));
    }

    public ParagraphTagProcessor(TextFormatterProvider textFormatterProvider, Predicate<Element> condition) {
        this.textFormatterProvider = textFormatterProvider;
        this.condition = condition;
    }

    @Override
    public boolean supports(Element element) {
        return condition.test(element);
    }

    @Override
    public TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        TextElements textElements = new TextElements();

        TextElement newParagraphElement = textFormatterProvider.formatText(element.clearAttributes(), ElementType.Paragraph);

        if (newParagraphElement == null) {
            return textElements;
        }

        textElements.add(newParagraphElement);

        return textElements;
    }
}
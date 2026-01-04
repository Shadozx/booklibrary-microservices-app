package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;

import java.util.List;
import java.util.function.Predicate;

public class StrongTagProcessor implements TagProcessor {
    private final TextFormatterProvider textFormatterProvider;
    private final Predicate<Element> condition;

    public StrongTagProcessor(TextFormatterProvider textFormatterProvider) {
        this(textFormatterProvider, TagProcessorPredicates.tagWithClass("p", "strong"));
    }

    public StrongTagProcessor(TextFormatterProvider textFormatterProvider, Predicate<Element> condition) {
        this.textFormatterProvider = textFormatterProvider;
        this.condition = condition;
    }

    @Override
    public boolean supports(Element element) {
        return condition.test(element);
    }

    @Override
    public TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        Element cleanElement = element.tagName("b").clearAttributes();
        TextElement textElement = textFormatterProvider.formatText(cleanElement, ElementType.Styled);

        TextElements textElements = new TextElements();
        if (textElement == null) {
            return textElements;
        }
        textElements.add(textElement);
        return textElements;
    }

}
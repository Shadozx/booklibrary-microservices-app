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

public class ItalicTagProcessor implements TagProcessor {
    private final TextFormatterProvider textFormatterProvider;
    private final Predicate<Element> condition;

    public ItalicTagProcessor(TextFormatterProvider textFormatterProvider) {
        this(textFormatterProvider, TagProcessorPredicates.or(
                TagProcessorPredicates.tag("i"),
                TagProcessorPredicates.tag("em")
        ));
    }

    public ItalicTagProcessor(TextFormatterProvider textFormatterProvider, Predicate<Element> condition) {
        this.textFormatterProvider = textFormatterProvider;
        this.condition = condition;
    }

    @Override
    public boolean supports(Element element) {
        return condition.test(element);
    }

    @Override
    public TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        Element italicElement = element.tagName("i").clearAttributes();

        TextElements textElements = new TextElements();

        TextElement textElement = textFormatterProvider.formatText(italicElement, ElementType.Styled);

        if (textElement == null) {
            return textElements;
        }

        textElements.add(textElement);

        return textElements;
    }
}
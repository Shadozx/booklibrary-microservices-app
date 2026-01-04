package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;

import java.util.List;
import java.util.function.Predicate;

public class DefaultTagProcessor implements TagProcessor {
    private final TextFormatterProvider textFormatterProvider;
    private final Predicate<Element> condition = element -> true;

    public DefaultTagProcessor(TextFormatterProvider textFormatterProvider) {
        this.textFormatterProvider = textFormatterProvider;
    }

    @Override
    public boolean supports(Element element) {
        return condition.test(element);
    }

    @Override
    public TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        return new TextElements(List.of(textFormatterProvider.formatText(element.clearAttributes(), ElementType.Other)));
    }
}